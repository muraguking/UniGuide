package com.jeff.eduguide.auth

import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

class GoogleAuthUiClient(
    private val context: Context,
    private val webClientId: String
) {
    private val client by lazy {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()

        GoogleSignIn.getClient(context, options)
    }

    val signInIntent: Intent
        get() = client.signInIntent

    fun getIdTokenFromIntent(intent: Intent?): String? {
        return try {
            GoogleSignIn.getSignedInAccountFromIntent(intent)
                .getResult(ApiException::class.java)
                .idToken
        } catch (_: ApiException) {
            null
        }
    }
}
