package com.example.kolsa.presentation.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.kolsa.presentation.ui.player.PlayerFragment
import com.example.kolsa.R

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainer, WorkoutListFragment.newInstance())
            }
        }
    }

    fun navigateToPlayer(workoutId: Int) {
        supportFragmentManager.commit {
            replace(R.id.fragmentContainer, PlayerFragment.newInstance(workoutId))
            addToBackStack(null)
        }
    }
}