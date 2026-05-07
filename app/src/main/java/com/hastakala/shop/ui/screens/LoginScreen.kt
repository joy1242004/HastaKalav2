package com.hastakala.shop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hastakala.shop.ui.theme.*
import com.hastakala.shop.util.UserPrefs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onSuccess: () -> Unit) {
    val ctx = LocalContext.current
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().background(Cream).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(80.dp))
        Box(
            Modifier.size(96.dp).clip(CircleShape).background(TerracottaSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.Person, null, tint = Terracotta, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Hasta-Kala Shop", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Terracotta)
        Text("Welcome back, artisan.", color = InkMuted, fontSize = 13.sp)
        Spacer(Modifier.height(40.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it; error = null },
            label = { Text("Username") },
            leadingIcon = { Icon(Icons.Outlined.Person, null, tint = Terracotta) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = CreamSoft,
                focusedContainerColor = CreamSoft,
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = Terracotta,
            ),
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; error = null },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Outlined.Lock, null, tint = Terracotta) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = CreamSoft,
                focusedContainerColor = CreamSoft,
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = Terracotta,
            ),
        )

        if (error != null) {
            Spacer(Modifier.height(10.dp))
            Text(error!!, color = DangerRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(22.dp))
        Button(
            onClick = {
                if (UserPrefs.login(ctx, username, password)) onSuccess()
                else error = "Invalid credentials. Try admin / 1234"
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Terracotta, contentColor = Cream),
        ) { Text("Sign In", fontWeight = FontWeight.Bold) }

        Spacer(Modifier.height(16.dp))
        Text("Demo: admin / 1234", color = InkMuted, fontSize = 12.sp)
    }
}
