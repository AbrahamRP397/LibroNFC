package mx.edu.utez.bibliotecanfc.data.retrofit

import mx.edu.utez.bibliotecanfc.BuildConfig
import okhttp3.Credentials
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiAuthState {
    @Volatile private var authorizationHeader: String? = null
    @Synchronized fun setCredentials(username: String, password: String) {
        authorizationHeader = Credentials.basic(username.trim(), password, Charsets.UTF_8)
    }
    @Synchronized fun clear() { authorizationHeader = null }
    fun currentAuthorizationHeader(): String? = authorizationHeader
}

object RetrofitClient {
    private val client = OkHttpClient.Builder().addInterceptor { chain ->
        val request = chain.request()
        val credentials = ApiAuthState.currentAuthorizationHeader()
        chain.proceed(if (credentials == null) request else request.newBuilder().header("Authorization", credentials).build())
    }.connectTimeout(8, TimeUnit.SECONDS).readTimeout(12, TimeUnit.SECONDS).writeTimeout(12, TimeUnit.SECONDS).build()

    val apiService: ApiService by lazy {
        Retrofit.Builder().baseUrl(BuildConfig.LIBRARY_API_BASE_URL).client(client)
            .addConverterFactory(GsonConverterFactory.create()).build().create(ApiService::class.java)
    }
}
