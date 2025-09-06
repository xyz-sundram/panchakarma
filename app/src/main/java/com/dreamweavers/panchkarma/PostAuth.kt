package com.dreamweavers.panchkarma

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class PostAuth : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().getReference("users")

        checkIfNameExists()
    }

    private fun checkIfNameExists() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            // User not logged in, go back to login
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        database.child(userId).child("name").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists() && snapshot.value.toString().isNotEmpty()) {
                    // Name already exists, go to HomeActivity
                    startActivity(Intent(this@PostAuth, HomeActivity::class.java))
                    finish()
                } else {
                    // Name doesn't exist, ask user to enter it
                    askUserName()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                error.toException().printStackTrace()
            }
        })
    }

    private fun askUserName() {
        val editText = EditText(this)
        val dialog = AlertDialog.Builder(this)
            .setTitle("Enter Your Name")
            .setMessage("Please type your name below")
            .setView(editText)
            .setCancelable(false) // force user to enter name
            .setPositiveButton("Save") { _, _ ->
                val userName = editText.text.toString().trim()
                if (userName.isNotEmpty()) {
                    saveNameToFirebase(userName)
                } else {
                    // If empty, ask again
                    askUserName()
                }
            }
            .create()

        dialog.show()
    }

    private fun saveNameToFirebase(name: String) {
        val userId = auth.currentUser?.uid ?: return
        database.child(userId).child("name").setValue(name)
            .addOnSuccessListener {
                // Name saved, go to HomeActivity
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                e.printStackTrace()
                // Optional: show error and ask again
                askUserName()
            }
    }
}