package com.spotifast.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.dp
import com.spotifast.data.Album
import org.junit.Rule
import org.junit.Test

class AlbumCardImageFallbackTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // Verifica que AlbumCard no falla cuando imageUrl es null y imageResource es 0
    // (caso que antes llamaba painterResource(0) y provocaba Resources.NotFoundException)
    @Test
    fun albumCard_withNullImageUrlAndZeroResource_doesNotCrash() {
        composeTestRule.setContent {
            AlbumCard(
                album = Album(
                    id = 999,
                    title = "Test Album",
                    artist = "Test Artist",
                    imageResource = 0,
                    imageUrl = null
                ),
                modifier = androidx.compose.ui.Modifier.width(160.dp)
            )
        }

        // Si llegamos aquí sin excepción, el fallback ColorPainter funcionó
        composeTestRule.onNodeWithText("Test Album").assertExists()
        composeTestRule.onNodeWithText("Test Artist").assertExists()
    }

    // Verifica que AlbumCard renderiza correctamente cuando imageUrl no es null
    @Test
    fun albumCard_withNonEmptyImageUrl_rendersTitleAndArtist() {
        composeTestRule.setContent {
            AlbumCard(
                album = Album(
                    id = 1000,
                    title = "URL Album",
                    artist = "URL Artist",
                    imageResource = 0,
                    imageUrl = "https://example.com/album.jpg"
                ),
                modifier = androidx.compose.ui.Modifier.width(160.dp)
            )
        }

        composeTestRule.onNodeWithText("URL Album").assertExists()
        composeTestRule.onNodeWithText("URL Artist").assertExists()
    }
}
