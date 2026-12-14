package com.zhejiao.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

@Entity(tableName = "items")
data class Item(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val type: String = "book",
    val title: String = "",
    val creator: String = "",
    val status: Int = 0,      // 0想要 1进行中 2已完成 3搁置 4弃坑
    val rating: Float = 0f,
    val date: String = "",
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id); put("type", type); put("title", title); put("creator", creator)
        put("status", status); put("rating", rating.toDouble()); put("date", date)
        put("note", note); put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(o: JSONObject): Item = Item(
            id = o.optString("id", UUID.randomUUID().toString()),
            type = o.optString("type", "book"),
            title = o.optString("title", ""),
            creator = o.optString("creator", ""),
            status = o.optInt("status", 0),
            rating = o.optDouble("rating", 0.0).toFloat(),
            date = o.optString("date", ""),
            note = o.optString("note", ""),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
        )
    }
}

object ItemJson {
    fun encode(items: List<Item>, updatedAt: Long): String = JSONObject().apply {
        put("updatedAt", updatedAt)
        val arr = JSONArray()
        items.forEach { arr.put(it.toJson()) }
        put("items", arr)
        put("lists", JSONArray())
        put("goals", JSONObject())
    }.toString()

    fun decode(s: String): Pair<List<Item>, Long> {
        val o = JSONObject(s)
        val arr = o.optJSONArray("items") ?: JSONArray()
        val list = ArrayList<Item>()
        for (i in 0 until arr.length()) list.add(Item.fromJson(arr.getJSONObject(i)))
        return list to o.optLong("updatedAt", 0L)
    }
}
