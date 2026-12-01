package com.digital.khata.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digital.khata.data.Store
import com.digital.khata.data.Txn

@Composable
fun DashboardScreen(padding: PaddingValues) {
    val txns by Store.txns.collectAsState()
    val customers by Store.customers.collectAsState()
    val profile by Store.profile.collectAsState()
    var txnDialog by remember { mutableStateOf<String?>(null) } // "udhaar" | "jama"

    Column(Modifier.fillMaxSize().padding(padding)) {
        LazyColumn(contentPadding = PaddingValues(20.dp, 12.dp, 20.dp, 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text(
                    profile?.shopName?.ifBlank { "Digital Khata" } ?: "Digital Khata",
                    fontSize = 24.sp, fontWeight = FontWeight.Bold
                )
                Text(Store.today(), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(Lang.t("aaj_udhaar"), Store.fmt(Store.dayUdhaar()), MaterialTheme.colorScheme.errorContainer, Modifier.weight(1f))
                    StatCard(Lang.t("aaj_jama"), Store.fmt(Store.dayJama()), MaterialTheme.colorScheme.primaryContainer, Modifier.weight(1f))
                }
            }
            item {
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer).padding(18.dp)
                ) {
                    Column {
                        Text(Lang.t("total_outstanding"), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(
                            Store.fmt(Store.totalOutstanding()),
                            fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { txnDialog = "udhaar" }, modifier = Modifier.weight(1f).height(54.dp)) {
                        Text("＋ " + Lang.t("udhaar"), fontSize = 16.sp)
                    }
                    OutlinedButton(onClick = { txnDialog = "jama" }, modifier = Modifier.weight(1f).height(54.dp)) {
                        Text("＋ " + Lang.t("jama"), fontSize = 16.sp)
                    }
                }
            }
            item {
                Spacer(Modifier.height(4.dp))
                Text(Lang.t("recent"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            val recent = txns.sortedWith(compareByDescending<Txn> { it.date }.thenByDescending { it.createdAt }).take(8)
            if (recent.isEmpty()) {
                item { Text(Lang.t("no_txns"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
                items(recent, key = { it.id }) { t ->
                    val c = Store.customer(t.customerId)
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp, 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(c?.name ?: "?", fontWeight = FontWeight.SemiBold)
                                Text(t.date + (if (t.note.isNotBlank()) " · " + t.note else ""), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                (if (t.type == "udhaar") "+ " else "− ") + Store.fmt(t.amount),
                                fontWeight = FontWeight.Bold, fontSize = 15.sp,
                                color = if (t.type == "udhaar") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    txnDialog?.let { type -> TxnDialog(type, preselect = null, onDismiss = { txnDialog = null }) }
}

@Composable
fun StatCard(label: String, value: String, bg: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(16.dp)).background(bg).padding(16.dp)) {
        Column {
            Text(label, fontSize = 12.5.sp)
            Text(value, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** Shared dialog: choose customer + amount + note + date. */
@Composable
fun TxnDialog(type: String, preselect: String?, onDismiss: () -> Unit) {
    val customers by Store.customers.collectAsState()
    var customerId by remember { mutableStateOf(preselect ?: "") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }
    var pickerOpen by remember { mutableStateOf(false) }
    var addNewOpen by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (type == "udhaar") "＋ " + Lang.t("udhaar") else "＋ " + Lang.t("jama")) },
        text = {
            Column {
                if (preselect == null) {
                    OutlinedTextField(
                        value = customers.firstOrNull { it.id == customerId }?.name ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(Lang.t("choose_customer")) },
                        modifier = Modifier.fillMaxWidth().clickable { pickerOpen = true }
                    )
                    Spacer(Modifier.height(8.dp))
                }
                OutlinedTextField(amount, { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(Lang.t("amount")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(note, { note = it }, label = { Text(Lang.t("note")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (err.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(err, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amt = amount.toDoubleOrNull()
                when {
                    preselect == null && customerId.isBlank() -> err = Lang.t("choose_customer")
                    amt == null || amt <= 0 -> err = Lang.t("amount_required")
                    else -> {
                        Store.addTxn(
                            Txn(Store.newId(), customerId, type, amt, Store.today(), note.trim(), System.currentTimeMillis())
                        )
                        onDismiss()
                    }
                }
            }) { Text(Lang.t("save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(Lang.t("cancel")) } }
    )

    if (pickerOpen) {
        AlertDialog(
            onDismissRequest = { pickerOpen = false },
            title = { Text(Lang.t("choose_customer")) },
            text = {
                Column {
                    TextButton(onClick = { pickerOpen = false; addNewOpen = true }) {
                        Text("＋ " + Lang.t("new_customer"), modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary)
                    }
                    customers.filter { !it.archived }.forEach { c ->
                        TextButton(onClick = { customerId = c.id; pickerOpen = false }) {
                            Text(c.name, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { pickerOpen = false }) { Text(Lang.t("cancel")) } }
        )
    }
    if (addNewOpen) {
        com.digital.khata.ui.CustomerDialog(customer = null, onDismiss = { addNewOpen = false })
    }
}
