package com.dreamweavers.panchkarma

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

class OtpActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    // Views for sending OTP
    private lateinit var phoneNumberInput: EditText
    private lateinit var sendOtpButton: Button

    // Views for verifying OTP
    private lateinit var otpInput: EditText
    private lateinit var verifyButton: Button
    private lateinit var resendOtpButton: Button // Optional: for resending OTP

    private lateinit var progressBar: ProgressBar

    private var storedVerificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null // For resending OTP

    private val TAG = "OtpActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp) // Ensure this layout has all the new views

        auth = FirebaseAuth.getInstance()

        // Initialize Views
        phoneNumberInput = findViewById(R.id.et_phone_number) // Add this to your XML
        sendOtpButton = findViewById(R.id.btn_send_otp)       // Add this to your XML
        otpInput = findViewById(R.id.et_otp)
        verifyButton = findViewById(R.id.btn_verify_otp) // Renamed for clarity, or use your existing ID
        resendOtpButton = findViewById(R.id.btn_resend_otp) // Add this to your XML
        progressBar = findViewById(R.id.progressBar_otp)    // Add this to your XML

        // Initial UI State
        setVerifyOtpEnabled(false) // Verify button disabled initially
        otpInput.isEnabled = false   // OTP input field disabled initially
        resendOtpButton.isEnabled = false // Resend button disabled initially

        // TextWatcher to enable Verify OTP button only when OTP is of certain length (e.g., 6 digits)
        otpInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                // Enable verify button only if OTP is sent and OTP length is sufficient
                if (storedVerificationId != null && s?.length == 6) {
                    verifyButton.isEnabled = true
                } else {
                    verifyButton.isEnabled = false
                }
            }
        })

        sendOtpButton.setOnClickListener {
            val phoneNumber = phoneNumberInput.text.toString().trim()
            if (validatePhoneNumber(phoneNumber)) {
                sendVerificationCode(phoneNumber)
            } else {
                phoneNumberInput.error = "Invalid phone number (e.g., +16505551234)"
            }
        }

        verifyButton.setOnClickListener {
            val otp = otpInput.text.toString().trim()
            if (otp.isNotEmpty() && storedVerificationId != null) {
                showLoading(true)
                val credential = PhoneAuthProvider.getCredential(storedVerificationId!!, otp)
                signInWithPhoneAuthCredential(credential)
            } else {
                Toast.makeText(this, "Please enter the OTP", Toast.LENGTH_SHORT).show()
            }
        }

        resendOtpButton.setOnClickListener {
            val phoneNumber = phoneNumberInput.text.toString().trim() // Or get it from a stored variable
            if (validatePhoneNumber(phoneNumber) && resendToken != null) {
                resendVerificationCode(phoneNumber, resendToken!!)
            } else {
                Toast.makeText(this, "Cannot resend OTP at this moment.", Toast.LENGTH_SHORT).show()
            }
        }

        // Retrieve storedVerificationId if Activity is recreated (e.g. screen rotation)
        // or if it was passed from a previous activity where OTP was already sent.
        if (savedInstanceState != null) {
            storedVerificationId = savedInstanceState.getString("storedVerificationId")
            // If verificationId exists, it means OTP was sent, so update UI accordingly
            if (storedVerificationId != null) {
                setOtpSentStateUi()
            }
        } else {
            // If this activity *always* starts with sending OTP, this part is less critical.
            // But if OTP could have been sent by a *previous* activity and its ID passed here:
            val passedVerificationId = intent.getStringExtra("storedVerificationId")
            if (passedVerificationId != null) {
                storedVerificationId = passedVerificationId
                val passedPhoneNumber = intent.getStringExtra("phoneNumber") // Also pass phone if needed for resend
                if (passedPhoneNumber != null) phoneNumberInput.setText(passedPhoneNumber)
                // Assuming resend token isn't easily passed, resend might need full re-auth if activity restarts cold
                setOtpSentStateUi()
                Toast.makeText(this, "Enter the OTP you received.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun validatePhoneNumber(phoneNumber: String): Boolean {
        // Add a more robust validation if needed, this is a basic check.
        // Firebase expects E.164 format, e.g., +16505551234
        return phoneNumber.isNotEmpty() && phoneNumber.startsWith("+") && phoneNumber.length > 10
    }

    private fun sendVerificationCode(phoneNumber: String) {
        showLoading(true)
        sendOtpButton.isEnabled = false // Disable send button while processing

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)       // Phone number to verify
            .setTimeout(60L, TimeUnit.SECONDS) // Timeout and unit
            .setActivity(this)                 // Activity (for callback binding)
            .setCallbacks(callbacks)          // OnVerificationStateChangedCallbacks
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
        Log.d(TAG, "OTP Sent to $phoneNumber")
    }

    private fun resendVerificationCode(
        phoneNumber: String,
        token: PhoneAuthProvider.ForceResendingToken
    ) {
        showLoading(true)
        resendOtpButton.isEnabled = false // Disable resend button while processing

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(callbacks)
            .setForceResendingToken(token) // Pass the resend token
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
        Log.d(TAG, "Resent OTP to $phoneNumber")
    }

    private val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            // This callback will be invoked in two situations:
            // 1 - Auto-retrieval of the SMS code on some devices.
            // 2 - Instant verification without needing to send or enter a code
            //     (e.g. if the user is re-verifying on the same device).
            Log.d(TAG, "onVerificationCompleted:$credential")
            showLoading(true) // Show loading as we are signing in
            signInWithPhoneAuthCredential(credential)
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Log.w(TAG, "onVerificationFailed", e)
            showLoading(false)
            sendOtpButton.isEnabled = true // Re-enable send button on failure
            resendOtpButton.isEnabled = storedVerificationId != null // Re-enable if we had a previous attempt

            // Show more specific error messages
            val errorMessage = when (e) {
                is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException -> "Invalid request: ${e.message}"
                is com.google.firebase.FirebaseTooManyRequestsException -> "Quota exceeded. Please try again later."
                else -> "Verification failed: ${e.message}"
            }
            Toast.makeText(this@OtpActivity, errorMessage, Toast.LENGTH_LONG).show()
            setVerifyOtpEnabled(false) // Keep verify disabled
            otpInput.isEnabled = false
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            Log.d(TAG, "onCodeSent:$verificationId")
            showLoading(false)
            // Save verification ID and resending token so we can use them later
            storedVerificationId = verificationId
            resendToken = token

            setOtpSentStateUi()
            Toast.makeText(this@OtpActivity, "OTP Sent. Please check your messages.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setOtpSentStateUi() {
        otpInput.isEnabled = true
        otpInput.requestFocus() // Focus on OTP input
        // Verify button is enabled via TextWatcher when OTP is entered
        resendOtpButton.isEnabled = true
        sendOtpButton.isEnabled = false // Keep send OTP disabled or change its text to "Change Number"
    }


    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                showLoading(false)
                if (task.isSuccessful) {
                    Log.d(TAG, "signInWithCredential:success")
                    // Sign in success, update UI with the signed-in user's information
                    // Navigate to next activity
                    startActivity(Intent(this, PostAuth::class.java)) // Or HomeActivity
                    finish()
                } else {
                    Log.w(TAG, "signInWithCredential:failure", task.exception)
                    Toast.makeText(this, "Authentication failed: ${task.exception?.message}",
                        Toast.LENGTH_LONG).show()
                    setVerifyOtpEnabled(storedVerificationId != null && otpInput.text.length == 6) // Re-evaluate verify button
                    // Consider re-enabling resend button if appropriate
                    resendOtpButton.isEnabled = storedVerificationId != null
                }
            }
    }

    private fun setVerifyOtpEnabled(enabled: Boolean) {
        verifyButton.isEnabled = enabled
        verifyButton.alpha = if (enabled) 1.0f else 0.5f // Visual cue for disabled state
    }

    private fun showLoading(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        // Optionally disable buttons further during loading to prevent double clicks
        if (isLoading) {
            sendOtpButton.isEnabled = false
            verifyButton.isEnabled = false
            resendOtpButton.isEnabled = false
        }
        // Re-enablement should be handled by specific success/failure paths
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("storedVerificationId", storedVerificationId)
        // Note: ForceResendingToken is not Parcelable, so it's harder to save.
        // It's often better to re-initiate the flow or just allow resend to re-request.
    }
}
