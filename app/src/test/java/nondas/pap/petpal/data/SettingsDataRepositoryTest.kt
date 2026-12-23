package nondas.pap.petpal.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.model.Settings
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockedStatic
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

@RunWith(MockitoJUnitRunner::class)
class SettingsDataRepositoryTest {

    private lateinit var settingsRepository: SettingsDataRepository

    @Mock
    private lateinit var firebaseAuth: MockedStatic<FirebaseAuth>

    @Mock
    private lateinit var auth: FirebaseAuth

    @Mock
    private lateinit var user: FirebaseUser

    @Mock
    private lateinit var firestore: FirebaseFirestore

    @Mock
    private lateinit var settingsCollection: CollectionReference

    @Mock
    private lateinit var settingsDocument: DocumentReference

    private val settings = Settings(darkThemeEnabled = true, reminderTime = "18:00")

    @Before
    fun setUp() {
        firebaseAuth.`when`<FirebaseAuth> { FirebaseAuth.getInstance() }.thenReturn(auth)
        whenever(auth.currentUser).thenReturn(user)
        whenever(user.uid).thenReturn("userId")
        whenever(firestore.collection("settings")).thenReturn(settingsCollection)
        whenever(settingsCollection.document("userId")).thenReturn(settingsDocument)

        settingsRepository = SettingsDataRepository(firestore)
    }

    @Test
    fun get_emitsStoredSettings() = runTest {
        val snapshot = mock<DocumentSnapshot>()
        whenever(snapshot.toObject(Settings::class.java)).thenReturn(settings)
        settingsDocument.emitsSnapshots(snapshot)

        val result = settingsRepository.get().first()

        assertEquals(settings, result)
    }

    @Test
    fun get_whenDocumentIsMissing_emitsDefaultSettings() = runTest {
        val existing = mock<DocumentSnapshot>()
        whenever(existing.toObject(Settings::class.java)).thenReturn(settings)
        settingsDocument.emitsSnapshots(mock<DocumentSnapshot>(), existing)

        val results = settingsRepository.get().take(2).toList()

        assertEquals(listOf(Settings.DEFAULT, settings), results)
    }

    @Test
    fun get_whenNotAuthenticated_emitsDefaultSettings() = runTest {
        whenever(auth.currentUser).thenReturn(null)

        val result = settingsRepository.get().first()

        assertEquals(Settings.DEFAULT, result)
        verifyNoInteractions(firestore)
    }

    @Test
    fun update_mergesSettings() = runTest {
        whenever(settingsDocument.set(settings, SetOptions.merge())).thenReturn(completedTask())

        settingsRepository.update(settings)

        verify(settingsDocument).set(settings, SetOptions.merge())
    }

    @Test
    fun update_whenNotAuthenticated_throwsException() = runTest {
        whenever(auth.currentUser).thenReturn(null)

        val result = runCatching { settingsRepository.update(settings) }

        assertEquals("User not authenticated", result.exceptionOrNull()?.message)
        verifyNoInteractions(firestore)
    }
}
