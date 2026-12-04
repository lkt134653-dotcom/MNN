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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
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
            LiquidTab("首页", DemoIcons.Home),
            LiquidTab("发现", DemoIcons.Search),
            LiquidTab("消息", DemoIcons.Email),
            LiquidTab("我的", DemoIcons.Person)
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

/** Four hand-built glyphs so the demo needs no icons dependency. */
private object DemoIcons {

    private fun vector(pathData: String): ImageVector =
        ImageVector.Builder(
            name = "demo",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            addPath(
                pathData = addPathNodes(pathData),
                fill = SolidColor(Color.Black)
            )
        }.build()

    val Home: ImageVector = vector("M3,10 L12,3 L21,10 L21,20 L14,20 L14,14 L10,14 L10,20 L3,20 Z")

    val Search: ImageVector = vector(
        "M11,4 A7,7 0 1,1 10.999,18 A7,7 0 1,1 11,4 Z " +
            "M16.2,16.2 L20.5,20.5 L22,19 L17.7,14.7 Z"
    )

    val Email: ImageVector = vector(
        "M2,6 L2,18 L22,18 L22,6 Z M4,7.6 L12,13.2 L20,7.6 Z"
    )

    val Person: ImageVector = vector(
        "M12,4 A4,4 0 1,1 11.999,12 A4,4 0 1,1 12,4 Z " +
            "M4,20 C4,16.2 7.6,13.6 12,13.6 C16.4,13.6 20,16.2 20,20 Z"
    )
}
