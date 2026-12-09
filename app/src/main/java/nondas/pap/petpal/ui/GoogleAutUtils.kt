package nondas.pap.petpal.ui

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import nondas.pap.petpal.R

suspend fun launchCredential(
    context: Context,
    onRequestResult: (String) -> Unit
) {
    try {
        val signInWithGoogleOption = GetSignInWithGoogleOption
            .Builder(serverClientId = context.getString(R.string.default_web_client_id))
            .build()


        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()

        val result = CredentialManager.create(context).getCredential(
            request = request,
            context = context
        )

        val credential = result.credential

        if (credential is androidx.credentials.CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {

            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)

            onRequestResult(googleIdTokenCredential.idToken)

        }
        else {
            // This is the silent failure path — log it
            Log.e("CREDENTIAL", "Wrong credential type: ${credential::class.simpleName} type=${credential.type}")
        }

    } catch (e: NoCredentialException) {
        Log.w("CREDENTIAL", "No credentials available", e)
    } catch (e: androidx.credentials.exceptions.GetCredentialException) {
        Log.w("CREDENTIAL", "GetCredentialException: ${e.javaClass.simpleName} — ${e.message}", e)
    } catch (e: Exception) {
        Log.e("CREDENTIAL", "Unexpected exception during sign-in", e)
    }


}