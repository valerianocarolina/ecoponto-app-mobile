package com.ecoponto.mobile.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ecoponto.mobile.model.CollectionPoint
import com.ecoponto.mobile.model.PointInput
import com.ecoponto.mobile.ui.theme.EcoBorder
import com.ecoponto.mobile.ui.theme.EcoGreen
import com.ecoponto.mobile.ui.theme.EcoGreenLight
import com.ecoponto.mobile.ui.theme.EcoMutedText
import com.ecoponto.mobile.ui.theme.EcoSurface
import com.ecoponto.mobile.ui.theme.EcoText
import com.ecoponto.mobile.util.formatCep
import com.ecoponto.mobile.util.formatCnpj
import com.ecoponto.mobile.util.formatPhone
import com.ecoponto.mobile.util.formatUf
import com.ecoponto.mobile.util.onlyDigits
import com.ecoponto.mobile.viewmodel.EcopontoUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.text.Normalizer

private enum class EmpresaSection { Pontos, Formulario, Perfil }

private data class EmpresaDay(
    val key: String,
    val label: String
)

private data class EmpresaDaySchedule(
    val open: String,
    val close: String
)

private val EMPRESA_DAYS = listOf(
    EmpresaDay("seg", "Seg"),
    EmpresaDay("ter", "Ter"),
    EmpresaDay("qua", "Qua"),
    EmpresaDay("qui", "Qui"),
    EmpresaDay("sex", "Sex"),
    EmpresaDay("sab", "Sab"),
    EmpresaDay("dom", "Dom")
)

private val EMPRESA_MATERIALS = listOf(
    "plastico" to "Plastico",
    "vidro" to "Vidro",
    "papel" to "Papel",
    "metal" to "Metal",
    "eletronico" to "Eletronico",
    "oleo" to "Oleo"
)

