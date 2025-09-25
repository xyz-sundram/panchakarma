package com.dreamweavers.panchkarma

import android.os.Bundle
import android.widget.Toast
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
                "1",
                "Sarah Johnson",
                "After 21 days of Panchakarma, I felt lighter, healthier, and mentally calm. The transformation was incredible!",
                "https://example.com/sarah.jpg",
                21
            ),
            Testimonial(
                "2",
                "Michael Chen",
                "The ancient wisdom combined with modern care gave me a new perspective on holistic health.",
                "https://example.com/michael.jpg",
                14
            )
        )
        testimonialAdapter.submitList(testimonials)

        // Load centers
        val centers = listOf(
            TherapyCenter(
                "1",
                "Ayurveda Wellness Center",
                "123 Health Street, Mumbai",
                "https://example.com/center1.jpg",
                4.5f,
                2.5f
            ),
            TherapyCenter(
                "2",
                "Traditional Healing Hub",
                "456 Nature Road, Delhi",
                "https://example.com/center2.jpg",
                4.8f,
                3.2f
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
        binding.btnFindCenter.setOnClickListener {
            // TODO: Implement center search functionality
            Toast.makeText(this, "Finding centers near you...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun onCenterBookClicked(center: TherapyCenter) {
        // TODO: Implement booking functionality
        Toast.makeText(this, "Booking appointment at ${center.name}...", Toast.LENGTH_SHORT).show()
    }
}