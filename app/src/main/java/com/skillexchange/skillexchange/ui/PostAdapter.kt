package com.skillexchange.skillexchange.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.skillexchange.skillexchange.R
import com.skillexchange.skillexchange.model.SkillPost

class PostAdapter(private var posts: List<SkillPost>, private val onClick: (SkillPost) -> Unit) :
    RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.postTitle)
        val skill: TextView = view.findViewById(R.id.postSkill)
        val description: TextView = view.findViewById(R.id.postDescription)
        val points: TextView = view.findViewById(R.id.postPoints)
        val status: TextView = view.findViewById(R.id.postStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.title.text = post.title
        holder.skill.text = "Required: ${post.requiredSkill}"
        holder.description.text = post.description
        holder.points.text = "${post.pointsOffered} Skill Points"
        holder.status.text = if (post.status != "OPEN") post.status else ""
        holder.itemView.setOnClickListener { onClick(post) }
    }

    override fun getItemCount() = posts.size

    fun updatePosts(newPosts: List<SkillPost>) {
        posts = newPosts
        notifyDataSetChanged()
    }
}
