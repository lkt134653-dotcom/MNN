package com.example.liquidglass.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

private val demoPalette = listOf(
    0xFF3B6BFF to 0xFF21C4FF,
    0xFFFF5E7E to 0xFFFFB86B,
    0xFF7A5CFF to 0xFF3BD1A8,
    0xFFFF7ACB to 0xFF8B6BFF,
    0xFF22C55E to 0xFF14B8A6
)

@Composable
fun LiquidBottomTabsDemo() {
    // The page backdrop: everything behind the bar is captured here.
    // The solid fill matters — without it the transparent parts of the glass
    // would sample "nothing" and come out black.
    val pageBackdrop = rememberLayerBackdrop(
        onDraw = {
            drawRect(Color(0xFF0B1020))
            drawContent()
        }
    )

    var selectedIndex by remember { mutableIntStateOf(0) }
    val tabs = remember {
        listOf(
            LiquidTab("首页", Icons.Rounded.Home),
            LiquidTab("发现", Icons.Rounded.Search),
            LiquidTab("消息", Icons.Rounded.Email),
            LiquidTab("我的", Icons.Rounded.Person)
        )
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1020))
    ) {
        LazyColumn(
            Modifier
                .fillMaxSize()
                .layerBackdrop(pageBackdrop)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 28.dp, bottom = 132.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(12) { index ->
                val (start, end) = demoPalette[index % demoPalette.size]
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(start), Color(end)),
                                start = Offset.Zero,
                                end = Offset.Infinite
                            )
                        )
                        .padding(18.dp)
                ) {
                    Text(
                        text = "卡片 ${index + 1}",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        LiquidBottomTabs(
            selectedIndex = selectedIndex,
            onTabSelected = { selectedIndex = it },
            tabs = tabs,
            backdrop = pageBackdrop,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

@Preview(name = "Liquid bottom tabs", showBackground = true, heightDp = 800)
@Composable
private fun LiquidBottomTabsDemoPreview() {
    MaterialTheme {
        Surface(color = Color(0xFF0B1020)) {
            LiquidBottomTabsDemo()
        }
    }
}
