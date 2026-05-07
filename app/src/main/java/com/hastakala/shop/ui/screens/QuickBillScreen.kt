package com.hastakala.shop.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hastakala.shop.data.entities.ColorVariant
import com.hastakala.shop.data.entities.Sale
import com.hastakala.shop.ui.theme.*
import com.hastakala.shop.util.UserPrefs
import com.hastakala.shop.util.WhatsAppShare
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickBillScreen(vm: com.hastakala.shop.viewmodel.MainViewModel) {
    val ctx = LocalContext.current
    val products by vm.products.collectAsStateWithLifecycle()
    val recent by vm.recentSales.collectAsStateWithLifecycle()
    var selectedProductId by remember { mutableStateOf<String?>(null) }
    var menuOpen by remember { mutableStateOf(false) }
    var selectedColor by remember { mutableStateOf("Terracotta") }
    var price by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var savedFlash by remember { mutableStateOf(false) }

    val selected = products.find { it.id == selectedProductId } ?: products.firstOrNull()
    LaunchedEffect(selected) {
        if (selected != null && price.isBlank()) price = selected.standardPrice.toInt().toString()
    }

    val productColors by (selected?.let { vm.colorsForProduct(it.id) }
        ?: kotlinx.coroutines.flow.flowOf(emptyList<ColorVariant>()))
        .collectAsStateWithLifecycle(initialValue = emptyList())

    LaunchedEffect(productColors) {
        if (productColors.isNotEmpty() && productColors.none { it.colorName == selectedColor }) {
            selectedColor = productColors.first().colorName
        }
    }
    val selectedVariant = productColors.find { it.colorName == selectedColor }
    val availableForColor = selectedVariant?.stock ?: 0

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(8.dp))
        Text("Quick Bill Entry", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text("Fast tracking for your latest masterpiece sale.", color = InkMuted, fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))

        Text("Select Product", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))
        ExposedDropdownMenuBox(expanded = menuOpen, onExpandedChange = { menuOpen = !menuOpen }) {
            OutlinedTextField(
                value = selected?.name ?: "Select",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { Icon(Icons.Outlined.KeyboardArrowDown, null) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = CreamSoft,
                    focusedContainerColor = CreamSoft,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = Terracotta,
                ),
            )
            ExposedDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                products.forEach { p ->
                    DropdownMenuItem(text = { Text(p.name) }, onClick = {
                        selectedProductId = p.id
                        price = p.standardPrice.toInt().toString()
                        menuOpen = false
                    })
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Select Color", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))
        val fallback = listOf(
            ColorVariant(productId = "", colorName = "Terracotta", colorHex = "#B8552E", stock = 0),
            ColorVariant(productId = "", colorName = "Indigo", colorHex = "#4A6B8A", stock = 0),
            ColorVariant(productId = "", colorName = "Sage", colorHex = "#6B8A5A", stock = 0),
            ColorVariant(productId = "", colorName = "Mustard", colorHex = "#D4A845", stock = 0),
        )
        val list = if (productColors.isNotEmpty()) productColors else fallback
        FlowRowSimple(items = list) { v ->
            ColorChip(v, selected = selectedColor == v.colorName) { selectedColor = v.colorName }
        }
        Text(
            "Available stock for $selectedColor: $availableForColor",
            color = if (availableForColor <= 0) DangerRed else InkMuted,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 6.dp),
            fontWeight = FontWeight.Medium,
        )

        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(2f)) {
                Text("Sale Price", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamSoft),
                    elevation = CardDefaults.cardElevation(0.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("₹", fontSize = 16.sp, color = InkMuted)
                        Spacer(Modifier.width(12.dp))
                        BasicTextFieldStyled(price, { price = it.filter { ch -> ch.isDigit() } })
                    }
                }
            }
            Column(Modifier.weight(1f)) {
                Text("Qty", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamSoft),
                    elevation = CardDefaults.cardElevation(0.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        BasicTextFieldStyled(qty, { qty = it.filter { ch -> ch.isDigit() }.take(3) })
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Customer (optional)", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = customerName, onValueChange = { customerName = it },
            placeholder = { Text("Customer name") },
            leadingIcon = { Icon(Icons.Outlined.Person, null, tint = Terracotta) },
            singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = CreamSoft, focusedContainerColor = CreamSoft,
                unfocusedBorderColor = Color.Transparent, focusedBorderColor = Terracotta,
            ),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = customerPhone,
            onValueChange = { customerPhone = it.filter { c -> c.isDigit() || c == '+' }.take(15) },
            placeholder = { Text("Phone (with country code, e.g. 91XXXXXXXXXX)") },
            leadingIcon = { Icon(Icons.Outlined.Phone, null, tint = Terracotta) },
            singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = CreamSoft, focusedContainerColor = CreamSoft,
                unfocusedBorderColor = Color.Transparent, focusedBorderColor = Terracotta,
            ),
        )

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                val p = selected ?: return@Button
                val amt = price.toDoubleOrNull() ?: return@Button
                val q = qty.toIntOrNull()?.coerceAtLeast(1) ?: 1
                vm.addSale(Sale(
                    productId = p.id, productName = p.name, color = selectedColor,
                    price = amt, timestamp = System.currentTimeMillis(),
                    quantity = q, customerName = customerName, customerPhone = customerPhone,
                ))
                savedFlash = true
            },
            enabled = (selected != null) && availableForColor >= (qty.toIntOrNull() ?: 1),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Terracotta, contentColor = Cream),
        ) {
            Icon(Icons.Outlined.Save, null); Spacer(Modifier.width(8.dp))
            Text("Save Sale", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = {
                val p = selected ?: return@OutlinedButton
                val amt = price.toDoubleOrNull() ?: return@OutlinedButton
                val q = qty.toIntOrNull()?.coerceAtLeast(1) ?: 1
                // Save the sale, then share bill on WhatsApp
                vm.addSale(Sale(
                    productId = p.id, productName = p.name, color = selectedColor,
                    price = amt, timestamp = System.currentTimeMillis(),
                    quantity = q, customerName = customerName, customerPhone = customerPhone,
                ))
                val bill = WhatsAppShare.buildBill(
                    shopName = "Hasta-Kala Shop",
                    customerName = customerName,
                    productName = p.name,
                    color = selectedColor,
                    quantity = q,
                    unitPrice = amt,
                )
                WhatsAppShare.send(ctx, customerPhone, bill)
                savedFlash = true
            },
            enabled = selected != null,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, SuccessGreen),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = SuccessGreen),
        ) {
            Icon(Icons.Outlined.Share, null); Spacer(Modifier.width(8.dp))
            Text("Save & Share Bill on WhatsApp", fontWeight = FontWeight.Bold)
        }

        AnimatedVisibility(savedFlash, enter = fadeIn(), exit = fadeOut()) {
            LaunchedEffect(Unit) { delay(1500); savedFlash = false }
            Box(Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(10.dp))
                .background(SuccessSoft).padding(12.dp)) {
                Text("✓ Sale saved successfully!", color = SuccessGreen, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(28.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Recent Sales", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.weight(1f))
            Text("View History", color = Terracotta, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Spacer(Modifier.height(10.dp))
        recent.take(5).forEach { s ->
            RecentSaleRow(s.productName, s.color, "₹${"%,.0f".format(s.price * s.quantity)}")
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun ColorChip(v: ColorVariant, selected: Boolean, onClick: () -> Unit) {
    val color = runCatching { Color(android.graphics.Color.parseColor(v.colorHex)) }.getOrDefault(Terracotta)
    val border = if (selected) BorderStroke(2.dp, color) else BorderStroke(1.dp, Color(0xFFEDE5DA))
    val out = if (v.stock <= 0) 0.45f else 1f
    Row(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .border(border, RoundedCornerShape(20.dp))
            .background(CreamSoft)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(14.dp).clip(CircleShape).background(color.copy(alpha = out)))
        Spacer(Modifier.width(8.dp))
        Text(v.colorName, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = InkDark.copy(alpha = out))
        Spacer(Modifier.width(6.dp))
        Text("(${v.stock})", fontSize = 11.sp, color = if (v.stock <= 0) DangerRed else InkMuted)
    }
}

@Composable
private fun RecentSaleRow(name: String, color: String, amount: String) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CreamSoft),
        elevation = CardDefaults.cardElevation(0.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold)
                Text(color, color = InkMuted, fontSize = 12.sp)
            }
            Text(amount, fontWeight = FontWeight.ExtraBold, color = Terracotta)
        }
    }
}

@Composable
fun BasicTextFieldStyled(value: String, onChange: (String) -> Unit) {
    BasicTextField(
        value = value,
        onValueChange = onChange,
        textStyle = TextStyle(color = InkDark, fontSize = 22.sp, fontWeight = FontWeight.Bold),
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> FlowRowSimple(items: List<T>, content: @Composable (T) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { content(it) }
    }
}
