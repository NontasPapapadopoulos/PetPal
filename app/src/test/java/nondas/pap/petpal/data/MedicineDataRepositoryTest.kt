package nondas.pap.petpal.data

import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import nondas.pap.petpal.domain.model.Medicine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@RunWith(MockitoJUnitRunner::class)
class MedicineDataRepositoryTest {

    private lateinit var medicineRepository: MedicineDataRepository

    @Mock
    private lateinit var firestore: FirebaseFirestore

    @Mock
    private lateinit var petCollection: CollectionReference

    @Mock
    private lateinit var petDocument: DocumentReference

    @Mock
    private lateinit var medicineCollection: CollectionReference

    @Mock
    private lateinit var medicineDocument: DocumentReference

    private val medicine = Medicine(id = "medicineId", petId = "petId", name = "Rabies")

    @Before
    fun setUp() {
        whenever(firestore.collection("Pet")).thenReturn(petCollection)
        whenever(petCollection.document("petId")).thenReturn(petDocument)
        whenever(petDocument.collection("Medicine")).thenReturn(medicineCollection)
        whenever(medicineCollection.document("medicineId")).thenReturn(medicineDocument)

        medicineRepository = MedicineDataRepository(firestore)
    }

    @Test
    fun get_skipsMissingDocumentAndEmitsMedicine() = runTest {
        val missing = mock<DocumentSnapshot>()
        val existing = mock<DocumentSnapshot>()
        whenever(existing.toObject(Medicine::class.java)).thenReturn(medicine)
        medicineDocument.emitsSnapshots(missing, existing)

        val result = medicineRepository.get("petId", "medicineId").first()

        assertEquals(medicine, result)
    }

    @Test
    fun getAll_emitsMedicinesOfThePet() = runTest {
        val medicines = listOf(medicine, medicine.copy(id = "otherId"))
        val snapshot = mock<QuerySnapshot>()
        whenever(snapshot.toObjects(Medicine::class.java)).thenReturn(medicines)
        medicineCollection.emitsSnapshots(snapshot)

        val result = medicineRepository.getAll("petId").first()

        assertEquals(medicines, result)
    }

    @Test
    fun add_savesAndReturnsMedicineWithGeneratedId() = runTest {
        whenever(medicineCollection.document(any())).thenReturn(medicineDocument)
        whenever(medicineDocument.set(any())).thenReturn(completedTask())

        val saved = medicineRepository.add(medicine.copy(id = ""))

        assertTrue(saved.id.isNotEmpty())
        assertEquals(medicine.copy(id = saved.id), saved)
        verify(medicineCollection).document(saved.id)
        verify(medicineDocument).set(saved)
    }

    @Test
    fun add_whenFirestoreFails_throwsException() = runTest {
        val exception = IllegalStateException("Firestore failed")
        whenever(medicineCollection.document(any())).thenReturn(medicineDocument)
        whenever(medicineDocument.set(any())).thenReturn(Tasks.forException(exception))

        val result = runCatching { medicineRepository.add(medicine) }

        assertEquals("Firestore failed", result.exceptionOrNull()?.message)
    }

    @Test
    fun update_mergesMedicine() = runTest {
        whenever(medicineDocument.set(medicine, SetOptions.merge())).thenReturn(completedTask())

        medicineRepository.update(medicine)

        verify(medicineDocument).set(medicine, SetOptions.merge())
    }

    @Test
    fun delete_deletesMedicine() = runTest {
        whenever(medicineDocument.delete()).thenReturn(completedTask())

        medicineRepository.delete(medicine)

        verify(medicineDocument).delete()
    }

    @Test
    fun setDone_updatesOnlyDoneField() = runTest {
        whenever(medicineDocument.update("done", true)).thenReturn(completedTask())

        medicineRepository.setDone("petId", "medicineId", true)

        verify(medicineDocument).update("done", true)
    }
}
