package com.ecoponto.mobile.viewmodel

import android.app.Application
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ecoponto.mobile.model.AuthSession
import com.ecoponto.mobile.model.AuthUser
import com.ecoponto.mobile.model.ClienteRegisterRequest
import com.ecoponto.mobile.model.CollectionPoint
import com.ecoponto.mobile.model.EmpresaRegisterRequest
import com.ecoponto.mobile.model.LoginRequest
import com.ecoponto.mobile.model.PointInput
import com.ecoponto.mobile.network.EcopontoRetrofitClient
import com.ecoponto.mobile.session.SessionManager
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class EcopontoUiState(
    val session: AuthSession? = null,
    val authLoading: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val clientPoints: List<CollectionPoint> = emptyList(),
    val myPoints: List<CollectionPoint> = emptyList(),
    val selectedPoint: CollectionPoint? = null,
    val empresaProfile: AuthUser? = null,
    val favoriteIds: Set<String> = emptySet(),
    val currentLat: Double? = null,
    val currentLng: Double? = null,
    val biometricEnabled: Boolean = false
)

class EcopontoViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)
    private val api = EcopontoRetrofitClient.apiService
    private val gson = Gson()

    private val _uiState = MutableStateFlow(EcopontoUiState())
    val uiState: StateFlow<EcopontoUiState> = _uiState.asStateFlow()

    init {
        val session = sessionManager.getSession()
        EcopontoRetrofitClient.setToken(session?.token)
        _uiState.update {
            it.copy(
                session = session,
                favoriteIds = session?.let(::favoriteIdsForSession).orEmpty(),
                biometricEnabled = session?.let { sessionManager.isBiometricEnabled(it.tipo) } ?: false
            )
        }
        if (session != null) {
            loadInitialData(session.tipo)
        }
    }


    fun restoreBiometricSession(tipo: String): Boolean {
        val session = sessionManager.getBiometricSession(tipo) ?: return false
        sessionManager.restoreSession(session)
        EcopontoRetrofitClient.setToken(session.token)
        _uiState.update {
            it.copy(
                session = session,
                favoriteIds = favoriteIdsForSession(session),
                biometricEnabled = true,
                error = null,
                message = "Login biometrico realizado."
            )
        }
        loadInitialData(tipo)
        return true
    }

    fun setBiometricEnabled(enabled: Boolean) {
        val session = _uiState.value.session ?: return
        if (enabled) {
            sessionManager.saveBiometricSession(session)
        } else {
            sessionManager.clearBiometricSession(session.tipo)
        }
        _uiState.update {
            it.copy(
                biometricEnabled = enabled,
                message = null,
                error = null
            )
        }
    }

    fun deleteEmpresaAccount() {
        launchLoading {
            api.deleteEmpresa()
            sessionManager.clearBiometricSession("cooperative")
            sessionManager.clearSession()
            EcopontoRetrofitClient.setToken(null)
            _uiState.value = EcopontoUiState(message = "Conta excluida.")
        }
    }

    fun deleteClienteAccount() {
        sessionManager.clearBiometricSession("user")
        sessionManager.clearSession()
        EcopontoRetrofitClient.setToken(null)
        _uiState.value = EcopontoUiState(message = "Conta excluida.")
    }
    fun loginCliente(email: String, senha: String) {
        authenticate("user") {
            api.loginCliente(LoginRequest(email.trim(), senha))
        }
    }

    fun loginEmpresa(email: String, senha: String) {
        authenticate("cooperative") {
            api.loginEmpresa(LoginRequest(email.trim(), senha))
        }
    }

    fun registerCliente(
        nome: String,
        email: String,
        senha: String,
        autoLogin: Boolean = true,
        onSuccess: (() -> Unit)? = null
    ) {
        val request = ClienteRegisterRequest(
            nome = nome.trim(),
            email = email.trim(),
            senha = senha
        )

        if (autoLogin) {
            authenticate("user") {
                val response = api.registerCliente(request)
                if (response.token.isNullOrBlank()) {
                    api.loginCliente(LoginRequest(email.trim(), senha))
                } else {
                    response
                }
            }
        } else {
            submitRegistration(
                request = { api.registerCliente(request) },
                onSuccess = onSuccess
            )
        }
    }

    fun registerEmpresa(
        nome: String,
        email: String,
        telefone: String,
        documento: String,
        senha: String,
        autoLogin: Boolean = true,
        onSuccess: (() -> Unit)? = null
    ) {
        val request = EmpresaRegisterRequest(
            nome = nome.trim(),
            email = email.trim(),
            telefone = telefone.trim(),
            documento = documento.trim(),
            senha = senha
        )

        if (autoLogin) {
            authenticate("cooperative") {
                val response = api.registerEmpresa(request)
                if (response.token.isNullOrBlank()) {
                    api.loginEmpresa(LoginRequest(email.trim(), senha))
                } else {
                    response
                }
            }
        } else {
            submitRegistration(
                request = { api.registerEmpresa(request) },
                onSuccess = onSuccess
            )
        }
    }

    fun logout() {
        sessionManager.clearSession()
        EcopontoRetrofitClient.setToken(null)
        _uiState.value = EcopontoUiState(
            biometricEnabled = sessionManager.isBiometricEnabled("user") || sessionManager.isBiometricEnabled("cooperative")
        )
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null, error = null) }
    }

    fun loadClientPoints(tag: String? = null, nome: String? = null, cidade: String? = null, uf: String? = null) {
        launchLoading {
            val response = api.getAllCollectionPoints(
                tag = tag.blankToNull(),
                nome = nome.blankToNull(),
                cidade = cidade.blankToNull(),
                uf = uf.blankToNull()
            )
            _uiState.update {
                it.copy(
                    clientPoints = response.pontos.orEmpty(),
                    loading = false,
                    error = null
                )
            }
        }
    }

    fun loadPointDetails(id: String) {
        launchLoading {
            val response = parsePointResponse(api.getPoint(id))
            _uiState.update {
                it.copy(
                    selectedPoint = response,
                    loading = false,
                    error = null
                )
            }
        }
    }

    fun clearSelectedPoint() {
        _uiState.update { it.copy(selectedPoint = null) }
    }

    fun loadPointForEdit(id: String, onLoaded: (CollectionPoint?) -> Unit) {
        viewModelScope.launch {
            runCatching {
                parsePointResponse(api.getPoint(id))
            }.onSuccess { point ->
                _uiState.update { it.copy(error = null) }
                onLoaded(point)
            }.onFailure { throwable ->
                _uiState.update { it.copy(error = throwable.userMessage()) }
                onLoaded(null)
            }
        }
    }

    fun toggleFavorite(point: CollectionPoint) {
        val session = _uiState.value.session ?: return
        val pointId = point.pointId
        if (pointId.isBlank()) return

        val current = _uiState.value.favoriteIds
        val next = if (pointId in current) current - pointId else current + pointId
        sessionManager.saveFavoriteIds(favoriteKey(session), next)
        _uiState.update { it.copy(favoriteIds = next) }
    }

    fun setCurrentLocation(lat: Double, lng: Double) {
        _uiState.update {
            it.copy(
                currentLat = lat,
                currentLng = lng,
                message = "Localizacao atualizada."
            )
        }
    }

    fun updateCliente(nome: String) {
        launchLoading {
            api.updateCliente(AuthUser(nome = nome.trim()))
            val currentSession = _uiState.value.session
            val updatedUser = currentSession?.user?.copy(nome = nome.trim())
            val updatedSession = if (currentSession != null && updatedUser != null) {
                sessionManager.saveSession(
                    token = currentSession.token,
                    user = updatedUser,
                    tipo = currentSession.tipo
                )
            } else {
                null
            }
            _uiState.update {
                it.copy(
                    session = updatedSession ?: it.session,
                    loading = false,
                    error = null,
                    message = "Perfil atualizado."
                )
            }
        }
    }

    fun loadCompanyData() {
        viewModelScope.launch {
            val hasCachedContent = _uiState.value.empresaProfile != null || _uiState.value.myPoints.isNotEmpty()
            _uiState.update {
                it.copy(
                    loading = !hasCachedContent,
                    error = null,
                    message = if (hasCachedContent) "Atualizando dados..." else null
                )
            }

            val profileResult = runCatching { api.getEmpresa().asUser() }
            val pointsResult = runCatching { api.getMyPoints().pontos.orEmpty() }

            if (profileResult.isSuccess || pointsResult.isSuccess) {
                val partialError = pointsResult.exceptionOrNull() ?: profileResult.exceptionOrNull()
                _uiState.update { current ->
                    current.copy(
                        empresaProfile = profileResult.getOrNull() ?: current.empresaProfile,
                        myPoints = pointsResult.getOrNull() ?: current.myPoints,
                        loading = false,
                        error = partialError?.userMessage(),
                        message = null
                    )
                }
            } else {
                val error = pointsResult.exceptionOrNull() ?: profileResult.exceptionOrNull()
                _uiState.update {
                    it.copy(
                        loading = false,
                        error = error?.userMessage() ?: "Nao foi possivel carregar os dados da empresa.",
                        message = null
                    )
                }
            }
        }
    }

    fun updateEmpresa(nome: String, email: String, telefone: String) {
        launchLoading {
            api.updateEmpresa(AuthUser(nome = nome.trim(), email = email.trim(), telefone = telefone.trim()))
            val profile = api.getEmpresa().asUser()
            _uiState.update {
                it.copy(
                    empresaProfile = profile,
                    loading = false,
                    error = null,
                    message = "Perfil atualizado."
                )
            }
        }
    }

    fun createPoint(input: PointInput, imageUri: Uri?) {
        launchLoading {
            api.createPoint(input.toPartMap(), imageUri.toImagePart())
            val points = api.getMyPoints().pontos.orEmpty()
            _uiState.update {
                it.copy(
                    myPoints = points,
                    loading = false,
                    error = null,
                    message = "Ponto criado."
                )
            }
        }
    }

    fun updatePoint(id: String, input: PointInput, imageUri: Uri?) {
        launchLoading {
            api.updatePoint(id, input.toPartMap(), imageUri.toImagePart())
            val points = api.getMyPoints().pontos.orEmpty()
            _uiState.update {
                it.copy(
                    myPoints = points,
                    loading = false,
                    error = null,
                    message = "Ponto atualizado."
                )
            }
        }
    }

    fun deletePoint(id: String) {
        launchLoading {
            api.deletePoint(id)
            val points = api.getMyPoints().pontos.orEmpty()
            _uiState.update {
                it.copy(
                    myPoints = points,
                    loading = false,
                    error = null,
                    message = "Ponto removido."
                )
            }
        }
    }

    private fun authenticate(tipo: String, request: suspend () -> com.ecoponto.mobile.model.AuthResponse) {
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, error = null, message = null) }
            runCatching {
                val response = request()
                val token = response.token ?: error(response.mensagem ?: "Token nao retornado pela API.")
                val user = if (tipo == "user") response.usuario else response.cooperativa
                val session = sessionManager.saveSession(
                    token = token,
                    user = user ?: AuthUser(),
                    tipo = tipo
                )
                EcopontoRetrofitClient.setToken(token)
                _uiState.update {
                    it.copy(
                        session = session,
                        authLoading = false,
                        error = null,
                        favoriteIds = favoriteIdsForSession(session),
                        biometricEnabled = sessionManager.isBiometricEnabled(tipo)
                    )
                }
                loadInitialData(tipo)
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        authLoading = false,
                        error = throwable.userMessage()
                    )
                }
            }
        }
    }

    private fun submitRegistration(
        request: suspend () -> Unit,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, error = null, message = null) }
            runCatching {
                request()
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        authLoading = false,
                        error = null,
                        message = "Cadastro realizado."
                    )
                }
                onSuccess?.invoke()
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        authLoading = false,
                        error = throwable.userMessage()
                    )
                }
            }
        }
    }

    private fun loadInitialData(tipo: String) {
        if (tipo == "cooperative") {
            loadCompanyData()
        } else {
            loadClientPoints()
        }
    }

    private fun launchLoading(block: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null, message = null) }
            runCatching {
                block()
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        loading = false,
                        error = throwable.userMessage()
                    )
                }
            }
        }
    }

    private fun PointInput.toPartMap(): Map<String, RequestBody> {
        val map = mutableMapOf<String, RequestBody>()
        fun put(key: String, value: String) {
            if (value.isNotBlank()) {
                map[key] = value.trim().toRequestBody(TEXT_MEDIA_TYPE)
            }
        }

        put("nome", nome)
        put("cep", cep)
        put("logradouro", logradouro)
        put("numero", numero.ifBlank { "S/N" })
        put("bairro", bairro)
        put("cidade", cidade)
        put("uf", uf)
        val resolvedAddress = endereco.ifBlank {
            buildString {
                if (logradouro.isNotBlank()) append(logradouro)
                if (logradouro.isNotBlank()) append(", ").append(numero.ifBlank { "S/N" })
                if (bairro.isNotBlank()) append(" - ").append(bairro)
                if (cidade.isNotBlank()) append(", ").append(cidade)
                if (uf.isNotBlank()) append(" - ").append(uf)
            }
        }
        put("endereco", resolvedAddress)
        put("lat", lat)
        put("lng", lng)

        val tagList = tags.split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
        if (tagList.isNotEmpty()) {
            map["tags"] = gson.toJson(tagList).toRequestBody(TEXT_MEDIA_TYPE)
        }

        if (horario.isNotBlank()) {
            map["horario"] = horario.trim().toRequestBody(TEXT_MEDIA_TYPE)
        }

        return map
    }

    private fun Uri?.toImagePart(): MultipartBody.Part? {
        if (this == null) return null
        val resolver = getApplication<Application>().contentResolver
        val bytes = resolver.openInputStream(this)?.use { it.readBytes() } ?: return null
        val mimeType = resolver.getType(this)
            ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(MimeTypeMap.getFileExtensionFromUrl(toString()))
            ?: "image/*"
        val body = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        return MultipartBody.Part.createFormData("imagem", "ecoponto-imagem", body)
    }

    private fun parsePointResponse(json: com.google.gson.JsonElement): CollectionPoint? {
        val pointJson = if (json.isJsonObject && json.asJsonObject.has("ponto")) {
            json.asJsonObject.get("ponto")
        } else {
            json
        }
        return runCatching {
            gson.fromJson(pointJson, CollectionPoint::class.java)
        }.getOrNull()
    }

    private fun favoriteIdsForSession(session: AuthSession): Set<String> {
        return sessionManager.getFavoriteIds(favoriteKey(session))
    }

    private fun favoriteKey(session: AuthSession): String {
        return session.user.email ?: session.token.take(16)
    }

    private fun String?.blankToNull(): String? {
        return this?.trim()?.takeIf { it.isNotBlank() }
    }

    private fun Throwable.userMessage(): String {
        if (this is HttpException) {
            val apiMessage = response()?.errorBody()?.string()?.let { body ->
                runCatching {
                    val json = gson.fromJson(body, com.google.gson.JsonObject::class.java)
                    json.get("mensagem")?.asString
                        ?: json.get("message")?.asString
                        ?: json.get("error")?.asString
                }.getOrNull()
            }

            if (!apiMessage.isNullOrBlank()) return apiMessage

            return when (code()) {
                400, 401, 403 -> "Email ou senha invalidos."
                404 -> "Registro nao encontrado."
                else -> "Nao foi possivel concluir a operacao."
            }
        }

        val rawMessage = message.orEmpty()
        if (this is SocketTimeoutException || rawMessage.contains("timeout", ignoreCase = true)) {
            return "Tempo de resposta esgotado. Verifique sua conexao e toque em Atualizar."
        }
        if (this is UnknownHostException) {
            return "Sem conexao com a internet. Verifique a rede e tente novamente."
        }
        if (this is IOException) {
            return "Falha de conexao. Verifique sua internet e tente novamente."
        }
        if (
            rawMessage.contains("java.") ||
            rawMessage.contains("Expected BEGIN_") ||
            rawMessage.contains("JsonSyntaxException") ||
            rawMessage.contains("IllegalStateException")
        ) {
            return "Nao foi possivel carregar os dados. Tente atualizar novamente."
        }

        return rawMessage.takeIf { it.isNotBlank() } ?: "Nao foi possivel concluir a operacao."
    }

    private companion object {
        val TEXT_MEDIA_TYPE = "text/plain".toMediaType()
    }
}






