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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digital.khata.R
import com.digital.khata.data.Store
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun ReportsScreen(padding: PaddingValues) {
    var month by remember { mutableStateOf(Store.today().take(7)) } // yyyy-MM

    val (mUdhaar, mJama) = Store.monthTotals(month)
    val debtors = Store.topDebtors(5)

    Column(Modifier.fillMaxSize().padding(padding)) {
        LazyColumn(contentPadding = PaddingValues(20.dp, 12.dp, 20.dp, 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text(Lang.t("monthly_report"), fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = { month = shiftMonth(month, -1) }) {
                        Icon(ImageVector.vectorResource(R.drawable.ic_back), "prev")
                    }
                    Text(
                        monthLabel(month), fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    IconButton(onClick = { month = shiftMonth(month, 1) }) {
                        Icon(ImageVector.vectorResource(R.drawable.ic_next), "next")
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(Lang.t("total_udhaar"), Store.fmt(mUdhaar), MaterialTheme.colorScheme.errorContainer, Modifier.weight(1f))
                    StatCard(Lang.t("total_jama"), Store.fmt(mJama), MaterialTheme.colorScheme.primaryContainer, Modifier.weight(1f))
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(Lang.t("total_outstanding"), fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text(Store.fmt(Store.totalOutstanding()), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            item {
                Spacer(Modifier.height(6.dp))
                Text(Lang.t("top_debtors"), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
            if (debtors.isEmpty()) {
                item { Text("—", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
                items(debtors, key = { it.first.id }) { (c, bal) ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(Modifier.fillMaxWidth().padding(16.dp, 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(c.name, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(Store.fmt(bal), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

private fun shiftMonth(month: String, delta: Int): String {
    val cal = Calendar.getInstance()
    cal.time = SimpleDateFormat("yyyy-MM", Locale.US).parse(month) ?: return month
    cal.add(Calendar.MONTH, delta)
    return SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
}

private fun monthLabel(month: String): String =
    SimpleDateFormat("MMMM yyyy", Locale.US).format(SimpleDateFormat("yyyy-MM", Locale.US).parse(month) ?: return month)
