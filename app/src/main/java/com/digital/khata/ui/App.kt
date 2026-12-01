package com.digital.khata.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import com.digital.khata.R
import com.digital.khata.data.Store

private data class Tab(val key: String, val iconRes: Int)

private val tabs = listOf(
    Tab("dashboard", R.drawable.ic_home),
    Tab("customers", R.drawable.ic_people),
    Tab("reports", R.drawable.ic_report),
    Tab("settings", R.drawable.ic_settings),
)

@Composable
fun App() {
    val profile by Store.profile.collectAsState()
    var unlocked by remember { mutableStateOf(false) }

    when {
        profile == null -> SetupScreen(onDone = { unlocked = true })
        !unlocked -> LockScreen(onOk = { unlocked = true })
        else -> {
            var tab by rememberSaveable { mutableIntStateOf(0) }
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        tabs.forEachIndexed { i, t ->
                            NavigationBarItem(
                                selected = tab == i,
                                onClick = { tab = i },
                                icon = { Icon(ImageVector.vectorResource(t.iconRes), contentDescription = t.key) },
                                label = { Text(Lang.t(t.key)) },
                            )
                        }
                    }
                }
            ) { p ->
                when (tab) {
                    0 -> DashboardScreen(p)
                    1 -> CustomersScreen(p)
                    2 -> ReportsScreen(p)
                    else -> SettingsScreen(p)
                }
            }
        }
    }
}
