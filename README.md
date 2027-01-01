# Sound Map

Sound Map, çevredeki sesleri konumlarıyla birlikte kaydetmek ve harita üzerinden keşfetmek için geliştirilmiş bir Android öğrenci projesidir. Kullanıcı ses kaydı alır, isterse kısa bir açıklama ekler ve kaydı paylaşır. Paylaşılan kayıtlar haritada gösterilir ve diğer kullanıcılar tarafından dinlenebilir.

## Özellikler

- Hesap oluşturma, giriş yapma ve JWT ile oturum yönetimi.
- Mikrofon izniyle ses kaydetme, kaydı durdurma ve paylaşmadan önce dinleme.
- Kayıt sırasında ses düzeyine göre hareket eden çizgi.
- Kayıt için isteğe bağlı, en fazla 100 karakterlik açıklama.
- Konum izniyle alınan konumu ses kaydıyla birlikte paylaşma.
- OpenStreetMap üzerinde paylaşılan kayıtları işaretleme, ayrıntılarını açma ve dinleme.
- **Kayıtlarım** ekranında kullanıcının kayıtlarını listeleme, dinleme, oynatmayı durdurma ve silme.
- İsteğe bağlı YAMNet servisiyle ses türü tahmini ve tahmin puanını gösterme.

Ses sınıflandırması bir tahmindir; sonucu kesin olarak değerlendirilmemelidir. Analiz servisi çalışmıyorsa kayıt paylaşılabilir, ancak tahmin hazır görünmez.

## Kullanılan teknolojiler

| Bileşen | Teknoloji ve görevi |
| --- | --- |
| Android uygulaması | Kotlin, Jetpack Compose ve MVVM; ekranlar ve kayıt işlemleri |
| Konum ve harita | Google Play konum servisleri, osmdroid ve OpenStreetMap |
| Android–sunucu iletişimi | Retrofit ve OkHttp; REST API istekleri |
| Sunucu | Node.js ve Express; kullanıcı ve kayıt işlemleri |
| Kimlik doğrulama | JWT ve bcrypt; oturum ve parola doğrulama |
| Veritabanı | PostgreSQL; kullanıcı, kayıt ve analiz bilgileri |
| Ses analizi | Python, FastAPI, TensorFlow ve YAMNet |

## Proje yapısı

```text
Sound-Map/
├── android/       Android uygulaması
├── server/        Express REST API
├── database/      PostgreSQL tablo ve geçiş dosyaları
├── ml-service/    YAMNet ses analizi servisi
└── docker-compose.yml
```

## Gereksinimler

- Android Studio, Android SDK Platform 35 ve Android emülatörü
- JDK 17
- Node.js ve npm (Node.js 18 veya üzeri)
- PostgreSQL ya da Docker Compose
- Ses tahmini için Python ve `ml-service/requirements.txt` içindeki paketler
- İlk Gradle bağımlılıkları, harita döşemeleri ve YAMNet modeli için internet bağlantısı

## Kurulum ve çalıştırma

### 1. PostgreSQL veritabanı

PostgreSQL'de `soundmap` adında bir veritabanı oluşturup `database/init.sql` dosyasını bu veritabanında çalıştırın. Bu dosya yeni kurulum için tablo yapısını içerir.

Docker kullanılıyorsa proje ana klasöründe şu komut yeni bir PostgreSQL servisi başlatır:

```bash
docker compose up -d db
```

Docker'daki başlangıç SQL dosyası yalnızca yeni veritabanı oluşturulurken çalışır. Önceden kurulmuş veritabanları için `database/002_analysis_visualization.sql` ve `database/003_recording_description.sql` geçişlerini gerektiğinde ayrıca uygulayın.

### 2. Sunucuyu başlatma

Projenin ana klasöründen ayrı bir terminal açın:

```bash
cd server
cp .env.example .env
npm install
npm start
```

`.env` dosyasındaki `DATABASE_URL` değerini PostgreSQL kurulumunuza göre düzenleyin. `JWT_SECRET` için kendinize özel uzun ve rastgele bir değer kullanın. `.env` dosyasını paylaşmayın. Dosya zaten varsa üzerine yazmak yerine mevcut ayarları kontrol edin.

Sunucu varsayılan olarak **3000** numaralı portta çalışır. Kontrol için tarayıcıda veya terminalde `http://localhost:3000/health` adresi açılabilir; başarılı yanıtta `status: ok` görülür.

### 3. Android uygulamasını açma

1. Android Studio'da **Open** seçeneğiyle proje içindeki `android` klasörünü açın.
2. Gradle eşitlemesinin tamamlanmasını bekleyin. Gerekli SDK bileşenleri istenirse yükleyin.
3. **Device Manager** üzerinden bir Android emülatörü başlatın.
4. `app` çalıştırma yapılandırmasını ve emülatörü seçip **Run ▶** düğmesine basın.
5. İstendiğinde uygulamaya mikrofon ve konum izni verin.

Uygulama, Android emülatöründen bilgisayardaki sunucuya `http://10.0.2.2:3000/` adresiyle bağlanacak şekilde yapılandırılmıştır. Harita osmdroid/OpenStreetMap kullanır; Google Maps API anahtarı gerekmez.