@Composable
fun EmpresaScreen(
    uiState: EcopontoUiState,
    onLogoutClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onProfileSaveClick: (String, String, String) -> Unit,
    onCreatePointClick: (PointInput, Uri?) -> Unit,
    onUpdatePointClick: (String, PointInput, Uri?) -> Unit,
    onLoadPointForEdit: (String, (CollectionPoint?) -> Unit) -> Unit,
    onDeletePointClick: (String) -> Unit,
    onGalleryClick: () -> Unit,
    onBiometricToggle: (Boolean) -> Unit,
    onDeleteAccountClick: () -> Unit
) {
    var section by remember { mutableStateOf(EmpresaSection.Pontos) }
    var nomePerfil by remember { mutableStateOf("") }
    var emailPerfil by remember { mutableStateOf("") }
    var telefonePerfil by remember { mutableStateOf("") }
    var documentoPerfil by remember { mutableStateOf("") }
    var pointInput by remember { mutableStateOf(PointInput()) }
    var editingPointId by remember { mutableStateOf<String?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedMaterials by remember { mutableStateOf(emptySet<String>()) }
    var pointSchedule by remember { mutableStateOf(emptyEmpresaSchedule()) }
    var confirmingLogout by remember { mutableStateOf(false) }
    var pointPendingDelete by remember { mutableStateOf<CollectionPoint?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { selectedImageUri = it }
    )
    LaunchedEffect(uiState.empresaProfile?.email, uiState.empresaProfile?.nome) {
        nomePerfil = uiState.empresaProfile?.nome.orEmpty()
        emailPerfil = uiState.empresaProfile?.email.orEmpty()
        telefonePerfil = formatPhone(uiState.empresaProfile?.telefone.orEmpty())
        documentoPerfil = formatCnpj(uiState.empresaProfile?.documento.orEmpty())
    }

    fun resetForm() {
        editingPointId = null
        pointInput = PointInput()
        selectedMaterials = emptySet()
        pointSchedule = emptyEmpresaSchedule()
        selectedImageUri = null
    }

    fun startCreate() {
        resetForm()
        section = EmpresaSection.Formulario
    }

    fun startEdit(point: CollectionPoint) {
        val pointId = point.pointId
        if (pointId.isBlank()) return

        onLoadPointForEdit(pointId) { loadedPoint ->
            val source = loadedPoint ?: point
            editingPointId = pointId
            pointInput = PointInput(
                nome = source.displayName,
                cep = source.cep.orEmpty(),
                logradouro = source.logradouro.orEmpty(),
                numero = source.numero.orEmpty(),
                bairro = source.bairro.orEmpty(),
                cidade = source.cidade.orEmpty(),
                uf = source.uf.orEmpty(),
                endereco = source.displayAddress,
                lat = source.lat?.toString().orEmpty(),
                lng = source.lng?.toString().orEmpty(),
                tags = source.displayMaterials.joinToString(", "),
                horario = rawScheduleFromPoint(source)
            )
            selectedMaterials = source.displayMaterials.map { it.toEmpresaMaterialKey() }.toSet()
            pointSchedule = parseEmpresaScheduleInput(pointInput.horario)
            selectedImageUri = null
            section = EmpresaSection.Formulario
        }
    }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            EmpresaHeader(
                companyName = uiState.empresaProfile?.nome ?: uiState.session?.user?.nome ?: "Minha empresa",
                onNewClick = ::startCreate,
                onProfileClick = { section = EmpresaSection.Perfil },
                onLogoutClick = { confirmingLogout = true }
            )

            when (section) {
                EmpresaSection.Pontos -> EmpresaPointsContent(
                    uiState = uiState,
                    onRefreshClick = onRefreshClick,
                    onCreateClick = ::startCreate,
                    onEditClick = ::startEdit,
                    onDeleteClick = { point -> pointPendingDelete = point }
                )
                EmpresaSection.Formulario -> EmpresaPointFormContent(
                    input = pointInput,
                    editingPointId = editingPointId,
                    selectedMaterials = selectedMaterials,
                    schedule = pointSchedule,
                    imageUri = selectedImageUri,
                    onBackClick = {
                        resetForm()
                        section = EmpresaSection.Pontos
                    },
                    onInputChange = { pointInput = it },
                    onScheduleChange = { pointSchedule = it },
                    onToggleMaterial = { material ->
                        selectedMaterials = if (material in selectedMaterials) {
                            selectedMaterials - material
                        } else {
                            selectedMaterials + material
                        }
                    },
                    onPickImageClick = {
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onGalleryClick = onGalleryClick,
                    onSaveClick = {
                        val payload = pointInput.copy(
                            tags = selectedMaterials.joinToString(", "),
                            horario = scheduleToApiHorario(pointSchedule)
                        )
                        val id = editingPointId
                        if (id == null) onCreatePointClick(payload, selectedImageUri) else onUpdatePointClick(id, payload, selectedImageUri)
                        resetForm()
                        section = EmpresaSection.Pontos
                    }
                )
                EmpresaSection.Perfil -> EmpresaProfileContent(
                    uiState = uiState,
                    nome = nomePerfil,
                    email = emailPerfil,
                    telefone = telefonePerfil,
                    documento = documentoPerfil,
                    biometricEnabled = uiState.biometricEnabled,
                    onNomeChange = { nomePerfil = it },
                    onEmailChange = { emailPerfil = it },
                    onTelefoneChange = { telefonePerfil = it },
                    onBackClick = { section = EmpresaSection.Pontos },
                    onSaveClick = { onProfileSaveClick(nomePerfil, emailPerfil, telefonePerfil) },
                    onBiometricToggle = onBiometricToggle,
                    onLogoutClick = { confirmingLogout = true },
                    onDeleteAccountClick = onDeleteAccountClick
                )
            }
        }
    }

    if (confirmingLogout) {
        AlertDialog(
            onDismissRequest = { confirmingLogout = false },
            title = { Text("Sair da conta") },
            text = { Text("Tem certeza que deseja sair?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmingLogout = false
                        onLogoutClick()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = EcoGreen)
                ) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmingLogout = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = EcoMutedText)
                ) { Text("Cancelar") }
            }
        )
    }

    pointPendingDelete?.let { point ->
        AlertDialog(
            onDismissRequest = { pointPendingDelete = null },
            title = { Text("Deletar ponto de coleta") },
            text = { Text("Tem certeza que deseja deletar este ponto? Esta acao nao pode ser desfeita.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pointPendingDelete = null
                        onDeletePointClick(point.pointId)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(
                    onClick = { pointPendingDelete = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = EcoMutedText)
                ) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun EmpresaHeader(
    companyName: String,
    onNewClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(EcoSurface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EcoAppIcon(size = 32)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text("Meus Pontos", color = EcoText, fontSize = 14.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(companyName, color = EcoMutedText, fontSize = 12.sp, lineHeight = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            EmpresaNewButton(onClick = onNewClick)
            EmpresaHeaderButton(Icons.Filled.Settings, "Perfil da empresa", false, onProfileClick)
            EmpresaHeaderButton(Icons.Filled.Logout, "Sair", false, onLogoutClick)
        }
    }
}


@Composable
private fun EmpresaNewButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(36.dp)
            .width(92.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(EcoGreen)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("Novo", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun EmpresaHeaderButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean = false,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(36.dp)
            .background(if (active) EcoGreenLight else EcoSurface, RoundedCornerShape(8.dp))
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) EcoGreen else EcoMutedText,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun EmpresaPointsContent(
    uiState: EcopontoUiState,
    onRefreshClick: () -> Unit,
    onCreateClick: () -> Unit,
    onEditClick: (CollectionPoint) -> Unit,
    onDeleteClick: (CollectionPoint) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        uiState.error?.let { error -> item { EmpresaErrorCard(message = error, onRetryClick = onRefreshClick) } }
        uiState.message?.let { item { Text(it, color = EcoGreen) } }
        if (uiState.loading && uiState.myPoints.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillParentMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = EcoGreen)
                }
            }
        } else if (uiState.loading) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = EcoGreen, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Atualizando...", color = EcoMutedText, fontSize = 13.sp)
                }
            }
        }

        if (!uiState.loading && uiState.myPoints.isEmpty() && uiState.error == null) {
            item {
                EcoCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = EcoMutedText, modifier = Modifier.size(40.dp))
                        Text("Nenhum ponto cadastrado", color = EcoText, fontWeight = FontWeight.Bold)
                        Text("Adicione seu primeiro ponto de coleta", color = EcoMutedText, fontSize = 13.sp)
                        EcoPrimaryButton(onClick = onCreateClick) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Novo")
                        }
                    }
                }
            }
        }

        items(uiState.myPoints, key = { it.pointId }) { point ->
            EmpresaPointCard(
                point = point,
                onEditClick = { onEditClick(point) },
                onDeleteClick = { onDeleteClick(point) }
            )
        }
    }
}

