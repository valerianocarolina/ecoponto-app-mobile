package com.ecoponto.mobile.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ecoponto.mobile.viewmodel.EcopontoViewModel

private enum class AppScreen {
    Home,
    ClienteLogin,
    ClienteCadastro,
    EmpresaLogin,
    EmpresaCadastro,
    ClienteHome,
    EmpresaHome,
    PontoDetalhe,
    Localizacao,
    Galeria
}

@Composable
fun EcopontoApp(viewModel: EcopontoViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var currentScreen by remember { mutableStateOf(AppScreen.Home) }
    var pendingLoginEmail by remember { mutableStateOf("") }

    LaunchedEffect(uiState.session?.tipo) {
        currentScreen = when (uiState.session?.tipo) {
            "user" -> AppScreen.ClienteHome
            "cooperative" -> AppScreen.EmpresaHome
            else -> AppScreen.Home
        }
        if (uiState.session != null) {
            pendingLoginEmail = ""
        }
    }

    when (currentScreen) {
        AppScreen.Home -> HomeScreen(
            onClienteLoginClick = { currentScreen = AppScreen.ClienteLogin },
            onEmpresaLoginClick = { currentScreen = AppScreen.EmpresaLogin }
        )

        AppScreen.ClienteLogin -> AuthScreen(
            title = "Login Cliente",
            subtitle = "Acesse para encontrar pontos",
            isEmpresa = false,
            isRegister = false,
            uiState = uiState,
            onBackClick = { currentScreen = AppScreen.Home },
            onAlternateClick = { currentScreen = AppScreen.ClienteCadastro },
            alternateLabel = "Cadastre-se",
            onSubmitLogin = viewModel::loginCliente,
            onSubmitRegisterCliente = { nome, email, senha ->
                viewModel.registerCliente(nome, email, senha, autoLogin = false) {
                    pendingLoginEmail = email
                    currentScreen = AppScreen.ClienteLogin
                }
            },
            onSubmitRegisterEmpresa = { nome, email, telefone, documento, senha ->
                viewModel.registerEmpresa(nome, email, telefone, documento, senha, autoLogin = false) {
                    pendingLoginEmail = email
                    currentScreen = AppScreen.EmpresaLogin
                }
            },
            onBiometricLogin = { viewModel.restoreBiometricSession("user") },
            initialEmail = pendingLoginEmail
        )

        AppScreen.ClienteCadastro -> AuthScreen(
            title = "Cadastro Cliente",
            subtitle = "Crie sua conta",
            isEmpresa = false,
            isRegister = true,
            uiState = uiState,
            onBackClick = { currentScreen = AppScreen.Home },
            onAlternateClick = { currentScreen = AppScreen.ClienteLogin },
            alternateLabel = "Ja tenho conta",
            onSubmitLogin = viewModel::loginCliente,
            onSubmitRegisterCliente = { nome, email, senha ->
                viewModel.registerCliente(nome, email, senha, autoLogin = false) {
                    pendingLoginEmail = email
                    currentScreen = AppScreen.ClienteLogin
                }
            },
            onSubmitRegisterEmpresa = { nome, email, telefone, documento, senha ->
                viewModel.registerEmpresa(nome, email, telefone, documento, senha, autoLogin = false) {
                    pendingLoginEmail = email
                    currentScreen = AppScreen.EmpresaLogin
                }
            },
            onBiometricLogin = { viewModel.restoreBiometricSession("user") }
        )

        AppScreen.EmpresaLogin -> AuthScreen(
            title = "Login Empresa",
            subtitle = "Acesse a area de gerenciamento",
            isEmpresa = true,
            isRegister = false,
            uiState = uiState,
            onBackClick = { currentScreen = AppScreen.Home },
            onAlternateClick = { currentScreen = AppScreen.EmpresaCadastro },
            alternateLabel = "Cadastre sua empresa",
            onSubmitLogin = viewModel::loginEmpresa,
            onSubmitRegisterCliente = { nome, email, senha ->
                viewModel.registerCliente(nome, email, senha, autoLogin = false) {
                    pendingLoginEmail = email
                    currentScreen = AppScreen.ClienteLogin
                }
            },
            onSubmitRegisterEmpresa = { nome, email, telefone, documento, senha ->
                viewModel.registerEmpresa(nome, email, telefone, documento, senha, autoLogin = false) {
                    pendingLoginEmail = email
                    currentScreen = AppScreen.EmpresaLogin
                }
            },
            onBiometricLogin = { viewModel.restoreBiometricSession("cooperative") },
            initialEmail = pendingLoginEmail
        )

        AppScreen.EmpresaCadastro -> AuthScreen(
            title = "Cadastro de Empresa",
            subtitle = "Crie sua conta para gerenciar pontos",
            isEmpresa = true,
            isRegister = true,
            uiState = uiState,
            onBackClick = { currentScreen = AppScreen.EmpresaLogin },
            onAlternateClick = { currentScreen = AppScreen.EmpresaLogin },
            alternateLabel = "Faca login",
            onSubmitLogin = viewModel::loginEmpresa,
            onSubmitRegisterCliente = { nome, email, senha ->
                viewModel.registerCliente(nome, email, senha, autoLogin = false) {
                    pendingLoginEmail = email
                    currentScreen = AppScreen.ClienteLogin
                }
            },
            onSubmitRegisterEmpresa = { nome, email, telefone, documento, senha ->
                viewModel.registerEmpresa(nome, email, telefone, documento, senha, autoLogin = false) {
                    pendingLoginEmail = email
                    currentScreen = AppScreen.EmpresaLogin
                }
            },
            onBiometricLogin = { viewModel.restoreBiometricSession("cooperative") }
        )

        AppScreen.ClienteHome -> ClienteScreen(
            uiState = uiState,
            onLogoutClick = {
                viewModel.logout()
                currentScreen = AppScreen.Home
            },
            onSearchClick = viewModel::loadClientPoints,
            onPointClick = { point ->
                viewModel.loadPointDetails(point.pointId)
                currentScreen = AppScreen.PontoDetalhe
            },
            onFavoriteClick = viewModel::toggleFavorite,
            onLocationClick = { currentScreen = AppScreen.Localizacao },
            onLocationFound = viewModel::setCurrentLocation,
            onProfileSaveClick = viewModel::updateCliente,
            onBiometricToggle = viewModel::setBiometricEnabled,
            onDeleteAccountClick = {
                viewModel.deleteClienteAccount()
                currentScreen = AppScreen.Home
            }
        )

        AppScreen.EmpresaHome -> EmpresaScreen(
            uiState = uiState,
            onLogoutClick = {
                viewModel.logout()
                currentScreen = AppScreen.Home
            },
            onRefreshClick = viewModel::loadCompanyData,
            onProfileSaveClick = viewModel::updateEmpresa,
            onCreatePointClick = viewModel::createPoint,
            onUpdatePointClick = viewModel::updatePoint,
            onLoadPointForEdit = viewModel::loadPointForEdit,
            onDeletePointClick = viewModel::deletePoint,
            onGalleryClick = { currentScreen = AppScreen.Galeria },
            onBiometricToggle = viewModel::setBiometricEnabled,
            onDeleteAccountClick = {
                viewModel.deleteEmpresaAccount()
                currentScreen = AppScreen.Home
            }
        )

        AppScreen.PontoDetalhe -> PointDetailScreen(
            uiState = uiState,
            onBackClick = {
                viewModel.clearSelectedPoint()
                currentScreen = AppScreen.ClienteHome
            },
            onFavoriteClick = viewModel::toggleFavorite
        )

        AppScreen.Localizacao -> LocalizacaoScreen(
            uiState = uiState,
            onBackClick = { currentScreen = AppScreen.ClienteHome },
            onLocationFound = viewModel::setCurrentLocation
        )

        AppScreen.Galeria -> GaleriaScreen(
            onBackClick = { currentScreen = AppScreen.EmpresaHome }
        )
    }
}



