package com.wizsuite.tictactoe2

import android.media.SoundPool
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.collections.get
import kotlin.inc
import kotlin.text.set

class MainActivity : ComponentActivity() {

    private lateinit var soundPool: SoundPool
    private var tapSound = 0
    private var winSound = 0
    private var drawSound = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        soundPool = SoundPool.Builder().setMaxStreams(3).build()
        tapSound = soundPool.load(this, R.raw.tap, 1)
        winSound = soundPool.load(this, R.raw.win, 1)
        drawSound = soundPool.load(this, R.raw.draw, 1)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {

                TicTacToeApp(
                    onPlaySound = { sound ->
                        when (sound) {
                            "tap" -> soundPool.play(tapSound, 1f, 1f, 0, 0, 1f)
                            "win" -> soundPool.play(winSound, 1f, 1f, 0, 0, 1f)
                            "draw" -> soundPool.play(drawSound, 1f, 1f, 0, 0, 1f)
                        }
                    }
                )

            }
        }
    }
}


@Composable
fun TicTacToeApp(onPlaySound: (String) -> Unit) {
    var board by remember { mutableStateOf(List(9) { "" }) }
    var currentPlayer by rememberSaveable { mutableStateOf("X") }
    var winner by rememberSaveable { mutableStateOf<String?>(null) }
    var winningLine by rememberSaveable { mutableStateOf<List<Int>>(emptyList()) }
    var isDraw by rememberSaveable { mutableStateOf(false) }

    var xScore by rememberSaveable { mutableStateOf(0) }
    var oScore by rememberSaveable { mutableStateOf(0) }
    var drawCount by rememberSaveable { mutableStateOf(0) }

    fun checkWinner(): String? {
        val lines = arrayOf(
            intArrayOf(0, 1, 2), intArrayOf(3, 4, 5), intArrayOf(6, 7, 8), // rows
            intArrayOf(0, 3, 6), intArrayOf(1, 4, 7), intArrayOf(2, 5, 8), // cols
            intArrayOf(0, 4, 8), intArrayOf(2, 4, 6)                        // diagonals
        )
        for (l in lines) {
            val (a, b, c) = l
            if (board[a].isNotEmpty() && board[a] == board[b] && board[a] == board[c]) {
                return board[a] // "X" or "O"
            }
        }
        return null
    }

    fun boardFull(): Boolean = board.all { it.isNotEmpty() }


    fun handleTap(index: Int) {
        if (winner != null || isDraw) return
        if (board[index].isNotEmpty()) return

        board = board.toMutableList().also { it[index] = currentPlayer }
        val w = checkWinner()
        if (w != null) {
            winner = w
            if (w == "X") xScore++ else oScore++
            return
        }
        if (boardFull()) {
            isDraw = true
            drawCount++
            return
        }
        currentPlayer = if (currentPlayer == "X") "O" else "X"

       /* if (board[index].isEmpty() && winner == null) {
            board = board.toMutableList().also { it[index] = currentPlayer }
            winner = checkWinner()
            if (winner == null) {
                currentPlayer = if (currentPlayer == "X") "O" else "X"
            }
        }*/
    }

    fun newGame() {
        board = List(9) { "" }
        winner = null
        isDraw = false
        currentPlayer = "X"
    }

    fun resetAll() {
        newGame()
        xScore = 0
        oScore = 0
        drawCount = 0
    }

    // Background stadium gradient
    Box(
        modifier = Modifier
            .fillMaxSize()
        /*.background(
            brush = Brush.linearGradient(
                listOf(Color(0xFF1E3C72), Color(0xFF2A5298))
            )
        )*/
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_background_2),
            contentDescription = "Background Image", // For accessibility
            contentScale = ContentScale.Crop, // Or other ContentScale options
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(100.dp))

            Text(
                "⚽ Tic Tac Toe ⚽",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.shadow(6.dp, RoundedCornerShape(8.dp))
            )

            Spacer(Modifier.height(20.dp))

            // Scoreboard
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xAA000000))
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ScoreItem("Player X", xScore, Color(0xFFFFD54F))
                Spacer(Modifier.width(16.dp))
                ScoreItem("Draw", drawCount, Color(0xFFFA81A7))
                Spacer(Modifier.width(16.dp))
                ScoreItem("Player O", oScore, Color(0xFF81D4FA))
            }

            Spacer(Modifier.height(20.dp))

            val status = when {
                winner != null -> {
                    onPlaySound("win")
                    "Winner: $winner 🏆"
                }
                isDraw -> {
                    onPlaySound("draw")
                    "Draw Game!"
                }
                else -> "Turn: $currentPlayer"
            }
            Text(status, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)

            Spacer(Modifier.height(20.dp))

            // Board grid
            Box(modifier = Modifier.size(330.dp)) {
                Column {
                    for (row in 0 until 3) {
                        Row {
                            for (col in 0 until 3) {
                                val index = row * 3 + col
                                SportyCell(
                                    value = board[index],
                                    onClick = {
                                       /* if (winner == null && !isDraw && board[index].isEmpty()) {
                                            board = board.toMutableList()
                                                .apply { this[index] = currentPlayer }
                                            onPlaySound("tap")
                                            // TODO: Check winner logic here...
                                        }*/
                                        onPlaySound("tap")
                                        handleTap(index)
                                    }
                                )
                            }
                        }
                    }
                }

                // Winning line overlay
                if (winningLine.isNotEmpty()) {
                    AnimatedWinningLine(winningLine)
                }
            }

            Spacer(Modifier.height(20.dp))

            // Controls
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconButton(onClick = { newGame() }){
                    Image(painter = painterResource(id = R.drawable.ic_reset), contentDescription = "Reset", contentScale = ContentScale.Crop, modifier = Modifier.size(24.dp))
                    //Text("Undo", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { /* new game */ newGame() },
                   // colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047))
                ) {
                    Image(painter = painterResource(id = R.drawable.ic_reset), contentDescription = "Reset", contentScale = ContentScale.Crop, modifier = Modifier.size(24.dp))
                    //Text("New Game", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { /* reset */ resetAll() },
                   // colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Image(painter = painterResource(id = R.drawable.ic_reset), contentDescription = "Reset", contentScale = ContentScale.Crop, modifier = Modifier.size(24.dp))
                   // Text("Reset All", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}


@Composable
fun SportyCell(value: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(100.dp)
            .padding(4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0x33000000))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_cell_bg_2),
            contentDescription = "Background Image", // For accessibility
            contentScale = ContentScale.Crop, // Or other ContentScale options
            modifier = Modifier.fillMaxSize()
        )
        when (value) {
            "X" -> Icon(
                painter = painterResource(R.drawable.ic_x),
                contentDescription = "X",
                tint = Color.Unspecified,
                modifier = Modifier.size(70.dp)
            )

            "O" -> Icon(
                painter = painterResource(R.drawable.ic_o),
                contentDescription = "O",
                tint = Color.Unspecified,
                modifier = Modifier.size(70.dp)
            )
        }
    }
}

@Composable
fun ScoreItem(player: String, score: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(player, color = color, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(
            score.toString(),
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun AnimatedWinningLine(cells: List<Int>) {
    // Animate a line strike-through effect using Canvas
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cellSize = size.width / 3
        val (startX, startY) = cellCenter(cells.first(), cellSize)
        val (endX, endY) = cellCenter(cells.last(), cellSize)

        drawLine(
            color = Color.Yellow,
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = 10f
        )
    }
}

fun cellCenter(index: Int, cellSize: Float): Pair<Float, Float> {
    val row = index / 3
    val col = index % 3
    val x = col * cellSize + cellSize / 2
    val y = row * cellSize + cellSize / 2
    return x to y
}