@Composable
private fun EmpresaErrorCard(
    message: String,
    onRetryClick: () -> Unit
) {
    EcoCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Text(
                    text = "Nao foi possivel carregar agora",
                    color = EcoText,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(message, color = EcoMutedText, fontSize = 13.sp)
            EcoSecondaryButton(onClick = onRetryClick) {
                Text("Tentar novamente")
            }
        }
    }
}
@Composable
private fun EmpresaPointFormContent(
    input: PointInput,
    editingPointId: String?,
    selectedMaterials: Set<String>,
    schedule: Map<String, EmpresaDaySchedule?>,
    imageUri: Uri?,
    onBackClick: () -> Unit,
    onInputChange: (PointInput) -> Unit,
    onScheduleChange: (Map<String, EmpresaDaySchedule?>) -> Unit,
    onToggleMaterial: (String) -> Unit,
    onPickImageClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var confirmingSave by remember { mutableStateOf(false) }
    var cepLoading by remember { mutableStateOf(false) }

    fun lookupCep(maskedCep: String) {
        val digits = onlyDigits(maskedCep)
        if (digits.length != 8) return

        cepLoading = true
        scope.launch {
            val address = withContext(Dispatchers.IO) {
                runCatching {
                    val json = JSONObject(URL("https://viacep.com.br/ws/$digits/json/").readText())
                    if (json.optBoolean("erro", false)) {
                        null
                    } else {
                        ViaCepAddress(
                            logradouro = json.optString("logradouro"),
                            bairro = json.optString("bairro"),
                            cidade = json.optString("localidade"),
                            uf = json.optString("uf")
                        )
                    }
                }.getOrNull()
            }
            cepLoading = false

            if (address == null) {
                Toast.makeText(context, "CEP nao encontrado.", Toast.LENGTH_SHORT).show()
            } else {
                onInputChange(
                    input.copy(
                        cep = formatCep(digits),
                        logradouro = address.logradouro,
                        bairro = address.bairro,
                        cidade = address.cidade,
                        uf = formatUf(address.uf)
                    )
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EmpresaSectionHeader(
                title = if (editingPointId == null) "Novo Ponto de Coleta" else "Editar Ponto",
                icon = Icons.Filled.LocationOn,
                onBackClick = onBackClick
            )
        }
        item {
            EcoCard {
                EcoTextField(input.nome, { onInputChange(input.copy(nome = it)) }, "Nome do ponto", placeholder = "EcoPonto Centro")
                EcoMaskedTextField(
                    value = input.cep,
                    onValueChange = { masked ->
                        onInputChange(input.copy(cep = masked))
                        lookupCep(masked)
                    },
                    label = "CEP",
                    formatter = ::formatCep,
                    placeholder = "00000-000"
                )
                if (cepLoading) {
                    Text("Buscando endereco...", color = EcoMutedText, fontSize = 12.sp)
                }
                EcoTextField(input.logradouro, { onInputChange(input.copy(logradouro = it)) }, "Logradouro", placeholder = "Rua, avenida...")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EcoTextField(input.numero, { onInputChange(input.copy(numero = it)) }, "Numero", placeholder = "123", modifier = Modifier.weight(0.8f))
                    EcoTextField(input.bairro, { onInputChange(input.copy(bairro = it)) }, "Bairro", placeholder = "Centro", modifier = Modifier.weight(1.2f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EcoTextField(input.cidade, { onInputChange(input.copy(cidade = it)) }, "Cidade", modifier = Modifier.weight(1f))
                    EcoTextField(input.uf, { onInputChange(input.copy(uf = formatUf(it))) }, "UF", modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EcoTextField(input.lat, { onInputChange(input.copy(lat = it)) }, "Latitude", modifier = Modifier.weight(1f))
                    EcoTextField(input.lng, { onInputChange(input.copy(lng = it)) }, "Longitude", modifier = Modifier.weight(1f))
                }
                Text("Materiais aceitos", color = EcoText, fontSize = 14.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(EMPRESA_MATERIALS, key = { it.first }) { (key, label) ->
                        EmpresaMaterialChip(key, label, key in selectedMaterials) { onToggleMaterial(key) }
                    }
                }
                Text("Horario de funcionamento", color = EcoText, fontSize = 14.sp)
                EmpresaHoursSchedule(
                    schedule = schedule,
                    onChange = onScheduleChange
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EcoSecondaryButton(onClick = onPickImageClick, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (imageUri == null) "Imagem" else "Selecionada", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    EcoSecondaryButton(onClick = onGalleryClick, modifier = Modifier.weight(1f)) { Text("Galeria") }
                }
                imageUri?.let { EcoPointImage(imageUrl = it.toString(), height = 180.dp, contentDescription = "Imagem selecionada") }
                EcoPrimaryButton(onClick = {
                    val missingRequired = input.nome.isBlank() || input.cep.isBlank() || input.logradouro.isBlank() || input.bairro.isBlank() || input.cidade.isBlank() || input.uf.isBlank() || selectedMaterials.isEmpty()
                    if (missingRequired) {
                        Toast.makeText(context, "Preencha os campos obrigatorios.", Toast.LENGTH_SHORT).show()
                    } else {
                        confirmingSave = true
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (editingPointId == null) "Cadastrar ponto" else "Atualizar ponto")
                }
            }
        }
    }

    if (confirmingSave) {
        AlertDialog(
            onDismissRequest = { confirmingSave = false },
            title = { Text(if (editingPointId == null) "Criar ponto de coleta" else "Salvar alteracoes") },
            text = { Text(if (editingPointId == null) "Tem certeza que deseja criar este ponto de coleta?" else "Tem certeza que deseja salvar as alteracoes neste ponto?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmingSave = false
                        onSaveClick()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = EcoGreen)
                ) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmingSave = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = EcoMutedText)
                ) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun EmpresaHoursSchedule(
    schedule: Map<String, EmpresaDaySchedule?>,
    onChange: (Map<String, EmpresaDaySchedule?>) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        EMPRESA_DAYS.forEach { day ->
            val active = schedule[day.key]
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.width(82.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Checkbox(
                        checked = active != null,
                        onCheckedChange = {
                            onChange(schedule + (day.key to if (active == null) EmpresaDaySchedule("08", "18") else null))
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = EcoGreen,
                            uncheckedColor = EcoBorder,
                            checkmarkColor = Color.White
                        )
                    )
                    Text(day.label, color = EcoText, fontSize = 13.sp)
                }

                EmpresaHourInput(
                    value = active?.open.orEmpty(),
                    enabled = active != null,
                    placeholder = "08",
                    onValueChange = { hour ->
                        val current = active ?: EmpresaDaySchedule("", "18")
                        onChange(schedule + (day.key to current.copy(open = hour)))
                    }
                )
                Text("h as", color = EcoMutedText, fontSize = 12.sp)
                EmpresaHourInput(
                    value = active?.close.orEmpty(),
                    enabled = active != null,
                    placeholder = "18",
                    onValueChange = { hour ->
                        val current = active ?: EmpresaDaySchedule("08", "")
                        onChange(schedule + (day.key to current.copy(close = hour)))
                    }
                )
                Text("h", color = EcoMutedText, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun EmpresaHourInput(
    value: String,
    enabled: Boolean,
    placeholder: String,
    onValueChange: (String) -> Unit
) {
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter { char -> char.isDigit() }.take(2)) },
        enabled = enabled,
        modifier = Modifier.width(56.dp),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center),
        placeholder = { Text(placeholder, color = EcoMutedText, fontSize = 13.sp) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(6.dp),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EcoGreen,
            unfocusedBorderColor = EcoBorder,
            disabledBorderColor = EcoBorder.copy(alpha = 0.5f),
            focusedContainerColor = MaterialTheme.colorScheme.background,
            unfocusedContainerColor = MaterialTheme.colorScheme.background,
            disabledContainerColor = MaterialTheme.colorScheme.background,
            disabledTextColor = EcoMutedText.copy(alpha = 0.45f),
            cursorColor = EcoGreen
        )
    )
}
private data class ViaCepAddress(
    val logradouro: String,
    val bairro: String,
    val cidade: String,
    val uf: String
)

@Composable
private fun EmpresaProfileContent(
    uiState: EcopontoUiState,
    nome: String,
    email: String,
    telefone: String,
    documento: String,
    biometricEnabled: Boolean,
    onNomeChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onTelefoneChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit,
    onBiometricToggle: (Boolean) -> Unit,
    onLogoutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit
) {
    val context = LocalContext.current
    var confirmingDelete by remember { mutableStateOf(false) }
    var confirmingSave by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { EmpresaSectionHeader("Dados da Empresa", Icons.Filled.Business, onBackClick) }
        item {
            EcoCard {
                Text("Informacoes", color = EcoText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                EcoTextField(nome, onNomeChange, "Nome da empresa")
                ReadOnlyProfileField(label = "CNPJ", value = documento.ifBlank { "CNPJ nao informado" })
                EcoMaskedTextField(
                    value = telefone,
                    onValueChange = onTelefoneChange,
                    label = "Telefone",
                    formatter = ::formatPhone,
                    placeholder = "(00) 00000-0000"
                )
                EcoTextField(email, onEmailChange, "E-mail de contato", placeholder = "contato@empresa.com")
                EcoPrimaryButton(onClick = { confirmingSave = true }, enabled = !uiState.loading, modifier = Modifier.fillMaxWidth()) {
                    Text(if (uiState.loading) "Salvando..." else "Salvar alteracoes")
                }
                EcoSecondaryButton(onClick = {
                    val next = !biometricEnabled
                    onBiometricToggle(next)
                    Toast.makeText(context, if (next) "Biometria ativada." else "Biometria desativada.", Toast.LENGTH_SHORT).show()
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Fingerprint, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (biometricEnabled) "Desativar Biometria" else "Ativar Login Biometrico")
                }
                EcoSecondaryButton(onClick = onLogoutClick, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sair da conta")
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
                        text = "Ao excluir sua conta, todos os pontos de coleta cadastrados serao removidos permanentemente.",
                        color = EcoMutedText,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    DangerButton(onClick = { confirmingDelete = true }, modifier = Modifier.fillMaxWidth()) { Text("Excluir conta") }

                }
            }
        }
        item {
            uiState.message?.let { Text(it, color = EcoGreen) }
            uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }

    if (confirmingSave) {
        AlertDialog(
            onDismissRequest = { confirmingSave = false },
            title = { Text("Salvar alteracoes?") },
            text = { Text("As informacoes do perfil da empresa serao atualizadas.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmingSave = false
                        onSaveClick()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = EcoGreen)
                ) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmingSave = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = EcoMutedText)
                ) { Text("Cancelar") }
            }
        )
    }

    if (confirmingDelete) {
        AlertDialog(
            onDismissRequest = { confirmingDelete = false },
            title = { Text("Excluir conta da empresa?") },
            text = { Text("Esta acao e irreversivel. Todos os pontos de coleta serao removidos permanentemente.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmingDelete = false
                        onDeleteAccountClick()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmingDelete = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = EcoMutedText)
                ) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun ReadOnlyProfileField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = EcoText, fontSize = 14.sp)
        Text(
            text = value,
            color = EcoMutedText,
            fontSize = 14.sp,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                .padding(14.dp)
        )
    }
}

@Composable
private fun DangerButton(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = Color.White),
        content = { content() }
    )
}
@Composable
private fun EmpresaSectionHeader(title: String, icon: ImageVector, onBackClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconButton(onClick = onBackClick) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar", tint = EcoMutedText)
        }
        Icon(icon, contentDescription = null, tint = EcoGreen, modifier = Modifier.size(22.dp))
        Text(title, color = EcoText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EmpresaPointCard(point: CollectionPoint, onEditClick: () -> Unit, onDeleteClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = EcoSurface),
        border = BorderStroke(1.dp, EcoBorder)
    ) {
        EcoPointImage(imageUrl = point.displayImage, height = 160.dp, contentDescription = "Imagem de ${point.displayName}")
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(point.displayName, color = EcoText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    EmpresaInfoRow(Icons.Filled.LocationOn, point.displayAddress)
                    EmpresaInfoRow(Icons.Filled.AccessTime, point.displayHours())
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    EmpresaCardIconButton(Icons.Filled.Edit, "Editar", EcoMutedText, onEditClick)
                    EmpresaCardIconButton(Icons.Filled.Delete, "Excluir", MaterialTheme.colorScheme.error, onDeleteClick)
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                items(point.displayMaterials, key = { it }) { material -> EmpresaMaterialBadge(material) }
            }
        }
    }
}

