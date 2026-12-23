package nondas.pap.petpal.data

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.AdditionalUserInfo
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserInfo
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.model.ReAuthCredential
import nondas.pap.petpal.domain.model.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockedStatic
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.any
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

@RunWith(MockitoJUnitRunner::class)
class UserDataRepositoryTest {

    private lateinit var userRepository: UserDataRepository

    @Mock
    private lateinit var firebaseAuth: MockedStatic<FirebaseAuth>

    @Mock
    private lateinit var emailAuthProvider: MockedStatic<EmailAuthProvider>

    @Mock
    private lateinit var googleAuthProvider: MockedStatic<GoogleAuthProvider>

    @Mock
    private lateinit var auth: FirebaseAuth

    @Mock
    private lateinit var firebaseUser: FirebaseUser

    @Mock
    private lateinit var authResult: AuthResult

    @Mock
    private lateinit var emailCredential: AuthCredential

    @Mock
    private lateinit var googleCredential: AuthCredential

    @Mock
    private lateinit var firestore: FirebaseFirestore

    @Mock
    private lateinit var userCollection: CollectionReference

    @Mock
    private lateinit var userDocument: DocumentReference

    private val exception = IllegalStateException("Firebase failed")

    @Before
    fun setUp() {
        firebaseAuth.`when`<FirebaseAuth> { FirebaseAuth.getInstance() }.thenReturn(auth)
        emailAuthProvider.`when`<AuthCredential> {
            EmailAuthProvider.getCredential("john@example.com", "password")
        }.thenReturn(emailCredential)
        googleAuthProvider.`when`<AuthCredential> {
            GoogleAuthProvider.getCredential("token", null)
        }.thenReturn(googleCredential)
        whenever(auth.currentUser).thenReturn(firebaseUser)
        whenever(authResult.user).thenReturn(firebaseUser)
        whenever(firebaseUser.uid).thenReturn("userId")
        whenever(firebaseUser.email).thenReturn("john@example.com")
        whenever(firestore.collection("User")).thenReturn(userCollection)
        whenever(userCollection.document("userId")).thenReturn(userDocument)

        userRepository = UserDataRepository(firestore)
    }

    @Test
    fun get_emitsUser() = runTest {
        val user = User(fullName = "John Doe", email = "john@example.com")
        val snapshot = mock<DocumentSnapshot>()
        whenever(snapshot.toObject(User::class.java)).thenReturn(user)
        userDocument.emitsSnapshots(snapshot)

        val result = userRepository.get().first()

        assertEquals(user, result)
    }

    @Test
    fun get_whenDocumentIsMissing_throwsException() = runTest {
        userDocument.emitsSnapshots(mock<DocumentSnapshot>())

        val result = runCatching { userRepository.get().first() }

        assertEquals("User not found", result.exceptionOrNull()?.message)
    }

    @Test
    fun get_whenNotAuthenticated_throwsException() = runTest {
        whenever(auth.currentUser).thenReturn(null)

        val result = runCatching { userRepository.get().first() }

        assertEquals("Not authenticated", result.exceptionOrNull()?.message)
        verifyNoInteractions(firestore)
    }

    @Test
    fun login_signsInWithEmailAndPassword() = runTest {
        whenever(auth.signInWithEmailAndPassword("john@example.com", "password"))
            .thenReturn(Tasks.forResult(authResult))

        userRepository.login("john@example.com", "password")

        verify(auth).signInWithEmailAndPassword("john@example.com", "password")
    }

    @Test
    fun login_whenSignInFails_throwsException() = runTest {
        whenever(auth.signInWithEmailAndPassword("john@example.com", "password"))
            .thenReturn(Tasks.forException(exception))

        val result = runCatching { userRepository.login("john@example.com", "password") }

        assertEquals("Firebase failed", result.exceptionOrNull()?.message)
    }

    @Test
    fun loginWithGoogle_whenUserIsNew_savesProfile() = runTest {
        givenGoogleSignIn(isNewUser = true)
        whenever(firebaseUser.displayName).thenReturn("John Doe")
        whenever(userDocument.set(any())).thenReturn(completedTask())

        userRepository.loginWithGoogle("token")

        verify(userDocument).set(User(fullName = "John Doe", email = "john@example.com"))
    }

    @Test
    fun loginWithGoogle_whenUserExists_doesNotOverwriteProfile() = runTest {
        givenGoogleSignIn(isNewUser = false)

        userRepository.loginWithGoogle("token")

        verify(auth).signInWithCredential(googleCredential)
        verifyNoInteractions(firestore)
    }

    @Test
    fun register_savesProfileWithoutPassword() = runTest {
        whenever(auth.createUserWithEmailAndPassword("john@example.com", "password"))
            .thenReturn(Tasks.forResult(authResult))
        whenever(userDocument.set(any())).thenReturn(completedTask())

        userRepository.register(User("John Doe", "john@example.com", "password"))

        verify(userDocument).set(User("John Doe", "john@example.com", null))
    }

    @Test
    fun register_whenAccountCreationFails_doesNotSaveProfile() = runTest {
        whenever(auth.createUserWithEmailAndPassword("john@example.com", "password"))
            .thenReturn(Tasks.forException(exception))

        val result = runCatching {
            userRepository.register(User("John Doe", "john@example.com", "password"))
        }

        assertEquals("Firebase failed", result.exceptionOrNull()?.message)
        verifyNoInteractions(firestore)
    }

