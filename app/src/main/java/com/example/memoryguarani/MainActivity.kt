package com.example.memoryguarani

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnFacil).setOnClickListener { startGame(3) }
        findViewById<Button>(R.id.btnMedio).setOnClickListener { startGame(4) }
        findViewById<Button>(R.id.btnDificil).setOnClickListener { startGame(6) }
    }

    private fun startGame(gridSize: Int) {
        val intent = Intent(this, GameActivity::class.java)
        intent.putExtra("GRID_SIZE", gridSize)
        startActivity(intent)
    }
}
