package com.digital.khata.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digital.khata.data.Profile
import com.digital.khata.data.Store

@Composable
fun SetupScreen(onDone: () -> Unit) {
    var shop by remember { mutableStateOf("") }
    var owner by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("📒", fontSize = 52.sp)
        Text("Digital Khata", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(
            "Har udhaar safe, har customer ka balance turant",
            fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center, modifier = Modifier.padding(4.dp, 8.dp, 4.dp, 20.dp)
        )
        OutlinedTextField(shop, { shop = it }, label = { Text(Lang.t("shop_name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(owner, { owner = it }, label = { Text(Lang.t("owner_name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(city, { city = it }, label = { Text(Lang.t("city")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(phone, { phone = it }, label = { Text(Lang.t("phone")) }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(pin, { if (it.length <= 4) pin = it.filter { c -> c.isDigit() } }, label = { Text(Lang.t("create_pin")) },
            singleLine = true, visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(pin2, { if (it.length <= 4) pin2 = it.filter { c -> c.isDigit() } }, label = { Text(Lang.t("confirm_pin")) },
            singleLine = true, visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
        if (err.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(err, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }
        Spacer(Modifier.height(20.dp))
        Button(onClick = {
            when {
                shop.isBlank() -> err = Lang.t("name_required")
                pin.length != 4 -> err = Lang.t("create_pin")
                pin != pin2 -> err = Lang.t("err_pin_mismatch")
                else -> {
                    Store.saveProfile(Profile(shop.trim(), owner.trim(), city.trim(), phone.trim(), Store.pinHash(pin)))
                    onDone()
                }
            }
        }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(Lang.t("finish"), fontSize = 17.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text(Lang.t("pin_hint"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun LockScreen(onOk: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("📒", fontSize = 52.sp)
        Text("Digital Khata", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        Text(Lang.t("enter_pin"), fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(pin, {
            pin = it.filter { c -> c.isDigit() }.take(4)
            err = ""
            if (pin.length == 4) {
                if (Store.pinHash(pin) == Store.profile.value?.pinHash) onOk()
                else { err = Lang.t("wrong_pin"); pin = "" }
            }
        }, singleLine = true, visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.fillMaxWidth(0.6f))
        if (err.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(err, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }
    }
}
