package org.setu.car_meets_assignment.models

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.concurrent.atomic.AtomicLong

class CarmeetStore(private val file: File){
    private val carmeets = ArrayList<CarmeetModel>()
    private val lastId = AtomicLong(0L)

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    init {
        load()
    }

    private fun load() {
        if (!file.exists()) return

        val type = object : TypeToken<ArrayList<CarmeetModel>>() {}.type

        val loaded: ArrayList<CarmeetModel> =
            gson.fromJson(file.readText(), type) ?: arrayListOf()

        carmeets.clear()
        carmeets.addAll(loaded)

        lastId.set(carmeets.maxOfOrNull { it.id } ?: 0L)
    }

    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(gson.toJson(carmeets))
    }

    fun findAll(): List<CarmeetModel> {
        return carmeets
    }

    fun create(carmeet: CarmeetModel) {
        carmeet.validate()
        carmeet.id = lastId.incrementAndGet()
        carmeets.add(carmeet)
        save()
    }

    fun update(carmeet: CarmeetModel): Boolean {
        carmeet.validate()

        val foundCarmeet = findOnebyID(carmeet.id)
        return if (foundCarmeet != null) {
            foundCarmeet.title = carmeet.title;
            foundCarmeet.description = carmeet.description;
            foundCarmeet.x = carmeet.x;
            foundCarmeet.y = carmeet.y;
            foundCarmeet.date = carmeet.date;
            foundCarmeet.imageUri = carmeet.imageUri
            save()
            true
        } else {
            false
        }
    }

    fun delete(id: Long): Boolean {
        val foundCarmeet = findOnebyID(id)
        return if (foundCarmeet != null) {
            carmeets.remove(foundCarmeet)
            save()
            true
        } else {
            false
        }
    }

    fun findOnebyID(id: Long): CarmeetModel? {
        return carmeets.find { p -> p.id == id }
    }

    fun findOnebyLocation(x: Double, y: Double): CarmeetModel? {
        return carmeets.find { p ->
            p.x == x && p.y == y
        }
    }

    // Meets whose title, description or date contain the query (ignoring case).
    // A blank query returns every meet.
    fun search(query: String): List<CarmeetModel> {
        val q = query.trim()
        if (q.isEmpty()) return findAll()

        return carmeets.filter { meet ->
            meet.title.contains(q, ignoreCase = true) ||
                meet.description.contains(q, ignoreCase = true) ||
                meet.date.contains(q)
        }
    }
}

