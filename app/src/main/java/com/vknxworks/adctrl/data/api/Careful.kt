package com.vknxworks.adctrl.data.api

import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/*
 * AdGuard Home takes some settings only as a whole: the custom rules, the access list, a client. So what is sent has to
 * start from what the server has at that moment, with only your change in it. A part that is missing from the server's
 * answer is unknown, never empty.
 */

/** GET [path] as an object that has all of [keys]; [AghError.Incomplete] when one is missing. */
suspend fun AghClient.getWhole(path: String, vararg keys: String): JsonObject {
    val o = get(path) as? JsonObject ?: throw AghError.Incomplete()
    if (keys.any { it !in o }) throw AghError.Incomplete()
    return o
}

suspend fun <T> AghClient.getWhole(path: String, strategy: DeserializationStrategy<T>, vararg keys: String): T = decode(strategy, getWhole(path, *keys))

/** The list of texts under [key]; null is how AdGuard Home sometimes writes an empty one. */
fun JsonObject.texts(key: String): List<String> = when (val l = this[key]) {
    is JsonNull -> emptyList()
    is JsonArray -> l.map { (it as? JsonPrimitive)?.contentOrNull ?: throw AghError.Incomplete() }
    else -> throw AghError.Incomplete()
}

/** The custom rules as they are on the server now, to change and send back. */
suspend fun AghClient.userRules(): List<String> = getWhole("filtering/status", FilteringStatus.serializer(), "user_rules").userRules

/** The rewrites. Only an answer that can be read counts, so "none" is what the server said. */
suspend fun AghClient.rewrites(): List<Rewrite> = get("rewrite/list").let { if (it is JsonNull) emptyList() else decode(ListSerializer(Rewrite.serializer()), it) }

object Change {
    /** [now] with the change from [was] to [new]: what was added is added, what was taken away is taken away. */
    fun <T> list(was: List<T>, new: List<T>, now: List<T>): List<T> = when {
        new == was -> now
        now == was -> new
        else -> {
            val gone = was - new.toSet()
            val kept = now - gone.toSet()
            kept + (new - was.toSet()).filter { it !in kept }
        }
    }

    /** The same for any value: an object key by key, everything else as a whole. Null is a key that isn't there. */
    fun value(was: JsonElement?, new: JsonElement?, now: JsonElement?): JsonElement? = when {
        new == was -> now
        new is JsonObject && now is JsonObject -> objects(was as? JsonObject ?: JsonObject(emptyMap()), new, now)
        new is JsonArray && (was == null || was is JsonArray || was is JsonNull) && now is JsonArray -> JsonArray(list(was as? JsonArray ?: JsonArray(emptyList()), new, now))
        else -> new
    }

    /** [now] with every key that differs between [was] and [new]; keys this app doesn't know stay as they are. */
    fun objects(was: JsonObject, new: JsonObject, now: JsonObject): JsonObject {
        val out = now.toMutableMap()
        for (k in was.keys + new.keys) {
            if (was[k] == new[k]) continue
            val v = value(was[k], new[k], now[k])
            if (v == null) out.remove(k) else out[k] = v
        }
        return JsonObject(out)
    }
}
