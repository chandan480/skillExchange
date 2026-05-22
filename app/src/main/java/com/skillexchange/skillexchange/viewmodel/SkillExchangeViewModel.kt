package com.skillexchange.skillexchange.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillexchange.skillexchange.model.SkillPost
import com.skillexchange.skillexchange.model.SwapOffer
import com.skillexchange.skillexchange.model.User
import com.skillexchange.skillexchange.repository.FirestoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SkillExchangeViewModel : ViewModel() {
    private val repository = FirestoreRepository()

    private val _posts = MutableStateFlow<List<SkillPost>>(emptyList())
    val posts: StateFlow<List<SkillPost>> = _posts

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _currentPostOffers = MutableStateFlow<List<SwapOffer>>(emptyList())
    val currentPostOffers: StateFlow<List<SwapOffer>> = _currentPostOffers

    fun fetchPosts(skill: String? = null) {
        viewModelScope.launch {
            val result = if (skill.isNullOrEmpty()) {
                repository.getAllPosts()
            } else {
                repository.getPostsBySkill(skill)
            }
            _posts.value = result
        }
    }

    fun createPost(title: String, description: String, requiredSkill: String, points: Int) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val post = SkillPost(
                ownerId = user.uid,
                ownerName = user.name,
                title = title,
                description = description,
                requiredSkill = requiredSkill,
                pointsOffered = points
            )
            repository.createPost(post)
            fetchPosts()
        }
    }

    fun submitOffer(postId: String, message: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val offer = SwapOffer(
                postId = postId,
                offererId = user.uid,
                offererName = user.name,
                message = message
            )
            repository.createOffer(offer)
        }
    }

    fun fetchOffers(postId: String) {
        viewModelScope.launch {
            _currentPostOffers.value = repository.getOffersForPost(postId)
        }
    }

    fun acceptOffer(postId: String, offerId: String) {
        viewModelScope.launch {
            repository.acceptOffer(postId, offerId)
            fetchPosts()
        }
    }

    fun completeSwap(postId: String, offerId: String, ownerId: String, offererId: String, points: Int) {
        viewModelScope.launch {
            repository.completeSwap(postId, offerId, ownerId, offererId, points)
            fetchPosts()
        }
    }

    // Mock login for demonstration
    fun login(uid: String) {
        viewModelScope.launch {
            var user = repository.getUser(uid)
            if (user == null) {
                user = User(uid = uid, name = "Technician $uid", skills = listOf("Plumber"), points = 10)
                repository.createUser(user)
            }
            _currentUser.value = user
        }
    }
}
