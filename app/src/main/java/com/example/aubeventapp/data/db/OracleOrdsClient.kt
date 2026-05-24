package com.example.aubeventapp.data.db

import android.util.Base64
import android.util.Log
import com.example.aubeventapp.data.model.Event
import com.example.aubeventapp.data.model.Feedback
import com.example.aubeventapp.data.model.Registration
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * OracleOrdsClient
 * ─────────────────────────────────────────────────────────────────────────────
 * Communicates with an Oracle REST Data Services (ORDS) endpoint.
 *
 * No JDBC / Oracle driver needed on Android.
 * All queries go through ORDS REST endpoints (JSON over HTTP).
 *
 * Oracle-side setup required (run once in SQL Developer / SQLcl):
 * ─────────────────────────────────────────────────────────────────────────────
 *
 * -- 1. Create tables
 * CREATE TABLE events (
 *   id               NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 *   title            VARCHAR2(255)  NOT NULL,
 *   description      CLOB,
 *   category         VARCHAR2(50),
 *   venue            VARCHAR2(255),
 *   event_date       VARCHAR2(20),
 *   event_time       VARCHAR2(20),
 *   capacity         NUMBER DEFAULT 100,
 *   registered_count NUMBER DEFAULT 0,
 *   organizer_name   VARCHAR2(255),
 *   is_published     NUMBER(1) DEFAULT 1
 * );
 *
 * CREATE TABLE registrations (
 *   id             NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 *   event_id       NUMBER REFERENCES events(id) ON DELETE CASCADE,
 *   student_name   VARCHAR2(255),
 *   student_email  VARCHAR2(255),
 *   faculty        VARCHAR2(255),
 *   registered_at  VARCHAR2(30)
 * );
 *
 * -- 2. Enable ORDS on schema
 * BEGIN
 *   ORDS.ENABLE_SCHEMA(p_enabled => TRUE, p_schema => 'ACLEDA_EVENTS',
 *                      p_url_mapping_type => 'BASE_PATH',
 *                      p_url_mapping_pattern => 'acleda', p_auto_rest_auth => FALSE);
 *   COMMIT;
 * END;
 *
 * -- 3. Enable AutoREST on each table
 * BEGIN
 *   ORDS.ENABLE_OBJECT(p_enabled => TRUE, p_schema => 'ACLEDA_EVENTS',
 *                      p_object => 'EVENTS', p_object_type => 'TABLE',
 *                      p_object_alias => 'events', p_auto_rest_auth => FALSE);
 *   ORDS.ENABLE_OBJECT(p_enabled => TRUE, p_schema => 'ACLEDA_EVENTS',
 *                      p_object => 'REGISTRATIONS', p_object_type => 'TABLE',
 *                      p_object_alias => 'registrations', p_auto_rest_auth => FALSE);
 *   COMMIT;
 * END;
 *
 * -- After that your REST endpoints are:
 * --   GET/POST  https://<host>/ords/acleda/events/
 * --   GET/POST  https://<host>/ords/acleda/registrations/
 * --   PUT       https://<host>/ords/acleda/events/{id}
 * --   DELETE    https://<host>/ords/acleda/events/{id}
 * ─────────────────────────────────────────────────────────────────────────────
 */
