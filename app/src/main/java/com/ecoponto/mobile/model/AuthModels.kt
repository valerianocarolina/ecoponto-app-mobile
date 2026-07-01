package com.ecoponto.mobile.model

data class AuthUser(
    val nome: String? = null,
    val email: String? = null,
    val telefone: String? = null,
    val documento: String? = null
)

data class AuthSession(
    val token: String,
    val user: AuthUser,
    val tipo: String,
    val expiresAt: Long
)

data class LoginRequest(
    val email: String,
    val senha: String
)

data class ClienteRegisterRequest(
    val nome: String,
    val email: String,
    val senha: String
)

data class EmpresaRegisterRequest(
    val nome: String,
    val email: String,
    val telefone: String,
    val documento: String,
    val senha: String
)

data class AuthResponse(
    val token: String? = null,
    val usuario: AuthUser? = null,
    val cooperativa: AuthUser? = null,
    val mensagem: String? = null
)

data class MessageResponse(
    val mensagem: String? = null,
    val message: String? = null
)
