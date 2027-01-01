# Sound Map

Sound Map, kullanıcıların çevrelerindeki sesleri konumlarıyla kaydetmesine, paylaşmasına ve harita üzerinden dinlemesine yönelik bir öğrenci projesidir.

## Teknolojiler

- Android: Kotlin, Jetpack Compose, MVVM, Retrofit ve osmdroid/OpenStreetMap
- Sunucu: Node.js, Express ve JWT
- Veritabanı: PostgreSQL
- Ses sınıflandırma: Python, FastAPI ve YAMNet

## Kurulum

Gereksinimler: Android Studio ve Android SDK 35, Java 17, Node.js, PostgreSQL ve isteğe bağlı ses analizi için Python.

### 1. Veritabanı

PostgreSQL'de `soundmap` adında bir veritabanı oluşturun ve `database/init.sql` dosyasını bu veritabanında çalıştırın. Docker kullanıyorsanız proje kök dizininde `docker compose up -d db` komutu yeni bir veritabanını başlatır ve şemayı oluşturur. Mevcut veritabanlarında ayrıca `database/002_analysis_visualization.sql` ve `database/003_recording_description.sql` geçişlerinin durumunu kontrol edin.

### 2. Sunucu

```bash
cd server
cp .env.example .env
npm install
npm start
```

`.env` içindeki veritabanı bağlantısını kendi kurulumunuza göre ayarlayın ve `JWT_SECRET` için kendinize özel uzun, rastgele bir değer belirleyin. Bu dosyayı paylaşmayın. Sunucu varsayılan olarak 3000 numaralı portu kullanır.

### 3. Android uygulaması

Android Studio ile `android` klasörünü açın, Gradle eşitlemesinin bitmesini bekleyin ve `app` yapılandırmasını bir emülatörde çalıştırın. Emülatör sunucuya `10.0.2.2:3000` üzerinden bağlanır. Mikrofon ve konum izinlerini verin; emülatörde mikrofon için Extended Controls > Microphone bölümünden host mikrofon erişimini açın.

Harita OpenStreetMap/osmdroid kullanır; Google Maps API anahtarı gerekmez.

### 4. Ses analizi (isteğe bağlı)

Ayrı bir terminalde:

```bash
cd ml-service
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app:app --port 8000
```

YAMNet modeli ilk analiz sırasında indirilir. Analiz servisi kapalıysa kayıt yüklenebilir, ancak ses türü tahmini hazır olmaz.

## Test

Sunucu sağlık testi: `cd server && npm test`. Android uygulaması Android Studio'da derlenip çalıştırılabilir.

Ses dosyaları sunucunun `uploads` dizininde tutulur; konum, açıklama ve dosya yolu gibi bilgiler PostgreSQL'e kaydedilir. Kişisel ses kayıtları, yerel ayarlar ve bağımlılıklar depoya dahil edilmez.
