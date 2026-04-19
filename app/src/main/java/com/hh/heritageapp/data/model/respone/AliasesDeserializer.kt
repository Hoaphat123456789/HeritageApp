package com.hh.heritageapp.data.model.respone

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import java.lang.reflect.Type

/**
 * API đôi khi trả [aliases] là JSON array, đôi khi là chuỗi kiểu Postgres `{a,b}`.
 */
class AliasesDeserializer : JsonDeserializer<List<String>> {

    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?,
    ): List<String> {
        if (json == null || json.isJsonNull) return emptyList()
        return when {
            json.isJsonArray ->
                json.asJsonArray.mapNotNull { el ->
                    if (el.isJsonPrimitive && !el.asJsonPrimitive.isJsonNull) el.asString else null
                }
            json.isJsonPrimitive && json.asJsonPrimitive.isString ->
                parseStringAliases(json.asString)
            else -> emptyList()
        }
    }

    private fun parseStringAliases(raw: String): List<String> {
        val s = raw.trim()
        if (s.isEmpty()) return emptyList()
        if (s.startsWith("{") && s.endsWith("}")) {
            val inner = s.substring(1, s.length - 1).trim()
            if (inner.isEmpty()) return emptyList()
            return inner.split(',').map { part ->
                part.trim().removeSurrounding("\"").removeSurrounding("'").trim()
            }.filter { it.isNotEmpty() }
        }
        return listOf(s)
    }
}
