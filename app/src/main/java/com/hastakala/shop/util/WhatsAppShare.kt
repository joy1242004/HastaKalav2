package com.hastakala.shop.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object WhatsAppShare {
    fun send(ctx: Context, phoneE164Digits: String, message: String) {
        // Strip non-digits; WhatsApp expects country code + number, no +
        val phone = phoneE164Digits.filter { it.isDigit() }
        val url = if (phone.isNotBlank())
            "https://wa.me/$phone?text=" + Uri.encode(message)
        else
            "https://wa.me/?text=" + Uri.encode(message)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            ctx.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(ctx, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
        }
    }

    fun buildBill(
        shopName: String,
        customerName: String,
        productName: String,
        color: String,
        quantity: Int,
        unitPrice: Double,
    ): String {
        val total = unitPrice * quantity
        val nf = { v: Double -> "₹${"%,.0f".format(v)}" }
        val cust = if (customerName.isBlank()) "Valued Customer" else customerName
        return buildString {
            appendLine("*$shopName — Bill Receipt*")
            appendLine()
            appendLine("Hello $cust, thank you for your purchase!")
            appendLine()
            appendLine("• Item: $productName")
            appendLine("• Color: $color")
            appendLine("• Qty: $quantity")
            appendLine("• Unit Price: ${nf(unitPrice)}")
            appendLine("---------------------------")
            appendLine("• *Total: ${nf(total)}*")
            appendLine()
            appendLine("We appreciate your support of handcrafted art. ✨")
        }
    }
}
