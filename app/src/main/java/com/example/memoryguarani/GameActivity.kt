package com.example.memoryguarani

import android.content.res.Resources
import android.media.MediaPlayer
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.widget.Button
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

data class Card(
    val imageRes: Int,
    val guarani: String,
    val spanish: String,
    var isFlipped: Boolean = false,
    var isMatched: Boolean = false
)

class GameActivity : AppCompatActivity() {

    private lateinit var gridLayout: GridLayout
    private lateinit var timerText: TextView
    private lateinit var scoreText: TextView
    private lateinit var tvMatchWord: TextView
    private lateinit var btnRestart: Button
    private lateinit var btnMenu: Button

    private var cards = mutableListOf<Card>()
    private var firstCard: ImageView? = null
    private var secondCard: ImageView? = null
    private var firstCardIndex = -1
    private var score = 0
    private var gridSize = 3

    private lateinit var countDownTimer: CountDownTimer
    private var mediaPlayer: MediaPlayer? = null
    private var matchSound: MediaPlayer? = null
    private var flipSound: MediaPlayer? = null

    private var isBusy = false  // Bloquea clics mientras se chequea

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        gridSize = intent.getIntExtra("GRID_SIZE", 3)

        gridLayout = findViewById(R.id.gridLayout)
        timerText = findViewById(R.id.timerText)
        scoreText = findViewById(R.id.scoreText)
        tvMatchWord = findViewById(R.id.tvMatchWord)
        btnRestart = findViewById(R.id.btnRestart)
        btnMenu = findViewById(R.id.btnMenu)

        setupSounds()
        setupCards()
        setupGrid()
        startTimer()

        btnRestart.setOnClickListener { restartGame() }
        btnMenu.setOnClickListener { finish() }
    }

    private fun setupSounds() {
        mediaPlayer = MediaPlayer.create(this, R.raw.background_music)
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()

        matchSound = MediaPlayer.create(this, R.raw.match_sound)
        flipSound = MediaPlayer.create(this, R.raw.flip_sound)
    }

    private fun setupCards() {
        val symbols = listOf(
            Triple(R.drawable.yvy, "Yvy", "Tierra"),
            Triple(R.drawable.petei, "Peteî", "Uno"),
            Triple(R.drawable.mbohapy, "Mbohapy", "Tres"),
            Triple(R.drawable.yvoty, "Yvoty", "Flor"),
            Triple(R.drawable.ka, "Ka", "Hierba"),
            Triple(R.drawable.tupa, "Tupã", "Dios"),
            Triple(R.drawable.jasy, "Jasy", "Luna"),
            Triple(R.drawable.kuarahy, "Kuarahy", "Sol"),
            Triple(R.drawable.y, "Y", "Agua"),
            Triple(R.drawable.tata, "Tata", "Fuego"),
            Triple(R.drawable.karai, "Karai", "Espíritu"),
            Triple(R.drawable.mbopi, "Mbopi", "Murciélago"),
            Triple(R.drawable.pindo, "Pindo", "Palmera"),
            Triple(R.drawable.jaguarete, "Jaguar", "Jaguar"),
            Triple(R.drawable.karai_guasu, "Karai Guasu", "Sabio"),
            Triple(R.drawable.mita, "Mita", "Niño"),
            Triple(R.drawable.eiru, "Eiru", "Abeja"),
            Triple(R.drawable.arasa, "Arasa", "Guayaba")
        )

        val neededPairs = (gridSize * gridSize) / 2
        val selected = mutableListOf<Triple<Int, String, String>>()

        while (selected.size < neededPairs) {
            val item = symbols.random()
            if (!selected.contains(item)) selected.add(item)
        }

        for ((image, guarani, spanish) in selected) {
            cards.add(Card(image, guarani, spanish))
            cards.add(Card(image, guarani, spanish))
        }
        cards.shuffle()
    }

    private fun setupGrid() {
        gridLayout.removeAllViews()
        gridLayout.columnCount = gridSize
        gridLayout.rowCount = gridSize

        val displayMetrics = Resources.getSystem().displayMetrics
        val screenWidth = displayMetrics.widthPixels
        val cardSize = (screenWidth - (16 * gridSize)) / gridSize

        for (i in cards.indices) {
            val cardView = ImageView(this)
            cardView.setImageResource(R.drawable.back)
            cardView.scaleType = ImageView.ScaleType.CENTER_CROP
            cardView.layoutParams = GridLayout.LayoutParams().apply {
                width = cardSize
                height = cardSize
                setMargins(8, 8, 8, 8)
            }
            cardView.setOnClickListener { flipCard(cardView, i) }
            gridLayout.addView(cardView)
        }
    }

    private fun flipCard(cardView: ImageView, index: Int) {
        if (isBusy) return
        val card = cards[index]
        if (card.isFlipped || card.isMatched) return

        cardView.setImageResource(card.imageRes)
        card.isFlipped = true
        flipSound?.start()

        if (firstCard == null) {
            firstCard = cardView
            firstCardIndex = index
        } else {
            secondCard = cardView
            isBusy = true

            Handler().postDelayed({
                checkMatch(firstCardIndex, index)
                isBusy = false
            }, 800)
        }
    }

    private fun checkMatch(firstIndex: Int, secondIndex: Int) {
        val card1 = cards[firstIndex]
        val card2 = cards[secondIndex]

        val firstImage = gridLayout.getChildAt(firstIndex) as? ImageView
        val secondImage = gridLayout.getChildAt(secondIndex) as? ImageView

        if (card1.imageRes == card2.imageRes) {
            card1.isMatched = true
            card2.isMatched = true
            score += 10
            matchSound?.start()
            showMatchedWord("${card1.guarani} = ${card1.spanish}")
        } else {
            card1.isFlipped = false
            card2.isFlipped = false
            firstImage?.setImageResource(R.drawable.back)
            secondImage?.setImageResource(R.drawable.back)
        }

        firstCard = null
        secondCard = null
        firstCardIndex = -1
        scoreText.text = "Puntos: $score"

        if (cards.all { it.isMatched }) {
            countDownTimer.cancel()
            Toast.makeText(this, "¡Felicidades! Has completado el juego 🎉", Toast.LENGTH_LONG).show()
        }
    }

    private fun showMatchedWord(word: String) {
        tvMatchWord.text = word
        Handler().postDelayed({
            tvMatchWord.text = ""
        }, 2000)
    }

    private fun startTimer() {
        val totalTime = (gridSize * 10_000L)
        countDownTimer = object : CountDownTimer(totalTime, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timerText.text = "Tiempo: ${millisUntilFinished / 1000} s"
            }

            override fun onFinish() {
                Toast.makeText(this@GameActivity, "⏰ ¡Tiempo agotado!", Toast.LENGTH_LONG).show()
            }
        }.start()
    }

    private fun restartGame() {
        cards.clear()
        score = 0
        firstCard = null
        secondCard = null
        setupCards()
        setupGrid()
        countDownTimer.cancel()
        startTimer()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        matchSound?.release()
        flipSound?.release()
    }
}
