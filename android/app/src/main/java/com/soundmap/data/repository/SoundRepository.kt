package com.soundmap.data.repository
import com.soundmap.data.api.SoundMapApi
import com.soundmap.data.model.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
class SoundRepository(private val api:SoundMapApi) {
 suspend fun login(email:String,password:String)=api.login(Credentials(email=email,password=password))
 suspend fun register(name:String,email:String,password:String)=api.register(Credentials(name,email,password))
 suspend fun publicRecordings()=api.publicRecordings().recordings
 suspend fun mine()=api.myRecordings().recordings
 suspend fun upload(file:File,lat:Double,lng:Double,duration:Int,public:Boolean,description:String) = api.upload(MultipartBody.Part.createFormData("audio",file.name,file.asRequestBody("audio/wav".toMediaType())),lat.toString().toRequestBody(),lng.toString().toRequestBody(),java.time.Instant.now().toString().toRequestBody(),duration.toString().toRequestBody(),public.toString().toRequestBody(),description.toRequestBody("text/plain; charset=utf-8".toMediaType()))
 suspend fun delete(id:String)=api.delete(id)
}
