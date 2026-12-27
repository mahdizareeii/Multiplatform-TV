package com.example.androidtvtest.ui.home

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

@Composable
fun HomeScreen(
    onOpenMovie: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val sections = remember {
        listOf(
            "Popular Movies",
            "Recently Added",
            "Action Movies",
            "Comedy Movies",
            "Drama Movies",
            "Documentaries",
            "Science Fiction",
            "Animations"
        )
    }

    var savedKey by rememberSaveable {
        mutableStateOf<String?>("0-0")
    }

    var activeKey by remember {
        mutableStateOf<String?>(null)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        activeKey = savedKey
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 32.dp)
    ) {
        itemsIndexed(
            items = sections,
            key = { _, title -> title }
        ) { index, title ->

            MovieSection(
                title = title,
                sectionId = index,
                focusKey = activeKey,
                onMovieClick = { movieIndex ->

                    savedKey = "$index-$movieIndex"

                    onOpenMovie(index, movieIndex)
                },

                onInitialFocusGranted = {
                    activeKey = null
                    savedKey = null
                }
            )
        }
    }
}