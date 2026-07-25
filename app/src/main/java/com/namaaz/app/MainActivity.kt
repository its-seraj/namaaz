package com.namaaz.app

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.namaaz.app.data.AyahPrefs
import com.namaaz.app.data.PrayerDay
import com.namaaz.app.data.PrayerTimesPrefs
import com.namaaz.app.data.RakaatData
import com.namaaz.app.databinding.ActivityMainBinding
import com.namaaz.app.network.QuranApiClient
import com.namaaz.app.scheduling.PrayerFetchWorker
import com.namaaz.app.util.PrayerTimeCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: PrayerTimesPrefs
    private lateinit var ayahAdapter: AyahAdapter
    private lateinit var ayahPrefs: AyahPrefs
    private var currentAyahNumber = 1

    private val requestLocationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            if (permissions.values.any { it }) {
                // Granted, proceed
                checkNotificationPermission()
            } else {
                showMessage(getString(R.string.location_permission_needed), showSettings = true)
            }
        }

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                checkExactAlarmPermission()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        prefs = PrayerTimesPrefs(this)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        checkPermissions()
    }

    override fun onResume() {
        super.onResume()
        // Re-check exact alarm on resume in case they came back from settings
        if (hasLocationPermissions()) {
            val todayEpochDay = LocalDate.now().toEpochDay()
            if (prefs.isValidForToday(todayEpochDay)) {
                loadAndDisplayData()
            } else {
                fetchData()
            }
        }
    }

    private fun checkPermissions() {
        if (!hasLocationPermissions()) {
            requestLocationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            checkNotificationPermission()
        }
    }

    private fun hasLocationPermissions() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        checkExactAlarmPermission()
    }

    private fun checkExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                showMessage(getString(R.string.exact_alarm_permission_needed), showExactAlarmSettings = true)
            } else {
                hideMessage()
            }
        }
    }

    private fun showMessage(text: String, showSettings: Boolean = false, showExactAlarmSettings: Boolean = false) {
        binding.messageLayout.visibility = View.VISIBLE
        binding.messageText.text = text
        if (showSettings || showExactAlarmSettings) {
            binding.actionButton.visibility = View.VISIBLE
            binding.actionButton.setOnClickListener {
                if (showExactAlarmSettings) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                            data = Uri.parse("package:$packageName")
                        })
                    }
                } else {
                    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.parse("package:$packageName")
                    })
                }
            }
        } else {
            binding.actionButton.visibility = View.GONE
        }
    }

    private fun hideMessage() {
        binding.messageLayout.visibility = View.GONE
    }

    private fun fetchData() {
        binding.loadingLayout.visibility = View.VISIBLE
        binding.recyclerView.visibility = View.GONE

        val workRequest = OneTimeWorkRequestBuilder<PrayerFetchWorker>().build()
        WorkManager.getInstance(this).enqueueUniqueWork(
            "NightlyPrayerFetch",
            ExistingWorkPolicy.KEEP,
            workRequest
        )

        WorkManager.getInstance(this).getWorkInfoByIdLiveData(workRequest.id)
            .observe(this) { workInfo ->
                if (workInfo != null) {
                    when (workInfo.state) {
                        WorkInfo.State.SUCCEEDED -> {
                            loadAndDisplayData()
                        }
                        WorkInfo.State.FAILED -> {
                            // Failed, try to load old data
                            loadAndDisplayData(showError = true)
                        }
                        else -> {
                            // Enqueued, Running, Blocked
                        }
                    }
                }
            }
    }

    private fun loadAndDisplayData(showError: Boolean = false) {
        binding.loadingLayout.visibility = View.GONE
        binding.recyclerView.visibility = View.VISIBLE

        val day = prefs.load()
        if (day != null) {
            if (showError || !prefs.isValidForToday(LocalDate.now().toEpochDay())) {
                showMessage(getString(R.string.error_fetching))
            } else {
                hideMessage()
            }
            renderList(day)
        } else {
            if (showError) {
                showMessage("Could not fetch data and no saved data available.")
            }
        }
    }

    private fun renderList(prayerDay: PrayerDay) {
        val currentIndex = PrayerTimeCalculator.getCurrentPrayerIndex(prayerDay)
        
        val items = listOf(
            PrayerItem("Fajr", prayerDay.fajr, RakaatData.COUNTS["Fajr"] ?: 0, currentIndex == 0, RakaatData.DETAILS["Fajr"] ?: emptyList()),
            PrayerItem("Dhuhr", prayerDay.dhuhr, RakaatData.COUNTS["Dhuhr"] ?: 0, currentIndex == 1, RakaatData.DETAILS["Dhuhr"] ?: emptyList()),
            PrayerItem("Asr", prayerDay.asr, RakaatData.COUNTS["Asr"] ?: 0, currentIndex == 2, RakaatData.DETAILS["Asr"] ?: emptyList()),
            PrayerItem("Maghrib", prayerDay.maghrib, RakaatData.COUNTS["Maghrib"] ?: 0, currentIndex == 3, RakaatData.DETAILS["Maghrib"] ?: emptyList()),
            PrayerItem("Isha", prayerDay.isha, RakaatData.COUNTS["Isha"] ?: 0, currentIndex == 4, RakaatData.DETAILS["Isha"] ?: emptyList())
        )

        val prayerAdapter = PrayerAdapter(items)
        
        if (!::ayahAdapter.isInitialized) {
            ayahAdapter = AyahAdapter(
                onPreviousClicked = { fetchAyahOffset(-1) },
                onNextClicked = { fetchAyahOffset(1) }
            )
            ayahPrefs = AyahPrefs(this)
            fetchAyah(ayahPrefs.getDailyAyah())
        }

        binding.recyclerView.adapter = ConcatAdapter(prayerAdapter, ayahAdapter)
    }

    private fun fetchAyahOffset(offset: Int) {
        val newNumber = currentAyahNumber + offset
        if (newNumber in 1..AyahPrefs.MAX_AYAH) {
            fetchAyah(newNumber)
        }
    }

    private fun fetchAyah(number: Int) {
        currentAyahNumber = number
        ayahAdapter.setLoading()
        lifecycleScope.launch(Dispatchers.IO) {
            val ayahData = QuranApiClient.fetchAyah(number)
            withContext(Dispatchers.Main) {
                ayahAdapter.updateData(ayahData)
            }
        }
    }
}
