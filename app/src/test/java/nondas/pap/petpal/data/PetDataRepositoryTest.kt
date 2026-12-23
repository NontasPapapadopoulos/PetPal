package nondas.pap.petpal.data

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QueryDocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.model.Pet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockedStatic
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

@RunWith(MockitoJUnitRunner::class)
class PetDataRepositoryTest {

    private lateinit var petRepository: PetDataRepository

    @Mock
    private lateinit var firebaseAuth: MockedStatic<FirebaseAuth>

    @Mock
    private lateinit var auth: FirebaseAuth

    @Mock
    private lateinit var user: FirebaseUser

    @Mock
    private lateinit var firestore: FirebaseFirestore

    @Mock
    private lateinit var petCollection: CollectionReference

    @Mock
    private lateinit var petDocument: DocumentReference

    @Mock
    private lateinit var medicineCollection: CollectionReference

    private val pet = Pet(id = "petId", ownerId = "userId", name = "Rex")

    @Before
    fun setUp() {
        firebaseAuth.`when`<FirebaseAuth> { FirebaseAuth.getInstance() }.thenReturn(auth)
        whenever(auth.currentUser).thenReturn(user)
        whenever(user.uid).thenReturn("userId")
        whenever(firestore.collection("Pet")).thenReturn(petCollection)
        whenever(petCollection.document("petId")).thenReturn(petDocument)

        petRepository = PetDataRepository(firestore)
    }

    @Test
    fun get_skipsMissingDocumentAndEmitsPet() = runTest {
        val missing = mock<DocumentSnapshot>()
        val existing = mock<DocumentSnapshot>()
        whenever(existing.toObject(Pet::class.java)).thenReturn(pet)
        petDocument.emitsSnapshots(missing, existing)

        val result = petRepository.get("petId").first()

        assertEquals(pet, result)
    }

    @Test
    fun getAll_emitsPetsOwnedByTheUser() = runTest {
        val query = mock<Query>()
        val snapshot = mock<QuerySnapshot>()
        whenever(petCollection.whereEqualTo("ownerId", "userId")).thenReturn(query)
        whenever(snapshot.toObjects(Pet::class.java)).thenReturn(listOf(pet))
        query.emitsSnapshots(snapshot)

        val result = petRepository.getAll().first()

        assertEquals(listOf(pet), result)
    }

    @Test
    fun getAll_whenNotAuthenticated_throwsException() = runTest {
        whenever(auth.currentUser).thenReturn(null)

        val result = runCatching { petRepository.getAll().first() }

        assertEquals("User not authenticated", result.exceptionOrNull()?.message)
        verifyNoInteractions(firestore)
    }

    @Test
    fun add_savesPetWithOwnerAndGeneratedId() = runTest {
        whenever(petCollection.document(any())).thenReturn(petDocument)
        whenever(petDocument.set(any())).thenReturn(completedTask())

        petRepository.add(Pet(name = "Rex"))

        val captor = argumentCaptor<Pet>()
        verify(petDocument).set(captor.capture())
        val saved = captor.firstValue
        assertTrue(saved.id.isNotEmpty())
        assertEquals(Pet(id = saved.id, ownerId = "userId", name = "Rex"), saved)
        verify(petCollection).document(saved.id)
    }

    @Test
    fun add_whenNotAuthenticated_throwsException() = runTest {
        whenever(auth.currentUser).thenReturn(null)

        val result = runCatching { petRepository.add(pet) }

        assertEquals("User not authenticated", result.exceptionOrNull()?.message)
        verifyNoInteractions(firestore)
    }

    @Test
    fun update_savesPet() = runTest {
        whenever(petDocument.set(pet)).thenReturn(completedTask())

        petRepository.update(pet)

        verify(petDocument).set(pet)
    }

    @Test
    fun delete_deletesMedicinesBeforePet() = runTest {
        val medicineDocument = mock<DocumentReference>()
        val medicine = mock<QueryDocumentSnapshot>()
        val medicines = mock<QuerySnapshot>()
        whenever(petDocument.collection("Medicine")).thenReturn(medicineCollection)
        whenever(medicineCollection.get()).thenReturn(Tasks.forResult(medicines))
        whenever(medicines.iterator()).thenReturn(mutableListOf(medicine).iterator())
        whenever(medicine.reference).thenReturn(medicineDocument)
        whenever(medicineDocument.delete()).thenReturn(completedTask())
        whenever(petDocument.delete()).thenReturn(completedTask())

        petRepository.delete("petId")

        inOrder(medicineDocument, petDocument) {
            verify(medicineDocument).delete()
            verify(petDocument).delete()
        }
    }
}
