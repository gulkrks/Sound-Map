package com.soundmap.data.api
import com.soundmap.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*
interface SoundMapApi {
 @POST("auth/register") suspend fun register(@Body body:Credentials):AuthResponse
 @POST("auth/login") suspend fun login(@Body body:Credentials):AuthResponse
 @GET("recordings") suspend fun publicRecordings():RecordingsResponse
 @GET("recordings/me") suspend fun myRecordings():RecordingsResponse
 @Multipart @POST("recordings") suspend fun upload(@Part audio:MultipartBody.Part,@Part("latitude") latitude:RequestBody,@Part("longitude") longitude:RequestBody,@Part("recordedAt") recordedAt:RequestBody,@Part("duration") duration:RequestBody,@Part("isPublic") isPublic:RequestBody,@Part("description") description:RequestBody):RecordingResponse
 @DELETE("recordings/{id}") suspend fun delete(@Path("id") id:String)
}
