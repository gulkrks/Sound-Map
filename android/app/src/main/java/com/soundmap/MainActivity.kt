package com.soundmap
import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.media.MediaPlayer
import android.media.audiofx.Visualizer
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import com.soundmap.data.api.createApi
import com.soundmap.data.auth.TokenStore
import com.soundmap.data.model.Recording
import com.soundmap.data.repository.SoundRepository
import com.soundmap.ui.auth.AuthViewModel
import com.soundmap.ui.map.MapViewModel
import com.soundmap.ui.recording.*
import com.soundmap.util.Factory
import java.io.File
class MainActivity:ComponentActivity(){
 @Composable private fun Watermark(lower:Boolean=false,content:@Composable BoxScope.()->Unit){Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)){Image(painterResource(R.drawable.sound_map_logo),contentDescription=null,modifier=Modifier.align(if(lower)Alignment.BottomCenter else Alignment.Center).size(320.dp).alpha(0.09f).blur(5.dp));content()}}
 private var playback:MediaPlayer?=null
 private var visualizer:Visualizer?=null
 private var playingId by mutableStateOf<String?>(null)
 private var playbackLevels by mutableStateOf<List<Float>>(emptyList())
 private val tokens by lazy{TokenStore(this)};private val repo by lazy{SoundRepository(createApi(tokens))}
 private val auth by viewModels<AuthViewModel>{Factory{AuthViewModel(repo,tokens)}};private val recorder by viewModels<RecordingViewModel>{Factory{RecordingViewModel(repo)}};private val map by viewModels<MapViewModel>{Factory{MapViewModel(repo)}};private val mine by viewModels<MyRecordingsViewModel>{Factory{MyRecordingsViewModel(repo)}}
 private var location by mutableStateOf<Location?>(null);private var pending:File?=null
 private val perms=registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){g->if(g[Manifest.permission.ACCESS_FINE_LOCATION]==true)locate() else Toast.makeText(this,"Konum izni verilmedi. Paylaşmak için ayarlardan konum iznini aç.",Toast.LENGTH_LONG).show();if(g[Manifest.permission.RECORD_AUDIO]==true)pending?.let(recorder::start)else{pending=null;Toast.makeText(this,"Kayıt için mikrofon izni gerekiyor. Ayarlardan izin verebilirsin.",Toast.LENGTH_LONG).show()}}
 override fun onCreate(s:Bundle?){super.onCreate(s);setContent{MaterialTheme(colorScheme=lightColorScheme(primary=Color(0xFF126B61),onPrimary=Color.White,primaryContainer=Color(0xFFD0EDE5),secondary=Color(0xFF50675F),background=Color(0xFFF5F8F5),surface=Color.White,surfaceVariant=Color(0xFFE5F1EB),onSurface=Color(0xFF182D27))){App()}}}
 private fun locate(){if(ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED){location=null;LocationServices.getFusedLocationProviderClient(this).getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,null).addOnSuccessListener{location=it}}}
 @OptIn(ExperimentalMaterial3Api::class) @Composable fun App(){val a by auth.state.collectAsState();if(!a.loggedIn){Login(a.error,a.loading){e,p,n->auth.login(e,p,n)};return};val r by recorder.state.collectAsState();val public by map.items.collectAsState();val own by mine.items.collectAsState();var tab by remember{mutableStateOf(0)};LaunchedEffect(Unit){map.refresh();mine.refresh();locate()};Scaffold(topBar={TopAppBar(title={Text("Sound Map")},actions={TextButton(onClick=auth::logout){Text("Çıkış")}})},bottomBar={NavigationBar{listOf("Kaydet","Harita","Kayıtlarım").forEachIndexed{i,t->NavigationBarItem(tab==i,{tab=i},{},label={Text(t)})}}}){p->Box(Modifier.padding(p)){when(tab){0->Record(r,location!=null,{start->if(start){locate();val f=File(cacheDir,"sound-${System.currentTimeMillis()}.wav");if(ContextCompat.checkSelfPermission(this@MainActivity,Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED)recorder.start(f)else{pending=f;perms.launch(arrayOf(Manifest.permission.RECORD_AUDIO,Manifest.permission.ACCESS_FINE_LOCATION))}}else recorder.stop()},{recorder.preview()},{recorder.discard()},{location?.let{recorder.upload(it.latitude,it.longitude,true);map.refresh();mine.refresh()}});1->Map(public);else->Mine(own,{mine.delete(it)})}}}}
 @Composable fun Login(err:String?,loading:Boolean,go:(String,String,String?)->Unit){
  var email by remember{mutableStateOf("")};var password by remember{mutableStateOf("")};var name by remember{mutableStateOf("")};var registering by remember{mutableStateOf(false)}
  Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(horizontal=28.dp,vertical=48.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
   Text("◉  SOUND MAP",color=MaterialTheme.colorScheme.primary,style=MaterialTheme.typography.labelLarge,fontWeight=FontWeight.Bold)
   Spacer(Modifier.height(18.dp))
   Text(if(registering)"Hesap oluştur" else "Dünyayı\ndinlemeye başla.",style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Bold)
   Text(if(registering)"Sesleri keşfetmeye başlamak için bilgilerini gir." else "Çevrendeki sesleri kaydet, paylaş ve haritada keşfet.",style=MaterialTheme.typography.bodyLarge,color=MaterialTheme.colorScheme.secondary)
   Spacer(Modifier.height(12.dp))
   if(registering)OutlinedTextField(name,{name=it},modifier=Modifier.fillMaxWidth(),singleLine=true,shape=RoundedCornerShape(16.dp),label={Text("Ad")})
   OutlinedTextField(email,{email=it},modifier=Modifier.fillMaxWidth(),singleLine=true,shape=RoundedCornerShape(16.dp),label={Text("E-posta")})
   OutlinedTextField(password,{password=it},modifier=Modifier.fillMaxWidth(),singleLine=true,visualTransformation=PasswordVisualTransformation(),shape=RoundedCornerShape(16.dp),label={Text("Parola")})
   err?.let{Text(it,color=MaterialTheme.colorScheme.error)}
   Button(enabled=!loading,onClick={go(email,password,if(registering)name else null)},modifier=Modifier.fillMaxWidth().height(54.dp)){Text(if(registering)"Hesap oluştur" else "Giriş yap")}
   OutlinedButton(enabled=!loading,onClick={registering=!registering;auth.clearError()},modifier=Modifier.fillMaxWidth().height(54.dp)){Text(if(registering)"Zaten hesabım var · Giriş yap" else "Yeni hesap oluştur")}
  }
 }
 @Composable fun Record(s:RecordUiState,hasLoc:Boolean,onRecord:(Boolean)->Unit,onPlay:()->Unit,onDelete:()->Unit,onUpload:()->Unit){Watermark(lower=true){Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){Text("YAKININDAKİ SESLER",style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold);Text("Bir anı kaydet",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold);Text("Bulunduğun yerdeki sesleri haritaya ekle.",color=MaterialTheme.colorScheme.secondary);Card(shape=RoundedCornerShape(28.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),modifier=Modifier.fillMaxWidth()){Column(Modifier.fillMaxWidth().padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(16.dp)){if(s.isRecording){val lineColor=MaterialTheme.colorScheme.primary;Canvas(Modifier.fillMaxWidth().height(72.dp)){val values=s.levels;val path=Path();path.moveTo(0f,size.height/2);values.forEachIndexed{i,v->val x=size.width*(i+1)/48f;val y=size.height/2+(if(i%2==0)-1 else 1)*v*size.height*0.48f;path.lineTo(x,y)};path.lineTo(size.width,size.height/2);drawPath(path,lineColor,style=Stroke(width=3.dp.toPx()))}}else Text("◉",style=MaterialTheme.typography.displayLarge,color=MaterialTheme.colorScheme.primary);Text(if(s.isRecording)"Kayıt devam ediyor" else if(s.file!=null)"Kayıt hazır · ${s.duration} sn" else "Kaydetmeye hazır",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold);if(s.file==null)Button(onClick={onRecord(true)},modifier=Modifier.fillMaxWidth()){Text("Kaydı başlat")}else if(s.isRecording)Button(onClick={onRecord(false)},modifier=Modifier.fillMaxWidth()){Text("Kaydı durdur")}else{OutlinedTextField(value=s.description,onValueChange=recorder::setDescription,label={Text("Açıklama (isteğe bağlı)")},supportingText={Text("${s.description.codePointCount(0,s.description.length)}/100")},modifier=Modifier.fillMaxWidth(),maxLines=3);Button(enabled=hasLoc,onClick=onUpload,modifier=Modifier.fillMaxWidth()){Text("Onayla ve paylaş")};Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedButton(onClick=onPlay,modifier=Modifier.weight(1f)){Text("Ön dinle")};OutlinedButton(onClick=onDelete,modifier=Modifier.weight(1f)){Text("Sil")}}}}};Text(if(hasLoc)"●  Konum hazır" else "○  Konum bekleniyor",color=MaterialTheme.colorScheme.secondary,style=MaterialTheme.typography.bodyMedium);s.message?.let{Text(it,color=MaterialTheme.colorScheme.primary)}}}}
 @Composable fun Map(items:List<Recording>){val loadError by map.error.collectAsState();var selected by remember{mutableStateOf<Recording?>(null)};LaunchedEffect(Unit){map.refresh()};val mapView=remember{Configuration.getInstance().userAgentValue=packageName;MapView(this).apply{setMultiTouchControls(true);controller.setZoom(11.0);controller.setCenter(location?.let{GeoPoint(it.latitude,it.longitude)}?:GeoPoint(37.8746,32.4932))}};DisposableEffect(mapView){mapView.onResume();onDispose{mapView.onPause();mapView.onDetach()}};LaunchedEffect(items){mapView.overlays.clear();items.forEach{r->mapView.overlays.add(Marker(mapView).apply{position=GeoPoint(r.latitude,r.longitude);title=r.user_name?:"Ses kaydı";setAnchor(Marker.ANCHOR_CENTER,Marker.ANCHOR_BOTTOM);setOnMarkerClickListener{_,_->selected=r;true}})};if(location==null && items.isNotEmpty())mapView.controller.setCenter(GeoPoint(items[0].latitude,items[0].longitude));mapView.invalidate()};Box(Modifier.fillMaxSize()){AndroidView(factory={mapView},modifier=Modifier.fillMaxSize());Button(onClick={map.refresh()},modifier=Modifier.padding(12.dp)){Text("Haritayı yenile")};loadError?.let{Text(it,modifier=Modifier.align(Alignment.BottomCenter).padding(bottom=30.dp).background(MaterialTheme.colorScheme.surface).padding(8.dp),color=MaterialTheme.colorScheme.error)};Text("© OpenStreetMap katkıda bulunanları",modifier=Modifier.align(androidx.compose.ui.Alignment.BottomEnd).padding(4.dp),color=androidx.compose.ui.graphics.Color.Black)};selected?.let{Detail(it){selected=null}}}
 private fun soundLabel(label:String):String = mapOf("Speech" to "Konuşma", "Music" to "Müzik", "Bird" to "Kuş sesi", "Bird vocalization, bird call, bird song" to "Kuş sesi", "Dog" to "Köpek sesi", "Bark" to "Havlama", "Cat" to "Kedi sesi", "Meow" to "Miyavlama", "Traffic noise, roadway noise" to "Trafik sesi", "Vehicle" to "Araç sesi", "Rain" to "Yağmur", "Wind" to "Rüzgâr", "Water" to "Su sesi", "Silence" to "Sessizlik")[label] ?: label
 @Composable fun Detail(r:Recording,dismiss:()->Unit){AlertDialog(onDismissRequest={stopPlayback();dismiss()},title={Text(r.user_name?:"Ses kaydı")},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Text("${r.duration} saniye\n${r.recorded_at}");r.description?.takeIf{it.isNotBlank()}?.let{Text(it)};val label=r.analysis_label;if(label==null||label=="model_pending")Text("Ses türü henüz analiz edilmedi. Daha sonra haritayı yenile.") else{Text("Tahmini ses türü: ${soundLabel(label)}");r.analysis_confidence?.let{Text("Tahmin puanı: %${(it.coerceIn(0f,1f)*100).toInt()}")};Text("Bu sonuç bir tahmindir.",style=MaterialTheme.typography.bodySmall)}}},confirmButton={Button(onClick={play(r.audio_url)}){Text("Sesi oynat")}},dismissButton={Row{TextButton(onClick={stopPlayback()}){Text("Durdur")};TextButton(onClick={stopPlayback();dismiss()}){Text("Kapat")}}})}
 private fun stopPlayback(){visualizer?.release();visualizer=null;playback?.release();playback=null;playingId=null;playbackLevels=emptyList()}
 override fun onDestroy(){stopPlayback();super.onDestroy()}
 private fun play(url:String,id:String?=null){stopPlayback();val player=MediaPlayer();playback=player;playingId=id;try{player.setDataSource("${com.soundmap.BuildConfig.API_BASE_URL.trimEnd('/')}$url");player.setOnPreparedListener{media->media.start();if(id!=null)startVisualizer(media)};player.setOnCompletionListener{stopPlayback()};player.setOnErrorListener{_,_,_->stopPlayback();Toast.makeText(this,"Ses oynatılamadı. Bağlantını kontrol edip tekrar dene.",Toast.LENGTH_LONG).show();true};player.prepareAsync()}catch(e:Exception){stopPlayback();Toast.makeText(this,"Ses oynatılamadı. Bağlantını kontrol edip tekrar dene.",Toast.LENGTH_LONG).show()}}
 private fun startVisualizer(player:MediaPlayer){try{val effect=Visualizer(player.audioSessionId);visualizer=effect;effect.captureSize=Visualizer.getCaptureSizeRange()[0];effect.setDataCaptureListener(object:Visualizer.OnDataCaptureListener{override fun onWaveFormDataCapture(v:Visualizer?,waveform:ByteArray?,rate:Int){if(waveform==null)return;val level=waveform.maxOfOrNull{kotlin.math.abs((it.toInt() and 255)-128)}?.div(128f)?:0f;runOnUiThread{if(visualizer===effect)playbackLevels=(playbackLevels+level).takeLast(48)}};override fun onFftDataCapture(v:Visualizer?,fft:ByteArray?,rate:Int){}},Visualizer.getMaxCaptureRate()/2,true,false);effect.enabled=true}catch(e:Exception){visualizer?.release();visualizer=null}}
 @Composable fun PlaybackWave(){val lineColor=MaterialTheme.colorScheme.primary;val levels=playbackLevels;Canvas(Modifier.fillMaxWidth().height(48.dp)){val path=Path();path.moveTo(0f,size.height/2);levels.forEachIndexed{i,v->path.lineTo(size.width*(i+1)/48f,size.height/2+(if(i%2==0)-1 else 1)*v*size.height*0.48f)};path.lineTo(size.width,size.height/2);drawPath(path,lineColor,style=Stroke(width=3.dp.toPx()))}}
 @Composable fun Mine(items:List<Recording>,del:(String)->Unit){val loadError by mine.error.collectAsState();LaunchedEffect(Unit){mine.refresh()};Watermark{Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Text("KÜTÜPHANEM",style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold);Text("Kayıtlarım",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold);Text("Kaydettiğin sesler burada.",color=MaterialTheme.colorScheme.secondary);if(loadError!=null){Text(loadError!!,color=MaterialTheme.colorScheme.error);TextButton(onClick={mine.refresh()}){Text("Tekrar dene")}};if(items.isEmpty() && loadError==null)Card(shape=RoundedCornerShape(24.dp),modifier=Modifier.fillMaxWidth()){Text("Henüz kayıt yok. İlk sesini kaydetmeye ne dersin?",Modifier.padding(24.dp))};items.forEach{r->Card(shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(18.dp)){Text("◉  Ses kaydı",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold);Text("${r.duration} saniye · ${r.recorded_at.take(10)}",color=MaterialTheme.colorScheme.secondary,style=MaterialTheme.typography.bodyMedium);r.description?.takeIf{it.isNotBlank()}?.let{Text(it)};if(playingId==r.id)PlaybackWave();Row{TextButton(onClick={play(r.audio_url,r.id)}){Text("Dinle")};TextButton(onClick={stopPlayback()}){Text("Durdur")};TextButton(onClick={del(r.id)}){Text("Sil")}}}}}}}}
}
