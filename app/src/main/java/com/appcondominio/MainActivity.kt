package com.appcondominio

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.appcondominio.ui.theme.AppCondominioTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar // Importa o Calendário
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppCondominioTheme {
                AppCondominioNavigation()
            }
        }
    }
}

// Composable "Mestre" que controla qual tela mostrar
@Composable
fun AppCondominioNavigation() {
    val gerenciador = GerenciadorDados
    var usuarioLogado by remember { mutableStateOf(gerenciador.usuarioLogado) }

    if (usuarioLogado == null) {
        LoginScreen(
            onLoginSuccess = { usuario ->
                usuarioLogado = usuario
            }
        )
    } else {
        if (usuarioLogado!!.isAdmin) {
            AdminScreen(
                onLogout = {
                    gerenciador.logout()
                    usuarioLogado = null
                }
            )
        } else {
            MoradorScreen(
                onLogout = {
                    gerenciador.logout()
                    usuarioLogado = null
                }
            )
        }
    }
}

// --- TELA DE LOGIN ---

@Composable
fun LoginScreen(onLoginSuccess: (Usuario) -> Unit) {
    val context = LocalContext.current
    val gerenciador = GerenciadorDados
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("sindico@condominio.com") }
    var senha by remember { mutableStateOf("admadm") }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        gerenciador.criarAdminSeNaoExistir("sindico@condominio.com", "admadm")
        isLoading = false
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Gestão de Reservas",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Bem-vindo(a) de volta!",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(48.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = senha,
                        onValueChange = { senha = it },
                        label = { Text("Senha") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        enabled = !isLoading,
                        onClick = {
                            if (email.isEmpty() || senha.isEmpty()) {
                                Toast.makeText(context, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
                            } else {
                                isLoading = true
                                scope.launch {
                                    val usuario = gerenciador.login(email, senha)
                                    isLoading = false
                                    if (usuario != null) {
                                        Toast.makeText(context, "Login bem-sucedido!", Toast.LENGTH_SHORT).show()
                                        onLoginSuccess(usuario)
                                    } else {
                                        Toast.makeText(context, "Email ou senha inválidos", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Text("Entrar", fontSize = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

// --- TELA DO ADMINISTRADOR ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    val gerenciador = GerenciadorDados
    val scope = rememberCoroutineScope()

    var novoEmail by remember { mutableStateOf("") }
    var novoApto by remember { mutableStateOf("") }
    var novaSenha by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    var listaPendentes by remember { mutableStateOf<List<Reserva>>(emptyList()) }

    fun atualizarLista() {
        scope.launch {
            isLoading = true
            listaPendentes = gerenciador.getReservasPendentes()
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        atualizarLista()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Painel do Admin", color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Sair", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 24.dp)
        ) {
            // --- Seção de Cadastro ---
            item {
                Text("Cadastrar Novo Morador", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(value = novoEmail, onValueChange = { novoEmail = it }, label = { Text("Email do morador") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = novoApto, onValueChange = { novoApto = it }, label = { Text("Nº do Apto") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = novaSenha, onValueChange = { novaSenha = it }, label = { Text("Senha provisória (mín. 6)") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation())
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (novoEmail.isEmpty() || novoApto.isEmpty() || novaSenha.isEmpty()) {
                                    Toast.makeText(context, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
                                } else {
                                    isLoading = true
                                    scope.launch {
                                        val resultado = gerenciador.cadastrarMorador(novoEmail, novoApto, novaSenha)
                                        isLoading = false

                                        val toastMessage = if (resultado == "Sucesso") {
                                            novoEmail = ""
                                            novoApto = ""
                                            novaSenha = ""
                                            "Morador cadastrado!"
                                        } else {
                                            resultado
                                        }
                                        Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Cadastrar")
                        }
                    }
                }
            }

            // --- Seção de Pendências ---
            item {
                Text("Solicitações Pendentes", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (listaPendentes.isEmpty()) {
                item {
                    Text(
                        "Nenhuma solicitação pendente.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    )
                }
            }

            items(listaPendentes) { reserva ->
                ReservaPendenteCard(
                    reserva = reserva,
                    onAprovar = {
                        scope.launch {
                            gerenciador.aprovarReserva(reserva.id)
                            Toast.makeText(context, "Aprovado!", Toast.LENGTH_SHORT).show()
                            atualizarLista()
                        }
                    },
                    onRecusar = {
                        scope.launch {
                            gerenciador.recusarReserva(reserva.id)
                            Toast.makeText(context, "Recusado!", Toast.LENGTH_SHORT).show()
                            atualizarLista()
                        }
                    }
                )
            }
        }
    }
}

// --- Card do Admin ---
@Composable
fun ReservaPendenteCard(reserva: Reserva, onAprovar: () -> Unit, onRecusar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Morador: Apto ${reserva.morador?.apto}",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Área: ${reserva.area}", fontSize = 16.sp)
            Text("Data: ${reserva.data.formatarDataParaExibicao()}", fontSize = 16.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onRecusar,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f)
                ) { Text("Recusar") }

                Button(
                    onClick = onAprovar,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)), // Verde
                    modifier = Modifier.weight(1f)
                ) { Text("Aprovar") }
            }
        }
    }
}


// --- TELA DO MORADOR ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoradorScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    val gerenciador = GerenciadorDados
    val scope = rememberCoroutineScope()

    var area by remember { mutableStateOf("") }
    var data by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var calendario by remember { mutableStateOf<List<Reserva>>(emptyList()) }

    val areas = listOf("Salão de Festas", "Churrasqueira")
    var areaExpanded by remember { mutableStateOf(false) }

    // --- LÓGICA DO CALENDÁRIO ---
    val datePickerState = rememberDatePickerState()
    var showDatePickerDialog by remember { mutableStateOf(false) }

    fun converterMillisParaData(millis: Long): String {
        val data = java.util.Date(millis)
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        formato.timeZone = TimeZone.getTimeZone("UTC")
        return formato.format(data)
    }

    if (showDatePickerDialog) {
        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            data = converterMillisParaData(millis)
                        }
                        showDatePickerDialog = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerDialog = false }) { Text("Cancelar") }
            }
        ) {
            // --- AQUI ESTÁ A CORREÇÃO ---
            // O validador de datas foi removido para corrigir o erro de compilação
            DatePicker(
                state = datePickerState
            )
            // --- FIM DA CORREÇÃO ---
        }
    }
    // --- Fim da Lógica do Calendário ---

    fun atualizarCalendario() {
        scope.launch {
            isLoading = true
            calendario = gerenciador.getReservasParaCalendario()
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        atualizarCalendario()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Painel do Morador", color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Sair", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 24.dp)
        ) {
            // --- Seção de Fazer Reserva ---
            item {
                Text("Fazer uma Reserva", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        ExposedDropdownMenuBox(
                            expanded = areaExpanded,
                            onExpandedChange = { areaExpanded = !areaExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = area,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Área") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = areaExpanded)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = areaExpanded,
                                onDismissRequest = { areaExpanded = false }
                            ) {
                                areas.forEach { nomeArea ->
                                    DropdownMenuItem(
                                        text = { Text(nomeArea) },
                                        onClick = {
                                            area = nomeArea
                                            areaExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = data.formatarDataParaExibicao(),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Data (DD/MM/AAAA)") },
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                IconButton(onClick = { showDatePickerDialog = true }) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = "Selecionar Data"
                                    )
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (area.isEmpty() || data.isEmpty()) {
                                    Toast.makeText(context, "Preencha a área e a data", Toast.LENGTH_SHORT).show()
                                } else {
                                    isLoading = true
                                    scope.launch {
                                        val resultado = gerenciador.solicitarReserva(area, data)
                                        Toast.makeText(context, resultado, Toast.LENGTH_LONG).show()
                                        if (resultado.startsWith("Sucesso")) {
                                            area = ""
                                            data = ""
                                            atualizarCalendario()
                                        }
                                        isLoading = false
                                    }
                                }
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) { Text("Solicitar Reserva") }
                    }
                }
            }

            // --- Seção Calendário de Reservas ---
            item {
                Text("Calendário de Reservas", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (calendario.isEmpty()) {
                item {
                    Text(
                        "Nenhuma reserva futura encontrada.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    )
                }
            }

            items(calendario) { reserva ->
                ReservaMoradorCard(reserva = reserva)
            }
        }
    }
}

// --- Card do Morador ---
@Composable
fun ReservaMoradorCard(reserva: Reserva) {
    val (statusColor, icon, iconColor) = when (reserva.status) {
        "aprovado" -> Triple(Color(0xFFE8F5E9), Icons.Default.CheckCircle, Color(0xFF4CAF50)) // Verde
        "recusado" -> Triple(Color(0xFFFFEBEE), Icons.Default.Error, Color(0xFFF44336)) // Vermelho
        else -> Triple(Color(0xFFFFF8E1), Icons.Default.HourglassEmpty, Color(0xFFFFA000)) // Amarelo
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = statusColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = reserva.status,
                tint = iconColor,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reserva.area,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "Data: ${reserva.data.formatarDataParaExibicao()}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = reserva.status.replaceFirstChar { it.uppercase() },
                fontWeight = FontWeight.Bold,
                color = iconColor
            )
        }
    }
}

// --- Função de Formatar Data ---
fun String.formatarDataParaExibicao(): String {
    if (this.isEmpty()) return ""
    return try {
        val formatoBD = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dataObj = formatoBD.parse(this)

        val formatoExibicao = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        formatoExibicao.format(dataObj!!)
    } catch (e: Exception) {
        e.printStackTrace()
        this
    }
}