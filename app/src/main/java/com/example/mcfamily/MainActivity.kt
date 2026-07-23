// ── REEMPLAZA MainActivity.kt ──
package com.example.mcfamily

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.mcfamily.presentation.navigation.McFamilyNavHost
import com.example.mcfamily.presentation.theme.McFamilyTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var auth: FirebaseAuth
    @Inject lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            McFamilyTheme {
                Surface(modifier = Modifier.fillMaxSize()) {

                    val isAuthenticated = auth.currentUser != null
                    var isChild by remember { mutableStateOf(false) }
                    var roleLoaded by remember { mutableStateOf(!isAuthenticated) }

                    // Si ya está autenticado, leer rol antes de mostrar la UI
                    LaunchedEffect(isAuthenticated) {
                        if (isAuthenticated) {
                            val uid = auth.currentUser?.uid ?: return@LaunchedEffect
                            firestore.collection("families").document(uid).get()
                                .addOnSuccessListener { doc ->
                                    isChild = doc.getString("role") == "CHILD"
                                    roleLoaded = true
                                }
                                .addOnFailureListener {
                                    roleLoaded = true
                                }
                        }
                    }

                    if (roleLoaded) {
                        McFamilyNavHost(
                            startAuthenticated = isAuthenticated,
                            startAsChild = isChild
                        )
                    }
                }
            }
        }
    }
}
