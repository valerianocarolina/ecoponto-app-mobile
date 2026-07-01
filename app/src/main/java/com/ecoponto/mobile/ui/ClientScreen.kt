package com.ecoponto.mobile.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.ecoponto.mobile.model.CollectionPoint
import com.ecoponto.mobile.ui.theme.EcoAccent
import com.ecoponto.mobile.ui.theme.EcoBorder
import com.ecoponto.mobile.ui.theme.EcoGreen
import com.ecoponto.mobile.ui.theme.EcoGreenLight
import com.ecoponto.mobile.ui.theme.EcoMutedText
import com.ecoponto.mobile.ui.theme.EcoSurface
import com.ecoponto.mobile.ui.theme.EcoText
import com.ecoponto.mobile.viewmodel.EcopontoUiState
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import java.text.Normalizer
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private enum class ClienteSection {
    Mapa,
    Favoritos,
    Perfil
}

private data class MaterialOption(
    val key: String,
    val label: String
)

private val CLIENT_MATERIALS = listOf(
    MaterialOption("plastico", "Plastico"),
    MaterialOption("vidro", "Vidro"),
    MaterialOption("papel", "Papel"),
    MaterialOption("metal", "Metal"),
    MaterialOption("eletronico", "Eletronico"),
    MaterialOption("oleo", "Oleo")
)

@Composable
fun ClienteScreen(
    uiState: EcopontoUiState,
    onLogoutClick: () -> Unit,
    onSearchClick: (String?, String?, String?, String?) -> Unit,
    onPointClick: (CollectionPoint) -> Unit,
    onFavoriteClick: (CollectionPoint) -> Unit,
    onLocationClick: () -> Unit,
    onLocationFound: (Double, Double) -> Unit,
    onProfileSaveClick: (String) -> Unit,
    onBiometricToggle: (Boolean) -> Unit,
    onDeleteAccountClick: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var section by remember { mutableStateOf(ClienteSection.Mapa) }
    var selectedMaterials by remember { mutableStateOf(emptySet<String>()) }
    var nome by remember { mutableStateOf("") }
    var cidade by remember { mutableStateOf("") }
    var uf by remember { mutableStateOf("") }
    var notificationEnabled by remember { mutableStateOf(context.hasNotificationPermission()) }
    var notificationStatus by remember {
        mutableStateOf(if (notificationEnabled) "Notificacoes ativadas" else "Ative notificacoes para novos pontos.")
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            notificationEnabled = granted
            notificationStatus = if (granted) {
                "Notificacoes ativadas."
            } else {
                "Permissao de notificacao negada."
            }
        }
    )
    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (granted) {
                context.findLastKnownLocation()?.let {
                    onLocationFound(it.latitude, it.longitude)
                }
            }
        }
    )

    LaunchedEffect(Unit) {
        if (uiState.currentLat == null || uiState.currentLng == null) {
            if (context.hasLocationPermission()) {
                context.findLastKnownLocation()?.let {
                    onLocationFound(it.latitude, it.longitude)
                }
            } else {
                locationLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    val favoritePoints = uiState.clientPoints.filter { it.pointId in uiState.favoriteIds }
    val filteredPoints = remember(uiState.clientPoints, selectedMaterials) {
        if (selectedMaterials.isEmpty()) {
            uiState.clientPoints
        } else {
            uiState.clientPoints.filter { point ->
                point.displayMaterials.any { material ->
                    material.toMaterialKey() in selectedMaterials
                }
            }
        }
    }
    val sortedPoints = remember(filteredPoints, uiState.currentLat, uiState.currentLng) {
        val lat = uiState.currentLat
        val lng = uiState.currentLng
        if (lat == null || lng == null) {
            filteredPoints
        } else {
            filteredPoints.sortedBy { point ->
                if (point.lat != null && point.lng != null) {
                    calculateDistanceKm(lat, lng, point.lat, point.lng)
                } else {
                    Double.MAX_VALUE
                }
            }
        }
    }

    fun openRoute(point: CollectionPoint) {
        val lat = point.lat
        val lng = point.lng
        if (lat != null && lng != null) {
            uriHandler.openUri("https://www.google.com/maps/dir/?api=1&destination=$lat,$lng")
        }
    }

    fun requestNotifications() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            notificationEnabled = true
            notificationStatus = "Notificacoes ativadas."
            return
        }

        if (context.hasNotificationPermission()) {
            notificationEnabled = true
            notificationStatus = "Notificacoes ja estao ativadas."
        } else {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            ClienteMapHeader(
                notificationEnabled = notificationEnabled,
                onNotificationClick = ::requestNotifications,
                onFavoritesClick = { section = ClienteSection.Favoritos },
                onProfileClick = { section = ClienteSection.Perfil },
                onMapClick = { section = ClienteSection.Mapa },
                onLogoutClick = onLogoutClick
            )

            when (section) {
                ClienteSection.Mapa -> ClienteMapContent(
                    uiState = uiState,
                    points = sortedPoints,
                    selectedMaterials = selectedMaterials,
                    nome = nome,
                    cidade = cidade,
                    uf = uf,
                    notificationStatus = notificationStatus,
                    onNomeChange = { nome = it },
                    onCidadeChange = { cidade = it },
                    onUfChange = { uf = it },
                    onToggleMaterial = { material ->
                        selectedMaterials = if (material in selectedMaterials) {
                            selectedMaterials - material
                        } else {
                            selectedMaterials + material
                        }
                    },
                    onClearMaterials = { selectedMaterials = emptySet() },
                    onSearchClick = { onSearchClick(null, nome, cidade, uf) },
                    onLocationClick = onLocationClick,
                    onPointClick = onPointClick,
                    onFavoriteClick = onFavoriteClick,
                    onRouteClick = ::openRoute
                )

                ClienteSection.Favoritos -> ClienteFavoritesContent(
                    points = favoritePoints,
                    onBackClick = { section = ClienteSection.Mapa },
                    onPointClick = onPointClick,
                    onFavoriteClick = onFavoriteClick,
                    onRouteClick = ::openRoute
                )

                ClienteSection.Perfil -> ClienteProfileContent(
                    uiState = uiState,
                    notificationEnabled = notificationEnabled,
                    onBackClick = { section = ClienteSection.Mapa },
                    onNotificationClick = ::requestNotifications,
                    onLogoutClick = onLogoutClick,
                    onProfileSaveClick = onProfileSaveClick,
                    onBiometricToggle = onBiometricToggle,
                    onDeleteAccountClick = onDeleteAccountClick
                )
            }
        }
    }
}

