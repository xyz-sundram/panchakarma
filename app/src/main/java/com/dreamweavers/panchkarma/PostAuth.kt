package com.dreamweavers.panchkarma

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class PostAuth : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth
    private var progressDialog: ProgressDialog? = null

    private val DATABASE_URL = "https://panchkarma-28bc4-default-rtdb.asia-southeast1.firebasedatabase.app"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance(DATABASE_URL).getReference("users")

        // Show loading while checking user data
        showProgressDialog("Checking user data...")
        checkIfNameExists()
    }

    private fun checkIfNameExists() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            hideProgressDialog()
            // User not logged in, go back to login
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        database.child(userId).child("name").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                hideProgressDialog()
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
                hideProgressDialog()
                error.toException().printStackTrace()
                showErrorDialog("Failed to check user data. Please try again.") {
                    checkIfNameExists()
                }
            }
        })
    }

    private fun askUserName() {
        val editText = EditText(this).apply {
            inputType = InputType.TYPE_TEXT_VARIATION_PERSON_NAME
            hint = "Enter your full name"
            setPadding(50, 30, 50, 30)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Welcome!")
            .setMessage("Please enter your name to complete your profile")
            .setView(editText)
            .setCancelable(false) // force user to enter name
            .setPositiveButton("Save") { _, _ ->
                val userName = editText.text.toString().trim()
                when {
                    userName.isEmpty() -> {
                        showErrorDialog("Name cannot be empty. Please try again.") {
                            askUserName()
                        }
                    }
                    !isValidName(userName) -> {
                        showErrorDialog("Please enter a valid name (at least 2 characters, letters and spaces only).") {
                            askUserName()
                        }
                    }
                    else -> {
                        saveNameToFirebase(userName)
                    }
                }
            }
            .setNegativeButton("Sign Out") { _, _ ->
                signOutUser()
            }
            .create()

        dialog.show()

        // Request focus and show keyboard
        editText.requestFocus()
        editText.postDelayed({
            val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.showSoftInput(editText, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
        }, 200)
    }

    private fun isValidName(name: String): Boolean {
        return name.length >= 2 &&
                name.length <= 50 &&
                name.matches(Regex("^[a-zA-Z\\s]+$")) &&
                name.trim().split("\\s+".toRegex()).size >= 1 // At least one word
    }

    private fun saveNameToFirebase(name: String) {
        val userId = auth.currentUser?.uid ?: return

        showProgressDialog("Saving your name...")

        database.child(userId).child("name").setValue(name.trim())
            .addOnSuccessListener {
                hideProgressDialog()
                // Name saved successfully, go to HomeActivity
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                hideProgressDialog()
                e.printStackTrace()
                showErrorDialog("Failed to save your name. Please check your internet connection and try again.") {
                    askUserName()
                }
            }
    }

    private fun signOutUser() {
        showProgressDialog("Signing out...")
        auth.signOut()
        hideProgressDialog()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun showProgressDialog(message: String) {
        hideProgressDialog() // Hide any existing dialog first
        progressDialog = ProgressDialog(this).apply {
            setMessage(message)
            setCancelable(false)
            show()
        }
    }

    private fun hideProgressDialog() {
        progressDialog?.dismiss()
        progressDialog = null
    }

    private fun showErrorDialog(message: String, retryAction: (() -> Unit)? = null) {
        val builder = AlertDialog.Builder(this)
            .setTitle("Error")
            .setMessage(message)
            .setCancelable(false)

        if (retryAction != null) {
            builder.setPositiveButton("Retry") { _, _ ->
                retryAction()
            }
            builder.setNegativeButton("Sign Out") { _, _ ->
                signOutUser()
            }
        } else {
            builder.setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
        }

        builder.create().show()
    }

    override fun onDestroy() {
        super.onDestroy()
        hideProgressDialog()
    }
}