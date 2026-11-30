package com.example.labexam3

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.labexam3.ThriveWell.data.ThriveWellRepository
import com.example.labexam3.R
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply theme before setContentView
        applyTheme()
        
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        setupBottomNavigation()
    }
    
    /**
     * Applies the user's selected theme
     */
    private fun applyTheme() {
        val repository = ThriveWellRepository(this)
        val settings = repository.getUserSettings()
        
        when (settings.theme) {
            "light" -> setTheme(R.style.Theme_LabExam3_Light)
            "dark" -> setTheme(R.style.Theme_LabExam3_Dark)
            "system" -> setTheme(R.style.Theme_LabExam3)
            else -> setTheme(R.style.Theme_LabExam3)
        }
    }
    
    /**
     * Sets up bottom navigation with fragments
     */
    private fun setupBottomNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        
        val bottomNavView: BottomNavigationView = findViewById(R.id.bottom_navigation)
        bottomNavView.setupWithNavController(navController)
    }
}