package com.dbsnHealth.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.fragment.app.Fragment
import com.dbsnHealth.R
import com.dbsnHealth.fragments.CircularsFragment
import com.dbsnHealth.fragments.FragmentAI
import com.dbsnHealth.fragments.HealthFragment
import com.dbsnHealth.fragments.HomeFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class Dashboard : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav: BottomNavigationView = findViewById(R.id.bottom_navigation)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val bundle = Bundle().apply {
                        putString("name", getExtraString("name"))
                        putInt("age", getExtraInt("age"))
                        putString("class", getExtraString("class"))
                        putString("grno", getExtraString("grno"))
                    }
                    loadFragment(HomeFragment(), bundle)
                    true
                }
                R.id.nav_circulars -> {
                    loadFragment(CircularsFragment())
                    true
                }
                R.id.nav_ai -> {
                    loadFragment(FragmentAI())
                    true
                }
                R.id.nav_health -> {
                    val bundle = Bundle().apply {
                        putString("name", getExtraString("name"))
                        putString("uid", getExtraString("uid"))
                        putInt("age", getExtraInt("age"))
                        putString("bldgrp", getExtraString("bldgrp"))
                        putStringArray("conditions", getExtraString("conditions")?.split(",")?.toTypedArray())
                        putStringArray("allergies", getExtraString("allergies")?.split(",")?.toTypedArray())
                    }
                    loadFragment(HealthFragment(), bundle)
                    true
                }
                else -> false
            }
        }
        bottomNav.selectedItemId = R.id.nav_home
    }

    private fun loadFragment(fragment: Fragment, data: Bundle? = null) {
        data?.let { fragment.arguments = it }
        supportFragmentManager.beginTransaction()
            .replace(R.id.nav_host_fragment, fragment)
            .commit()
    }

    private fun getExtraString(key: String): String? {
        return intent.getStringExtra(key)
    }

    private fun getExtraInt(key: String, default: Int = 0): Int {
        return intent.getIntExtra(key, default)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.header_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                val editor = getSharedPreferences("cud", MODE_PRIVATE).edit()
                editor.putBoolean("isLoggedIn", false)
                editor.apply()
                startActivity(Intent(this, Startup::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    fun logout(view: View) {
        val editor = getSharedPreferences("cud", MODE_PRIVATE).edit()
        editor.putBoolean("isLoggedIn", false)
        editor.apply()
        gotoStartup()
    }

    private fun gotoStartup(){
        val intent = Intent(this, Startup::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