@Composable
private fun EmpresaCardIconButton(icon: ImageVector, contentDescription: String, tint: Color, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(36.dp)
            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(6.dp))
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun EmpresaInfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(icon, contentDescription = null, tint = EcoMutedText, modifier = Modifier.padding(top = 1.dp).size(14.dp))
        Text(text, color = EcoMutedText, fontSize = 13.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun EmpresaMaterialChip(material: String, label: String, selected: Boolean, onClick: () -> Unit) {
    val (softColor, strongColor) = empresaMaterialBadgeColors(material)
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) strongColor else softColor,
            contentColor = if (selected) Color.White else strongColor
        ),
        border = BorderStroke(1.dp, if (selected) strongColor else strongColor.copy(alpha = 0.28f))
    ) {
        Icon(Icons.Filled.Recycling, contentDescription = null, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun EmpresaMaterialBadge(material: String) {
    val normalized = material.toEmpresaMaterialKey()
    val (background, foreground) = empresaMaterialBadgeColors(normalized)
    Text(
        text = empresaMaterialLabel(normalized),
        color = foreground,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .background(background, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

private fun emptyEmpresaSchedule(): Map<String, EmpresaDaySchedule?> {
    return EMPRESA_DAYS.associate { it.key to null }
}

private fun rawScheduleFromPoint(point: CollectionPoint): String {
    point.horario?.let { horario ->
        return if (horario.isJsonPrimitive) horario.asString else horario.toString()
    }
    return point.hours.orEmpty()
}

private fun parseEmpresaScheduleInput(value: String): Map<String, EmpresaDaySchedule?> {
    if (value.isBlank()) return emptyEmpresaSchedule()

    val json = runCatching { JSONObject(value) }.getOrNull() ?: return emptyEmpresaSchedule()
    val schedule = emptyEmpresaSchedule().toMutableMap()

    EMPRESA_DAYS.forEach { day ->
        val item = json.optJSONObject(day.key) ?: return@forEach
        when {
            item.has("open") && item.has("close") -> {
                schedule[day.key] = EmpresaDaySchedule(
                    open = item.optString("open").take(2).padStart(2, '0'),
                    close = item.optString("close").take(2).padStart(2, '0')
                )
            }
            item.has("inicio") && item.has("fim") -> {
                schedule[day.key] = EmpresaDaySchedule(
                    open = item.optString("inicio").substringBefore(":").take(2).padStart(2, '0'),
                    close = item.optString("fim").substringBefore(":").take(2).padStart(2, '0')
                )
            }
            item.optBoolean("aberto", true).not() -> {
                schedule[day.key] = null
            }
        }
    }

    return schedule
}

private fun scheduleToApiHorario(schedule: Map<String, EmpresaDaySchedule?>): String {
    val root = JSONObject()
    EMPRESA_DAYS.forEach { day ->
        val entry = schedule[day.key]
        val item = JSONObject()
        if (entry == null) {
            item.put("aberto", false)
        } else {
            item.put("aberto", true)
            item.put("inicio", "${entry.open.padStart(2, '0')}:00")
            item.put("fim", "${entry.close.padStart(2, '0')}:00")
        }
        root.put(day.key, item)
    }
    return root.toString()
}
private fun String.toEmpresaMaterialKey(): String {
    val lower = Normalizer.normalize(lowercase(), Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "")
    return when {
        lower.contains("plast") -> "plastico"
        lower.contains("vidro") -> "vidro"
        lower.contains("papel") -> "papel"
        lower.contains("metal") -> "metal"
        lower.contains("eletron") -> "eletronico"
        lower.contains("oleo") -> "oleo"
        else -> lower.trim()
    }
}

private fun empresaMaterialLabel(material: String): String {
    return when (material.toEmpresaMaterialKey()) {
        "plastico" -> "Plastico"
        "vidro" -> "Vidro"
        "papel" -> "Papel"
        "metal" -> "Metal"
        "eletronico" -> "Eletronico"
        "oleo" -> "Oleo"
        else -> material.replaceFirstChar { it.uppercase() }
    }
}

private fun empresaMaterialBadgeColors(material: String): Pair<Color, Color> {
    return when (material.toEmpresaMaterialKey()) {
        "plastico" -> Color(0xFFFEE2E2) to Color(0xFFB91C1C)
        "vidro" -> Color(0xFFE0F2FE) to Color(0xFF0369A1)
        "papel" -> Color(0xFFFEF3C7) to Color(0xFF92400E)
        "metal" -> Color(0xFFE2E8F0) to Color(0xFF334155)
        "eletronico" -> Color(0xFFF3E8FF) to Color(0xFF7E22CE)
        "oleo" -> Color(0xFFFEF9C3) to Color(0xFF854D0E)
        else -> Color(0xFFE2E8F0) to Color(0xFF334155)
    }
}

