@Composable
private fun ClienteMapHeader(
    notificationEnabled: Boolean,
    onNotificationClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onProfileClick: () -> Unit,
    onMapClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(EcoSurface)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EcoAppIcon(size = 32)
            Text(
                text = "EcoPonto",
                color = EcoText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            HeaderActionButton(
                icon = Icons.Filled.Map,
                contentDescription = "Mapa",
                onClick = onMapClick
            )
            HeaderActionButton(
                icon = if (notificationEnabled) Icons.Filled.Notifications else Icons.Filled.NotificationsOff,
                contentDescription = if (notificationEnabled) "Notificacoes ativadas" else "Ativar notificacoes",
                onClick = onNotificationClick,
                active = notificationEnabled
            )
            HeaderActionButton(
                icon = Icons.Filled.Favorite,
                contentDescription = "Favoritos",
                onClick = onFavoritesClick
            )
            HeaderActionButton(
                icon = Icons.Filled.Person,
                contentDescription = "Meu perfil",
                onClick = onProfileClick
            )
            HeaderActionButton(
                icon = Icons.Filled.Logout,
                contentDescription = "Sair",
                onClick = onLogoutClick
            )
        }
    }
}

@Composable
private fun HeaderActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    active: Boolean = false
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(34.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) EcoGreen else EcoMutedText,
            modifier = Modifier
                .size(32.dp)
                .background(
                    color = if (active) EcoGreenLight else EcoSurface,
                    shape = RoundedCornerShape(6.dp)
                )
                .padding(7.dp)
        )
    }
}

