package com.mechpro.engineer

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mechpro.engineer.data.LocalDatabase
import com.mechpro.engineer.ui.screens.*
import com.mechpro.engineer.ui.theme.MechProTheme
import com.mechpro.engineer.ui.theme.SlateDark
import com.mechpro.engineer.ui.theme.SlateSurface

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = LocalDatabase(applicationContext)

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MechProTheme {
                    MechProApp(db)
                }
            }
        }
    }
}

@Composable
private fun MechProApp(db: LocalDatabase) {
    val navController = rememberNavController()
    val tabs = listOf(
        NavTab("home", "الرئيسية", Icons.Filled.Home),
        NavTab("calculators", "الحاسبات", Icons.Filled.Calculate),
        NavTab("parts", "قطع 3D", Icons.Filled.ViewInAr),
        NavTab("troubleshooting", "الأعطال", Icons.Filled.Build),
        NavTab("ai", "الذكي AI", Icons.Filled.AutoAwesome)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val hideBottomBar = currentRoute?.startsWith("pdf_viewer") == true || currentRoute == "settings"

    Scaffold(
        containerColor = SlateDark,
        bottomBar = {
            if (!hideBottomBar) {
                NavigationBar(containerColor = SlateSurface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        popUpTo("home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(db = db, onNavigate = { route -> navController.navigate(route) })
            }
            composable("calculators") { CalculatorsScreen() }
            composable("references") {
                ReferencesScreen(
                    db = db,
                    onOpenPdf = { path, title ->
                        navController.navigate("pdf_viewer?path=${Uri.encode(path)}&title=${Uri.encode(title)}")
                    }
                )
            }
            composable("circuits") { CircuitsScreen(db = db) }
            composable("parts") { SparePartsScreen(db = db) }
            composable("troubleshooting") { TroubleshootingScreen(db = db) }
            composable("ai") {
                AiAssistantScreen(db = db, onOpenSettings = { navController.navigate("settings") })
            }
            composable("settings") {
                SettingsScreen(db = db, onBack = { navController.popBackStack() })
            }
            composable(
                route = "pdf_viewer?path={path}&title={title}",
                arguments = listOf(
                    navArgument("path") { type = NavType.StringType; defaultValue = "" },
                    navArgument("title") { type = NavType.StringType; defaultValue = "كتالوج PDF" }
                )
            ) { entry ->
                val path = Uri.decode(entry.arguments?.getString("path") ?: "")
                val title = Uri.decode(entry.arguments?.getString("title") ?: "كتالوج PDF")
                PdfViewerScreen(filePath = path, title = title, onBack = { navController.popBackStack() })
            }
        }
    }
}
