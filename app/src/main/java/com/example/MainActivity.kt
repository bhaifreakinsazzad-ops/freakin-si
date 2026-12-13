package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.FirebaseAiService
import com.example.data.ai.configureAppCheck
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.signOut
import com.example.data.repository.EngineRepository
import com.example.ui.MainViewModel
import com.example.ui.NotRealEngineApp
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.NotRealEngineTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Configure Firebase App Check before any ViewModel, Firestore, or Firebase.ai call.
        configureAppCheck(this, intent)

        val firebaseAuth = FirebaseAuth.getInstance()
        val firestoreDb = FirebaseFirestore.getInstance(getString(R.string.firestore_database_id))
        val repository = EngineRepository(
            db = firestoreDb,
            auth = firebaseAuth,
            aiService = FirebaseAiService()
        )

        setContent {
            NotRealEngineTheme {
                val scope = rememberCoroutineScope()
                val authFlow = remember(firebaseAuth) { firebaseAuth.authStateFlow() }
                val currentUser by authFlow.collectAsStateWithLifecycle(
                    initialValue = firebaseAuth.currentUser
                )

                val signedInUser = currentUser
                if (signedInUser == null) {
                    AuthScreen(auth = firebaseAuth)
                } else {
                    key(signedInUser.uid) {
                        val vm: MainViewModel = viewModel(
                            key = signedInUser.uid,
                            factory = MainViewModel.Factory(repository, signedInUser.uid)
                        )
                        NotRealEngineApp(
                            viewModel = vm,
                            currentUser = signedInUser,
                            onSignOut = {
                                scope.launch {
                                    signOut(this@MainActivity, firebaseAuth)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
