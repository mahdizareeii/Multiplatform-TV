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
import androidx.compose.ui.focus.focusProperties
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
    val rows = remember {
        listOf(
            listOf("A", "B", "C"),
            listOf("D", "E", "F"),
            listOf("G", "H", "I")
        )
    }

    val focusRequesters = remember {
        rows.flatten().associateWith {
            FocusRequester()
        }
    }

    var focusedItem by remember {
        mutableStateOf<String?>(null)
    }

    var selectedItem by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {
        focusRequesters.getValue("A").requestFocus()
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            space = 24.dp,
            alignment = Alignment.CenterVertically
        )
    ) {
        Text(
            text = "Custom Focus Navigation",
            style = MaterialTheme.typography.headlineMedium
        )

        rows.forEach { row ->

            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {

                row.forEach { item ->

                    Button(
                        modifier = Modifier
                            .focusRequester(
                                focusRequesters.getValue(item)
                            )
                            .focusProperties {

                                if (item == "B") {
                                    down = focusRequesters.getValue("I")
                                }

                                if (item == "C") {
                                    right = focusRequesters.getValue("A")
                                }

                                if (item == "E") {
                                    left = FocusRequester.Cancel
                                }
                            }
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
                        Text(text = item)
                    }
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