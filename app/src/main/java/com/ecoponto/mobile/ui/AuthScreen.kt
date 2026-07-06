package com.ecoponto.mobile.ui

import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.ecoponto.mobile.ui.theme.EcoGreen
import com.ecoponto.mobile.ui.theme.EcoMutedText
import com.ecoponto.mobile.ui.theme.EcoText
import com.ecoponto.mobile.util.formatCnpj
import com.ecoponto.mobile.util.formatPhone
import com.ecoponto.mobile.util.isValidCnpj
import com.ecoponto.mobile.util.onlyDigits
import com.ecoponto.mobile.util.validateEmail
import com.ecoponto.mobile.util.validatePhone
import com.ecoponto.mobile.viewmodel.EcopontoUiState

@Composable
fun AuthScreen(
    title: String,
    subtitle: String,
    isEmpresa: Boolean,
    isRegister: Boolean,
    uiState: EcopontoUiState,
    onBackClick: () -> Unit,
    onAlternateClick: () -> Unit,
    alternateLabel: String,
    onSubmitLogin: (String, String) -> Unit,
    onSubmitRegisterCliente: (String, String, String) -> Unit,
    onSubmitRegisterEmpresa: (String, String, String, String, String) -> Unit,
    onBiometricLogin: (() -> Unit)? = null,
    initialEmail: String = ""
) {
    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(initialEmail) }
    var telefone by remember { mutableStateOf("") }
    var documento by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var cnpjError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var localError by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val visibleError = localError ?: uiState.error

    LaunchedEffect(initialEmail) {
        if (initialEmail.isNotBlank()) {
            email = initialEmail
        }
    }

    LaunchedEffect(visibleError) {
        visibleError?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(snackbarHost = { SnackbarHost(hostState = snackbarHostState) }) { paddingValues ->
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
                    .widthIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Voltar",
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
                        text = subtitle,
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
                            label = if (isEmpresa) "Nome da empresa" else "Nome",
                            placeholder = if (isEmpresa) "EcoRecicla LTDA" else "Seu nome"
                        )
                    }

                    if (isRegister && isEmpresa) {
                        EcoMaskedTextField(
                            value = documento,
                            onValueChange = {
                                documento = it
                                cnpjError = null
                            },
                            label = "CNPJ",
                            formatter = ::formatCnpj,
                            placeholder = "00.000.000/0000-00",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            error = cnpjError
                        )
                        EcoMaskedTextField(
                            value = telefone,
                            onValueChange = {
                                telefone = it
                                phoneError = null
                            },
                            label = "Telefone",
                            formatter = ::formatPhone,
                            placeholder = "(00) 00000-0000",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            error = phoneError
                        )
                    }

                    EcoTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = null
                        },
                        label = "Email",
                        placeholder = when {
                            isEmpresa -> "empresa@email.com"
                            isRegister -> "Seu email"
                            else -> "cliente@email.com"
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        error = emailError
                    )

                    EcoTextField(
                        value = senha,
                        onValueChange = {
                            senha = it
                            passwordError = null
                        },
                        label = "Senha",
                        placeholder = when {
                            isRegister && isEmpresa -> "Minimo 6 caracteres"
                            isRegister -> "Sua senha"
                            else -> "********"
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        error = passwordError
                    )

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
                            cnpjError = null
                            emailError = null
                            phoneError = null
                            passwordError = null

                            if (email.isBlank() || senha.isBlank() || (isRegister && nome.isBlank())) {
                                localError = "Preencha todos os campos"
                                return@EcoPrimaryButton
                            }

                            if (isRegister && isEmpresa) {
                                if (!isValidCnpj(documento)) {
                                    cnpjError = "CNPJ invalido"
                                    return@EcoPrimaryButton
                                }
                                if (telefone.isNotBlank() && !validatePhone(telefone)) {
                                    phoneError = "Telefone invalido"
                                    return@EcoPrimaryButton
                                }
                            }

                            if (isRegister && !validateEmail(email)) {
                                emailError = "Email invalido"
                                return@EcoPrimaryButton
                            }

                            if (isRegister && senha.length < 6) {
                                passwordError = if (isEmpresa) {
                                    "Senha deve ter pelo menos 6 caracteres"
                                } else {
                                    "A senha deve ter pelo menos 6 digitos"
                                }
                                return@EcoPrimaryButton
                            }

                            if (isRegister && isEmpresa) {
                                onSubmitRegisterEmpresa(nome.trim(), email.trim(), telefone, onlyDigits(documento), senha)
                            } else if (isRegister) {
                                onSubmitRegisterCliente(nome.trim(), email.trim(), senha)
                            } else {
                                onSubmitLogin(email.trim(), senha)
                            }
                        },
                        enabled = !uiState.authLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (uiState.authLoading) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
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
