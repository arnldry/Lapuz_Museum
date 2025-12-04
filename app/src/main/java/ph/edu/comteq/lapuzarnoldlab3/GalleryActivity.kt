package ph.edu.comteq.lapuzarnoldlab3

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close // Changed from ArrowForward to Close for better context
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import ph.edu.comteq.lapuzarnoldlab3.ui.theme.LapuzArnoldLab3Theme
import kotlin.math.absoluteValue


// --- Data Classes ---

data class Artwork(
    val title: String,
    val years: String,
    val born_at: String,
    val comment: String
)

data class Artist(
    val name: String,
    val years: String,
    val avatarResId: Int,
    val artworkNames: List<String>,
    val artworkImageResIds: List<Int>
)

data class ExhibitData(
    val artwork: Artwork,
    val imageResId: Int
)

object MockData {
    val leonardoDaVinci = Artist(
        name = "Leonardo da Vinci",
        years = "1452 - 1519",
        avatarResId = R.drawable.leonardo_da_vinci,
        artworkNames = listOf("Mona Lisa", "Lady Ermine", "Litta Madonna"),
        artworkImageResIds = listOf(
            R.drawable.mona_lisa,
            R.drawable.lady_ermine,
            R.drawable.litta_madonna
        )
    )

    val michelangelo = Artist(
        name = "Michelangelo",
        years = "1475 - 1564",
        avatarResId = R.drawable.michelangelo,
        artworkNames = listOf("David", "Delphic Sibyl", "Torment of Saint Anthony"),
        artworkImageResIds = listOf(
            R.drawable.david,
            R.drawable.delphic_sibyl,
            R.drawable.torment_of_saint_anthony
        )
    )

    val artists = listOf(leonardoDaVinci, michelangelo)
}

enum class ArtworkShape {
    CIRCLE,
    ARCHED_TOP,
    BOX
}

// --- JSON Loading Function ---

fun loadArtworksFromJson(context: Context): List<Artwork> {
    return try {
        val fileName = "artworks.json"
        val inputStream = context.assets.open(fileName)
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        val gson = Gson()
        val artworkArray = gson.fromJson(jsonString, Array<Artwork>::class.java)

        Log.d("JSON_DEBUG", "Loaded ${artworkArray.size} artworks successfully using GSON")
        artworkArray.toList()
    } catch (e: Exception) {
        Log.e("JSON_ERROR", "Failed to load artworks.json from assets (GSON): ${e.message}", e)
        listOf(
            Artwork(
                title = "Error Loading JSON",
                years = "N/A",
                born_at = "N/A",
                comment = "Failed to load artworks.json. Default data is shown for one item."
            )
        )
    }
}

// --- Activity ---

class GalleryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LapuzArnoldLab3Theme {
                Gallery()
            }
        }
    }
}

// --- Theme Constants ---

val RenaissanceGold = Color(0xFFC7A747)
val BackgroundColor = Color(0xFFEDEADF)
val DarkBackground = Color(0xFF262626)
val ImageArcRadius = 80.dp


// --- Gallery Composable (Main Screen) ---

@Composable
fun Gallery() {
    val context = LocalContext.current
    val allArtworks = remember { loadArtworksFromJson(context) }

    // NEW STATE: Stores the selected Artist and the index of the clicked artwork
    var selectedExhibitState by remember { mutableStateOf<Pair<Artist, Int>?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundColor
    ) {
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = "Background Texture",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize().alpha(0.2f)
        )

        if (selectedExhibitState != null) {
            val (artist, initialIndex) = selectedExhibitState!!

            // Compute the list of ExhibitData based on the selected artist
            val artistExhibitList = remember(artist) {
                artist.artworkNames.mapIndexed { index, name ->
                    val imageResId = artist.artworkImageResIds[index]
                    val nameToMatch = name.trim().lowercase()

                    // Look up details from JSON, fall back to default if not found
                    val artworkDetails = allArtworks.firstOrNull { it.title.trim().lowercase() == nameToMatch }
                        ?: Artwork(title = name, years = "N/A", born_at = "Unknown", comment = "Data Missing in JSON.")

                    ExhibitData(artwork = artworkDetails, imageResId = imageResId)
                }
            }

            // Call the NEW scrollable detail page
            ExhibitPageScrollable(
                exhibitList = artistExhibitList,
                initialArtworkIndex = initialIndex,
                onBackClick = { selectedExhibitState = null }
            )
        } else {
            // Call ArtistPageContent, passing the new click handler
            ArtistPageContent(
                artists = MockData.artists,
                onArtworkClick = { artist, artworkIndex -> selectedExhibitState = Pair(artist, artworkIndex) }
            )
        }
    }
}


// --- ArtistPage Content Composable ---

