package com.digital.khata.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digital.khata.R
import com.digital.khata.data.Customer
import com.digital.khata.data.Store

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersScreen(padding: PaddingValues) {
    val customers by Store.customers.collectAsState()
    var query by remember { mutableStateOf("") }
    var detailId by remember { mutableStateOf<String?>(null) }
    var addEdit by remember { mutableStateOf<Customer?>(null) } // non-null = edit, null + flag = add
    var showAdd by remember { mutableStateOf(false) }

    if (detailId != null) {
        CustomerDetail(detailId!!, onBack = { detailId = null })
        return
    }

    Scaffold(
        modifier = Modifier.padding(padding),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(ImageVector.vectorResource(R.drawable.ic_add), Lang.t("add_customer"))
            }
        }
    ) { p2 ->
        Column(Modifier.fillMaxSize().padding(p2)) {
            Text(Lang.t("customers"), fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp, 16.dp, 20.dp, 10.dp))
            OutlinedTextField(
                query, { query = it },
                label = { Text(Lang.t("search")) }, singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(20.dp, 0.dp, 20.dp, 10.dp)
            )
            Button(
                onClick = { showAdd = true },
                modifier = Modifier.fillMaxWidth().height(54.dp).padding(20.dp, 0.dp, 20.dp, 10.dp)
            ) {
                Text("＋ " + Lang.t("new_customer"), fontSize = 16.sp)
            }
            val list = customers.filter { !it.archived || query.isNotBlank() }
                .filter { query.isBlank() || it.name.contains(query, true) || it.phone.contains(query) }
                .sortedBy { it.name.lowercase() }
            if (list.isEmpty()) {
                Text(Lang.t("no_customers"), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(20.dp))
            }
            LazyColumn(contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 90.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list, key = { it.id }) { c ->
                    val bal = Store.balanceOf(c.id)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        onClick = { detailId = c.id }
                    ) {
                        Row(Modifier.fillMaxWidth().padding(16.dp, 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    c.name + if (c.archived) " (archived)" else "",
                                    fontWeight = FontWeight.SemiBold, fontSize = 16.sp
                                )
                                if (c.phone.isNotBlank()) Text(c.phone, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    Store.fmt(kotlin.math.abs(bal)),
                                    fontWeight = FontWeight.Bold, fontSize = 15.sp,
                                    color = if (bal > 0) MaterialTheme.colorScheme.error
                                    else if (bal < 0) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    if (bal > 0) Lang.t("udhaar") else if (bal < 0) Lang.t("jama") else "—",
                                    fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd || addEdit != null) {
        CustomerDialog(customer = addEdit, onDismiss = { showAdd = false; addEdit = null })
    }
}

@Composable
fun CustomerDialog(customer: Customer?, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(customer?.name ?: "") }
    var phone by remember { mutableStateOf(customer?.phone ?: "") }
    var note by remember { mutableStateOf(customer?.note ?: "") }
    var err by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (customer == null) Lang.t("add_customer") else Lang.t("edit")) },
        text = {
            Column {
                OutlinedTextField(name, { name = it }, label = { Text(Lang.t("name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(phone, { phone = it }, label = { Text(Lang.t("phone")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(note, { note = it }, label = { Text(Lang.t("note")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (err.isNotBlank()) { Spacer(Modifier.height(6.dp)); Text(err, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank()) { err = Lang.t("name_required"); return@TextButton }
                if (customer == null) {
                    Store.addCustomer(Customer(Store.newId(), name.trim(), phone.trim(), note.trim(), createdAt = System.currentTimeMillis()))
                } else {
                    Store.updateCustomer(customer.copy(name = name.trim(), phone = phone.trim(), note = note.trim()))
                }
                onDismiss()
            }) { Text(Lang.t("save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(Lang.t("cancel")) } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerDetail(id: String, onBack: () -> Unit) {
    val customers by Store.customers.collectAsState()
    val txns by Store.txns.collectAsState()
    val c = customers.firstOrNull { it.id == id } ?: run { onBack(); return }
    val bal = Store.balanceOf(id)
    var txnType by remember { mutableStateOf<String?>(null) }
    var editOpen by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val ctx = LocalContext.current

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← " + Lang.t("customers")) }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { editOpen = true }) { Icon(ImageVector.vectorResource(R.drawable.ic_edit), Lang.t("edit")) }
            IconButton(onClick = { confirmDelete = true }) { Icon(ImageVector.vectorResource(R.drawable.ic_delete), Lang.t("delete")) }
        }
        Text(c.name, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        if (c.phone.isNotBlank()) Text(c.phone, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        Text(
            Store.fmt(kotlin.math.abs(bal)) + "  " + if (bal > 0) Lang.t("outstanding_word") else if (bal < 0) Lang.t("you_owe") else "",
            fontSize = 32.sp, fontWeight = FontWeight.Bold,
            color = if (bal > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { txnType = "udhaar" }, modifier = Modifier.weight(1f).height(52.dp)) { Text("＋ " + Lang.t("udhaar"), fontSize = 15.sp) }
            OutlinedButton(onClick = { txnType = "jama" }, modifier = Modifier.weight(1f).height(52.dp)) { Text("＋ " + Lang.t("jama"), fontSize = 15.sp) }
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val msg = "Assalam-o-Alaikum ${c.name}! 🙏\n" +
                    (Store.profile.value?.shopName ?: "") + " ka khata:\n" +
                    "Aap par " + Store.fmt(kotlin.math.abs(bal)) + " " + Lang.t("outstanding_word") + ".\n" +
                    "Baraye meharbani jald izafa farmayein. Shukriya!"
                shareReminder(ctx, msg)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) { Text("💬 " + Lang.t("reminder")) }

        Spacer(Modifier.height(14.dp))
        Text(Lang.t("transactions"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))

        val list = txns.filter { it.customerId == id }
            .sortedWith(compareByDescending<com.digital.khata.data.Txn> { it.date }.thenByDescending { it.createdAt })
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (list.isEmpty()) item { Text(Lang.t("no_txns"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(list, key = { it.id }) { t ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp, 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(t.date + (if (t.note.isNotBlank()) " · " + t.note else ""), fontSize = 13.sp)
                        }
                        Text(
                            (if (t.type == "udhaar") "+ " else "− ") + Store.fmt(t.amount),
                            fontWeight = FontWeight.Bold,
                            color = if (t.type == "udhaar") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = { Store.deleteTxn(t.id) }) {
                            Icon(ImageVector.vectorResource(R.drawable.ic_delete), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    txnType?.let { TxnDialog(it, preselect = id, onDismiss = { txnType = null }) }
    if (editOpen) CustomerDialog(customer = c, onDismiss = { editOpen = false })
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(Lang.t("delete") + " — " + c.name) },
            text = { Text(Lang.t("delete_confirm")) },
            confirmButton = {
                TextButton(onClick = { Store.deleteCustomer(id); confirmDelete = false; onBack() }) { Text(Lang.t("delete")) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(Lang.t("cancel")) } }
        )
    }
}

private fun shareReminder(ctx: Context, text: String) {
    val wa = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
        setPackage("com.whatsapp")
    }
    runCatching { ctx.startActivity(wa) }.onFailure {
        val any = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
        runCatching { ctx.startActivity(any) }
    }
}
