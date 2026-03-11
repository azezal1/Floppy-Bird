++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
+++++++++++++++++++++++++
+

+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++package com.example.floppybird

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.random.Random

data class Bird(
    var y: Float,
    var velocity: Float = 0f,
    var rotation: Float = 0f
)

data class Pipe(
    var x: Float,
    val gapY: Float,
    val gapSize: Float = 200f
)

data class GameLevel(
    val number: Int,
    val name: String,
    val pipeSpeed: Float,
    val pipeSpacing: Float,
    val gapSize: Float,
    val scoreToUnlock: Int
)

@Composable
fun FlappyBirdGame() {
    var gameState by remember { mutableStateOf(GameState.START) }
    var score by remember { mutableIntStateOf(0) }
    var highScore by remember { mutableIntStateOf(0) }
    var currentLevel by remember { mutableIntStateOf(1) }
    
    val skyGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF87CEEB),
            Color(0xFFB0E0E6)
        )
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(skyGradient)
    ) {
        when (gameState) {
            GameState.START -> StartScreen(
                highScore = highScore,
                onStart = { level ->
                    currentLevel = level
                    gameState = GameState.PLAYING
                }
            )
            GameState.PLAYING -> GameScreen(
                level = currentLevel,
                onGameOver = { finalScore ->
                    score = finalScore
                    if (finalScore > highScore) {
                        highScore = finalScore
                    }
                    gameState = GameState.GAME_OVER
                }
            )
            GameState.GAME_OVER -> GameOverScreen(
                score = score,
                highScore = highScore,
                onRestart = { 
                    gameState = GameState.PLAYING
                },
                onMenu = { 
                    currentLevel = 1
                    gameState = GameState.START 
                }
            )
        }
    }
}