@Composable
private fun ClienteMapContent(
    uiState: EcopontoUiState,
    points: List<CollectionPoint>,
    selectedMaterials: Set<String>,
    nome: String,
    cidade: String,
    uf: String,
    notificationStatus: String,
    onNomeChange: (String) -> Unit,
    onCidadeChange: (String) -> Unit,
    onUfChange: (String) -> Unit,
    onToggleMaterial: (String) -> Unit,
    onClearMaterials: () -> Unit,
    onSearchClick: () -> Unit,
    onLocationClick: () -> Unit,
    onPointClick: (CollectionPoint) -> Unit,
    onFavoriteClick: (CollectionPoint) -> Unit,
    onRouteClick: (CollectionPoint) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            FilterPanel(
                selectedMaterials = selectedMaterials,
                nome = nome,
                cidade = cidade,
                uf = uf,
                onNomeChange = onNomeChange,
                onCidadeChange = onCidadeChange,
                onUfChange = onUfChange,
                onToggleMaterial = onToggleMaterial,
                onClearMaterials = onClearMaterials,
                onSearchClick = onSearchClick,
                onLocationClick = onLocationClick
            )
        }

        item {
            StatusBar(
                count = points.size,
                locationAvailable = uiState.currentLat != null && uiState.currentLng != null,
                notificationStatus = notificationStatus
            )
        }

        uiState.error?.let { error ->
            item {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (uiState.loading) {
            item {
                CircularProgressIndicator(color = EcoGreen)
            }
        }

        if (!uiState.loading && points.isEmpty()) {
            item {
                EmptyState("Nenhum ponto encontrado com os filtros selecionados.")
            }
        }

        items(points, key = { it.pointId }) { point ->
            val distance = uiState.currentLat?.let { lat ->
                uiState.currentLng?.let { lng ->
                    if (point.lat != null && point.lng != null) {
                        calculateDistanceKm(lat, lng, point.lat, point.lng)
                    } else {
                        null
                    }
                }
            }
            CollectionPointCard(
                point = point,
                distanceKm = distance,
                isFavorite = point.pointId in uiState.favoriteIds,
                onClick = { onPointClick(point) },
                onFavoriteClick = { onFavoriteClick(point) },
                onRouteClick = { onRouteClick(point) }
            )
        }
    }
}

@Composable
private fun FilterPanel(
    selectedMaterials: Set<String>,
    nome: String,
    cidade: String,
    uf: String,
    onNomeChange: (String) -> Unit,
    onCidadeChange: (String) -> Unit,
    onUfChange: (String) -> Unit,
    onToggleMaterial: (String) -> Unit,
    onClearMaterials: () -> Unit,
    onSearchClick: () -> Unit,
    onLocationClick: () -> Unit
) {
    EcoCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Filtrar por material",
                color = EcoText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (selectedMaterials.isNotEmpty()) {
                Text(
                    text = "Limpar",
                    color = EcoGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onClearMaterials)
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CLIENT_MATERIALS, key = { it.key }) { option ->
                MaterialChip(
                    label = option.label,
                    selected = option.key in selectedMaterials,
                    onClick = { onToggleMaterial(option.key) }
                )
            }
        }

        EcoTextField(
            value = nome,
            onValueChange = onNomeChange,
            label = "Nome do ponto"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EcoTextField(
                value = cidade,
                onValueChange = onCidadeChange,
                modifier = Modifier.weight(1f),
                label = "Cidade"
            )
            EcoTextField(
                value = uf,
                onValueChange = onUfChange,
                modifier = Modifier.weight(1f),
                label = "UF"
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EcoPrimaryButton(
                onClick = onSearchClick,
                modifier = Modifier.weight(1f)
            ) {
                Text("Buscar")
            }
            EcoSecondaryButton(
                onClick = onLocationClick,
                modifier = Modifier.weight(1f)
            ) {
                Text("Localizacao")
            }
        }
    }
}

