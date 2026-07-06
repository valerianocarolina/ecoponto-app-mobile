package com.ecoponto.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.biometric.BiometricPrompt
import com.ecoponto.mobile.ui.theme.EcoGreen
import com.ecoponto.mobile.ui.theme.EcoMutedText
import com.ecoponto.mobile.ui.theme.EcoText
import com.ecoponto.mobile.util.formatCnpj
import com.ecoponto.mobile.util.formatPhone
import com.ecoponto.mobile.viewmodel.EcopontoUiState

@Composable
fun AuthScreen(
    title: String,
    isEmpresa: Boolean,
    isRegister: Boolean,
    uiState: EcopontoUiState,
    onBackClick: () -> Unit,
    onAlternateClick: () -> Unit,
    alternateLabel: String,
    onSubmitLogin: (String, String) -> Unit,
    onSubmitRegisterCliente: (String, String, String) -> Unit,
    onSubmitRegisterEmpresa: (String, String, String, String, String) -> Unit,
    onBiometricLogin: (() -> Unit)? = null
) {
    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefone by remember { mutableStateOf("") }
    var documento by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    val context = LocalContext.current
    var localError by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val visibleError = localError ?: uiState.error

    LaunchedEffect(visibleError) {
        visibleError?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (isRegister) 380.dp else 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = if (isRegister) "Voltar ao login" else "Voltar",
                        tint = EcoMutedText
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (isRegister) 24.dp else 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EcoAppIcon(size = 56)
                    Text(
                        text = title,
                        color = EcoText,
                        fontSize = 24.sp,
                        lineHeight = 29.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (isRegister) {
                            "Crie sua conta para gerenciar pontos"
                        } else {
                            "Acesse a area de gerenciamento"
                        },
                        color = EcoMutedText,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (isRegister) {
                        EcoTextField(
                            value = nome,
                            onValueChange = { nome = it },
                            label = if (isEmpresa) "Nome da Empresa *" else "Nome *",
                            placeholder = "EcoRecicla Ltda"
                        )
                    }

                    if (isRegister && isEmpresa) {
                        EcoMaskedTextField(
                            value = documento,
                            onValueChange = { documento = it },
                            label = "CNPJ *",
                            formatter = ::formatCnpj,
                            placeholder = "00.000.000/0000-00",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        EcoMaskedTextField(
                            value = telefone,
                            onValueChange = { telefone = it },
                            label = "Telefone",
                            formatter = ::formatPhone,
                            placeholder = "(11) 99999-0000",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                        )
                    }

                    EcoTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = if (isRegister) "Email *" else "Email",
                        placeholder = "empresa@email.com",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    EcoTextField(
                        value = senha,
                        onValueChange = { senha = it },
                        label = if (isRegister) "Senha *" else "Senha",
                        placeholder = if (isRegister) "Minimo 6 caracteres" else "********",
                        visualTransformation = PasswordVisualTransformation()
                    )

                    visibleError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    if (!isRegister && uiState.biometricEnabled && onBiometricLogin != null) {
                        EcoSecondaryButton(
                            onClick = {
                                val activity = context as? FragmentActivity
                                if (activity == null) {
                                    localError = "Biometria nao disponivel neste dispositivo"
                                } else {
                                    val prompt = BiometricPrompt(
                                        activity,
                                        ContextCompat.getMainExecutor(context),
                                        object : BiometricPrompt.AuthenticationCallback() {
                                            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                                onBiometricLogin()
                                            }

                                            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                                localError = errString.toString()
                                            }

                                            override fun onAuthenticationFailed() {
                                                localError = "Biometria nao reconhecida"
                                            }
                                        }
                                    )
                                    val info = BiometricPrompt.PromptInfo.Builder()
                                        .setTitle("Login biometrico")
                                        .setSubtitle("Confirme sua identidade para entrar")
                                        .setNegativeButtonText("Cancelar")
                                        .build()
                                    prompt.authenticate(info)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Fingerprint, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Entrar com biometria")
                        }
                    }
                    EcoPrimaryButton(
                        onClick = {
                            localError = null
                            if (email.isBlank() || senha.isBlank() || (isRegister && nome.isBlank())) {
                                localError = "Preencha todos os campos"
                            } else if (isRegister && isEmpresa && documento.isBlank()) {
                                localError = "Preencha todos os campos"
                            } else if (isRegister && senha.length < 6) {
                                localError = "A senha deve ter pelo menos 6 digitos"
                            } else if (isRegister && isEmpresa) {
                                onSubmitRegisterEmpresa(nome, email, telefone, documento, senha)
                            } else if (isRegister) {
                                onSubmitRegisterCliente(nome, email, senha)
                            } else {
                                onSubmitLogin(email, senha)
                            }
                        },
                        enabled = !uiState.authLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (uiState.authLoading) {
                            CircularProgressIndicator()
                        } else {
                            Text(
                                when {
                                    isRegister && isEmpresa -> "Cadastrar Empresa"
                                    isRegister -> "Cadastrar"
                                    else -> "Entrar"
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isRegister) "Ja tem conta? " else "Nao tem conta? ",
                        color = EcoMutedText,
                        fontSize = 14.sp
                    )
                    Text(
                        text = alternateLabel,
                        modifier = Modifier.clickable(onClick = onAlternateClick),
                        color = EcoGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}





