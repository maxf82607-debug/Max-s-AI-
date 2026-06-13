package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.room.Room
import com.example.data.ShadowArenaDatabase
import com.example.data.ShadowArenaRepository
import com.example.ui.ShadowArenaMainScreen
import com.example.ui.ShadowArenaViewModel
import com.example.ui.ShadowArenaViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Instantiate local Room database
    val database = Room.databaseBuilder(
      applicationContext,
      ShadowArenaDatabase::class.java,
      "shadow_arena_database"
    )
      .fallbackToDestructiveMigration() // safe upgrade handling
      .build()

    val repository = ShadowArenaRepository(
      database.playerProfileDao(),
      database.battleRecordDao()
    )

    val factory = ShadowArenaViewModelFactory(repository)
    val viewModel: ShadowArenaViewModel by viewModels { factory }

    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        ShadowArenaMainScreen(viewModel)
      }
    }
  }
}

