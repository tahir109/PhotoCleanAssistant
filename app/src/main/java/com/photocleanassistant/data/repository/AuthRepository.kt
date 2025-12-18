package com.photocleanassistant.data.repository

import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepository(private val context: Context) {

    private val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestEmail()
        // Scopes for Google Photos
        // Note: For real production, you'd use "https://www.googleapis.com/auth/photoslibrary.readonly"
        // But for development/testing, ensure you have the correct client ID if needed
        .requestScopes(Scope("https://www.googleapis.com/auth/photoslibrary.readonly"))
        .build()

    private val googleSignInClient: GoogleSignInClient = GoogleSignIn.getClient(context, gso)

    private val _currentAccount = MutableStateFlow<GoogleSignInAccount?>(GoogleSignIn.getLastSignedInAccount(context))
    val currentAccount: StateFlow<GoogleSignInAccount?> = _currentAccount.asStateFlow()

    fun getSignInIntent(): Intent {
        return googleSignInClient.signInIntent
    }

    fun handleSignInResult(account: GoogleSignInAccount?) {
        _currentAccount.value = account
    }

    fun signOut(onComplete: () -> Unit) {
        googleSignInClient.signOut().addOnCompleteListener {
            _currentAccount.value = null
            onComplete()
        }
    }

    fun getAccessToken(): String? {
        // In a real app, you'd use GoogleAuthUtil.getToken() or similar to get the OAuth2 token
        // for the photoslibrary scope. For now, we return the account's idToken or a placeholder.
        // Getting the actual OAuth2 token often requires a separate coroutine or task.
        return _currentAccount.value?.idToken
    }
}
