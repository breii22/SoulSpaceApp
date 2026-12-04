package com.example.soulspaceapp.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

data class SoulNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun BAR(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val barContainerColor = Color(0xFF4A3B45)   // Deep plum-charcoal
    val activeCircleColor = Color(0xFFFFEEF2)   // Soft blush highlight circle
    val activeIconColor = Color(0xFFD87093)     // SoulSpace primaryPink
    val inactiveIconColor = Color(0xFFFFF5F7).copy(alpha = 0.75f)

    val items = listOf(
        SoulNavItem(
            route = "dashboard",
            label = "Dashboard",
            selectedIcon = Icons.Rounded.Home,
            unselectedIcon = Icons.Outlined.Home
        ),
        SoulNavItem(
            route = "mood",
            label = "Mood",
            selectedIcon = Icons.Rounded.SentimentSatisfiedAlt,
            unselectedIcon = Icons.Outlined.SentimentSatisfied
        ),
        SoulNavItem(
            route = "rant",
            label = "Rant",
            selectedIcon = Icons.Rounded.ChatBubble,
            unselectedIcon = Icons.Outlined.ChatBubbleOutline
        ),
        SoulNavItem(
            route = "pet",
            label = "Pet",
            selectedIcon = Icons.Rounded.Favorite,
            unselectedIcon = Icons.Outlined.FavoriteBorder
        ),
        SoulNavItem(
            route = "profile",
            label = "Profile",
            selectedIcon = Icons.Rounded.Person,
            unselectedIcon = Icons.Outlined.PersonOutline
        )
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            shape = CircleShape,
            color = barContainerColor,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = currentRoute == item.route

                    val circleBg by animateColorAsState(
                        targetValue = if (isSelected) activeCircleColor else Color.Transparent,
                        label = "navCircleBg"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) activeIconColor else inactiveIconColor,
                        label = "navIconTint"
                    )

                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(circleBg)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo("dashboard") {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = iconTint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}