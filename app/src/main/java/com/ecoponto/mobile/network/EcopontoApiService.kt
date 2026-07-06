package com.ecoponto.mobile.network

import com.ecoponto.mobile.model.AuthResponse
import com.ecoponto.mobile.model.AuthUser
import com.ecoponto.mobile.model.ClienteRegisterRequest
import com.ecoponto.mobile.model.EmpresaProfileResponse
import com.ecoponto.mobile.model.EmpresaRegisterRequest
import com.ecoponto.mobile.model.LoginRequest
import com.ecoponto.mobile.model.MessageResponse
import com.ecoponto.mobile.model.PointsResponse
import com.google.gson.JsonElement
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query

interface EcopontoApiService {
    @POST("auth/login/usuario")
    suspend fun loginCliente(@Body request: LoginRequest): AuthResponse

    @POST("auth/registro/usuario")
    suspend fun registerCliente(@Body request: ClienteRegisterRequest): AuthResponse

    @POST("auth/login/cooperativa")
    suspend fun loginEmpresa(@Body request: LoginRequest): AuthResponse

    @POST("auth/registro/cooperativa")
    suspend fun registerEmpresa(@Body request: EmpresaRegisterRequest): AuthResponse

    @GET("pontos-coleta")
    suspend fun getAllCollectionPoints(
        @Query("tag") tag: String? = null,
        @Query("nome") nome: String? = null,
        @Query("cidade") cidade: String? = null,
        @Query("uf") uf: String? = null
    ): PointsResponse

    @GET("pontos-coleta/{id}")
    suspend fun getPoint(@Path("id") id: String): JsonElement

    @GET("pontos-coleta/meus/lista")
    suspend fun getMyPoints(): PointsResponse

    @Multipart
    @POST("pontos-coleta")
    suspend fun createPoint(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part image: MultipartBody.Part? = null
    ): MessageResponse

    @Multipart
    @PUT("pontos-coleta/{id}")
    suspend fun updatePoint(
        @Path("id") id: String,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part image: MultipartBody.Part? = null
    ): MessageResponse

    @DELETE("pontos-coleta/{id}")
    suspend fun deletePoint(@Path("id") id: String): MessageResponse

    @PUT("usuarios/perfil")
    suspend fun updateCliente(@Body user: AuthUser): MessageResponse

    @GET("cooperativas/perfil")
    suspend fun getEmpresa(): EmpresaProfileResponse

    @PUT("cooperativas/perfil")
    suspend fun updateEmpresa(@Body user: AuthUser): MessageResponse

    @DELETE("cooperativas/perfil")
    suspend fun deleteEmpresa(): MessageResponse
}
