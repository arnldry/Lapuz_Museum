package ph.edu.comteq.lapuzarnoldlab3

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ph.edu.comteq.lapuzarnoldlab3.ui.theme.LapuzArnoldLab3Theme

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

fun loadArtworksFromJson(context: Context): List<Artwork> {
    return try {
        val fileName = "artworks.json"
        val inputStream = context.assets.open(fileName)
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        val gson = com.google.gson.Gson()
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
                comment = "Failed to load artworks.json. Check 1) JSON file syntax and 2) GSON dependency. Default data is shown for one item."
            )
        )
    }
}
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

val RenaissanceGold = Color(0xFFC7A747)
val BackgroundColor = Color(0xFFEDEADF)
val DarkBackground = Color(0xFF262626)
val ImageArcRadius = 80.dp


@Composable
fun Gallery() {
    val context = LocalContext.current
    val allArtworks = remember { loadArtworksFromJson(context) }
    var selectedArtworkData by remember { mutableStateOf<Pair<String, Int>?>(null) }

    val exhibitData = remember(selectedArtworkData) {
        val (name, imageId) = selectedArtworkData ?: Pair("Lady Ermine", R.drawable.lady_ermine)
        val nameToMatch = name.trim().lowercase()
        val artworkDetails = allArtworks.firstOrNull { it.title.trim().lowercase() == nameToMatch }
        val isErrorState = allArtworks.size == 1 && allArtworks.first().title.contains("Error")

        val finalArtwork = if (isErrorState) {
            allArtworks.first()
        } else {
            artworkDetails
                ?: allArtworks.firstOrNull { it.title.trim().lowercase() == "lady ermine" }
                ?: Artwork(
                    title = name,
                    years = "Data Missing",
                    born_at = "Unknown",
                    comment = "Could not find specific data for '$name' in JSON."
                )
        }
        ExhibitData(
            artwork = finalArtwork,
            imageResId = imageId
        )
    }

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

        if (selectedArtworkData != null) {
            ExhibitPage(
                exhibitData = exhibitData,
                onBackClick = { selectedArtworkData = null }
            )
        } else {
            ArtistPageContent(
                artists = MockData.artists,
                onArtworkClick = { name, resId -> selectedArtworkData = Pair(name, resId) }
            )
        }
    }
}



@Composable
fun ArtistPageContent(artists: List<Artist>, onArtworkClick: (String, Int) -> Unit) {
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
            title = "Explore the art of\nRenaissance",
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
                    if (index % 2 == 0) {
                        ArtistItem(artist = artist, onArtworkClick = onArtworkClick)
                    } else {
                        MirroredArtistItem(artist = artist, onArtworkClick = onArtworkClick)
                    }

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

@Composable
fun ArtistItem(artist: Artist, onArtworkClick: (String, Int) -> Unit) {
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
                    onClick = { onArtworkClick(artworkName, imageResId) },
                    shapeType = shape
                )
            }
        }
    }
}

@Composable
fun MirroredArtistItem(artist: Artist, onArtworkClick: (String, Int) -> Unit) {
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
                    onClick = { onArtworkClick(artworkName, imageResId) },
                    shapeType = shape
                )
            }
        }
    }
}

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

@Composable
fun HeaderSection(title: String, searchQuery: String, onSearchQueryChange: (String) -> Unit) {
    Column(modifier = Modifier.padding(20.dp)) {
        Text(
            text = title.substringBefore('\n'),
            fontSize = 32.sp,
            fontWeight = FontWeight.Light,
            color = Color.Black
        )
        Text(
            text = title.substringAfter('\n'),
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

@Composable
fun ExhibitPage(exhibitData: ExhibitData, onBackClick: () -> Unit) {
    val artwork = exhibitData.artwork
    val imageResId = exhibitData.imageResId

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(WindowInsets.systemBars.asPaddingValues())
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(450.dp)
            ) {
                Image(
                    painter = painterResource(id = imageResId),
                    contentDescription = artwork.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = ImageArcRadius, topEnd = ImageArcRadius))
                )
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
                            text = artwork.title,
                            color = DarkBackground,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${artwork.years}, ${artwork.born_at}",
                            color = DarkBackground.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(DarkBackground)
                            .clickable(onClick = onBackClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowForward,
                            contentDescription = "Go back to list",
                            tint = RenaissanceGold,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 40.dp, bottom = 40.dp),
                verticalAlignment = Alignment.Top
            ) {

                Text(
                    text = "“",
                    fontSize = 100.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier
                        .offset(x = (-10).dp, y = (-30).dp)
                        .wrapContentSize(align = Alignment.TopStart)
                )

                Text(
                    text = artwork.comment,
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
    }
}