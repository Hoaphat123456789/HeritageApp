package com.hh.heritageapp.data.model.respone

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import java.lang.reflect.Type

/** Cho phép [lat]/[lng] là số hoặc chuỗi trong JSON. */
class LenientDoubleDeserializer : JsonDeserializer<Double?> {

    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?,
    ): Double? {
        if (json == null || json.isJsonNull) return null
        if (!json.isJsonPrimitive) return null
        val p = json.asJsonPrimitive
        return when {
            p.isNumber -> p.asDouble
            p.isString -> p.asString.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
            else -> null
        }
    }
}
