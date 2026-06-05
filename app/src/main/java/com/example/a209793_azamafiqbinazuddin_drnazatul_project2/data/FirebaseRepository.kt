package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import kotlin.jvm.java

/**
 * this class handles all talking to Firestore (a cloud database)
 * This class hides Firestore just like offlineStudyBoardRepository hides room from the ViewModel.
 */
class FirebaseRepository {

    // Entry point of Firestore, think of it as the "connection" of the cloud database
    private val db = FirebaseFirestore.getInstance()

    /**
     *  collection is like a table in Room
     *  All published boards live together inside a collection named "community_boards"
     */
    private val collection = db.collection("community_boards")

    /**
     * PUBLISH - it upload one board to the cloud
     * suspend is a network call that run off the main thread inside a coroutine '.await()' pauses
     * the coroutine until Firestone confirms to write, instead of using callbacks
     */
    suspend fun publishBoard(board: CommunityBoard) {
        collection.add(board).await()
    }

    /**
     * FETCH ALL - download every published board, newest first.
     *
     * The timestamp is ordered descending so that the newest shared board are always on the top.
     * Each Firestone document is converted back to a CommunityBoard object.
     */
    suspend fun getCommunityBoards(): List<CommunityBoard> {
        val snapshot = collection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .await()

        return snapshot.toObjects(CommunityBoard::class.java)
    }
}