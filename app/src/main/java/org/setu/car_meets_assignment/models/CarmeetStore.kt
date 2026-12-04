package org.setu.car_meets_assignment.models

import java.util.concurrent.atomic.AtomicLong

class CarmeetStore {
    private val carmeets = ArrayList<CarmeetModel>()
    private val lastId = AtomicLong(0L)


    fun findAll(): List<CarmeetModel> {
        return carmeets
    }

    fun create(carmeet: CarmeetModel) {
        carmeet.validate()
        carmeet.id = lastId.incrementAndGet()
        carmeets.add(carmeet)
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
            true
        } else {
            false
        }
    }

    fun delete(id: Long): Boolean {
        val foundCarmeet = findOnebyID(id)
        return if (foundCarmeet != null) {
            carmeets.remove(foundCarmeet)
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
}

