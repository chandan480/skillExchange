package com.skillexchange.skillexchange

import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.skillexchange.skillexchange.model.SkillPost
import com.skillexchange.skillexchange.ui.PostAdapter
import com.skillexchange.skillexchange.viewmodel.SkillExchangeViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: SkillExchangeViewModel by viewModels()
    private lateinit var adapter: PostAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupUI()
        observeViewModel()
        
        // Mock login for now
        viewModel.login("user_123")
        viewModel.fetchPosts()
    }

    private fun setupUI() {
        val recyclerView = findViewById<RecyclerView>(R.id.postsRecyclerView)
        adapter = PostAdapter(emptyList()) { post ->
            if (post.ownerId == viewModel.currentUser.value?.uid) {
                showManagePostDialog(post)
            } else {
                showOfferDialog(post.id)
            }
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        val skillFilter = findViewById<EditText>(R.id.skillFilter)
        findViewById<Button>(R.id.btnFilter).setOnClickListener {
            val skill = skillFilter.text.toString()
            viewModel.fetchPosts(skill)
        }

        findViewById<FloatingActionButton>(R.id.fabAddPost).setOnClickListener {
            showAddPostDialog()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.posts.collect { posts ->
                adapter.updatePosts(posts)
            }
        }
        lifecycleScope.launch {
            viewModel.currentUser.collect { user ->
                user?.let {
                    findViewById<TextView>(R.id.tvUserName).text = "Welcome, ${it.name}"
                    findViewById<TextView>(R.id.tvUserStats).text = "Points: ${it.points} | Trust: %.1f".format(it.trustScore)
                }
            }
        }
    }

    private fun showManagePostDialog(post: SkillPost) {
        if (post.status == "IN_PROGRESS") {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Ongoing Swap")
            builder.setMessage("Is the work for '${post.title}' complete?")
            builder.setPositiveButton("Yes, Complete It") { _, _ ->
                // In a full implementation, you'd track which offer was accepted.
                viewModel.completeSwap(post.id, "mock_offer_id", post.ownerId, "mock_offerer_id", post.pointsOffered)
            }
            builder.setNegativeButton("Back", null)
            builder.show()
            return
        }

        viewModel.fetchOffers(post.id)
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Offers for: ${post.title}")

        val recyclerView = RecyclerView(this)
        recyclerView.layoutManager = LinearLayoutManager(this)

        builder.setView(recyclerView)
        val dialog = builder.create()

        lifecycleScope.launch {
            viewModel.currentPostOffers.collect { offers ->
                recyclerView.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
                    override fun onCreateViewHolder(p: ViewGroup, t: Int) = object : RecyclerView.ViewHolder(
                        layoutInflater.inflate(R.layout.item_offer, p, false)) {}
                    override fun getItemCount() = offers.size
                    override fun onBindViewHolder(h: RecyclerView.ViewHolder, pos: Int) {
                        val offer = offers[pos]
                        h.itemView.findViewById<TextView>(R.id.offererName).text = offer.offererName
                        h.itemView.findViewById<TextView>(R.id.offerMessage).text = offer.message
                        h.itemView.findViewById<Button>(R.id.btnAcceptOffer).setOnClickListener {
                            viewModel.acceptOffer(post.id, offer.id)
                            dialog.dismiss()
                        }
                    }
                }
            }
        }
        dialog.show()
    }

    private fun showAddPostDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Post a Need")
        val view = layoutInflater.inflate(R.layout.dialog_add_post, null)
        builder.setView(view)

        builder.setPositiveButton("Post") { _, _ ->
            val title = view.findViewById<EditText>(R.id.editTitle).text.toString()
            val desc = view.findViewById<EditText>(R.id.editDesc).text.toString()
            val skill = view.findViewById<EditText>(R.id.editSkill).text.toString()
            val points = view.findViewById<EditText>(R.id.editPoints).text.toString().toIntOrNull() ?: 1
            viewModel.createPost(title, desc, skill, points)
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun showOfferDialog(postId: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Make a Swap Offer")
        val input = EditText(this)
        input.hint = "I'll help you with..."
        builder.setView(input)

        builder.setPositiveButton("Offer") { _, _ ->
            val message = input.text.toString()
            viewModel.submitOffer(postId, message)
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }
}