**Emülatörde mikrofon:** Extended Controls (`…`) → **Microphone** bölümünde **Enable Host Microphone Access** açık olmalıdır. Mac'in mikrofon iznini de kontrol edin. Mikrofon ayarını değiştirdikten sonra yeni bir kayıtla deneyin.

**Emülatörde konum:** Extended Controls → **Location** bölümünden bir konum kaydedip seçin ve **Set Location** düğmesine basın. Kaydı farklı konumlarda göstermek için yeni konumu ayarladıktan sonra yeni bir kayıt paylaşın.

### 4. Yapay zekâ ile ses tahmini (isteğe bağlı)

Ayrı bir terminalde:

```bash
cd ml-service
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app:app --port 8000
```

Servis varsayılan olarak **8000** numaralı portta açılır. YAMNet modeli ilk analiz isteğinde yüklenir; ilk kullanımda indirme gerekebilir. `http://localhost:8000/health` yanıtındaki `model_loaded`, modelin belleğe yüklenip yüklenmediğini gösterir. Analiz daha sonra tamamlanırsa sonucu görmek için harita yenilenebilir; servis kapalıyken başarısız olan analizler otomatik olarak yeniden başlatılmaz.

## Uygulama nasıl kullanılır?

1. Sunucuyu ve isteğe bağlı ses analizi servisini başlatın; Android uygulamasını açın.
2. **Yeni hesap oluştur** ile kaydolun veya mevcut hesapla giriş yapın.
3. **Kaydet** ekranında **Kaydı başlat** seçeneğine basın; bitince **Kaydı durdur** deyin.
4. **Ön dinle** ile kaydı dinleyin. İsterseniz en fazla 100 karakterlik açıklama yazın.
5. Konum hazır olduğunda **Onayla ve paylaş** düğmesine basın.
6. **Harita** ekranını yenileyin ve işarete dokunarak ayrıntıları görüntüleyin veya kaydı dinleyin.
7. **Kayıtlarım** ekranından kendi kayıtlarınızı dinleyin, durdurun ya da silin.

## Veritabanı ve dosyalar

PostgreSQL şeması `database/init.sql` dosyasındadır:

| Tablo | Sakladığı bilgiler |
| --- | --- |
| `users` | Kullanıcı kimliği, adı, e-postası ve parola özeti |
| `recordings` | Kayıt sahibi, ses dosyasının yolu, konum, zaman, süre ve açıklama |
| `sound_analyses` | Kayıt kimliği, tahmin edilen ses türü ve tahmin puanı |

Ses dosyaları varsayılan olarak sunucunun `server/uploads` klasöründe tutulur; PostgreSQL'de dosyanın yolu ve kayıt bilgileri bulunur. Bu depo kişisel kayıtları, veritabanı içeriğini ve yerel `.env` dosyasını içermez.

## API uç noktaları

| İstek | İşlev |
| --- | --- |
| `POST /auth/register` | Hesap oluşturma |
| `POST /auth/login` | Giriş ve JWT alma |
| `POST /recordings` | Ses dosyası ve kayıt bilgilerini yükleme |
| `GET /recordings` | Herkese açık kayıtları listeleme |
| `GET /recordings/me` | Giriş yapan kullanıcının kayıtlarını listeleme |
| `GET /recordings/:id` | Bir kaydın ayrıntısını getirme |
| `DELETE /recordings/:id` | Kullanıcının kendi kaydını silmesi |
| `GET /health` | Sunucunun sağlık yanıtı |

## Önemli kod dosyaları

| Dosya | Görevi |
| --- | --- |
| `android/app/src/main/java/com/soundmap/MainActivity.kt` | Giriş, kayıt, harita ve kayıtlarım ekranları; buton bağlantıları |
| `android/app/src/main/java/com/soundmap/ui/recording/RecordingViewModel.kt` | Ses kaydı, ön dinleme, açıklama ve yükleme işlemleri |
| `android/app/src/main/java/com/soundmap/ui/map/MapViewModel.kt` | Harita kayıtlarının yüklenmesi |
| `android/app/src/main/java/com/soundmap/data/repository/SoundRepository.kt` | Uygulamanın veri işlemleri ve sunucu çağrıları |
| `android/app/src/main/java/com/soundmap/data/api/SoundMapApi.kt` | Android tarafındaki API istek tanımları |
| `server/src/controllers/recordings.controller.js` | Sunucuda kayıt yükleme, listeleme, ayrıntı ve silme işlemleri |
| `server/src/config/db.js` | PostgreSQL bağlantısı |
| `database/init.sql` | Veritabanı tabloları |
| `ml-service/app.py` | Ses analizi servisi ve YAMNet model çağrısı |

## Test durumu

Sunucunun sağlık testi şu komutla çalıştırılır:

```bash
cd server
npm test
```

Bu test yalnızca `/health` uç noktasını kontrol eder; tüm kayıt, harita ve yapay zekâ akışlarını kapsamaz. Android uygulaması emülatörde çalıştırılarak mikrofon, konum ve oynatma ayrıca denenmelidir.
