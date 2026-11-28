package com.proyecto.cocinacapital

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.proyecto.cocinacapital.network.ApiClient
import com.proyecto.cocinacapital.offline.ColaComprasPendientes
import com.proyecto.cocinacapital.repository.PromocionRepository
import com.proyecto.cocinacapital.repository.TicketRepository
import com.proyecto.cocinacapital.repository.UbicacionRepository
import com.proyecto.cocinacapital.repository.UsuarioRepository
import com.proyecto.cocinacapital.ui.theme.CocinaCapitalTheme
import com.proyecto.cocinacapital.navigation.AppNavHost
import com.proyecto.cocinacapital.viewmodel.AdminViewModel
import com.proyecto.cocinacapital.viewmodel.InicioViewModel
import com.proyecto.cocinacapital.viewmodel.LoginViewModel
import com.proyecto.cocinacapital.viewmodel.RegistroViewModel
import com.proyecto.cocinacapital.viewmodel.SesionViewModel
import com.proyecto.cocinacapital.viewmodel.TicketViewModel
import com.proyecto.cocinacapital.viewmodel.ValidarTicketViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CocinaCapitalTheme {
                // Cada repositorio habla con su microservicio a través de Retrofit
                val usuarioRepository = remember { UsuarioRepository(ApiClient.usuarioApi) }
                val promocionRepository = remember { PromocionRepository(ApiClient.promocionApi) }
                val ticketRepository = remember { TicketRepository(ApiClient.ticketApi) }
                // API externa (Nominatim), separada de los microservicios propios
                val ubicacionRepository = remember { UbicacionRepository(ApiClient.nominatimApi) }
                val colaComprasPendientes = remember { ColaComprasPendientes(applicationContext) }
                val sesionViewModel = remember { SesionViewModel() }
                val registroViewModel = remember { RegistroViewModel(usuarioRepository) }
                val loginViewModel = remember { LoginViewModel(usuarioRepository, sesionViewModel) }
                val inicioViewModel = remember {
                    InicioViewModel(promocionRepository, ticketRepository, sesionViewModel, colaComprasPendientes)
                }
                val ticketViewModel = remember {
                    TicketViewModel(ticketRepository, promocionRepository, sesionViewModel)
                }
                val adminViewModel = remember {
                    AdminViewModel(promocionRepository, ubicacionRepository, sesionViewModel)
                }
                val validarTicketViewModel = remember {
                    ValidarTicketViewModel(ticketRepository, sesionViewModel)
                }

                AppNavHost(
                    registroViewModel = registroViewModel,
                    loginViewModel = loginViewModel,
                    inicioViewModel = inicioViewModel,
                    ticketViewModel = ticketViewModel,
                    adminViewModel = adminViewModel,
                    validarTicketViewModel = validarTicketViewModel
                )
            }
        }
    }
}

