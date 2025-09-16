package com.dbsnHealth.activities

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.dbsnHealth.R
import com.google.firebase.firestore.FirebaseFirestore

class Startup : AppCompatActivity() {

    private lateinit var connectivityManager: ConnectivityManager
    private var loggedIn: Boolean = false
    private lateinit var sharedPrefs: android.content.SharedPreferences

    private lateinit var noInternetText: TextView
    private lateinit var topProgressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_startup)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Init views
        noInternetText = findViewById(R.id.noInternetText)
        topProgressBar = findViewById(R.id.topProgressBar)

        // Init shared prefs
        sharedPrefs = getSharedPreferences("cud", MODE_PRIVATE)
        loggedIn = sharedPrefs.getBoolean("isLoggedIn", false)

        // Network manager
        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        connectivityManager.registerDefaultNetworkCallback(networkCallback)

        if (isInternetAvailable(this)) {
            showInternetContent()
            proceedAfterInternet()
        } else {
            showNoInternet()
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            runOnUiThread {
                showInternetContent()
                proceedAfterInternet()
            }
        }

        override fun onLost(network: Network) {
            runOnUiThread { showNoInternet() }
        }
    }

    private fun proceedAfterInternet() {
        if (loggedIn) {
            val uid = sharedPrefs.getString("userid", null)
            if (uid == null) {
                // Force login if UID is missing
                val intent = Intent(this, Login::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                return
            }

            val db = FirebaseFirestore.getInstance()
            db.collection("users").document(uid)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val name = doc.getString("name") ?: ""
                        val klass = doc.getString("class") ?: ""
                        val grno = doc.getString("grno") ?: ""
                        val age = doc.getLong("age")?.toInt() ?: 0
                        val bldgrp = doc.getString("bldgrp") ?: ""
                        val conditions = doc.get("conditions")
                        val allergies = doc.get("allergies")
                        val medicines = doc.get("medicines")

                        val intent = Intent(this, Dashboard::class.java).apply {
                            putExtra("uid", uid)
                            putExtra("name", name)
                            putExtra("class", klass)
                            putExtra("grno", grno)
                            putExtra("age", age)
                            putExtra("bldgrp", bldgrp)
                            putExtra("conditions", conditions.toString())
                            putExtra("allergies", allergies.toString())
                            putExtra("medicines", medicines.toString())
                        }
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, "User data not found. Please login again.", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, Login::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error fetching user details", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, Login::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
        } else {
            val intent = Intent(this, Login::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun isInternetAvailable(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false

        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }

    private fun showInternetContent() {
        noInternetText.visibility = android.view.View.GONE
        topProgressBar.visibility = android.view.View.VISIBLE
    }

    private fun showNoInternet() {
        noInternetText.visibility = android.view.View.VISIBLE
        topProgressBar.visibility = android.view.View.GONE
    }

    override fun onDestroy() {
        super.onDestroy()
        connectivityManager.unregisterNetworkCallback(networkCallback)
    }
}
