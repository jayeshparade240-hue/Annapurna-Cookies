package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.navigation.Screen
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa

data class NavItem(
    val title: String,
    val screen: Screen,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomNavItems = listOf(
    NavItem("Home", Screen.Home, Icons.Filled.Home, Icons.Outlined.Home, "bottom_nav_home"),
    NavItem("Explore", Screen.Categories, Icons.Filled.Explore, Icons.Outlined.Explore, "bottom_nav_categories"),
    NavItem("Cart", Screen.Cart, Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag, "bottom_nav_cart"),
    NavItem("Orders", Screen.Orders, Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong, "bottom_nav_orders"),
    NavItem("Profile", Screen.Profile, Icons.Filled.Person, Icons.Outlined.Person, "bottom_nav_profile")
)

@Composable
fun CarePointBottomBar(
    currentScreen: Screen,
    onTabSelected: (Screen) -> Unit,
    cartItemCount: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = Color.White.copy(alpha = 0.98f),
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, SoftBeige)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                bottomNavItems.forEach { item ->
                    val isSelected = currentScreen == item.screen
                    val interactionSource = remember { MutableInteractionSource() }
                    val pillColor by animateColorAsState(
                        targetValue = if (isSelected) DeepChocolate else Color.Transparent,
                        animationSpec = tween(220),
                        label = "nav_pill_color"
                    )
                    val iconAndLabelColor by animateColorAsState(
                        targetValue = if (isSelected) Cream else WarmCocoa,
                        animationSpec = tween(220),
                        label = "nav_content_color"
                    )
                    val itemScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.03f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "nav_scale"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .pressScale(interactionSource, targetScale = 0.94f)
                            .graphicsLayer {
                                scaleX = itemScale
                                scaleY = itemScale
                            }
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(22.dp))
                            .background(pillColor)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true),
                                onClick = { onTabSelected(item.screen) }
                            )
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag(item.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (item.screen == Screen.Cart && cartItemCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = Caramel,
                                        contentColor = Color.White
                                    ) {
                                        AnimatedContent(
                                            targetState = if (cartItemCount > 99) "99+" else cartItemCount.toString(),
                                            transitionSpec = {
                                                (scaleIn() + fadeIn()) togetherWith (scaleOut() + fadeOut())
                                            },
                                            label = "bottom_cart_badge"
                                        ) { countLabel ->
                                            Text(
                                                text = countLabel,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title,
                                    tint = iconAndLabelColor,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title,
                                tint = iconAndLabelColor,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = item.title,
                            fontSize = 10.5.sp,
                            color = iconAndLabelColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CarePointNavigationRail(
    currentScreen: Screen,
    onTabSelected: (Screen) -> Unit,
    cartItemCount: Int,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = Cream
        ) {
            bottomNavItems.forEach { item ->
                val isSelected = currentScreen == item.screen
                NavigationRailItem(
                    modifier = Modifier.testTag("rail_${item.testTag}"),
                    selected = isSelected,
                    onClick = { onTabSelected(item.screen) },
                    icon = {
                        if (item.screen == Screen.Cart && cartItemCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = Caramel,
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            text = if (cartItemCount > 99) "99+" else cartItemCount.toString(),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    },
                    label = {
                        Text(
                            text = item.title,
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = DeepChocolate,
                        selectedTextColor = DeepChocolate,
                        indicatorColor = ButterYellow,
                        unselectedIconColor = WarmCocoa,
                        unselectedTextColor = WarmCocoa
                    )
                )
            }
        }
        VerticalDivider(
            thickness = 0.8.dp,
            color = SoftBeige
        )
    }
}
