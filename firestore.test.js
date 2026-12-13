const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("crm_leads").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Anon",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile: owner create & partial update succeed; cross-user & ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Founder",
      email: "alice@example.com",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Updated",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hijacked" }));

  // Ghost RBAC field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      isAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("CRM leads & projects: owner queries and mutations succeed; cross-user and extra 'id' fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("crm_leads").doc("lead_1").set({
      name: "Sarah M.",
      business: "Bloom Candles",
      email: "sarah@bloomco.com",
      phone: "+15550101",
      status: "active",
      valueUsd: 2400,
      source: "Referral",
      notes: "Needs brand kit",
      createdAt: now,
      updatedAt: now,
    })
  );

  // List query matching Kotlin repository
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("crm_leads").get()
  );

  // Partial update preserving createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("crm_leads").doc("lead_1").update({
      status: "completed",
      valueUsd: 3000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject @DocumentId 'id' in payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("crm_leads").doc("lead_2").set({
      id: "lead_2",
      name: "Bad",
      business: "Bad Co",
      status: "active",
      valueUsd: 100,
      source: "Direct",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user list denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("crm_leads").get()
  );
});

test("Support thread parent gate & terminal state locking", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Orphaned message without parent thread fails
  await assertFails(
    aliceDb
      .collection("users").doc(ALICE_UID)
      .collection("support_threads").doc("missing_thread")
      .collection("messages").doc("msg_1")
      .set({
        senderRole: "client",
        body: "Hello?",
        createdAt: now,
      })
  );

  // Create thread then message succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("support_threads").doc("t_1").set({
      subject: "Need LLC advice",
      category: "business-problem",
      priority: "high",
      preferredContact: "email",
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("users").doc(ALICE_UID)
      .collection("support_threads").doc("t_1")
      .collection("messages").doc("msg_1")
      .set({
        senderRole: "client",
        body: "Which state is best?",
        createdAt: now,
      })
  );

  // Resolve thread, then verify further non-admin updates are locked
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("support_threads").doc("t_1").update({
      status: "resolved",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("support_threads").doc("t_1").update({
      status: "open",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Notifications 'read' boolean and service order terminal state lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n1").set({
      title: "Welcome",
      body: "Workspace synced.",
      read: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n1").update({
      read: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("service_orders").doc("ord_1").set({
      serviceId: "growth-engine",
      serviceName: "Starter Growth Engine",
      customerName: "Alice",
      customerEmail: "alice@example.com",
      amountUsd: 199,
      paymentMethod: "manual",
      status: "pending_review",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("service_orders").doc("ord_1").update({
      status: "completed",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("service_orders").doc("ord_1").update({
      status: "pending_review",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