@Composable
private fun MaterialChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) EcoGreen else EcoSurface,
            contentColor = if (selected) Color.White else EcoMutedText
        ),
        border = if (selected) null else BorderStroke(1.dp, EcoBorder)
    ) {
        Text("R", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun StatusBar(
    count: Int,
    locationAvailable: Boolean,
    notificationStatus: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(EcoSurface, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$count ponto${if (count == 1) "" else "s"} encontrado${if (count == 1) "" else "s"}",
            color = EcoMutedText,
            fontSize = 12.sp
        )
        Text(
            text = if (locationAvailable) notificationStatus else "Localizacao nao disponivel",
            color = if (locationAvailable) EcoMutedText else EcoAccent,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun ClienteFavoritesContent(
    points: List<CollectionPoint>,
    onBackClick: () -> Unit,
    onPointClick: (CollectionPoint) -> Unit,
    onFavoriteClick: (CollectionPoint) -> Unit,
    onRouteClick: (CollectionPoint) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Meus Favoritos",
                onBackClick = onBackClick
            )
        }

        if (points.isEmpty()) {
            item {
                EmptyState("Nenhum favorito salvo ainda. Toque no coracao nos cards para salvar pontos.")
            }
        }

        items(points, key = { it.pointId }) { point ->
            CollectionPointCard(
                point = point,
                distanceKm = null,
                isFavorite = true,
                onClick = { onPointClick(point) },
                onFavoriteClick = { onFavoriteClick(point) },
                onRouteClick = { onRouteClick(point) }
            )
        }
    }
}

@Composable
private fun ClienteProfileContent(
    uiState: EcopontoUiState,
    notificationEnabled: Boolean,
    onBackClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onProfileSaveClick: (String) -> Unit,
    onBiometricToggle: (Boolean) -> Unit,
    onDeleteAccountClick: () -> Unit
) {
    val context = LocalContext.current
    var nome by remember { mutableStateOf(uiState.session?.user?.nome.orEmpty()) }
    val email = uiState.session?.user?.email.orEmpty()
    var confirmingSave by remember { mutableStateOf(false) }
    var confirmingLogout by remember { mutableStateOf(false) }
    var confirmingDelete by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.session?.user?.nome) {
        nome = uiState.session?.user?.nome.orEmpty()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SectionHeader(title = "Meu Perfil", onBackClick = onBackClick) }

        item {
            EcoCard {
                Text("Informacoes", color = EcoText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                EcoTextField(value = nome, onValueChange = { nome = it }, label = "Nome")
                Text("Email", color = EcoText, fontSize = 14.sp)
                Text(
                    text = email.ifBlank { "Email nao informado" },
                    color = EcoMutedText,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                )
                Text("O email nao pode ser alterado", color = EcoMutedText, fontSize = 12.sp)
                EcoPrimaryButton(
                    onClick = { confirmingSave = true },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.loading
                ) {
                    Text(if (uiState.loading) "Salvando..." else "Salvar alteracoes")
                }
            }
        }

        item {
            EcoCard {
                Text("Seguranca e Notificacoes", color = EcoText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                EcoSecondaryButton(
                    onClick = {
                        val next = !uiState.biometricEnabled
                        onBiometricToggle(next)
                        Toast.makeText(context, if (next) "Biometria ativada." else "Biometria desativada.", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Fingerprint, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (uiState.biometricEnabled) "Desativar Biometria" else "Ativar Login Biometrico")
                }
                EcoSecondaryButton(onClick = onNotificationClick, modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        imageVector = if (notificationEnabled) Icons.Filled.Notifications else Icons.Filled.NotificationsOff,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (notificationEnabled) "Notificacoes ativadas" else "Ativar Notificacoes")
                }
                EcoSecondaryButton(onClick = { confirmingLogout = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sair da Conta")
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = EcoSurface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        Text("Zona de perigo", color = MaterialTheme.colorScheme.error, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        text = "Ao excluir sua conta, todos os seus dados serao removidos permanentemente.",
                        color = EcoMutedText,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Button(
                        onClick = { confirmingDelete = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = Color.White)
                    ) { Text("Excluir Conta") }
                }
            }
        }

        item {
            uiState.message?.let { Text(text = it, color = EcoGreen) }
            uiState.error?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }
        }
    }

    ClienteConfirmDialog(
        open = confirmingSave,
        title = "Salvar alteracoes?",
        description = "Seus dados pessoais serao atualizados.",
        onConfirm = {
            confirmingSave = false
            onProfileSaveClick(nome)
        },
        onCancel = { confirmingSave = false }
    )

    ClienteConfirmDialog(
        open = confirmingLogout,
        title = "Sair da conta",
        description = "Tem certeza que deseja sair?",
        onConfirm = {
            confirmingLogout = false
            onLogoutClick()
        },
        onCancel = { confirmingLogout = false }
    )

    ClienteConfirmDialog(
        open = confirmingDelete,
        title = "Excluir conta?",
        description = "Esta acao e irreversivel. Todos os seus dados serao removidos permanentemente.",
        onConfirm = {
            confirmingDelete = false
            onDeleteAccountClick()
        },
        onCancel = { confirmingDelete = false },
        destructive = true
    )
}

@Composable
private fun ClienteConfirmDialog(
    open: Boolean,
    title: String,
    description: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    destructive: Boolean = false
) {
    if (!open) return

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(title) },
        text = { Text(description) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = if (destructive) MaterialTheme.colorScheme.error else EcoGreen)
            ) { Text("Confirmar") }
        },
        dismissButton = {
            TextButton(
                onClick = onCancel,
                colors = ButtonDefaults.textButtonColors(contentColor = EcoMutedText)
            ) { Text("Cancelar") }
        }
    )
}
@Composable
private fun SectionHeader(
    title: String,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconButton(onClick = onBackClick) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar", tint = EcoMutedText)
        }
        Text(
            text = title,
            color = EcoText,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PointDetailScreen(
    uiState: EcopontoUiState,
    onBackClick: () -> Unit,
    onFavoriteClick: (CollectionPoint) -> Unit,
    onLocationClick: () -> Unit
) {
    val point = uiState.selectedPoint
    val uriHandler = LocalUriHandler.current

    fun openRoute(point: CollectionPoint) {
        val lat = point.lat
        val lng = point.lng
        if (lat != null && lng != null) {
            uriHandler.openUri("https://www.google.com/maps/dir/?api=1&destination=$lat,$lng")
        }
    }

    Scaffold { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar", tint = EcoMutedText)
                }
            }

            if (uiState.loading || point == null) {
                item {
                    CircularProgressIndicator(color = EcoGreen)
                    uiState.error?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error)
                    }
                }
            } else {
                item {
                    EcoPointImage(
                        imageUrl = point.displayImage,
                        height = 220.dp,
                        contentDescription = "Imagem de ${point.displayName}"
                    )
                }
                item {
                    Text(
                        text = point.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(point.displayAddress, color = EcoMutedText)
                }
                item {
                    EcoCard {
                        Text("Materiais: ${point.displayMaterials.joinToString().ifBlank { "Nao informado" }}")
                        Text("Horario: ${point.displayHours()}")
                        point.displayCooperativaName?.let { Text("Cooperativa: $it") }
                        if (point.lat != null && point.lng != null) {
                            Text("Coordenadas: ${point.lat}, ${point.lng}")
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EcoPrimaryButton(
                            onClick = { openRoute(point) },
                            modifier = Modifier.weight(1f),
                            enabled = point.lat != null && point.lng != null
                        ) {
                            Text("Tracar rota")
                        }
                        EcoSecondaryButton(
                            onClick = { onFavoriteClick(point) },
                            modifier = Modifier.weight(1f)
                        ) {
                            val isFavorite = point.pointId in uiState.favoriteIds
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = null,
                                tint = if (isFavorite) EcoAccent else EcoMutedText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            val label = if (isFavorite) "Remover" else "Favoritar"
                            Text(label)
                        }
                    }
                }
                item {
                    EcoSecondaryButton(
                        onClick = onLocationClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Atualizar localizacao")
                    }
                }
            }
        }
    }
}

