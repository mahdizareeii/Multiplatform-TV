package com.example.androidtvtest.ui.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import androidx.tv.material3.Button
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text

@Composable
fun FocusScreen(
    modifier: Modifier = Modifier
) {
    val items = listOf("Play", "Details", "Buy")

    val firstFocusRequester = remember { FocusRequester() }

    var focusedItem by remember { mutableStateOf<String?>(null) }

    var selectedItem by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { firstFocusRequester.requestFocus() }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            space = 32.dp,
            alignment = Alignment.CenterVertically
        )
    ) {
        Text(
            text = "Focus Playground",
            style = MaterialTheme.typography.headlineMedium
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            items.fastForEachIndexed { index, item ->
                val focusModifier = if (index == 0) {
                    Modifier.focusRequester(firstFocusRequester)
                } else {
                    Modifier
                }

                Button(
                    modifier = focusModifier
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                focusedItem = item
                            } else if (focusedItem == item) {
                                focusedItem = null
                            }
                        },
                    onClick = {
                        selectedItem = item
                    }
                ) {
                    Text(
                        text = item
                    )
                }
            }
        }

        Text(
            text = "Focused: ${focusedItem ?: "None"}",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "Selected: ${selectedItem ?: "None"}",
            style = MaterialTheme.typography.titleLarge
        )
    }
}