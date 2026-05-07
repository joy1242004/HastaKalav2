package com.hastakala.shop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hastakala.shop.data.entities.ColorVariant
import com.hastakala.shop.data.entities.Product
import com.hastakala.shop.ui.theme.*
import com.hastakala.shop.viewmodel.MainViewModel

@Composable
fun StockScreen(vm: MainViewModel) {
    val products by vm.products.collectAsStateWithLifecycle()
    val lowCnt by vm.lowStockCount.collectAsStateWithLifecycle()
    val total by vm.totalProducts.collectAsStateWithLifecycle()
    val allColors by vm.allColors.collectAsStateWithLifecycle()

    var editing by remember { mutableStateOf<ColorVariant?>(null) }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Spacer(Modifier.height(8.dp))
            Text("Stock Management", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text("Manage your handcrafted inventory and color-wise stock.",
                color = InkMuted, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }
        item {
            StockStat("Total Items", total.toString(), Icons.Outlined.AssignmentTurnedIn, TerracottaSoft, Terracotta, InkDark)
        }
        item {
            StockStat("Low Stock Alert", "$lowCnt Items", Icons.Outlined.Warning, DangerSoft, DangerRed, DangerRed)
        }
        item {
            StockStat("In Transit", "12 Units", Icons.Filled.TrendingUp, SuccessSoft, SuccessGreen, InkDark)
        }
        item { Spacer(Modifier.height(4.dp)) }
        items(products) { p ->
            val variants = allColors.filter { it.productId == p.id }
            ProductRow(p, variants, onEdit = { editing = it })
        }
        item { Spacer(Modifier.height(20.dp)) }
    }

    editing?.let { variant ->
        EditColorStockDialog(
            variant = variant,
            onDismiss = { editing = null },
            onSave = { newStock -> vm.updateColorStock(variant.id, newStock); editing = null },
        )
    }
}

@Composable
private fun StockStat(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
                      iconBg: Color, iconTint: Color, valueColor: Color) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Cream),
        border = BorderStroke(1.dp, Color(0xFFEDE5DA)),
        elevation = CardDefaults.cardElevation(0.dp)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(iconBg),
                contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = iconTint)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(label, color = InkMuted, fontSize = 13.sp)
                Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = valueColor)
            }
        }
    }
}

@Composable
private fun ProductRow(p: Product, variants: List<ColorVariant>, onEdit: (ColorVariant) -> Unit) {
    val isLow = p.stock <= p.lowStockThreshold
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Cream),
        border = BorderStroke(1.dp, Color(0xFFEDE5DA)),
        elevation = CardDefaults.cardElevation(0.dp)) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(64.dp).clip(RoundedCornerShape(10.dp))
                    .background(if (isLow) DangerSoft else CreamSoft),
                    contentAlignment = Alignment.Center) {
                    Text(p.category.first().toString(), fontSize = 28.sp, fontWeight = FontWeight.Bold,
                        color = if (isLow) DangerRed else Terracotta)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(p.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (isLow) {
                        Text("Low Stock: ${p.stock} left", color = DangerRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    } else {
                        Text("${p.stock} in stock", color = InkMuted, fontSize = 13.sp)
                    }
                    Text("Ref: ${p.ref}  •  Category: ${p.category}", color = InkMuted, fontSize = 11.sp)
                }
                if (isLow) {
                    Box(Modifier.clip(RoundedCornerShape(20.dp)).background(DangerSoft).padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text("RESTOCK SOON", color = DangerRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (variants.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("Color-wise stock", color = InkMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    variants.forEach { v ->
                        ColorStockRow(v, onEdit = { onEdit(v) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorStockRow(v: ColorVariant, onEdit: () -> Unit) {
    val swatch = runCatching { Color(android.graphics.Color.parseColor(v.colorHex)) }.getOrDefault(Terracotta)
    val low = v.stock <= 2
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(CreamSoft).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(16.dp).clip(CircleShape).background(swatch))
        Spacer(Modifier.width(10.dp))
        Text(v.colorName, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Text(
            "${v.stock} pcs",
            color = if (low) DangerRed else InkDark,
            fontWeight = FontWeight.Bold, fontSize = 13.sp,
        )
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(Cream).clickable { onEdit() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.Edit, null, tint = InkMuted, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun EditColorStockDialog(
    variant: ColorVariant,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    var text by remember(variant.id) { mutableStateOf(variant.stock.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onSave(text.toIntOrNull()?.coerceAtLeast(0) ?: 0) }) {
                Text("Save", color = Terracotta, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = InkMuted) } },
        title = { Text("Update ${variant.colorName} stock", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.filter { c -> c.isDigit() }.take(5) },
                label = { Text("Stock") },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        },
        containerColor = Cream,
    )
}
