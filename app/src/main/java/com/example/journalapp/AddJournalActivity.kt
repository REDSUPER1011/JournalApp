package com.example.journalapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.journalapp.databinding.ActivityAddJournalBinding
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import java.util.Date

class AddJournalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddJournalBinding

    // Firebase
    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()
    private val storageReference: StorageReference = FirebaseStorage.getInstance().reference

    private var imageUri: Uri? = null

    // Activity Result Launcher for picking an image
    private val pickImageLauncher: ActivityResultLauncher<String> =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                imageUri = uri
                binding.postImageView.setImageURI(imageUri)
                binding.postImageView.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                binding.postImageView.setPadding(0, 0, 0, 0)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddJournalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // Display current user and date (Optional but good for UI)
        binding.postDateTextView.text = Date().toString()

        // Click on Image to select from gallery
        binding.postImageView.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Save Button Click
        binding.postSaveJournalButton.setOnClickListener {
            saveJournal()
        }
    }

    private fun saveJournal() {
        val title = binding.postTitleEt.text.toString().trim()
        val description = binding.postDescriptionEt.text.toString().trim()

        if (title.isEmpty() || description.isEmpty() || imageUri == null) {
            Toast.makeText(this, "Please fill in all fields and select an image", Toast.LENGTH_SHORT).show()
            return
        }

        binding.postProgressBar.visibility = View.VISIBLE
        binding.postSaveJournalButton.isEnabled = false

        val userId = auth.currentUser?.uid ?: return
        val userName = JournalUser.instance?.username ?: "Anonymous"
        
        // 1. Upload Image to Firebase Storage
        val timestamp = System.currentTimeMillis()
        val imagePath = storageReference.child("journal_images/$userId/$timestamp.jpg")

        imagePath.putFile(imageUri!!)
            .addOnSuccessListener {
                // 2. Get Download URL
                imagePath.downloadUrl.addOnSuccessListener { downloadUri ->
                    val imageUrl = downloadUri.toString()

                    // 3. Save Journal Data to Firestore
                    val journal = Journal(
                        title = title,
                        thought = description, // Mapping 'description' to 'thought' in Journal class
                        imageUrl = imageUrl,
                        userId = userId,
                        userName = userName,
                        timeAdded = Timestamp(Date())
                    )

                    db.collection("Journal")
                        .add(journal)
                        .addOnSuccessListener {
                            binding.postProgressBar.visibility = View.GONE
                            Toast.makeText(this, "Journal Saved Successfully!", Toast.LENGTH_SHORT).show()
                            finish() // Close Activity
                        }
                        .addOnFailureListener { e ->
                            binding.postProgressBar.visibility = View.GONE
                            binding.postSaveJournalButton.isEnabled = true
                            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .addOnFailureListener { e ->
                binding.postProgressBar.visibility = View.GONE
                binding.postSaveJournalButton.isEnabled = true
                Toast.makeText(this, "Upload Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
