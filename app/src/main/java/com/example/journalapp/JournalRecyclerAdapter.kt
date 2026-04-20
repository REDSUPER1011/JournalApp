package com.example.journalapp

import android.content.Context
import android.content.Intent
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.journalapp.databinding.JournalRowBinding

class JournalRecyclerAdapter(val context: Context, val journalList: List<Journal>)
    : RecyclerView.Adapter<JournalRecyclerAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = JournalRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val journal = journalList[position]
        holder.bind(journal)

        // Using Glide to load the image
        val imageUrl = journal.imageUrl
        
        Glide.with(context)
            .load(imageUrl)
            .fitCenter()
            .into(holder.binding.journalImageList)

        // Share button functionality
        holder.binding.journalRowShareButton.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            val shareBody = "Check out this journal entry!\n\nTitle: ${journal.title}\nThoughts: ${journal.thought}"
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, journal.title)
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareBody)
            
            holder.itemView.context.startActivity(
                Intent.createChooser(shareIntent, "Share via")
            )
        }
    }

    override fun getItemCount(): Int = journalList.size

    // View Holder
    class MyViewHolder(val binding: JournalRowBinding) : 
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(journal: Journal) {
            binding.journal = journal
            
            // Format the timestamp to "time ago" string
            journal.timeAdded?.let {
                val timeAgo = DateUtils.getRelativeTimeSpanString(
                    it.seconds * 1000,
                    System.currentTimeMillis(),
                    DateUtils.MINUTE_IN_MILLIS
                )
                binding.journalTimestampList.text = timeAgo
            }
            
            binding.executePendingBindings()
        }
    }
}
