package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AnnapurnaBrandMark
import com.example.ui.components.pressScale
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private val SplashBackgroundBrush = Brush.verticalGradient(
    listOf(
        Color(0xFFFAF0E1),
        Cream,
        Cream
    )
)

@Composable
fun SplashScreen(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(0.86f) }
    val alpha = remember { Animatable(0f) }
    val ctaInteraction = remember { MutableInteractionSource() }

    LaunchedEffect(Unit) {
        coroutineScope {
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
                )
            }
            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 520)
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SplashBackgroundBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .scale(scale.value)
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .border(1.5.dp, SoftBeige, RoundedCornerShape(32.dp)),
                contentAlignment = Alignment.BottomCenter
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_annapurna_hero_1796830990778),
                    contentDescription = "Freshly baked Annapurna artisan cookies",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .padding(bottom = 14.dp)
                        .clip(CircleShape)
                        .background(Cream)
                        .border(2.dp, ButterYellow, CircleShape)
                        .padding(6.dp)
                ) {
                    AnnapurnaBrandMark(size = 54.dp, cornerRadius = 27.dp)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "ARTISAN COOKIE ATELIER",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = Caramel,
                letterSpacing = 2.4.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Annapurna Cookies",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = DeepChocolate,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Little moments baked with pure cultured butter, Belgian couverture chocolate, and roasted nuts.",
                style = MaterialTheme.typography.bodyMedium,
                color = WarmCocoa,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .alpha(alpha.value)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9999.dp))
                        .background(Color.White)
                        .border(1.dp, SoftBeige, RoundedCornerShape(9999.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Cookie,
                        contentDescription = null,
                        tint = Caramel,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Small-Batch Fresh",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepChocolate
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9999.dp))
                        .background(Color.White)
                        .border(1.dp, SoftBeige, RoundedCornerShape(9999.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.BakeryDining,
                        contentDescription = null,
                        tint = DeepChocolate,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Pure Cultured Butter",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepChocolate
                    )
                }
            }
        }

        Button(
            onClick = onContinue,
            interactionSource = ctaInteraction,
            modifier = Modifier
                .pressScale(ctaInteraction, targetScale = 0.97f)
                .fillMaxWidth()
                .height(56.dp)
                .testTag("splash_continue_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = DeepChocolate,
                contentColor = Cream
            ),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(
                text = "Explore Cookies",
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
