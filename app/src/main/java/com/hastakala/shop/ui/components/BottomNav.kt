package com.hastakala.shop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hastakala.shop.ui.navigation.Routes
import com.hastakala.shop.ui.theme.Cream
import com.hastakala.shop.ui.theme.InkMuted
import com.hastakala.shop.ui.theme.Terracotta
import com.hastakala.shop.ui.theme.TerracottaSoft

private data class NavItem(val route: String, val label: String, val icon: ImageVector)

@Composable
fun BottomNav(current: String, onSelect: (String) -> Unit) {
    val items = listOf(
        NavItem(Routes.DASHBOARD, "Home", Icons.Outlined.Home),
        NavItem(Routes.ADD_SALE, "Add Sale", Icons.Outlined.AddCircle),
        NavItem(Routes.HISTORY, "History", Icons.Outlined.History),
        NavItem(Routes.ANALYTICS, "Analytics", Icons.Outlined.QueryStats),
        NavItem(Routes.STOCK, "Stock", Icons.Outlined.Inventory2),
    )
    Surface(color = Cream, shadowElevation = 8.dp) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            items.forEach { item ->
                val selected = current == item.route
                Column(
                    Modifier.clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(item.route) }
                        .background(if (selected) TerracottaSoft else Color.Transparent)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(item.icon, null, tint = if (selected) Terracotta else InkMuted)
                    Spacer(Modifier.height(2.dp))
                    Text(item.label, fontSize = 11.sp,
                        color = if (selected) Terracotta else InkMuted,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}
