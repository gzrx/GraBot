package com.example.grabot.api

import android.content.Context
import android.util.Base64
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import org.json.JSONObject
import org.json.JSONArray
import androidx.core.content.edit

object RetrofitInstance {
    private const val baseUrl = "https://128.199.120.76/api/"

    private lateinit var cookieJar: PersistentCookieJar

    fun init(context: Context) {
        cookieJar = PersistentCookieJar(context)
    }

    private fun getInstance() : Retrofit {

        val okHttpClient = OkHttpClient.Builder()
            .cookieJar(SessionCookieJar())
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    }

    val grabotApi: GraBotApi = getInstance().create(GraBotApi::class.java)

}

class SessionCookieJar : CookieJar {
    private val cookieStore = mutableMapOf<String, List<Cookie>>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        cookieStore[url.host] = cookies
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return cookieStore[url.host] ?: emptyList()
    }
}

class PersistentCookieJar(context: Context) : CookieJar {

    private val preferences =
        context.getSharedPreferences("cookie_prefs", Context.MODE_PRIVATE)

    private val cookieStore: MutableMap<String, MutableList<Cookie>> = mutableMapOf()

    init {
        loadCookies()
    }

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val host = url.host
        val storedCookies = cookieStore[host] ?: mutableListOf()
        storedCookies.clear()
        storedCookies.addAll(cookies)
        cookieStore[host] = storedCookies
        saveCookies()
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return cookieStore[url.host] ?: emptyList()
    }

    private fun saveCookies() {
        val json = JSONObject()

        cookieStore.forEach { (host, cookies) ->
            val cookieStrings = cookies.map { encodeCookie(it) }
            json.put(host, JSONArray(cookieStrings))
        }

        preferences.edit {
            putString("cookies", json.toString())
        }
    }

    private fun loadCookies() {
        val cookieJson = preferences.getString("cookies", null) ?: return
        val json = JSONObject(cookieJson)

        json.keys().forEach { host ->
            val cookieArray = json.getJSONArray(host)
            val list = mutableListOf<Cookie>()

            for (i in 0 until cookieArray.length()) {
                decodeCookie(cookieArray.getString(i))?.let { list.add(it) }
            }

            cookieStore[host] = list
        }
    }

    private fun encodeCookie(cookie: Cookie): String {
        return Base64.encodeToString(
            cookie.toString().encodeToByteArray(),
            Base64.NO_WRAP
        )
    }

    private fun decodeCookie(encoded: String): Cookie? {
        return try {
            val decoded = String(Base64.decode(encoded, Base64.NO_WRAP))
            Cookie.parse(HttpUrl.Builder()
                .scheme("https")
                .host("example.com")
                .build(), decoded)
        } catch (_: Exception) {
            null
        }
    }
}