@Composable
fun StartScreen(highScore: Int, onStart: (Int) -> Unit) {
    val levels = listOf(
        GameLevel(1, "Easy", 3f, 300f, 220f, 0),
        GameLevel(2, "Medium", 4.5f, 280f, 200f, 10),
        GameLevel(3, "Hard", 6f, 260f, 180f, 25),
        GameLevel(4, "Expert", 7.5f, 240f, 160f, 50)
    )
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "🐦 Floppy Bird",
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD700)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                modifier = Modifier.shadow(8.dp, RoundedCornerShape(16.dp))
            ) {
                Text(
                    text = "High Score: $highScore",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Select Level",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            levels.forEach { level ->
                val isLocked = highScore < level.scoreToUnlock
                Button(
                    onClick = { if (!isLocked) onStart(level.number) },
                    enabled = !isLocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLocked) Color.Gray else Color(0xFF4CAF50),
                        disabledContainerColor = Color.Gray
                    ),
                    modifier = Modifier
                        .width(250.dp)
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isLocked) "🔒 ${level.name} (Need ${level.scoreToUnlock})" else "Level ${level.number}: ${level.name}",
                        fontSize = 18.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GameOverScreen(score: Int, highScore: Int, onRestart: () -> Unit, onMenu: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
            modifier = Modifier
                .padding(32.dp)
                .shadow(16.dp, RoundedCornerShape(24.dp))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Text(
                    text = "Game Over!",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD32F2F)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Score: $score",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1976D2)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Best: $highScore",
                    fontSize = 24.sp,
                    color = Color(0xFF388E3C)
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Button(
                    onClick = onRestart,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    modifier = Modifier
                        .width(200.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Play Again", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Button(
                    onClick = onMenu,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                    modifier = Modifier
                        .width(200.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Main Menu", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GameScreen(level: Int, onGameOver: (Int) -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        
        val screenWidth = with(density) { maxWidth.toPx() }
        val screenHeight = with(density) { maxHeight.toPx() }
        
        // Game zone constraints (25% top, 75% bottom)
        val gameZoneTop = screenHeight * 0.25f
        val gameZoneBottom = screenHeight * 0.75f
        
        var bird by remember { mutableStateOf(Bird(y = (gameZoneTop + gameZoneBottom) / 2)) }
        var pipes by remember { mutableStateOf(listOf<Pipe>()) }
        var score by remember { mutableIntStateOf(0) }
        var gameOver by remember { mutableStateOf(false) }
        var lastPipeGapY by remember { mutableStateOf<Float?>(null) }
        
        val birdSize = 45f
        val pipeWidth = 70f
        val gravity = 0.35f
        val jumpVelocity = -9.5f
        val maxPipeGapChange = 120f
        
        // Level configurations
        val levelConfig = when (level) {
            1 -> GameLevel(1, "Easy", 3f, 300f, 220f, 0)
            2 -> GameLevel(2, "Medium", 4.5f, 280f, 200f, 10)
            3 -> GameLevel(3, "Hard", 6f, 260f, 180f, 25)
            4 -> GameLevel(4, "Expert", 7.5f, 240f, 160f, 50)
            else -> GameLevel(1, "Easy", 3f, 300f, 220f, 0)
        }
        
        // Reset game state when level changes
        LaunchedEffect(level) {
            bird = Bird(y = (gameZoneTop + gameZoneBottom) / 2)
            pipes = listOf()
            score = 0
            gameOver = false
            lastPipeGapY = null
        }
        
        LaunchedEffect(gameOver, level) {
            if (!gameOver) {
                while (isActive) {
                    delay(16)
                    
                    // Update bird physics
                    val newVelocity = bird.velocity + gravity
                    val newY = bird.y + newVelocity
                    val newRotation = (newVelocity * 3f).coerceIn(-30f, 90f)
                    
                    bird = bird.copy(
                        velocity = newVelocity,
                        y = newY,
                        rotation = newRotation
                    )
                    
                    // Check game zone boundaries
                    if (bird.y <= gameZoneTop || bird.y >= gameZoneBottom - birdSize) {
                        gameOver = true
                        onGameOver(score)
                    }
                    
                    // Update pipes
                    pipes = pipes.map { pipe ->
                        pipe.copy(x = pipe.x - levelConfig.pipeSpeed)
                    }.filter { it.x > -pipeWidth }
                    
                    // Add new pipes within game zone
                    if (pipes.isEmpty() || pipes.last().x < screenWidth - levelConfig.pipeSpacing) {
                        val minGapY = gameZoneTop + 50f
                        val maxGapY = gameZoneBottom - levelConfig.gapSize - 50f
                        
                        val gapY = if (lastPipeGapY == null) {
                            // First pipe - place in middle
                            (minGapY + maxGapY) / 2
                        } else {
                            // Subsequent pipes - limit change from last pipe
                            val targetGapY = Random.nextFloat() * (maxGapY - minGapY) + minGapY
                            val change = (targetGapY - lastPipeGapY!!).coerceIn(-maxPipeGapChange, maxPipeGapChange)
                            (lastPipeGapY!! + change).coerceIn(minGapY, maxGapY)
                        }
                        
                        lastPipeGapY = gapY
                        pipes = pipes + Pipe(x = screenWidth, gapY = gapY, gapSize = levelConfig.gapSize)
                    }
                    
                    // Check pipe collision and scoring
                    pipes.forEach { pipe ->
                        if (pipe.x < birdSize + 20f && pipe.x > -pipeWidth) {
                            if (bird.y < pipe.gapY || bird.y + birdSize > pipe.gapY + pipe.gapSize) {
                                gameOver = true
                                onGameOver(score)
                            }
                        }
                        
                        // Score when passing pipe
                        if (pipe.x + pipeWidth < birdSize && pipe.x + pipeWidth > birdSize - 5f) {
                            score++
                        }
                    }
                }
            }
        }
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures {
                        if (!gameOver) {
                            bird = bird.copy(velocity = jumpVelocity)
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Draw game zone boundaries (visual guides)
                drawRect(
                    color = Color.White.copy(alpha = 0.1f),
                    topLeft = Offset(0f, 0f),
                    size = Size(size.width, gameZoneTop)
                )
                drawRect(
                    color = Color.White.copy(alpha = 0.1f),
                    topLeft = Offset(0f, gameZoneBottom),
                    size = Size(size.width, size.height - gameZoneBottom)
                )
                
                // Draw pipes with gradient
                pipes.forEach { pipe ->
                    val pipeGradient = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF2E7D32), Color(0xFF66BB6A))
                    )
                    
                    // Top pipe
                    drawRect(
                        brush = pipeGradient,
                        topLeft = Offset(pipe.x, gameZoneTop),
                        size = Size(pipeWidth, pipe.gapY - gameZoneTop)
                    )
                    // Pipe cap
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF1B5E20), Color(0xFF4CAF50))
                        ),
                        topLeft = Offset(pipe.x - 5f, pipe.gapY - 20f),
                        size = Size(pipeWidth + 10f, 20f)
                    )
                    
                    // Bottom pipe
                    drawRect(
                        brush = pipeGradient,
                        topLeft = Offset(pipe.x, pipe.gapY + pipe.gapSize),
                        size = Size(pipeWidth, gameZoneBottom - pipe.gapY - pipe.gapSize)
                    )
                    // Pipe cap
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF1B5E20), Color(0xFF4CAF50))
                        ),
                        topLeft = Offset(pipe.x - 5f, pipe.gapY + pipe.gapSize),
                        size = Size(pipeWidth + 10f, 20f)
                    )
                }
                
                // Draw bird with rotation
                rotate(bird.rotation, Offset(birdSize + 20f, bird.y + birdSize / 2)) {
                    // Bird body
                    drawCircle(
                        color = Color(0xFFFFEB3B),
                        radius = birdSize / 2,
                        center = Offset(birdSize + 20f, bird.y + birdSize / 2)
                    )
                    
                    // Bird eye
                    drawCircle(
                        color = Color.White,
                        radius = 8f,
                        center = Offset(birdSize + 30f, bird.y + birdSize / 2 - 5f)
                    )
                    drawCircle(
                        color = Color.Black,
                        radius = 4f,
                        center = Offset(birdSize + 32f, bird.y + birdSize / 2 - 5f)
                    )
                    
                    // Bird beak
                    val beakPath = Path().apply {
                        moveTo(birdSize + 35f, bird.y + birdSize / 2)
                        lineTo(birdSize + 50f, bird.y + birdSize / 2 - 5f)
                        lineTo(birdSize + 50f, bird.y + birdSize / 2 + 5f)
                        close()
                    }
                    drawPath(beakPath, Color(0xFFFF9800))
                    
                    // Wing
                    drawCircle(
                        color = Color(0xFFFDD835),
                        radius = 12f,
                        center = Offset(birdSize + 10f, bird.y + birdSize / 2 + 8f)
                    )
                }
            }
            
            // Score display with background
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.6f)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
            ) {
                Text(
                    text = "Score: $score",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
            
            // Level indicator
            Text(
                text = "Level ${levelConfig.number}: ${levelConfig.name}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            )
        }
    }
}

enum class GameState {
    START, PLAYING, GAME_OVER
}
