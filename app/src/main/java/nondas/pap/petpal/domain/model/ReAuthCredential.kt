package nondas.pap.petpal.domain.model

interface ReAuthCredential {
    data class Password(val value: String) : ReAuthCredential
    data class GoogleToken(val idToken: String) : ReAuthCredential
}