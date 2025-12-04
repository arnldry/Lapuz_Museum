package ph.edu.comteq.lapuzarnoldlab3

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import ph.edu.comteq.lapuzarnoldlab3.ui.theme.LapuzArnoldLab3Theme

// COLORS
val DarkBG = Color(0xFF1B1B1B)
val GoldAccent = Color(0xFFD4AF37)

// FONTS
val playfairdisplayregular = FontFamily(
    Font(R.font.playfairdisplayregular, FontWeight.Normal)
)

val optima = FontFamily(
    Font(R.font.optima, FontWeight.Normal)
)

// CUSTOM ARCH SHAPE
private data class GalleryArchShape(
    val archRadius: Dp
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {

        val archPx = with(density) { archRadius.toPx() }

        val path = Path().apply {
            moveTo(0f, archPx)
            cubicTo(0f, 0f, size.width, 0f, size.width, archPx)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }

        return Outline.Generic(path)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LapuzArnoldLab3Theme {
                Homepage()
            }
        }
    }
}

@Composable
fun Homepage(modifier: Modifier = Modifier) {

    val context = LocalContext.current

    // animation state
    var museumVisible by remember { mutableStateOf(false) }
    var startTitleTyping by remember { mutableStateOf(false) }
    var startIntroTyping by remember { mutableStateOf(false) }
    var buttonVisible by remember { mutableStateOf(false) }

    val fullTitleText = "Experience Art"
    val fullIntroText =
        "We are thrilled to invite you to join us for an extraordinary event that will immerse you in the world of art."

    var displayedTitle by remember { mutableStateOf("") }
    var displayedIntro by remember { mutableStateOf("") }

    // MUSEUM REVEAL ANIMATION
    val revealProgress by animateFloatAsState(
        targetValue = if (museumVisible) 1f else 0f,
        animationSpec = tween(2000),
        label = ""
    )

    // ANIMATION SEQUENCE
    LaunchedEffect(Unit) {

        museumVisible = true
        delay(2000)

        startTitleTyping = true
        fullTitleText.forEachIndexed { i, _ ->
            delay(70)
            displayedTitle = fullTitleText.take(i + 1)
        }

        startIntroTyping = true
        fullIntroText.forEachIndexed { i, _ ->
            delay(25)
            displayedIntro = fullIntroText.take(i + 1)
        }
        delay(300)
        buttonVisible = true
    }

    // UI
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBG)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(40.dp))

            // LOGO + TEXT
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = null,
                modifier = Modifier.size(70.dp)
            )



            // ARCH SHAPE WITH IMAGE
            val archHeight = 500.dp
            val archRadius = 180.dp

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(archHeight)
                    .clip(GalleryArchShape(archRadius)),
                contentAlignment = Alignment.BottomCenter
            ) {

                Image(
                    painter = painterResource(R.drawable.louvre),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 10.dp)

                        .drawWithCache {

                            val gradient = Brush.verticalGradient(
                                listOf(Color.Transparent, DarkBG),
                                startY = size.height * 0.2f,
                                endY = size.height
                            )

                            onDrawWithContent {
                                val h = size.height * revealProgress

                                clipRect(0f, 0f, size.width, h) {

                                    val width = size.width
                                    val height = size.height
                                    val archPx = archRadius.toPx()

                                    val path = Path().apply {
                                        moveTo(0f, archPx)
                                        cubicTo(0f, 0f, width, 0f, width, archPx)
                                        lineTo(width, height)
                                        lineTo(0f, height)
                                        close()
                                    }

                                    clipPath(path) {
                                        this@onDrawWithContent.drawContent()
                                    }

                                    drawPath(path, GoldAccent, style = Stroke(4.dp.toPx()))
                                }

                                drawRect(gradient)
                            }
                        },
                    contentScale = ContentScale.Crop
                )
                // TITLE INSIDE ARCH
                Text(
                    text = displayedTitle,
                    fontSize = 40.sp,
                    fontFamily = playfairdisplayregular,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 20.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // INTRO TEXT
            Text(
                text = displayedIntro,
                fontFamily = optima,
                fontSize = 15.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(0.9f)
            )

            Spacer(modifier = Modifier.height(36.dp))

            // BUTTON
            AnimatedVisibility(
                visible = buttonVisible,
                enter = fadeIn(animationSpec = tween(durationMillis = 300, delayMillis = 300))
            ) {
                Button(
                    onClick = {
                        context.startActivity(Intent(context, ExploreActivity::class.java))
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(56.dp)
                        .clip(RoundedCornerShape(28.dp)),
                    colors = ButtonDefaults.buttonColors(GoldAccent)
                ) {
                    Text(
                        text = "Explore Now",
                        fontFamily = playfairdisplayregular,
                        fontSize = 20.sp,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewHome() {
    LapuzArnoldLab3Theme {
        Homepage()
    }
}
