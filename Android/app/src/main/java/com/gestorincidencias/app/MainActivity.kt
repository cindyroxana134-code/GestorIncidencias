package com.gestorincidencias.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.gestorincidencias.app.ui.theme.GestorIncidenciasTheme
import kotlinx.coroutines.launch
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

private val AzulOscuro = Color(0xFF12345A)
private val AzulPrincipal = Color(0xFF1976D2)
private val Fondo = Color(0xFFF4F7FC)
private val Verde = Color(0xFF21865B)
private val GrisTexto = Color(0xFF64748B)

data class LoginRequest(val correo: String, val password: String)
data class LoginResponse(val token: String, val tipo: String)

data class Incidencia(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val estado: String,
    val fechaCreacion: String? = null
)

data class IncidenciaRequest(
    val titulo: String,
    val descripcion: String,
    val estado: String = "Abierta"
)

data class EstadoRequest(val estado: String)

interface ApiService {
    @POST("api/Auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("api/Incidencias")
    suspend fun listar(@Header("Authorization") auth: String): List<Incidencia>

    @POST("api/Incidencias")
    suspend fun crear(
        @Header("Authorization") auth: String,
        @Body incidencia: IncidenciaRequest
    ): Response<Unit>

    @PUT("api/Incidencias/{id}")
    suspend fun actualizar(
        @Header("Authorization") auth: String,
        @Path("id") id: Int,
        @Body incidencia: IncidenciaRequest
    ): Response<Unit>

    @PATCH("api/Incidencias/{id}/estado")
    suspend fun cambiarEstado(
        @Header("Authorization") auth: String,
        @Path("id") id: Int,
        @Body estado: EstadoRequest
    ): Response<Unit>

    @DELETE("api/Incidencias/{id}")
    suspend fun eliminar(
        @Header("Authorization") auth: String,
        @Path("id") id: Int
    ): Response<Unit>
}

object ApiClient {
    val service: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl("http://127.0.0.1:5231/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GestorIncidenciasTheme {
                AppPrincipal()
            }
        }
    }
}

@Composable
fun AppPrincipal() {
    var token by remember { mutableStateOf("") }

    if (token.isBlank()) {
        LoginScreen(onLogin = { token = it })
    } else {
        IncidenciasScreen(
            token = "Bearer $token",
            onCerrar = { token = "" }
        )
    }
}

