package com.dreamweavers.panchkarma

import android.os.Bundle
import android.content.Intent
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.ViewModel
import com.google.android.material.button.MaterialButton
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dreamweavers.panchkarma.adapter.TherapyAdapter
import com.dreamweavers.panchkarma.database.AppDatabase
import com.dreamweavers.panchkarma.model.Therapy
import com.dreamweavers.panchkarma.model.TherapyStatus
import com.dreamweavers.panchkarma.notifications.NotificationHelper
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
    private lateinit var repository: TherapyRepository
    private lateinit var viewModel: HomeViewModel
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
    
    // Prototype navigation buttons
    private lateinit var btnSwitchToEnrolled: MaterialButton
    private lateinit var btnSwitchToNonEnrolled: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        initializeViews()
        setupFirebase()
        setupDatabase()
        setupViewModel()
        setupRecyclerView()
        loadUserName()
        observeUi()
        seedDataIfNeeded()
    }

    private fun initializeViews() {
        tvWelcome = findViewById(R.id.tvWelcome)
        cardCurrentTherapy = findViewById(R.id.cardCurrentTherapy)
        tvCurrentTherapyTitle = findViewById(R.id.tvCurrentTherapyTitle)
        tvCurrentTherapyName = findViewById(R.id.tvCurrentTherapyName)
        tvCurrentTherapyTime = findViewById(R.id.tvCurrentTherapyTime)
        tvNoCurrentTherapy = findViewById(R.id.tvNoCurrentTherapy)
        recyclerView = findViewById(R.id.recyclerViewTherapies)

        // Initialize prototype navigation buttons
        btnSwitchToEnrolled = findViewById(R.id.btnSwitchToEnrolled)
        btnSwitchToNonEnrolled = findViewById(R.id.btnSwitchToNonEnrolled)

        setupPrototypeNavigation()

        // Set patient name (placeholder for now)
        tvWelcome.text = getString(R.string.welcome_plain)
    }

    private fun setupFirebase() {
        auth = FirebaseAuth.getInstance()
        userDb = FirebaseDatabase.getInstance(DATABASE_URL).getReference("users")
    }

    private fun setupDatabase() {
        database = AppDatabase.getDatabase(this)
        repository = TherapyRepository(database.therapyDao())
    }

    private fun setupViewModel() {
        val factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return HomeViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
        viewModel = ViewModelProvider(this, factory)[HomeViewModel::class.java]
    }

    private fun setupPrototypeNavigation() {
        btnSwitchToEnrolled.setOnClickListener {
            // This is the current activity, so just finish and recreate
            recreate()
        }

        btnSwitchToNonEnrolled.setOnClickListener {
            startActivity(Intent(this, NonEnrolledUserHomeActivity::class.java))
            finish()
        }
    }

    private fun setupRecyclerView() {
        therapyAdapter = TherapyAdapter()
        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = therapyAdapter
        }
    }

    private fun observeUi() {
        lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    // list
                    therapyAdapter.submitList(state.therapies)
                    // current therapy section
                    if (state.currentTherapy != null) {
                        tvNoCurrentTherapy.visibility = View.GONE
                        tvCurrentTherapyName.visibility = View.VISIBLE
                        tvCurrentTherapyTime.visibility = View.VISIBLE
                        tvCurrentTherapyName.text = getString(R.string.current_therapy_name, state.currentTherapy.name)
                        tvCurrentTherapyTime.text = getString(R.string.started_at_time, formatTime(state.currentTherapy.scheduledTime))
                    } else {
                        tvNoCurrentTherapy.visibility = View.VISIBLE
                        tvCurrentTherapyName.visibility = View.GONE
                        tvCurrentTherapyTime.visibility = View.GONE
                        tvNoCurrentTherapy.text = getString(R.string.no_ongoing_therapy)
                    }
                }
            }
        }
    }

    private fun seedDataIfNeeded() {
        lifecycleScope.launch {
            repository.ensureSeedData(buildDummyData())
            viewModel.markLoaded()
            // After ensuring data, schedule reminders for upcoming/current sessions
            scheduleReminders()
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

    private fun formatTime(date: Date): String {
        val formatter = java.text.SimpleDateFormat("hh:mm a", Locale.getDefault())
        return formatter.format(date)
    }

    private fun buildDummyData(): List<Therapy> {
        val calendar = Calendar.getInstance()

        return listOf(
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
    }

    private fun scheduleReminders() {
        lifecycleScope.launch {
            database.therapyDao().getAllTherapies().collectLatest { therapies ->
                val now = System.currentTimeMillis()
                therapies.forEach { therapy ->
                    val startTime = therapy.scheduledTime.time
                    // Pre-procedure: 30 minutes before
                    val preTime = startTime - 30 * 60 * 1000
                    if (preTime > now) {
                        NotificationHelper.scheduleExact(
                            this@HomeActivity,
                            preTime,
                            ("pre" + therapy.id).hashCode(),
                            getString(R.string.notif_title_pre, therapy.name),
                            getString(R.string.notif_body_pre)
                        )
                    }
                    // Start reminder: at start
                    if (startTime > now) {
                        NotificationHelper.scheduleExact(
                            this@HomeActivity,
                            startTime,
                            ("start" + therapy.id).hashCode(),
                            getString(R.string.notif_title_start, therapy.name),
                            getString(R.string.notif_body_start)
                        )
                    }
                    // Post-procedure: 1 hour after
                    val postTime = startTime + (therapy.duration + 60) * 60 * 1000L
                    if (postTime > now) {
                        NotificationHelper.scheduleExact(
                            this@HomeActivity,
                            postTime,
                            ("post" + therapy.id).hashCode(),
                            getString(R.string.notif_title_post, therapy.name),
                            getString(R.string.notif_body_post)
                        )
                    }
                }
            }
        }
    }
}