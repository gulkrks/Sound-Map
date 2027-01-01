package com.soundmap.data.api
import com.soundmap.BuildConfig
import com.soundmap.data.auth.TokenStore
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
fun createApi(tokenStore: TokenStore): SoundMapApi = Retrofit.Builder().baseUrl(BuildConfig.API_BASE_URL).client(OkHttpClient.Builder().addInterceptor { chain -> chain.proceed(chain.request().newBuilder().apply { tokenStore.token()?.let { header("Authorization","Bearer $it") } }.build()) }.build()).addConverterFactory(GsonConverterFactory.create()).build().create(SoundMapApi::class.java)