class OracleOrdsClient(
    private val ordsBaseUrl: String,   // e.g. "https://myserver.com/ords/acleda"
    private val username: String,
    private val password: String
) {
    private val TAG = "OracleOrdsClient"

    // Basic-auth header value
    private val authHeader: String
        get() {
            val credentials = "$username:$password"
            return "Basic " + Base64.encodeToString(
                credentials.toByteArray(Charsets.UTF_8),
                Base64.NO_WRAP
            )
        }

    // ─── Connection helpers ───────────────────────────────────────────────────

    private fun openConnection(urlStr: String, method: String = "GET"): HttpURLConnection {
        val url  = URL(urlStr)
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.setRequestProperty("Authorization", authHeader)
        conn.setRequestProperty("Content-Type", "application/json")
        conn.setRequestProperty("Accept", "application/json")
        conn.connectTimeout = 15_000
        conn.readTimeout    = 15_000
        return conn
    }

    private fun get(path: String): Pair<Int, String> {
        val conn = openConnection("$ordsBaseUrl/$path")
        val code = conn.responseCode
        val body = if (code in 200..299)
            conn.inputStream.bufferedReader().readText()
        else
            conn.errorStream?.bufferedReader()?.readText() ?: ""
        conn.disconnect()
        return Pair(code, body)
    }

    private fun post(path: String, jsonBody: String): Pair<Int, String> {
        val conn = openConnection("$ordsBaseUrl/$path", "POST")
        conn.doOutput = true
        conn.outputStream.bufferedWriter().use { it.write(jsonBody) }
        val code = conn.responseCode
        val body = if (code in 200..299)
            conn.inputStream.bufferedReader().readText()
        else
            conn.errorStream?.bufferedReader()?.readText() ?: ""
        conn.disconnect()
        return Pair(code, body)
    }

    private fun put(path: String, jsonBody: String): Pair<Int, String> {
        val conn = openConnection("$ordsBaseUrl/$path", "PUT")
        conn.doOutput = true
        conn.outputStream.bufferedWriter().use { it.write(jsonBody) }
        val code = conn.responseCode
        val body = if (code in 200..299)
            conn.inputStream.bufferedReader().readText()
        else
            conn.errorStream?.bufferedReader()?.readText() ?: ""
        conn.disconnect()
        return Pair(code, body)
    }

    // ─── Test connection ──────────────────────────────────────────────────────

    suspend fun testConnection(): OracleResult<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            val (code, _) = get("events/?limit=1")
            if (code in 200..299)
                OracleResult.Success("Connected successfully (HTTP $code)")
            else
                OracleResult.Error("HTTP $code — check ORDS URL and credentials")
        } catch (e: Exception) {
            Log.e(TAG, "testConnection failed", e)
            OracleResult.Error("Cannot reach Oracle ORDS: ${e.message}")
        }
    }

    // ─── PUSH: SQLite Events → Oracle ────────────────────────────────────────

    suspend fun pushEvents(events: List<Event>): OracleResult<SyncStats> =
        withContext(Dispatchers.IO) {
            val results = events.map { event ->
                async {
                    try {
                        val json = eventToJson(event)
                        val (code, _) = put("events/${event.id}", json)
                        if (code == 404) {
                            val (postCode, _) = post("events/", json)
                            if (postCode in 200..201) 1 else -1
                        } else if (code in 200..299) {
                            1
                        } else {
                            Log.w(TAG, "pushEvents event ${event.id} → HTTP $code")
                            -1
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "pushEvents error for event ${event.id}", e)
                        -1
                    }
                }
            }.awaitAll()

            val pushed = results.count { it == 1 }
            val errors = results.count { it == -1 }
            OracleResult.Success(SyncStats(eventsPushed = pushed, errors = errors))
        }

    // ─── PULL: Oracle Events → SQLite ────────────────────────────────────────

    suspend fun pullEvents(): OracleResult<List<Event>> = withContext(Dispatchers.IO) {
        return@withContext try {
            val allEvents = mutableListOf<Event>()
            var offset = 0
            val limit  = 25
            var hasMore = true

            while (hasMore) {
                val (code, body) = get("events/?offset=$offset&limit=$limit")
                if (code !in 200..299) {
                    return@withContext OracleResult.Error("HTTP $code pulling events")
                }
                val root  = JSONObject(body)
                val items = root.optJSONArray("items") ?: JSONArray()
                for (i in 0 until items.length()) {
                    allEvents.add(jsonToEvent(items.getJSONObject(i)))
                }
                offset  += limit
                hasMore = allEvents.size < root.optInt("count", 0)
                if (items.length() < limit) hasMore = false
            }
            OracleResult.Success(allEvents)
        } catch (e: Exception) {
            Log.e(TAG, "pullEvents failed", e)
            OracleResult.Error("Pull failed: ${e.message}")
        }
    }

    // ─── PUSH: Registrations → Oracle ────────────────────────────────────────

    suspend fun pushRegistrations(regs: List<Registration>): OracleResult<SyncStats> =
        withContext(Dispatchers.IO) {
            val results = regs.map { reg ->
                async {
                    try {
                        val json = registrationToJson(reg)
                        val (code, _) = put("registrations/${reg.id}", json)
                        if (code == 404) {
                            val (postCode, _) = post("registrations/", json)
                            if (postCode in 200..201) 1 else -1
                        } else if (code in 200..299) {
                            1
                        } else {
                            -1
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "pushRegistrations error for reg ${reg.id}", e)
                        -1
                    }
                }
            }.awaitAll()

            val pushed = results.count { it == 1 }
            val errors = results.count { it == -1 }
            OracleResult.Success(SyncStats(registrationsSynced = pushed, errors = errors))
        }

    // ─── PULL: Registrations → SQLite ────────────────────────────────────────

    suspend fun pullRegistrations(): OracleResult<List<Registration>> =
        withContext(Dispatchers.IO) {
            return@withContext try {
                val allRegs = mutableListOf<Registration>()
                var offset  = 0
                val limit   = 50
                var hasMore = true
                while (hasMore) {
                    val (code, body) = get("registrations/?offset=$offset&limit=$limit")
                    if (code !in 200..299) {
                        return@withContext OracleResult.Error("HTTP $code pulling registrations")
                    }
                    val root  = JSONObject(body)
                    val items = root.optJSONArray("items") ?: JSONArray()
                    for (i in 0 until items.length()) {
                        allRegs.add(jsonToRegistration(items.getJSONObject(i)))
                    }
                    offset += limit
                    if (items.length() < limit) hasMore = false
                }
                OracleResult.Success(allRegs)
            } catch (e: Exception) {
                Log.e(TAG, "pullRegistrations failed", e)
                OracleResult.Error("Pull registrations failed: ${e.message}")
            }
        }

    // ─── PUSH: Feedback → Oracle ─────────────────────────────────────────────

    suspend fun pushFeedback(feedbackList: List<Feedback>): OracleResult<SyncStats> =
        withContext(Dispatchers.IO) {
            val results = feedbackList.map { fb ->
                async {
                    try {
                        val json = feedbackToJson(fb)
                        val (code, _) = put("feedback/${fb.id}", json)
                        if (code == 404) {
                            val (postCode, _) = post("feedback/", json)
                            if (postCode in 200..201) 1 else -1
                        } else if (code in 200..299) {
                            1
                        } else {
                            -1
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "pushFeedback error for fb ${fb.id}", e)
                        -1
                    }
                }
            }.awaitAll()

            val pushed = results.count { it == 1 }
            val errors = results.count { it == -1 }
            OracleResult.Success(SyncStats(feedbackSynced = pushed, errors = errors))
        }

    // ─── PULL: Feedback → SQLite ─────────────────────────────────────────────

    suspend fun pullFeedback(): OracleResult<List<Feedback>> =
        withContext(Dispatchers.IO) {
            return@withContext try {
                val allFeedback = mutableListOf<Feedback>()
                var offset = 0
                val limit = 50
                var hasMore = true
                while (hasMore) {
                    val (code, body) = get("feedback/?offset=$offset&limit=$limit")
                    if (code !in 200..299) {
                        return@withContext OracleResult.Error("HTTP $code pulling feedback")
                    }
                    val root = JSONObject(body)
                    val items = root.optJSONArray("items") ?: JSONArray()
                    for (i in 0 until items.length()) {
                        allFeedback.add(jsonToFeedback(items.getJSONObject(i)))
                    }
                    offset += limit
                    if (items.length() < limit) hasMore = false
                }
                OracleResult.Success(allFeedback)
            } catch (e: Exception) {
                Log.e(TAG, "pullFeedback failed", e)
                OracleResult.Error("Pull feedback failed: ${e.message}")
            }
        }

    // ─── JSON ↔ Model helpers ─────────────────────────────────────────────────

    private fun eventToJson(event: Event): String =
        JSONObject().apply {
            put("id",               event.id)
            put("title",            event.title)
            put("description",      event.description)
            put("category",         event.category)
            put("venue",            event.venue)
            put("event_date",       event.date)
            put("event_time",       event.time)
            put("capacity",         event.capacity)
            put("registered_count", event.registeredCount)
            put("organizer_name",   event.organizerName)
            put("is_published",     if (event.isPublished) 1 else 0)
        }.toString()

    private fun jsonToEvent(obj: JSONObject): Event =
        Event(
            id              = obj.optInt("id"),
            title           = obj.optString("title"),
            description     = obj.optString("description"),
            category        = obj.optString("category"),
            venue           = obj.optString("venue"),
            date            = obj.optString("event_date"),
            time            = obj.optString("event_time"),
            capacity        = obj.optInt("capacity", 100),
            registeredCount = obj.optInt("registered_count", 0),
            organizerName   = obj.optString("organizer_name"),
            isPublished     = obj.optInt("is_published", 1) == 1
        )

    private fun registrationToJson(reg: Registration): String =
        JSONObject().apply {
            put("id",            reg.id)
            put("event_id",      reg.eventId)
            put("student_name",  reg.studentName)
            put("student_email", reg.studentEmail)
            put("faculty",       reg.faculty)
            put("registered_at", reg.registeredAt)
        }.toString()

    private fun jsonToRegistration(obj: JSONObject): Registration =
        Registration(
            id           = obj.optInt("id"),
            eventId      = obj.optInt("event_id"),
            studentName  = obj.optString("student_name"),
            studentEmail = obj.optString("student_email"),
            faculty      = obj.optString("faculty"),
            registeredAt = obj.optString("registered_at")
        )

    private fun feedbackToJson(fb: Feedback): String =
        JSONObject().apply {
            put("id",           fb.id)
            put("event_id",     fb.eventId)
            put("student_name", fb.studentName)
            put("rating",       fb.rating)
            put("review",       fb.review)
            put("submitted_at", fb.submittedAt)
        }.toString()

    private fun jsonToFeedback(obj: JSONObject): Feedback =
        Feedback(
            id          = obj.optInt("id"),
            eventId     = obj.optInt("event_id"),
            studentName = obj.optString("student_name"),
            rating      = obj.optDouble("rating").toFloat(),
            review      = obj.optString("review"),
            submittedAt = obj.optString("submitted_at")
        )
}

// ─── Result wrapper ───────────────────────────────────────────────────────────

sealed class OracleResult<out T> {
    data class Success<T>(val data: T) : OracleResult<T>()
    data class Error(val message: String) : OracleResult<Nothing>()
}

data class SyncStats(
    val eventsPushed: Int = 0,
    val eventsPulled: Int = 0,
    val registrationsSynced: Int = 0,
    val feedbackSynced: Int = 0,
    val errors: Int = 0
)
