package com.example.androidtvtest

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.tv.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import com.example.androidtvtest.ui.focus.FocusScreen
import com.example.androidtvtest.ui.home.HomeScreen
import com.example.androidtvtest.ui.theme.AndroidTvTestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val focusRequester = remember { FocusRequester() }
            val selected = remember { mutableStateOf<String>("-1") }
            AndroidTvTestTheme {
                Column {
                    LazyColumn(
                        // modifier = Modifier.focusRestorer()
                    ) {
                        itemsIndexed(listOf("1", "2", "3")) { index, item ->
                            Button(
                                modifier = Modifier.focusProperties {
                                    canFocus = index != 0
                                },
                                onClick = {
                                    focusRequester.requestFocus()
                                    selected.value = item
                                }
                            ) {
                                if (selected.value == item)
                                    Box(
                                        modifier = Modifier.size(50.dp)
                                            .background(MaterialTheme.colorScheme.error)
                                    ) {}
                                Text(text = item)
                            }
                        }
                    }

                    LazyColumn() {
                        itemsIndexed(listOf("4", "5", "6")) { index, item ->
                            Button(
                                onClick = {
                                    focusRequester.requestFocus()
                                    selected.value = item
                                }
                            ) {
                                if (selected.value == item)
                                    Box(
                                        modifier = Modifier.size(50.dp)
                                            .background(MaterialTheme.colorScheme.error)
                                    ) {}
                                Text(text = item)

                               // if (index == 2) focusRequester.requestFocus()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AndroidTvTestTheme {
        Greeting("Android")
    }
}