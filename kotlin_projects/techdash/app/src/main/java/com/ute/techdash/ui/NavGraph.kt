package com.ute.techdash.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ute.techdash.ui.ajustes.PantallaAjustes
import com.ute.techdash.ui.hardware.DashboardHardware
import com.ute.techdash.ui.hardware.DashboardHardware2Biblioteca
import com.ute.techdash.ui.hardware.PantallaMenuBiblioteca
import com.ute.techdash.ui.hardware.gps.PantallaGPS
import com.ute.techdash.ui.hardware.gps.PantallaGPSBiblioteca
import com.ute.techdash.ui.hardware.sensores.PantallaSensores
import com.ute.techdash.ui.hardware.sensores.PantallaSensoresBiblioteca
import com.ute.techdash.ui.media.PantallaStreaming

@Composable
fun TechDashNavGraph() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = "dashboard") {
        // Rutas originales intactas
        composable("dashboard") { PantallaDashboard(navController) }
        composable("gps")       { PantallaGPS() }
        composable("sensores")  { PantallaSensores() }
        composable("hardware")  { DashboardHardware() }
        composable("ajustes")   { PantallaAjustes() }
        composable("streaming") { PantallaStreaming() }

        // Rutas añadidas de Biblioteca
        composable("menu_biblioteca")        { PantallaMenuBiblioteca(navController) }
        composable("gps_biblioteca")         { PantallaGPSBiblioteca() }
        composable("sensores_biblioteca")    { PantallaSensoresBiblioteca() }
        composable("hardware_2_biblioteca")  { DashboardHardware2Biblioteca() }
    }
}