@Composable
// UPDATED SIGNATURE: Takes Artist object and Int index
fun ArtistPageContent(artists: List<Artist>, onArtworkClick: (Artist, Int) -> Unit) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Artists", "Artworks")
    var searchQuery by remember { mutableStateOf("") }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(WindowInsets.systemBars.asPaddingValues())
            .verticalScroll(rememberScrollState())
    ) {

        HeaderSection(
            title = "Explore the art of Renaissance",
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it }
        )

        TabSection(
            tabs = tabs,
            selectedTabIndex = selectedTabIndex,
            onTabSelected = { selectedTabIndex = it }
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (selectedTabIndex == 0) {
            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                artists.forEachIndexed { index, artist ->
                    // Alternate between normal and mirrored layout
                    if (index % 2 == 0) {
                        ArtistItem(artist = artist, onArtworkClick = onArtworkClick)
                    } else {
                        MirroredArtistItem(artist = artist, onArtworkClick = onArtworkClick)
                    }

                    // Add a divider between artists
                    Divider(
                        color = Color.LightGray.copy(alpha = 0.5f),
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }
}

// --- Artist Item Composables ---

@Composable
// UPDATED SIGNATURE
fun ArtistItem(artist: Artist, onArtworkClick: (Artist, Int) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Image(
                painter = painterResource(id = artist.avatarResId),
                contentDescription = artist.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = artist.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = Color.Black
                )
                Text(
                    text = artist.years,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }


        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(artist.artworkImageResIds.size) { index ->
                val artworkName = artist.artworkNames.getOrElse(index) { "Unknown Artwork" }
                val imageResId = artist.artworkImageResIds[index]

                val shape = when (index % 3) {
                    0 -> ArtworkShape.CIRCLE
                    1 -> ArtworkShape.ARCHED_TOP
                    else -> ArtworkShape.BOX
                }

                ArtworkImage(
                    resourceId = imageResId,
                    // UPDATED CLICK HANDLER: Pass Artist object and Index
                    onClick = { onArtworkClick(artist, index) },
                    shapeType = shape
                )
            }
        }
    }
}

@Composable
// UPDATED SIGNATURE
fun MirroredArtistItem(artist: Artist, onArtworkClick: (Artist, Int) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.End
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = artist.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = Color.Black
                )
                Text(
                    text = artist.years,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.width(16.dp))
            Image(
                painter = painterResource(id = artist.avatarResId),
                contentDescription = artist.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(artist.artworkImageResIds.size) { index ->
                val artworkName = artist.artworkNames.getOrElse(index) { "Unknown Artwork" }
                val imageResId = artist.artworkImageResIds[index]

                val shape = when (index % 3) {
                    0 -> ArtworkShape.CIRCLE
                    1 -> ArtworkShape.ARCHED_TOP
                    else -> ArtworkShape.BOX
                }

                ArtworkImage(
                    resourceId = imageResId,
                    // UPDATED CLICK HANDLER: Pass Artist object and Index
                    onClick = { onArtworkClick(artist, index) },
                    shapeType = shape
                )
            }
        }
    }
}

// --- Artwork Image Composable (Remains the same) ---

@Composable
fun ArtworkImage(resourceId: Int, onClick: () -> Unit, shapeType: ArtworkShape) {
    val imageWidth = 120.dp
    val imageHeight = 160.dp
    val imageShape = when (shapeType) {
        ArtworkShape.CIRCLE -> RoundedCornerShape(percent = 50)
        ArtworkShape.ARCHED_TOP -> RoundedCornerShape(
            topStart = 0.dp,
            topEnd = 0.dp,
            bottomStart = 50.dp,
            bottomEnd = 50.dp
        )
        ArtworkShape.BOX -> RoundedCornerShape(8.dp)
    }

    Image(
        painter = painterResource(id = resourceId),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(width = imageWidth, height = imageHeight)
            .clip(imageShape)
            .clickable(onClick = onClick)
    )
}

// --- Header Section Composable (Remains the same) ---

@Composable
fun HeaderSection(title: String, searchQuery: String, onSearchQueryChange: (String) -> Unit) {
    Column(modifier = Modifier.padding(20.dp)) {
        Text(
            text = title.substringBeforeLast(' '),
            fontSize = 32.sp,
            fontWeight = FontWeight.Light,
            color = Color.Black
        )
        Text(
            text = title.substringAfterLast(' ', ""),
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = RenaissanceGold
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Type to search...", color = Color.Gray) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search icon", tint = Color.Gray) },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.scanning),
                        contentDescription = "Scan icon",
                        tint = Color.Gray,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(20.dp)

                    )
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RenaissanceGold,
                unfocusedBorderColor = Color.LightGray,
                cursorColor = RenaissanceGold,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )
    }
}

// --- Tab Section Composable (Remains the same) ---

@Composable
fun TabSection(tabs: List<String>, selectedTabIndex: Int, onTabSelected: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        tabs.forEachIndexed { index, title ->
            Column(
                modifier = Modifier
                    .padding(end = 40.dp)
                    .clickable { onTabSelected(index) },
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = title,
                    color = if (selectedTabIndex == index) Color.Black else Color.Gray,
                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                if (selectedTabIndex == index) {
                    Divider(
                        color = RenaissanceGold,
                        thickness = 3.dp,
                        modifier = Modifier.width(60.dp)
                    )
                }
            }
        }
    }
}

