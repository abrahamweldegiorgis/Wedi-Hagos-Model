package com.example.wedihagosbusinessmodel1.data.converters

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.time.LocalDate
import java.time.format.DateTimeFormatter

open class DataConverter {

    private val formatter : DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? {
        return date?.format(formatter)
    }

    @TypeConverter
    fun toLocalDate(dateString: String?): LocalDate? {
        return dateString?.let { LocalDate.parse(it, formatter) }
    }

    private val gson = Gson()

    @TypeConverter
    fun fromProductWithQuantity(value: List<Pair<String, Int>>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toProductWithQuantity(value: String?): List<Pair<String, Int>>? {
        val listType = object : TypeToken<List<Pair<String, Int>>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromGabyaList(gabyaList: List<Pair<String,Boolean>>?): String? {
        return gson.toJson(gabyaList)
    }

    @TypeConverter
    fun toGabyaList(gabyaListString: String?): List<Pair<String,Boolean>>? {
        val listType = object : TypeToken<List<Pair<String,Boolean>>>() {}.type
        return gson.fromJson(gabyaListString, listType)
    }

}
