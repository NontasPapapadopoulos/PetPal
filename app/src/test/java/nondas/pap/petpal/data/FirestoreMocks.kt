package nondas.pap.petpal.data

import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.EventListener
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.util.concurrent.Executor

fun completedTask(): Task<Void> = Tasks.forResult(null)

fun DocumentReference.emitsSnapshots(vararg snapshots: DocumentSnapshot) {
    whenever(addSnapshotListener(anyOrNull<Executor>(), any(), any())).thenAnswer { invocation ->
        val listener = invocation.getArgument<EventListener<DocumentSnapshot>>(2)
        snapshots.forEach { listener.onEvent(it, null) }
        mock<ListenerRegistration>()
    }
}

fun Query.emitsSnapshots(vararg snapshots: QuerySnapshot) {
    whenever(addSnapshotListener(anyOrNull<Executor>(), any(), any())).thenAnswer { invocation ->
        val listener = invocation.getArgument<EventListener<QuerySnapshot>>(2)
        snapshots.forEach { listener.onEvent(it, null) }
        mock<ListenerRegistration>()
    }
}