@Composable
fun LoginScreen(onLogin: (String) -> Unit) {
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedTextColor = AzulOscuro,
        unfocusedTextColor = AzulOscuro,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedBorderColor = AzulPrincipal,
        unfocusedBorderColor = GrisTexto,
        focusedLabelColor = AzulPrincipal,
        unfocusedLabelColor = GrisTexto,
        cursorColor = AzulPrincipal
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Fondo
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .background(AzulOscuro, RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "GI",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Gestor de Incidencias",
                style = MaterialTheme.typography.headlineMedium,
                color = AzulOscuro,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Administra y controla tus incidencias",
                color = GrisTexto
            )

            Spacer(Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(22.dp)) {
                    Text(
                        "Iniciar sesión",
                        style = MaterialTheme.typography.titleLarge,
                        color = AzulOscuro,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(18.dp))

                    OutlinedTextField(
                        value = correo,
                        onValueChange = { correo = it },
                        label = { Text("Correo electrónico") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = coloresCampo
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Contraseña") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = coloresCampo
                    )

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (correo.isBlank() || password.isBlank()) {
                                mensaje = "Completa todos los campos."
                            } else {
                                scope.launch {
                                    cargando = true
                                    mensaje = ""
                                    try {
                                        val respuesta = ApiClient.service.login(
                                            LoginRequest(correo.trim(), password)
                                        )
                                        onLogin(respuesta.token)
                                    } catch (e: Exception) {
                                        mensaje = "No se pudo iniciar sesión. Revisa tus datos y conexión."
                                    } finally {
                                        cargando = false
                                    }
                                }
                            }
                        },
                        enabled = !cargando,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulPrincipal
                        )
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White
                            )
                        } else {
                            Text("INICIAR SESIÓN", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (mensaje.isNotBlank()) {
                        Text(
                            mensaje,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IncidenciasScreen(token: String, onCerrar: () -> Unit) {
    var incidencias by remember { mutableStateOf(listOf<Incidencia>()) }
    var mensaje by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var mostrarFormulario by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<Incidencia?>(null) }
    var eliminarSeleccionada by remember { mutableStateOf<Incidencia?>(null) }
    var filtro by remember { mutableStateOf("Todas") }

    val scope = rememberCoroutineScope()

    fun cargar() {
        scope.launch {
            cargando = true
            try {
                incidencias = ApiClient.service.listar(token)
                mensaje = ""
            } catch (e: Exception) {
                mensaje = "No se pudieron cargar las incidencias. Comprueba la conexión o inicia sesión nuevamente."
            } finally {
                cargando = false
            }
        }
    }

    LaunchedEffect(Unit) {
        cargar()
    }

    val abiertas = incidencias.count {
        it.estado.equals("Abierta", ignoreCase = true)
    }

    val resueltas = incidencias.count {
        it.estado.equals("Resuelta", ignoreCase = true)
    }

    val filtradas = when (filtro) {
        "Abiertas" -> incidencias.filter {
            it.estado.equals("Abierta", ignoreCase = true)
        }
        "Resueltas" -> incidencias.filter {
            it.estado.equals("Resuelta", ignoreCase = true)
        }
        else -> incidencias
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulOscuro)
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "GESTOR DE INCIDENCIAS",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Panel de administración",
                    color = Color(0xFFD5E6FF),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            TextButton(onClick = onCerrar) {
                Text("Salir", color = Color.White)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    "¡Bienvenido!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = AzulOscuro,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Resumen general de tus incidencias",
                    color = GrisTexto
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EstadisticaCard(
                        "Total", incidencias.size.toString(),
                        AzulPrincipal, Modifier.weight(1f)
                    )
                    EstadisticaCard(
                        "Abiertas", abiertas.toString(),
                        Color(0xFFE58A24), Modifier.weight(1f)
                    )
                    EstadisticaCard(
                        "Resueltas", resueltas.toString(),
                        Verde, Modifier.weight(1f)
                    )
                }
            }

            item {
                Button(
                    onClick = {
                        editando = null
                        mostrarFormulario = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AzulPrincipal
                    )
                ) {
                    Text("+  Nueva incidencia", fontWeight = FontWeight.Bold)
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Mis incidencias",
                        style = MaterialTheme.typography.titleLarge,
                        color = AzulOscuro,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { cargar() }) {
                        Text("Actualizar")
                    }
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("Todas", "Abiertas", "Resueltas").forEach { opcion ->
                        FilterChip(
                            selected = filtro == opcion,
                            onClick = { filtro = opcion },
                            label = { Text(opcion) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AzulPrincipal,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (cargando) {
                item {
                    Box(
                        Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AzulPrincipal)
                    }
                }
            }

            if (mensaje.isNotBlank()) {
                item {
                    Text(mensaje, color = MaterialTheme.colorScheme.error)
                }
            }

            if (!cargando && filtradas.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Sin incidencias",
                                fontWeight = FontWeight.Bold,
                                color = AzulOscuro
                            )
                            Text(
                                "No hay registros en esta categoría.",
                                color = GrisTexto
                            )
                        }
                    }
                }
            }

            items(filtradas, key = { it.id }) { incidencia ->
                IncidenciaCard(
                    incidencia = incidencia,
                    onEditar = {
                        editando = incidencia
                        mostrarFormulario = true
                    },
                    onCambiarEstado = {
                        scope.launch {
                            try {
                                val nuevoEstado =
                                    if (incidencia.estado.equals("Abierta", true)) {
                                        "Resuelta"
                                    } else {
                                        "Abierta"
                                    }

                                val respuesta = ApiClient.service.cambiarEstado(
                                    token,
                                    incidencia.id,
                                    EstadoRequest(nuevoEstado)
                                )

                                if (respuesta.isSuccessful) {
                                    cargar()
                                } else {
                                    mensaje = "No se pudo cambiar el estado."
                                }
                            } catch (e: Exception) {
                                mensaje = "Error al cambiar el estado."
                            }
                        }
                    },
                    onEliminar = {
                        eliminarSeleccionada = incidencia
                    }
                )
            }

            item {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Gestor de Incidencias • Versión 1.0",
                    modifier = Modifier.fillMaxWidth(),
                    color = GrisTexto,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    if (mostrarFormulario) {
        FormularioIncidencia(
            incidencia = editando,
            onCancelar = {
                mostrarFormulario = false
            },
            onGuardar = { titulo, descripcion ->
                scope.launch {
                    try {
                        val datos = IncidenciaRequest(titulo, descripcion)

                        val respuesta = if (editando == null) {
                            ApiClient.service.crear(token, datos)
                        } else {
                            ApiClient.service.actualizar(
                                token,
                                editando!!.id,
                                datos
                            )
                        }

                        if (respuesta.isSuccessful) {
                            mostrarFormulario = false
                            cargar()
                        } else {
                            mensaje = "No se pudo guardar la incidencia."
                        }
                    } catch (e: Exception) {
                        mensaje = "Error de conexión al guardar."
                    }
                }
            }
        )
    }

    if (eliminarSeleccionada != null) {
        AlertDialog(
            onDismissRequest = {
                eliminarSeleccionada = null
            },
            title = { Text("Eliminar incidencia") },
            text = {
                Text(
                    "¿Seguro que deseas eliminar \"${eliminarSeleccionada!!.titulo}\"?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val incidencia = eliminarSeleccionada!!
                        eliminarSeleccionada = null

                        scope.launch {
                            try {
                                val respuesta = ApiClient.service.eliminar(
                                    token, incidencia.id
                                )

                                if (respuesta.isSuccessful) {
                                    cargar()
                                } else {
                                    mensaje = "No se pudo eliminar."
                                }
                            } catch (e: Exception) {
                                mensaje = "Error al eliminar."
                            }
                        }
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    eliminarSeleccionada = null
                }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun EstadisticaCard(
    titulo: String,
    cantidad: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                titulo,
                color = GrisTexto,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(6.dp))
            Text(
                cantidad,
                color = color,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun IncidenciaCard(
    incidencia: Incidencia,
    onEditar: () -> Unit,
    onCambiarEstado: () -> Unit,
    onEliminar: () -> Unit
) {
    val esAbierta = incidencia.estado.equals("Abierta", ignoreCase = true)
    val colorEstado = if (esAbierta) Color(0xFFE58A24) else Verde
    val siguienteEstado = if (esAbierta) "Marcar resuelta" else "Reabrir"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        incidencia.titulo,
                        color = AzulOscuro,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        incidencia.descripcion,
                        color = GrisTexto,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Surface(
                    color = colorEstado.copy(alpha = 0.13f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        incidencia.estado,
                        color = colorEstado,
                        modifier = Modifier.padding(
                            horizontal = 10.dp, vertical = 6.dp
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (!incidencia.fechaCreacion.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Fecha: ${incidencia.fechaCreacion}",
                    color = GrisTexto,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = Fondo
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onEditar) {
                    Text("Editar")
                }

                TextButton(onClick = onCambiarEstado) {
                    Text(siguienteEstado, color = AzulPrincipal)
                }

                TextButton(onClick = onEliminar) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun FormularioIncidencia(
    incidencia: Incidencia?,
    onCancelar: () -> Unit,
    onGuardar: (String, String) -> Unit
) {
    var titulo by remember(incidencia) {
        mutableStateOf(incidencia?.titulo ?: "")
    }

    var descripcion by remember(incidencia) {
        mutableStateOf(incidencia?.descripcion ?: "")
    }

    AlertDialog(
        onDismissRequest = onCancelar,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                if (incidencia == null) "Nueva incidencia"
                else "Editar incidencia",
                color = AzulOscuro,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onGuardar(titulo.trim(), descripcion.trim())
                },
                enabled = titulo.isNotBlank() && descripcion.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AzulPrincipal
                )
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar")
            }
        }
    )
}