// --- NEW Scrollable Exhibit Page (Replaces ExhibitPage) ---

@Composable
fun ExhibitPageScrollable(
    exhibitList: List<ExhibitData>,
    initialArtworkIndex: Int,
    onBackClick: () -> Unit
) {
    // State to control the scrolling
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialArtworkIndex)

    // Derived state to get the index of the item closest to the center
    val centralItemIndex by remember {
        derivedStateOf {
            if (listState.layoutInfo.visibleItemsInfo.isEmpty()) {
                initialArtworkIndex
            } else {
                val center = listState.layoutInfo.viewportSize.width / 2
                listState.layoutInfo.visibleItemsInfo
                    .minByOrNull { (it.offset + it.size / 2 - center).absoluteValue }
                    ?.index ?: initialArtworkIndex
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // LazyRow allows horizontal scrolling between exhibit items
        LazyRow(
            modifier = Modifier.fillMaxSize().padding(bottom = 150.dp), // Pushed up from the bottom
            state = listState,
            // Padding to allow items at the ends to be centered. Also creates the peeking effect.
            contentPadding = PaddingValues(horizontal = 48.dp), // Slightly reduced padding
            horizontalArrangement = Arrangement.spacedBy(16.dp), // Slightly reduced spacing
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(exhibitList.size) { index ->
                val exhibitData = exhibitList[index]

                val itemInfo = listState.layoutInfo.visibleItemsInfo.find { it.index == index }
                val centeringOffset = if (itemInfo != null) {
                    val center = listState.layoutInfo.viewportSize.width / 2
                    (itemInfo.offset + itemInfo.size / 2 - center).toFloat()
                } else {
                    0f
                }

                // Adjusted scale for a more subtle effect
                val scale = 1f - 0.15f * (centeringOffset.absoluteValue / (listState.layoutInfo.viewportSize.width / 2f))

                // Adjusted rotation for a more subtle effect
                val rotation = -8f * (centeringOffset / (listState.layoutInfo.viewportSize.width / 2f))

                // Using a slightly larger width for the central item to be clearer
                Box(
                    modifier = Modifier
                        .fillParentMaxWidth(0.8f) // Increased from 0.75f to 0.8f
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            rotationY = rotation
                        }
                ) {
                    ArtworkDisplayCard(exhibitData = exhibitData)
                }
            }
        }
        
        // This Column will hold the fading quote at the bottom of the screen
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 60.dp) // Adjusted padding
        ) {
            // AnimatedContent provides a nice fade transition for the text
            AnimatedContent(
                targetState = centralItemIndex,
                transitionSpec = {
                    // Fade in new content and fade out old content
                    (fadeIn(animationSpec = tween(600)) togetherWith fadeOut(animationSpec = tween(600)))
                }, label = "quote-animation"
            ) { targetIndex ->
                if (targetIndex in exhibitList.indices) {
                    val exhibitData = exhibitList[targetIndex]
                    // Extracted Quote UI
                    QuoteSection(comment = exhibitData.artwork.comment)
                }
            }
        }


        // Close button (Top-left, for consistency)
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .padding(WindowInsets.systemBars.asPaddingValues())
                .padding(16.dp)
                .align(Alignment.TopStart)
                .background(Color.Black.copy(alpha = 0.5f), shape = CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Back to Gallery",
                tint = Color.White
            )
        }
    }
}

@Composable
fun QuoteSection(comment: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 30.dp)
            .padding(top = 20.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "“",
            fontSize = 100.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White.copy(alpha = 0.3f),
            modifier = Modifier
                .offset(x = (-10).dp, y = (-40).dp)
                .wrapContentSize(align = Alignment.TopStart)
        )

        Text(
            text = comment,
            color = Color.White,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Light,
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp)
                .padding(top = 16.dp)
        )
    }
}

// Extracted the visual card structure for reuse in LazyRow
@Composable
fun ArtworkDisplayCard(exhibitData: ExhibitData) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(500.dp) // Increased height for a larger appearance
            // Clip the box to maintain the arc shape from the original design
            .clip(RoundedCornerShape(topStart = ImageArcRadius, topEnd = ImageArcRadius))
    ) {
        Image(
            painter = painterResource(id = exhibitData.imageResId),
            contentDescription = exhibitData.artwork.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Info Bar
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(80.dp)
                .background(RenaissanceGold),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.padding(start = 20.dp)
            ) {
                Text(
                    text = exhibitData.artwork.title,
                    color = DarkBackground,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${exhibitData.artwork.years}, ${exhibitData.artwork.born_at}",
                    color = DarkBackground.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
            }
            // Arrow icon inside the gold bar (as seen in the video)
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(DarkBackground), // Black box overlay
                contentAlignment = Alignment.Center
            ) {
                // Forward arrow icon (as seen in the video for Litta Madonna/Lady Ermine)
                Icon(
                    painter = painterResource(id = R.drawable.chevron_right), // Assuming you have a standard forward arrow drawable
                    contentDescription = "Next artwork",
                    tint = RenaissanceGold,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}
