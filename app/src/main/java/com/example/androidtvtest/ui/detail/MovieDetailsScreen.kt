package com.example.androidtvtest.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.tv.material3.Button
import androidx.tv.material3.Text

@Composable
fun MovieDetails(
    row: Int,
    movie: Int,
    onBack: () -> Unit
){
    val backFocusRequester = remember {
        FocusRequester()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            space = 24.dp,
            alignment = Alignment.CenterVertically
        )
    ) {
        Text(
            text = "Section ${row + 1} · Movie ${movie + 1}"
        )

        Button(
            modifier = Modifier.focusRequester(
                backFocusRequester
            ),
            onClick = onBack
        ){
            Text("Back")
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        backFocusRequester.requestFocus()
    }
}