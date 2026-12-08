package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.example.ui.theme.*
import kotlinx.coroutines.launch

private const val OVERPULSE_WEB_CLIENT_ID = "162943076485-v5fhr91qophm87ta4ttjv17kk327l0ke.apps.googleusercontent.com"

@Composable
fun ProfileDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity
    val auth = remember { FirebaseAuth.getInstance() }
    var user by remember { mutableStateOf(auth.currentUser) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = CardSlate,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(64.dp))
                Text("Your OverPulse Profile", color = TextPrimary)
                if (user != null) {
                    Text(user?.displayName ?: "OverPulse Player", color = TextPrimary)
                    Text(user?.email ?: "", color = TextSecondary)
                    OutlinedButton(onClick = {
                        auth.signOut()
                        user = null
                        message = "You have signed out."
                    }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Logout, contentDescription = null)
                        Text("  Sign out")
                    }
                } else {
                    Text("Sign in to sync your player profile.", color = TextSecondary)
                    Button(
                        enabled = !busy && activity != null,
                        onClick = {
                            if (activity == null) {
                                message = "Please reopen the app and try again."
                            } else {
                                busy = true
                                message = ""
                                scope.launch {
                                    try {
                                        val googleOption = GetGoogleIdOption.Builder()
                                            .setFilterByAuthorizedAccounts(false)
                                            .setServerClientId(OVERPULSE_WEB_CLIENT_ID)
                                            .setAutoSelectEnabled(false)
                                            .build()
                                        val request = GetCredentialRequest.Builder()
                                            .addCredentialOption(googleOption)
                                            .build()
                                        val result = CredentialManager.create(context).getCredential(activity, request)
                                        val credential = result.credential
                                        if (credential is CustomCredential &&
                                            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                                        ) {
                                            val google = GoogleIdTokenCredential.createFrom(credential.data)
                                            val firebaseCredential = GoogleAuthProvider.getCredential(google.idToken, null)
                                            auth.signInWithCredential(firebaseCredential)
                                                .addOnCompleteListener { task ->
                                                    busy = false
                                                    if (task.isSuccessful) {
                                                        user = auth.currentUser
                                                        message = "Google Sign-In successful."
                                                    } else {
                                                        message = task.exception?.localizedMessage ?: "Sign-In failed."
                                                    }
                                                }
                                        } else {
                                            busy = false
                                            message = "Google account credential was not returned."
                                        }
                                    } catch (e: GetCredentialException) {
                                        busy = false
                                        message = e.localizedMessage ?: "Google Sign-In cancelled or unavailable."
                                    } catch (e: Exception) {
                                        busy = false
                                        message = e.localizedMessage ?: "Unable to sign in."
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = MidnightSlate),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null)
                        Text(if (busy) "Connecting..." else "Continue with Google")
                    }
                }
                if (message.isNotBlank()) Text(message, color = TextSecondary)
                Spacer(Modifier.height(2.dp))
                OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Close") }
            }
        }
    }
}
