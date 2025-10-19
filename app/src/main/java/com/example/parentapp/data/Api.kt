// app/src/main/java/com/example/parentapp/data/Api.kt
package com.example.parentapp.data

import retrofit2.http.DELETE
import retrofit2.http.Path

import com.example.parentapp.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Dns
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.dnsoverhttps.DnsOverHttps
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.net.InetAddress
import java.util.concurrent.TimeUnit
import android.util.Log
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
data class DeleteResp(val deleted: String)
interface ApiService {
    @GET("api/Videos")
    suspend fun list(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("app") app: String? = null,
        @Query("skip") skip: Int = 0,
        @Query("take") take: Int = 100,
        @Query("q") q: String? = null
    ): ListResponse
    @DELETE("api/Videos/{name}")
    suspend fun delete(
        @Path(value = "name", encoded = true) nameEncoded: String,
        @Query("key") key: String
    ): DeleteResp

}

object Api {

    // Chỉ chặn IP ở bản release để bạn debug bằng IP được
    private val hostGuard: Interceptor = Interceptor { chain ->
        val host = chain.request().url.host
        val isIp = host.matches(Regex("""\d{1,3}(?:\.\d{1,3}){3}"""))
        // CHỈ CHẶN IP khi bạn muốn (tắt ở đây để chạy với IP)
        // if (!BuildConfig.DEBUG && isIp) {
        //     throw IllegalArgumentException("Host guard: URL host is IP ($host). Use domain in release.")
        // }
        chain.proceed(chain.request())
    }


    private val dohUrl: HttpUrl = HttpUrl.Builder()
        .scheme("https").host("cloudflare-dns.com")
        .addPathSegment("dns-query").build()

    private val dohClientBootstrap = OkHttpClient()

    private val dohDns: Dns = DnsOverHttps.Builder()
        .client(dohClientBootstrap).url(dohUrl)
        .bootstrapDnsHosts(InetAddress.getByName("1.1.1.1"), InetAddress.getByName("1.0.0.1"))
        .build()

    // ✅ Đúng cách: object expression
    private val compositeDns: Dns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> = try {
            val ips = dohDns.lookup(hostname)
            Log.i("DNS", "DoH ok: $hostname -> ${ips.joinToString { it.hostAddress }}")
            ips
        } catch (e: Exception) {
            val ips = Dns.SYSTEM.lookup(hostname)
            Log.w("DNS", "DoH fail, fallback SYSTEM: $hostname -> ${ips.joinToString { it.hostAddress }} ; ${e.message}")
            ips
        }
    }


    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
        else HttpLoggingInterceptor.Level.BASIC
    }

    private val http: OkHttpClient = OkHttpClient.Builder()
        .dns(compositeDns)
        .addInterceptor(hostGuard)
        .addInterceptor(logging)
        .retryOnConnectionFailure(true)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val svc: ApiService = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)   // ví dụ: "http://159.223.73.53/"
        .client(http)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(ApiService::class.java)
        .also { Log.i("API_BASE_URL", BuildConfig.API_BASE_URL) }

    val httpClientForPlayer: OkHttpClient get() = http

    fun streamUrl(name: String): String {
        val encoded = URLEncoder.encode(name, StandardCharsets.UTF_8.toString())
        return "${BuildConfig.API_BASE_URL}api/Videos/$encoded"
    }
    fun downloadUrl(name: String): String {
        val encoded = URLEncoder.encode(name, StandardCharsets.UTF_8.toString())
        return "${BuildConfig.API_BASE_URL}api/Videos/$encoded?download=true"
    }
    fun encodeName(raw: String): String =
        URLEncoder.encode(raw, StandardCharsets.UTF_8.toString())
}
