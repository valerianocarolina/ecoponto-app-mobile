package com.ecoponto.mobile.model

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.google.gson.annotations.SerializedName

data class CollectionPoint(
    @SerializedName("_id")
    val mongoId: String? = null,
    val id: String? = null,
    val nome: String? = null,
    val name: String? = null,
    val endereco: String? = null,
    val address: String? = null,
    val cep: String? = null,
    val logradouro: String? = null,
    val numero: String? = null,
    val bairro: String? = null,
    val cidade: String? = null,
    val uf: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val tags: JsonElement? = null,
    val materials: JsonElement? = null,
    val horario: JsonElement? = null,
    val hours: String? = null,
    val imagem: String? = null,
    val imageUrl: String? = null,
    val cooperativa: JsonElement? = null
) {
    val pointId: String
        get() = mongoId ?: id.orEmpty()

    val displayName: String
        get() = nome ?: name ?: "Ponto de coleta"

    val displayAddress: String
        get() = endereco ?: address ?: "Endereco nao informado"

    val displayImage: String?
        get() = imagem ?: imageUrl

    val displayMaterials: List<String>
        get() = parseMaterials(tags).takeIf { it.isNotEmpty() } ?: parseMaterials(materials)

    val displayCooperativaName: String?
        get() {
            val value = cooperativa ?: return null
            if (!value.isJsonObject) return null
            val obj = value.asJsonObject
            return obj.get("nome")?.asString
                ?: obj.get("name")?.asString
        }
}


private fun parseMaterials(value: JsonElement?): List<String> {
    if (value == null || value.isJsonNull) return emptyList()

    if (value.isJsonArray) {
        return value.asJsonArray.mapNotNull { item ->
            when {
                item.isJsonPrimitive -> item.asString
                else -> null
            }
        }.filter { it.isNotBlank() }
    }

    if (value.isJsonPrimitive) {
        val raw = value.asString.takeIf { it.isNotBlank() } ?: return emptyList()
        val parsed = runCatching { JsonParser.parseString(raw) }.getOrNull()
        if (parsed != null && parsed.isJsonArray) return parseMaterials(parsed)
        return raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    return emptyList()
}
data class PointsResponse(
    val pontos: List<CollectionPoint>? = emptyList()
)

data class EmpresaProfileResponse(
    val cooperativa: AuthUser? = null,
    val nome: String? = null,
    val email: String? = null,
    val telefone: String? = null,
    val documento: String? = null,
    val cnpj: String? = null
) {
    fun asUser(): AuthUser {
        return cooperativa ?: AuthUser(
            nome = nome,
            email = email,
            telefone = telefone,
            documento = documento ?: cnpj
        )
    }
}

data class PointInput(
    val nome: String = "",
    val cep: String = "",
    val logradouro: String = "",
    val numero: String = "",
    val bairro: String = "",
    val endereco: String = "",
    val cidade: String = "",
    val uf: String = "",
    val lat: String = "",
    val lng: String = "",
    val tags: String = "",
    val horario: String = ""
)






