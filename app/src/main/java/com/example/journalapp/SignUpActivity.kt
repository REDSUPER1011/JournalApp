package com.example.journalapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.example.journalapp.databinding.ActivitySignUpBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

class signUpActivity : AppCompatActivity() {
    lateinit var binding: ActivitySignUpBinding
    // Firebase auth
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_sign_up)

        auth = Firebase.auth
        
        binding.signupBtn.setOnClickListener {
            createUser()
        }
    }

    private fun createUser() {
        val email = binding.email.text.toString().trim()
        val password = binding.password.text.toString().trim()
        val username = binding.username.text.toString().trim()

        if (email.isNotEmpty() && password.isNotEmpty() && username.isNotEmpty()) {
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        // Sign in success, update UI with the signed-in user's information
                        Log.d("TAGY", "createUserWithEmail:success")
                        val user = auth.currentUser
                        
                        // Update JournalUser instance
                        JournalUser.instance?.userID = user?.uid
                        JournalUser.instance?.username = username
                        
                        updateUI(user)
                    } else {
                        // If sign in fails, display a message to the user.
                        Log.w("TAGGY", "createUserWithEmail:failure", task.exception)
                        Toast.makeText(baseContext, "Authentication failed: ${task.exception?.message}",
                            Toast.LENGTH_SHORT).show()
                        updateUI(null)
                    }
                }
        } else {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateUI(user: FirebaseUser?) {
        if (user != null) {
            val intent = Intent(this, JournalList::class.java)
            startActivity(intent)
            finish()
        }
    }

    override fun onStart() {
        super.onStart()
        // Check if user is signed in (non-null) and update UI accordingly.
        val currentUser = auth.currentUser
        if (currentUser != null) {
            JournalUser.instance?.userID = currentUser.uid
            updateUI(currentUser)
        }
    }
}
