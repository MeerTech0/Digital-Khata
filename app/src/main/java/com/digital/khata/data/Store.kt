package com.digital.khata.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.json.Json
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/** Offline-first store — poora khata phone par, JSON file mein. */
object Store {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private var file: File? = null

    val profile = MutableStateFlow<Profile?>(null)
    val customers = MutableStateFlow<List<Customer>>(emptyList())
    val txns = MutableStateFlow<List<Txn>>(emptyList())
    val lang = MutableStateFlow("ur")

    fun init(ctx: Context) {
        if (file != null) return
        val f = File(ctx.filesDir, "digital_khata.json")
        file = f
        runCatching {
            val s = json.decodeFromString(KhataState.serializer(), f.readText())
            profile.value = s.profile; customers.value = s.customers; txns.value = s.txns; lang.value = s.lang
        }
    }

    private fun save() {
        val f = file ?: return
        runCatching {
            f.writeText(json.encodeToString(KhataState.serializer(), KhataState(profile.value, customers.value, txns.value, lang.value)))
        }
    }

    fun exportJson(): String =
        json.encodeToString(KhataState.serializer(), KhataState(profile.value, customers.value, txns.value, lang.value))

    fun importJson(raw: String): Boolean = runCatching {
        val s = json.decodeFromString(KhataState.serializer(), raw)
        profile.value = s.profile; customers.value = s.customers; txns.value = s.txns; lang.value = s.lang
        save()
    }.isSuccess

    fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    fun monthKey(d: String) = d.take(7)

    fun saveProfile(p: Profile) { profile.value = p; save() }
    fun setLang(l: String) { lang.value = l; save() }

    fun addCustomer(c: Customer) { customers.value = customers.value + c; save() }
    fun updateCustomer(c: Customer) {
        customers.value = customers.value.map { if (it.id == c.id) c else it }; save()
    }
    fun deleteCustomer(id: String) {
        customers.value = customers.value.filterNot { it.id == id }
        txns.value = txns.value.filterNot { it.customerId == id }; save()
    }

    fun addTxn(t: Txn) { txns.value = txns.value + t; save() }
    fun deleteTxn(id: String) { txns.value = txns.value.filterNot { it.id == id }; save() }

    fun newId() = UUID.randomUUID().toString().take(8)

    /** Positive = customer par udhaar baqi; negative = hum par jama. */
    fun balanceOf(customerId: String): Double =
        txns.value.filter { it.customerId == customerId }.sumOf { if (it.type == "udhaar") it.amount else -it.amount }

    fun txnsOf(customerId: String): List<Txn> =
        txns.value.filter { it.customerId == customerId }.sortedWith(compareByDescending<Txn> { it.date }.thenByDescending { it.createdAt })

    fun totalOutstanding(): Double =
        customers.value.filter { !it.archived }.sumOf { balanceOf(it.id).coerceAtLeast(0.0) }

    fun dayUdhaar(date: String = today()): Double =
        txns.value.filter { it.type == "udhaar" && it.date == date }.sumOf { it.amount }

    fun dayJama(date: String = today()): Double =
        txns.value.filter { it.type == "jama" && it.date == date }.sumOf { it.amount }

    fun monthTotals(month: String): Pair<Double, Double> =
        txns.value.filter { monthKey(it.date) == month }.let { list ->
            list.filter { it.type == "udhaar" }.sumOf { it.amount } to list.filter { it.type == "jama" }.sumOf { it.amount }
        }

    /** Top debtors (positive balance sabse zyada). */
    fun topDebtors(n: Int = 5): List<Pair<Customer, Double>> =
        customers.value.filter { !it.archived }
            .map { it to balanceOf(it.id) }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(n)

    fun customer(id: String): Customer? = customers.value.firstOrNull { it.id == id }

    fun pinHash(pin: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(("khata-salt-2026::" + pin).toByteArray()).joinToString("") { "%02x".format(it) }.take(32)
    }

    fun fmt(amount: Double): String =
        if (amount == amount.toLong().toDouble()) String.format(Locale.US, "Rs. %,d", amount.toLong())
        else String.format(Locale.US, "Rs. %,.1f", amount)
}
