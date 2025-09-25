package com.dreamweavers.panchkarma

import com.dreamweavers.panchkarma.R

import android.os.Bundle
import android.widget.Toast
import android.app.DatePickerDialog
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.bumptech.glide.Glide
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.dreamweavers.panchkarma.adapter.BenefitAdapter
import com.dreamweavers.panchkarma.adapter.TestimonialAdapter
import com.dreamweavers.panchkarma.adapter.TherapyCenterAdapter
import com.dreamweavers.panchkarma.databinding.ActivityNonEnrolledUserHomeBinding
import com.dreamweavers.panchkarma.model.Benefit
import com.dreamweavers.panchkarma.model.Testimonial
import com.dreamweavers.panchkarma.model.TherapyCenter

class NonEnrolledUserHomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNonEnrolledUserHomeBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var userDb: DatabaseReference
    private val DATABASE_URL = "https://panchkarma-28bc4-default-rtdb.asia-southeast1.firebasedatabase.app"
    
    private val testimonialAdapter = TestimonialAdapter()
    private val centerAdapter = TherapyCenterAdapter { center ->
        onCenterBookClicked(center)
    }
    private val benefitAdapter = BenefitAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNonEnrolledUserHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupEdgeToEdge()
        setupFirebase()
        setupRecyclerViews()
        loadMockData()
        setupClickListeners()
        loadUserName()
    }

    private fun setupEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = insets.top, bottom = insets.bottom)
            windowInsets
        }
    }

    private fun setupFirebase() {
        auth = FirebaseAuth.getInstance()
        userDb = FirebaseDatabase.getInstance(DATABASE_URL).getReference("users")
    }

    private fun loadUserName() {
        val userId = auth.currentUser?.uid ?: return
        userDb.child(userId).child("name").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val name = snapshot.value as? String ?: return
                binding.tvWelcome.text = "Hello, $name"
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error
                binding.tvWelcome.text = "Hello"
            }
        })
    }

    private fun setupRecyclerViews() {
        binding.rvTestimonials.apply {
            adapter = testimonialAdapter
            layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
        }

        binding.rvCenters.apply {
            adapter = centerAdapter
            layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
        }

        binding.rvBenefits.apply {
            adapter = benefitAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }

    private fun loadMockData() {
        // Load testimonials
        val testimonials = listOf(
            Testimonial(
                id = "1",
                name = "Sarah Johnson",
                description = "After 21 days of Panchakarma, I felt lighter, healthier, and mentally calm. The transformation was incredible!",
                duration = 21,
                imageResId = R.drawable.testimonial1
            ),
            Testimonial(
                id = "2",
                name = "Michael Chen",
                description = "The ancient wisdom combined with modern care gave me a new perspective on holistic health.",
                duration = 14,
                imageResId = R.drawable.testimonial2
            )
        )
        testimonialAdapter.submitList(testimonials)

        // Load centers
        val centers = listOf(
            TherapyCenter(
                id = "1",
                name = "Ayurveda Wellness Center",
                location = "123 Health Street, Mumbai",
                imageResId = R.drawable.centre1,
                rating = 4.5f,
                distance = 2.5f
            ),
            TherapyCenter(
                id = "2",
                name = "Traditional Healing Hub",
                location = "456 Nature Road, Delhi",
                imageResId = R.drawable.centre2,
                rating = 4.8f,
                distance = 3.2f
            )
        )
        centerAdapter.submitList(centers)

        // Load benefits
        val benefits = listOf(
            Benefit(
                "1",
                "Detoxification",
                "Remove toxins and impurities from your body naturally",
                android.R.drawable.ic_menu_rotate // Replace with actual icons
            ),
            Benefit(
                "2",
                "Stress Relief",
                "Find inner peace and mental clarity through ancient practices",
                android.R.drawable.ic_menu_compass
            ),
            Benefit(
                "3",
                "Immunity Boost",
                "Strengthen your body's natural defense mechanisms",
                android.R.drawable.ic_menu_myplaces
            ),
            Benefit(
                "4",
                "Holistic Healing",
                "Address both physical and mental well-being",
                android.R.drawable.ic_menu_agenda
            )
        )
        benefitAdapter.submitList(benefits)
    }

    private fun setupClickListeners() {
        binding.root.findViewById<android.widget.ImageButton>(R.id.btnSwitchToggle)?.setOnClickListener {
            startActivity(android.content.Intent(this, HomeActivity::class.java))
            finish()
        }
        binding.btnFindCenter.setOnClickListener {
            showEnrollDialog()
        }
    }

    private fun onCenterBookClicked(center: TherapyCenter) {
        showBookingSheet(center)
    }

    private fun showEnrollDialog() {
        val inputLayout = com.google.android.material.textfield.TextInputLayout(this)
        val input = com.google.android.material.textfield.TextInputEditText(this)
        inputLayout.hint = "Enter course code"
        inputLayout.addView(input)

        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Enroll in Therapy")
            .setMessage("Enter the course code provided by your center")
            .setView(inputLayout)
            .setPositiveButton("Enroll") { d, _ ->
                val code = input.text?.toString()?.trim().orEmpty()
                if (code.isEmpty()) {
                    Toast.makeText(this, "Please enter a code", Toast.LENGTH_SHORT).show()
                } else {
                    // Demo: just open HomeActivity
                    startActivity(android.content.Intent(this, HomeActivity::class.java))
                    finish()
                }
                d.dismiss()
            }
            .setNegativeButton("Cancel") { d, _ -> d.dismiss() }
            .create()
        dialog.show()
    }

    private fun showBookingSheet(center: TherapyCenter) {
        val dialog = BottomSheetDialog(this)
        val view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_booking, null)
        dialog.setContentView(view)

        val etDate = view.findViewById<TextInputEditText>(R.id.etDate)
        val chipGroupSlots = view.findViewById<ChipGroup>(R.id.chipGroupSlots)
        val rgMode = view.findViewById<RadioGroup>(R.id.rgMode)
        val rbCenter = view.findViewById<RadioButton>(R.id.rbCenter)
        val rbVideo = view.findViewById<RadioButton>(R.id.rbVideo)
        val tvResultLabel = view.findViewById<TextView>(R.id.tvResultLabel)
        val ivQr = view.findViewById<ImageView>(R.id.ivQr)
        val tvLink = view.findViewById<TextView>(R.id.tvLink)
        val btnConfirm = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnConfirm)

        // Populate demo slots
        val slots = listOf("9:00 AM", "10:30 AM", "12:00 PM", "2:00 PM", "4:30 PM")
        slots.forEachIndexed { index, label ->
            val chip = Chip(this).apply {
                text = label
                isCheckable = true
                id = index + 1
            }
            chipGroupSlots.addView(chip)
        }

        // Date picker
        etDate.setOnClickListener {
            val cal = java.util.Calendar.getInstance()
            val picker = DatePickerDialog(
                this,
                { _, y, m, d ->
                    etDate.setText(String.format("%02d/%02d/%04d", d, m + 1, y))
                },
                cal.get(java.util.Calendar.YEAR),
                cal.get(java.util.Calendar.MONTH),
                cal.get(java.util.Calendar.DAY_OF_MONTH)
            )
            picker.datePicker.minDate = System.currentTimeMillis()
            picker.show()
        }

        fun updateResultPreview() {
            ivQr.visibility = android.view.View.GONE
            tvLink.visibility = android.view.View.GONE
            tvResultLabel.text = "Details will appear here"
        }

        rgMode.setOnCheckedChangeListener { _, _ -> updateResultPreview() }
        chipGroupSlots.setOnCheckedStateChangeListener { _, _ -> updateResultPreview() }

        btnConfirm.setOnClickListener {
            val date = etDate.text?.toString()?.trim().orEmpty()
            val slotId = chipGroupSlots.checkedChipId
            val slotText = chipGroupSlots.findViewById<Chip>(slotId)?.text?.toString().orEmpty()
            val isVideo = rgMode.checkedRadioButtonId == rbVideo.id

            if (date.isEmpty() || slotText.isEmpty()) {
                Toast.makeText(this, "Please choose date and slot", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isVideo) {
                // Demo meet link
                val meetLink = "https://meet.google.com/demo-${center.id.takeLast(3)}-${slotId}"
                tvResultLabel.text = "Your video consultation link:"
                tvLink.text = meetLink
                tvLink.visibility = android.view.View.VISIBLE
                ivQr.visibility = android.view.View.GONE
            } else {
                // Demo QR: show placeholder drawable if available
                tvResultLabel.text = "Show this QR at centre reception:"
                val token = (100000..999999).random()
                val data = "CENTER-${center.id}-${date}-${slotId}-${token}"
                val qrUrl = "https://api.qrserver.com/v1/create-qr-code/?size=160x160&data=" +
                        java.net.URLEncoder.encode(data, "UTF-8")
                Glide.with(ivQr).load(qrUrl).into(ivQr)
                ivQr.visibility = android.view.View.VISIBLE
                tvLink.visibility = android.view.View.GONE
            }

            Toast.makeText(this, "Booked at ${center.name} on $date, $slotText", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }
}