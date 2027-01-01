package com.soundmap.ui.recording
import android.media.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soundmap.data.repository.SoundRepository
import com.soundmap.util.userError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
data class RecordUiState(val isRecording:Boolean=false,val file:File?=null,val duration:Int=0,val message:String?=null,val levels:List<Float> = emptyList(),val description:String="")
class RecordingViewModel(private val repo:SoundRepository):ViewModel(){
 private val _state=MutableStateFlow(RecordUiState());val state=_state.asStateFlow();private var input:AudioRecord?=null;private var player:MediaPlayer?=null;private var running=false;private var started=0L;private val rate=44100;private val channel=AudioFormat.CHANNEL_IN_MONO;private val format=AudioFormat.ENCODING_PCM_16BIT
 fun start(file:File){runCatching{val size=AudioRecord.getMinBufferSize(rate,channel,format).coerceAtLeast(4096);input=AudioRecord(MediaRecorder.AudioSource.MIC,rate,channel,format,size);FileOutputStream(file).use{it.write(ByteArray(44))};input!!.startRecording();running=true;started=System.currentTimeMillis();Thread{append(file,size)}.start();_state.value=RecordUiState(true,file)}.onFailure{_state.value=RecordUiState(message="Mikrofon başlatılamadı: ${it.message}")}}
 private fun append(file:File,size:Int){val b=ByteArray(size);FileOutputStream(file,true).use{out->while(running){val n=input?.read(b,0,b.size)?:-1;if(n>0){out.write(b,0,n);var peak=0;for(i in 0 until n-1 step 2){val value=((b[i].toInt() and 255) or (b[i+1].toInt() shl 8)).toShort().toInt();peak=maxOf(peak,kotlin.math.abs(value))};_state.update{state->if(state.isRecording)state.copy(levels=(state.levels+(peak/32768f).coerceIn(0f,1f)).takeLast(48)) else state}}}}}
 fun stop(){runCatching{running=false;input?.stop();input?.release();input=null;val s=((System.currentTimeMillis()-started)/1000).toInt().coerceAtLeast(1);val f=_state.value.file?:return;header(f);_state.value=_state.value.copy(isRecording=false,duration=s,message="Kayıt hazır. Ön dinleyebilirsin.")}.onFailure{_state.value=RecordUiState(message="Kayıt durdurulamadı: ${it.message}")}}
 private fun header(f:File){val data=(f.length()-44).coerceAtLeast(0).toInt();val h=ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);h.put("RIFF".toByteArray());h.putInt(36+data);h.put("WAVEfmt ".toByteArray());h.putInt(16);h.putShort(1);h.putShort(1);h.putInt(rate);h.putInt(rate*2);h.putShort(2);h.putShort(16);h.put("data".toByteArray());h.putInt(data);java.io.RandomAccessFile(f,"rw").use{it.seek(0);it.write(h.array())}}
 fun preview(){val f=_state.value.file?:return;runCatching{player?.release();player=MediaPlayer().apply{setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());setDataSource(f.path);setOnPreparedListener{start();_state.value=_state.value.copy(message="Ön dinleme oynatılıyor.")};setOnCompletionListener{release();player=null};setOnErrorListener{_,_,_-> _state.value=_state.value.copy(message="Ön dinleme başlatılamadı.");true};prepareAsync()}}.onFailure{_state.value=_state.value.copy(message="Ön dinleme başlatılamadı: ${it.message}")}}
 fun setDescription(text:String){if(text.codePointCount(0,text.length)<=100)_state.update{it.copy(description=text)}}
 fun discard(){_state.value.file?.delete();_state.value=RecordUiState(message="Kayıt silindi.")};fun upload(lat:Double,lng:Double,public:Boolean)=viewModelScope.launch{val s=_state.value;val f=s.file?:return@launch;runCatching{repo.upload(f,lat,lng,s.duration,public,s.description)}.onSuccess{f.delete();_state.value=RecordUiState(message="Kayıt yüklendi.")}.onFailure{_state.value=s.copy(message=userError(it,"Yükleme")+" Kaydın cihazda duruyor; tekrar deneyebilirsin.")}};override fun onCleared(){running=false;input?.release();player?.release()}
}
