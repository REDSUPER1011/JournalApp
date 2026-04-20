package com.example.journalapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.journalapp.databinding.ActivityJournalListBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class JournalList : AppCompatActivity() {
    private lateinit var binding: ActivityJournalListBinding

    // Firebase references
    private lateinit var auth: FirebaseAuth
    private var user: FirebaseUser? = null
    private val db = FirebaseFirestore.getInstance()
    private val collectionReference: CollectionReference = db.collection("Journal")

    private lateinit var journalist: MutableList<Journal>
    private lateinit var adapter: JournalRecyclerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_journal_list)

        // Initialize Firebase Auth
        auth = Firebase.auth
        user = auth.currentUser

        // If no user is logged in, redirect to MainActivity
        if (user == null) {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        // Setup RecyclerView
        binding.recyclerView.setHasFixedSize(true)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        journalist = mutableListOf()
        adapter = JournalRecyclerAdapter(this, journalist)
        binding.recyclerView.adapter = adapter

        // Setup Buttons Click Listeners
        binding.addPostBtn.setOnClickListener {
            val intent = Intent(this, AddJournalActivity::class.java)
            startActivity(intent)
        }

        binding.signOutBtn.setOnClickListener {
            auth.signOut()
            // Clear singleton state
            JournalUser.instance?.userID = null
            JournalUser.instance?.username = null

            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    override fun onStart() {
        super.onStart()

        // Fetch ALL Journals from Firestore (Global Feed) ordered by time
        collectionReference.orderBy("timeAdded", Query.Direction.DESCENDING).get()
            .addOnSuccessListener { queryDocumentSnapshots ->
                journalist.clear()
                if (!queryDocumentSnapshots.isEmpty) {
                    for (document in queryDocumentSnapshots) {
                        val journal = document.toObject(Journal::class.java)
                        journalist.add(journal)
                    }
                    adapter.notifyDataSetChanged()
                    binding.listNoPosts.visibility = View.GONE
                } else {
                    binding.listNoPosts.visibility = View.VISIBLE
                    adapter.notifyDataSetChanged()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error fetching journals", Toast.LENGTH_SHORT).show()
            }
    }
}
