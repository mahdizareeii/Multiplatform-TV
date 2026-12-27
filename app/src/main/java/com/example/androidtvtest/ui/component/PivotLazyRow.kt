package com.example.androidtvtest.ui.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PivotLazyRow(
    modifier: Modifier = Modifier,
    parentFraction: Float = 0.5f,
    childFraction: Float = 0.5f,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: LazyListScope.() -> Unit
) {
    val bringIntoViewSpec = remember(
        parentFraction,
        childFraction
    ) {
        object : BringIntoViewSpec {

            override fun calculateScrollDistance(
                offset: Float,
                size: Float,
                containerSize: Float
            ): Float {

                val targetPosition =
                    (containerSize * parentFraction) -
                            (size * childFraction)

                val clampedPosition = if (size <= containerSize) {
                    targetPosition.coerceIn(
                        minimumValue = 0f,
                        maximumValue = containerSize - size
                    )
                } else {
                    targetPosition
                }

                return offset - clampedPosition
            }
        }
    }

    CompositionLocalProvider(
        LocalBringIntoViewSpec provides bringIntoViewSpec
    ) {
        LazyRow(
            modifier = modifier,
            contentPadding = contentPadding,
            horizontalArrangement = horizontalArrangement,
            content = content
        )
    }
}