@Composable
fun CollectionPointCard(
    point: CollectionPoint,
    distanceKm: Double?,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onRouteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = EcoSurface),
        border = BorderStroke(1.dp, EcoBorder)
    ) {
        EcoPointImage(
            imageUrl = point.displayImage,
            height = 128.dp,
            contentDescription = "Imagem de ${point.displayName}"
        )

        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = point.displayName,
                color = EcoText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            InfoRow(icon = Icons.Filled.LocationOn, text = point.displayAddress)
            InfoRow(icon = Icons.Filled.AccessTime, text = point.displayHours())
            distanceKm?.let {
                Text(
                    text = formatDistance(it),
                    color = EcoGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                items(point.displayMaterials, key = { it }) { material ->
                    MaterialBadge(material)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onRouteClick,
                    enabled = point.lat != null && point.lng != null,
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EcoGreen,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Navigation,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Tracar rota", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }

                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .size(38.dp)
                        .background(EcoSurface, RoundedCornerShape(6.dp))
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remover dos favoritos" else "Adicionar aos favoritos",
                        tint = if (isFavorite) EcoAccent else EcoMutedText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = EcoMutedText,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = text,
            color = EcoMutedText,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun MaterialBadge(material: String) {
    val normalized = material.toMaterialKey()
    val (background, foreground) = materialBadgeColors(normalized)
    Text(
        text = materialLabel(normalized),
        color = foreground,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .background(background, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
private fun EmptyState(message: String) {
    EcoCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = message,
                color = EcoMutedText,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun CardBlock(content: @Composable ColumnScope.() -> Unit) {
    EcoCard(content = content)
}

@Composable
fun DashboardHeader(
    title: String,
    subtitle: String,
    onLogoutClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            EcoBadge(text = title)
            Text(
                text = subtitle,
                modifier = Modifier.padding(top = 14.dp),
                color = EcoText,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "EcoPonto",
                style = MaterialTheme.typography.bodyMedium,
                color = EcoMutedText
            )
        }
        EcoSecondaryButton(onClick = onLogoutClick) {
            Text("Sair")
        }
    }
}

@Composable
fun RoleIntro(
    badge: String,
    title: String,
    subtitle: String,
    actionText: String,
    onActionClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        EcoSecondaryButton(onClick = onActionClick) {
            Text(actionText)
        }
        EcoBadge(text = badge)
        Text(
            text = title,
            color = EcoText,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = subtitle,
            color = EcoMutedText,
            fontSize = 16.sp,
            lineHeight = 24.sp
        )
    }
}

fun CollectionPoint.displayHours(): String {
    val rawHours = hours?.takeIf { it.isNotBlank() }
    if (rawHours != null) {
        val parsed = runCatching { JsonParser.parseString(rawHours) }.getOrNull()
        return if (parsed != null && parsed.isJsonObject) {
            formatSchedule(parsed)
        } else {
            rawHours
        }
    }

    val json = horario ?: return "Nao informado"
    return when {
        json.isJsonPrimitive -> {
            val value = json.asString
            val parsed = runCatching { JsonParser.parseString(value) }.getOrNull()
            if (parsed != null && parsed.isJsonObject) formatSchedule(parsed) else value
        }
        json.isJsonObject -> formatSchedule(json)
        else -> json.toString()
    }
}

private data class DayInfo(
    val key: String,
    val label: String
)

private data class ScheduleGroup(
    val days: MutableList<DayInfo>,
    val start: String,
    val end: String
)

private val WEEK_DAYS = listOf(
    DayInfo("seg", "Seg"),
    DayInfo("ter", "Ter"),
    DayInfo("qua", "Qua"),
    DayInfo("qui", "Qui"),
    DayInfo("sex", "Sex"),
    DayInfo("sab", "Sab"),
    DayInfo("dom", "Dom")
)

private fun formatSchedule(json: JsonElement): String {
    if (!json.isJsonObject) return json.toString()

    val obj = json.asJsonObject
    val groups = mutableListOf<ScheduleGroup>()

    WEEK_DAYS.forEachIndexed { index, day ->
        val dayData = obj.get(day.key)?.takeIf { it.isJsonObject }?.asJsonObject ?: return@forEachIndexed
        if (dayData.get("aberto")?.asBoolean == false) return@forEachIndexed

        val start = dayData.get("inicio")?.asString
            ?: dayData.get("open")?.asString
            ?: ""
        val end = dayData.get("fim")?.asString
            ?: dayData.get("close")?.asString
            ?: ""

        if (start.isBlank() && end.isBlank()) return@forEachIndexed

        val lastGroup = groups.lastOrNull()
        val previousDay = lastGroup?.days?.lastOrNull()
        val previousIndex = WEEK_DAYS.indexOfFirst { it.key == previousDay?.key }
        val isSequential = previousIndex + 1 == index

        if (lastGroup != null && lastGroup.start == start && lastGroup.end == end && isSequential) {
            lastGroup.days.add(day)
        } else {
            groups.add(ScheduleGroup(mutableListOf(day), start, end))
        }
    }

    return groups.joinToString(" | ") { group ->
        val dayText = if (group.days.size == 1) {
            group.days.first().label
        } else {
            "${group.days.first().label} - ${group.days.last().label}"
        }
        "$dayText: ${group.start} - ${group.end}"
    }.ifBlank { "Horario nao informado" }
}

private fun Context.hasNotificationPermission(): Boolean {
    return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
}

private fun Context.hasLocationPermission(): Boolean {
    return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
}

@Suppress("MissingPermission")
private fun Context.findLastKnownLocation(): Location? {
    val manager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
    return providers
        .filter { provider -> runCatching { manager.isProviderEnabled(provider) }.getOrDefault(false) }
        .mapNotNull { provider -> runCatching { manager.getLastKnownLocation(provider) }.getOrNull() }
        .maxByOrNull { it.time }
}

private fun calculateDistanceKm(
    lat1: Double,
    lng1: Double,
    lat2: Double,
    lng2: Double
): Double {
    val earthRadius = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLng / 2) * sin(dLng / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return earthRadius * c
}

private fun formatDistance(distanceKm: Double): String {
    return if (distanceKm < 1) {
        "${(distanceKm * 1000).toInt()}m"
    } else {
        String.format("%.1fkm", distanceKm)
    }
}

private fun materialLabel(material: String): String {
    return when (material.toMaterialKey()) {
        "plastico" -> "Plastico"
        "vidro" -> "Vidro"
        "papel" -> "Papel"
        "metal" -> "Metal"
        "eletronico" -> "Eletronico"
        "oleo" -> "Oleo"
        else -> material.replaceFirstChar { it.uppercase() }
    }
}

private fun materialBadgeColors(material: String): Pair<Color, Color> {
    return when (material.toMaterialKey()) {
        "plastico" -> Color(0xFFFEE2E2) to Color(0xFFB91C1C)
        "vidro" -> Color(0xFFE0F2FE) to Color(0xFF0369A1)
        "papel" -> Color(0xFFFEF3C7) to Color(0xFF92400E)
        "metal" -> Color(0xFFE2E8F0) to Color(0xFF334155)
        "eletronico" -> Color(0xFFF3E8FF) to Color(0xFF7E22CE)
        "oleo" -> Color(0xFFFEF9C3) to Color(0xFF854D0E)
        else -> Color(0xFFE2E8F0) to Color(0xFF334155)
    }
}

private fun String.toMaterialKey(): String {
    val withoutAccent = Normalizer.normalize(this.lowercase(), Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "")
    return when {
        withoutAccent.contains("plastico") -> "plastico"
        withoutAccent.contains("vidro") -> "vidro"
        withoutAccent.contains("papel") -> "papel"
        withoutAccent.contains("metal") -> "metal"
        withoutAccent.contains("eletron") -> "eletronico"
        withoutAccent.contains("oleo") -> "oleo"
        else -> withoutAccent.trim()
    }
}

