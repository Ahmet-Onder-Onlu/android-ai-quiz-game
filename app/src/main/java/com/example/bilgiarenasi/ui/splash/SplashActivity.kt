package com.example.bilgiarenasi.ui.splash

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.bilgiarenasi.data.remote.FirebaseSource
import com.example.bilgiarenasi.databinding.ActivitySplashBinding
import com.example.bilgiarenasi.ui.auth.AuthActivity
import com.example.bilgiarenasi.ui.main.MainActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.root.postDelayed({
            val currentUser = FirebaseSource.auth.currentUser

            if (currentUser != null) {
                startActivity(Intent(this, MainActivity::class.java))
            } else {
                startActivity(Intent(this, AuthActivity::class.java))
            }
            finish()
        }, 1200)
    }
}