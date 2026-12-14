package es.uniovi.biblioteca_freetoplay.data.db

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import es.uniovi.biblioteca_freetoplay.domain.models.Requirements

/** Pasa las listas y los objetos de requisitos a texto (JSON) para poder guardarlos en SQLite. */
class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        if (value == null) return null
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromRequirements(value: Requirements?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toRequirements(value: String?): Requirements? {
        if (value == null) return null
        val type = object : TypeToken<Requirements>() {}.type
        return gson.fromJson(value, type)
    }
}
