package com.dreamweavers.panchkarma

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dreamweavers.panchkarma.adapter.TherapyAdapter
import com.dreamweavers.panchkarma.database.AppDatabase
import com.dreamweavers.panchkarma.model.Therapy
import com.dreamweavers.panchkarma.model.TherapyStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.*

class HomeActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var therapyAdapter: TherapyAdapter
    private lateinit var auth: FirebaseAuth
    private lateinit var userDb: DatabaseReference

    private val DATABASE_URL = "https://panchkarma-28bc4-default-rtdb.asia-southeast1.firebasedatabase.app"

    // View references
    private lateinit var tvWelcome: TextView
    private lateinit var cardCurrentTherapy: CardView
    private lateinit var tvCurrentTherapyTitle: TextView
    private lateinit var tvCurrentTherapyName: TextView
    private lateinit var tvCurrentTherapyTime: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvNoCurrentTherapy: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        initializeViews()
        setupFirebase()
        setupDatabase()
        setupRecyclerView()
        loadUserName()
        loadData()
    }

    private fun initializeViews() {
        tvWelcome = findViewById(R.id.tvWelcome)
        cardCurrentTherapy = findViewById(R.id.cardCurrentTherapy)
        tvCurrentTherapyTitle = findViewById(R.id.tvCurrentTherapyTitle)
        tvCurrentTherapyName = findViewById(R.id.tvCurrentTherapyName)
        tvCurrentTherapyTime = findViewById(R.id.tvCurrentTherapyTime)
        tvNoCurrentTherapy = findViewById(R.id.tvNoCurrentTherapy)
        recyclerView = findViewById(R.id.recyclerViewTherapies)

        // Set patient name (placeholder for now)
        tvWelcome.text = getString(R.string.welcome_plain)
    }

    private fun setupFirebase() {
        auth = FirebaseAuth.getInstance()
        userDb = FirebaseDatabase.getInstance(DATABASE_URL).getReference("users")
    }

    private fun setupDatabase() {
        database = AppDatabase.getDatabase(this)
    }

    private fun setupRecyclerView() {
        therapyAdapter = TherapyAdapter()
        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = therapyAdapter
        }
    }

    private fun loadData() {
        // Check if database is empty and add dummy data
        lifecycleScope.launch {
            val count = database.therapyDao().getTherapyCount()
            if (count == 0) {
                insertDummyData()
            }

            // Load current therapy
            loadCurrentTherapy()

            // Observe all therapies
            database.therapyDao().getAllTherapies().collectLatest { therapies ->
                therapyAdapter.submitList(therapies)
            }
        }
    }

    private fun loadUserName() {
        val userId = auth.currentUser?.uid ?: return
        userDb.child(userId).child("name").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val name = snapshot.getValue(String::class.java)
                if (!name.isNullOrBlank()) {
                    tvWelcome.text = getString(R.string.welcome_name, name)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Ignore; keep default welcome text
            }
        })
    }

    private suspend fun loadCurrentTherapy() {
        val currentTherapy = database.therapyDao().getTherapyByStatus(TherapyStatus.ONGOING)

        runOnUiThread {
            if (currentTherapy != null) {
                tvNoCurrentTherapy.visibility = View.GONE
                tvCurrentTherapyName.visibility = View.VISIBLE
                tvCurrentTherapyTime.visibility = View.VISIBLE

                tvCurrentTherapyName.text = getString(R.string.current_therapy_name, currentTherapy.name)
                tvCurrentTherapyTime.text = getString(R.string.started_at_time, formatTime(currentTherapy.scheduledTime))
            } else {
                tvNoCurrentTherapy.visibility = View.VISIBLE
                tvCurrentTherapyName.visibility = View.GONE
                tvCurrentTherapyTime.visibility = View.GONE
                tvNoCurrentTherapy.text = getString(R.string.no_ongoing_therapy)
            }
        }
    }

    private fun formatTime(date: Date): String {
        val formatter = java.text.SimpleDateFormat("hh:mm a", Locale.getDefault())
        return formatter.format(date)
    }

    private suspend fun insertDummyData() {
        val calendar = Calendar.getInstance()

        val dummyTherapies = listOf(
            // Completed therapies
            Therapy(
                name = "Snehapanam",
                status = TherapyStatus.COMPLETED,
                scheduledTime = calendar.apply {
                    add(Calendar.DAY_OF_MONTH, -3)
                    set(Calendar.HOUR_OF_DAY, 9)
                }.time,
                therapist = "Dr. Sharma",
                duration = 45
            ),
            Therapy(
                name = "Swedanam",
                status = TherapyStatus.COMPLETED,
                scheduledTime = calendar.apply {
                    add(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 10)
                }.time,
                therapist = "Dr. Patel",
                duration = 60
            ),

            // Current therapy
            Therapy(
                name = "Abhyanga",
                status = TherapyStatus.ONGOING,
                scheduledTime = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 11)
                    set(Calendar.MINUTE, 0)
                }.time,
                therapist = "Dr. Kumar",
                duration = 90
            ),

            // Upcoming therapies
            Therapy(
                name = "Virechanam",
                status = TherapyStatus.UPCOMING,
                scheduledTime = calendar.apply {
                    time = Date()
                    add(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 9)
                }.time,
                therapist = "Dr. Reddy",
                duration = 120
            ),
            Therapy(
                name = "Nasyam",
                status = TherapyStatus.UPCOMING,
                scheduledTime = calendar.apply {
                    add(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 14)
                }.time,
                therapist = "Dr. Gupta",
                duration = 30
            ),
            Therapy(
                name = "Basti",
                status = TherapyStatus.UPCOMING,
                scheduledTime = calendar.apply {
                    add(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 10)
                }.time,
                therapist = "Dr. Singh",
                duration = 60
            )
        )

        database.therapyDao().insertTherapies(dummyTherapies)
    }
}