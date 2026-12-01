package com.digital.khata.ui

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digital.khata.data.Backup
import com.digital.khata.data.Profile
import com.digital.khata.data.Store
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(padding: PaddingValues) {
    val profile by Store.profile.collectAsState()
    val lang by Store.lang.collectAsState()
    val scope = rememberCoroutineScope()
    var msg by remember { mutableStateOf("") }
    var editOpen by remember { mutableStateOf(false) }
    var pinOpen by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(padding)) {
        LazyColumn(contentPadding = PaddingValues(20.dp, 12.dp, 20.dp, 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text(Lang.t("settings"), fontSize = 26.sp, fontWeight = FontWeight.Bold) }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(Lang.t("shop_profile"), fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text(profile?.shopName ?: "—", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(profile?.ownerName ?: "", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(listOfNotNull(profile?.city, profile?.phone).joinToString(" · "), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(onClick = { editOpen = true }, modifier = Modifier.fillMaxWidth()) { Text(Lang.t("edit")) }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(Lang.t("language"), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(if (lang == "en") "English" else "Roman Urdu", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Switch(checked = lang == "en", onCheckedChange = { Store.setLang(if (it) "en" else "ur") })
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("☁️ " + Lang.t("backup_now"), fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Khata offline chalta hai — backup sirf data safe rakhne ke liye hai (internet chahiye).",
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = {
                                scope.launch {
                                    msg = Backup.save()?.let { Lang.t("backup_fail") } ?: Lang.t("backed_up")
                                }
                            }, modifier = Modifier.weight(1f).height(48.dp)) { Text(Lang.t("backup_now"), fontSize = 13.sp) }
                            OutlinedButton(onClick = {
                                scope.launch {
                                    val (data, err) = Backup.restore()
                                    msg = if (data != null && Store.importJson(data)) Lang.t("restored") else Lang.t("restore_fail")
                                }
                            }, modifier = Modifier.weight(1f).height(48.dp)) { Text(Lang.t("restore"), fontSize = 13.sp) }
                        }
                        if (msg.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(msg, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("🔐 " + Lang.t("change_pin"), fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { pinOpen = true }, modifier = Modifier.fillMaxWidth()) { Text(Lang.t("change_pin")) }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("📒 " + Lang.t("about"), fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Digital Khata v1.0.0\nHar udhaar safe, har customer ka balance turant.\n\nDigital Khata By Sameer · Created by Onyz Team",
                            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (editOpen) ProfileDialog(onDismiss = { editOpen = false })
    if (pinOpen) ChangePinDialog(onDismiss = { pinOpen = false })
}

@Composable
private fun ProfileDialog(onDismiss: () -> Unit) {
    val profile by Store.profile.collectAsState()
    var shop by remember { mutableStateOf(profile?.shopName ?: "") }
    var owner by remember { mutableStateOf(profile?.ownerName ?: "") }
    var city by remember { mutableStateOf(profile?.city ?: "") }
    var phone by remember { mutableStateOf(profile?.phone ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Lang.t("shop_profile")) },
        text = {
            Column {
                OutlinedTextField(shop, { shop = it }, label = { Text(Lang.t("shop_name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(owner, { owner = it }, label = { Text(Lang.t("owner_name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(city, { city = it }, label = { Text(Lang.t("city")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(phone, { phone = it }, label = { Text(Lang.t("phone")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                Store.saveProfile(Profile(shop.trim(), owner.trim(), city.trim(), phone.trim(), profile?.pinHash ?: ""))
                onDismiss()
            }) { Text(Lang.t("save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(Lang.t("cancel")) } }
    )
}

@Composable
private fun ChangePinDialog(onDismiss: () -> Unit) {
    var old by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var new2 by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Lang.t("change_pin")) },
        text = {
            Column {
                OutlinedTextField(old, { old = it.filter { c -> c.isDigit() }.take(4) }, label = { Text(Lang.t("old_pin")) }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(new, { new = it.filter { c -> c.isDigit() }.take(4) }, label = { Text(Lang.t("new_pin")) }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(new2, { new2 = it.filter { c -> c.isDigit() }.take(4) }, label = { Text(Lang.t("confirm_pin")) }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
                if (err.isNotBlank()) { Spacer(Modifier.height(6.dp)); Text(err, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val p = Store.profile.value
                when {
                    Store.pinHash(old) != p?.pinHash -> err = Lang.t("wrong_pin")
                    new.length != 4 -> err = Lang.t("create_pin")
                    new != new2 -> err = Lang.t("err_pin_mismatch")
                    else -> {
                        Store.saveProfile(p.copy(pinHash = Store.pinHash(new)))
                        onDismiss()
                    }
                }
            }) { Text(Lang.t("save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(Lang.t("cancel")) } }
    )
}
