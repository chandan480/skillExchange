package com.skillexchange.skillexchange.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.skillexchange.skillexchange.model.SkillPost
import com.skillexchange.skillexchange.model.SwapOffer
import com.skillexchange.skillexchange.model.User
import kotlinx.coroutines.tasks.await

class FirestoreRepository {
    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")
    private val postsCollection = db.collection("posts")
    private val offersCollection = db.collection("offers")

    suspend fun createUser(user: User) {
        usersCollection.document(user.uid).set(user).await()
    }

    suspend fun getUser(uid: String): User? {
        return usersCollection.document(uid).get().await().toObject(User::class.java)
    }

    suspend fun getAllPosts(): List<SkillPost> {
        return postsCollection.whereEqualTo("status", "OPEN")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get().await().toObjects(SkillPost::class.java)
    }

    suspend fun getPostsBySkill(skill: String): List<SkillPost> {
        return postsCollection.whereEqualTo("status", "OPEN")
            .whereEqualTo("requiredSkill", skill)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get().await().toObjects(SkillPost::class.java)
    }

    suspend fun createPost(post: SkillPost) {
        val docRef = postsCollection.document()
        val newPost = post.copy(id = docRef.id)
        docRef.set(newPost).await()
    }

    suspend fun createOffer(offer: SwapOffer) {
        val docRef = offersCollection.document()
        val newOffer = offer.copy(id = docRef.id)
        docRef.set(newOffer).await()
    }

    suspend fun getOffersForPost(postId: String): List<SwapOffer> {
        return offersCollection.whereEqualTo("postId", postId)
            .get().await().toObjects(SwapOffer::class.java)
    }

    suspend fun acceptOffer(postId: String, offerId: String) {
        db.runTransaction { transaction ->
            transaction.update(postsCollection.document(postId), "status", "IN_PROGRESS")
            transaction.update(offersCollection.document(offerId), "status", "ACCEPTED")
        }.await()
    }

    suspend fun completeSwap(postId: String, offerId: String, ownerId: String, offererId: String, points: Int) {
        db.runTransaction { transaction ->
            // Mark post and offer as completed
            transaction.update(postsCollection.document(postId), "status", "COMPLETED")
            transaction.update(offersCollection.document(offerId), "status", "COMPLETED")

            // Update owner (the one who needed help) - they pay points
            val ownerRef = usersCollection.document(ownerId)
            val owner = transaction.get(ownerRef).toObject(User::class.java)
            owner?.let {
                transaction.update(ownerRef, "points", it.points - points)
                transaction.update(ownerRef, "totalSwaps", it.totalSwaps + 1)
                transaction.update(ownerRef, "trustScore", (it.trustScore * it.totalSwaps + 5.0) / (it.totalSwaps + 1))
            }

            // Update offerer (the one who helped) - they earn points
            val offererRef = usersCollection.document(offererId)
            val offerer = transaction.get(offererRef).toObject(User::class.java)
            offerer?.let {
                transaction.update(offererRef, "points", it.points + points)
                transaction.update(offererRef, "totalSwaps", it.totalSwaps + 1)
                transaction.update(offererRef, "trustScore", (it.trustScore * it.totalSwaps + 5.0) / (it.totalSwaps + 1))
            }
        }.await()
    }
}
