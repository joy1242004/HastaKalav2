package com.hastakala.shop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hastakala.shop.ui.theme.Cream
import com.hastakala.shop.ui.theme.Terracotta
import com.hastakala.shop.ui.theme.TerracottaSoft

@Composable
fun TopBar(onLogout: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().background(Cream).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(TerracottaSoft), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Person, null, tint = Terracotta, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text("Hasta-Kala Shop", fontWeight = FontWeight.ExtraBold, color = Terracotta, fontSize = 18.sp)
        Spacer(Modifier.weight(1f))
        Icon(Icons.Outlined.Notifications, null, tint = Terracotta)
        if (onLogout != null) {
            Spacer(Modifier.width(14.dp))
            Icon(
                Icons.Outlined.Logout, null, tint = Terracotta,
                modifier = Modifier.clickable { onLogout() }
            )
        }
    }
    HorizontalDivider(color = Color(0xFFEDE5DA))
}

@Composable
fun StatCard(
    label: String,
    value: String,
    sub: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = bg),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(label, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(8.dp))
            Text(value, color = fg, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(6.dp))
            Text(sub, color = fg.copy(alpha = 0.85f), fontSize = 12.sp)
        }
    }
}