    @Test
    fun changePassword_reauthenticatesBeforeUpdatingPassword() = runTest {
        whenever(firebaseUser.reauthenticate(emailCredential)).thenReturn(completedTask())
        whenever(firebaseUser.updatePassword("newPassword")).thenReturn(completedTask())

        userRepository.changePassword("password", "newPassword")

        inOrder(firebaseUser) {
            verify(firebaseUser).reauthenticate(emailCredential)
            verify(firebaseUser).updatePassword("newPassword")
        }
    }

    @Test
    fun changePassword_whenReauthenticationFails_doesNotUpdatePassword() = runTest {
        whenever(firebaseUser.reauthenticate(emailCredential))
            .thenReturn(Tasks.forException(exception))

        val result = runCatching { userRepository.changePassword("password", "newPassword") }

        assertEquals("Firebase failed", result.exceptionOrNull()?.message)
        verify(firebaseUser, never()).updatePassword(any())
    }

    @Test
    fun sendResetLink_sendsPasswordResetEmail() = runTest {
        whenever(auth.sendPasswordResetEmail("john@example.com")).thenReturn(completedTask())

        userRepository.sendResetLink("john@example.com")

        verify(auth).sendPasswordResetEmail("john@example.com")
    }

    @Test
    fun signOut_signsOut() {
        userRepository.signOut()

        verify(auth).signOut()
    }

    @Test
    fun deleteAccount_deletesMedicinesPetsProfileAndAccountInOrder() = runTest {
        val petDocument = mock<DocumentReference>()
        val medicineDocument = mock<DocumentReference>()
        givenPetWithMedicine(petDocument, medicineDocument)
        whenever(firebaseUser.reauthenticate(emailCredential)).thenReturn(completedTask())
        whenever(medicineDocument.delete()).thenReturn(completedTask())
        whenever(petDocument.delete()).thenReturn(completedTask())
        whenever(userDocument.delete()).thenReturn(completedTask())
        whenever(firebaseUser.delete()).thenReturn(completedTask())

        userRepository.deleteAccount(ReAuthCredential.Password("password"))

        inOrder(firebaseUser, medicineDocument, petDocument, userDocument) {
            verify(firebaseUser).reauthenticate(emailCredential)
            verify(medicineDocument).delete()
            verify(petDocument).delete()
            verify(userDocument).delete()
            verify(firebaseUser).delete()
        }
    }

    @Test
    fun deleteAccount_withGoogleToken_whenReauthenticationFails_deletesNothing() = runTest {
        whenever(firebaseUser.reauthenticate(googleCredential))
            .thenReturn(Tasks.forException(exception))

        val result = runCatching {
            userRepository.deleteAccount(ReAuthCredential.GoogleToken("token"))
        }

        assertEquals("Firebase failed", result.exceptionOrNull()?.message)
        verifyNoInteractions(firestore)
        verify(firebaseUser, never()).delete()
    }

    @Test
    fun isGoogleUser_whenGoogleProviderIsLinked_returnsTrue() = runTest {
        givenProviders("firebase", "google.com")

        assertTrue(userRepository.isGoogleUser())
    }

    @Test
    fun isGoogleUser_whenGoogleProviderIsNotLinked_returnsFalse() = runTest {
        givenProviders("firebase", "password")

        assertFalse(userRepository.isGoogleUser())
    }

    private fun givenGoogleSignIn(isNewUser: Boolean) {
        val userInfo = mock<AdditionalUserInfo>()
        whenever(userInfo.isNewUser).thenReturn(isNewUser)
        whenever(authResult.additionalUserInfo).thenReturn(userInfo)
        whenever(auth.signInWithCredential(googleCredential)).thenReturn(Tasks.forResult(authResult))
    }

    private fun givenProviders(vararg providerIds: String) {
        val providers = providerIds.map { id ->
            mock<UserInfo>().also { whenever(it.providerId).thenReturn(id) }
        }
        whenever(firebaseUser.providerData).thenReturn(providers)
    }

    private fun givenPetWithMedicine(
        petDocument: DocumentReference,
        medicineDocument: DocumentReference
    ) {
        val petCollection = mock<CollectionReference>()
        val petQuery = mock<Query>()
        val pets = mock<QuerySnapshot>()
        val pet = mock<DocumentSnapshot>()
        val medicineCollection = mock<CollectionReference>()
        val medicines = mock<QuerySnapshot>()
        val medicine = mock<DocumentSnapshot>()
        whenever(firestore.collection("Pet")).thenReturn(petCollection)
        whenever(petCollection.whereEqualTo("ownerId", "userId")).thenReturn(petQuery)
        whenever(petQuery.get()).thenReturn(Tasks.forResult(pets))
        whenever(pets.documents).thenReturn(listOf(pet))
        whenever(pet.id).thenReturn("petId")
        whenever(pet.reference).thenReturn(petDocument)
        whenever(petCollection.document("petId")).thenReturn(petDocument)
        whenever(petDocument.collection("Medicine")).thenReturn(medicineCollection)
        whenever(medicineCollection.get()).thenReturn(Tasks.forResult(medicines))
        whenever(medicines.documents).thenReturn(listOf(medicine))
        whenever(medicine.reference).thenReturn(medicineDocument)
    }
}
