package com.example.androidtvtest.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.example.androidtvtest.ui.component.PivotLazyRow

@Composable
fun MovieSection(
    title: String,
    sectionId: Int,
    onMovieClick: (Int) -> Unit,
    focusKey: String?,
    modifier: Modifier = Modifier,
    onInitialFocusGranted: () -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(horizontal = 32.dp),
            style = MaterialTheme.typography.titleLarge
        )

        PivotLazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .focusRestorer(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(
                horizontal = 32.dp,
                vertical = 16.dp
            )
        ) {
            items(
                count = 20,
                key = { index -> "$sectionId-$index" }
            ) { index ->

                val movieTitle = "Movie ${index + 1}"

                val itemKey = "$sectionId-$index"

                val requester = if (focusKey == itemKey) {
                    remember { FocusRequester() }
                } else {
                    null
                }

                val cardModifier = if (requester != null) {
                    Modifier.focusRequester(requester)
                } else {
                    Modifier
                }

                MovieCard(
                    modifier = cardModifier,
                    title = movieTitle,
                    onClick = {
                        onMovieClick(index)
                    }
                )

                if (requester != null) {
                    LaunchedEffect(requester) {
                        if (requester.requestFocus()) {
                            onInitialFocusGranted()
                        }
                    }
                }
            }
        }
    }
}