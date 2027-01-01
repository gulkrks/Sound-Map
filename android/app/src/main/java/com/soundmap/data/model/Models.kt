package com.soundmap.data.model

data class User(val id: String, val name: String, val email: String)
data class AuthResponse(val user: User, val token: String)
data class Recording(val id:String, val user_id:String, val audio_url:String, val latitude:Double, val longitude:Double, val recorded_at:String, val duration:Int, val is_public:Boolean, val description:String?=null, val intensity:Float?=null, val waveform:List<Int> = emptyList(), val analysis_label:String?=null, val analysis_confidence:Float?=null, val user_name:String? = null)
data class RecordingResponse(val recording: Recording)
data class RecordingsResponse(val recordings: List<Recording>)
data class Credentials(val name:String?=null, val email:String, val password:String)
