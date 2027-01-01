package com.soundmap.util

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

fun userError(error: Throwable, action: String): String = when (error) {
    is SocketTimeoutException -> "Bağlantı zaman aşımına uğradı. İnternetini kontrol edip tekrar dene."
    is IOException -> "Sunucuya ulaşılamıyor. İnternet bağlantını ve sunucunun çalıştığını kontrol et."
    is HttpException -> when (error.code()) {
        400, 413, 415 -> "Gönderilen bilgiler veya dosya kabul edilmedi. Bilgileri kontrol edip tekrar dene."
        401 -> if (action == "giriş") "E-posta veya parola hatalı. Bilgilerini kontrol et." else "Oturumun sona ermiş olabilir. Çıkış yapıp yeniden giriş yap."
        403 -> "Bu işlem için yetkin yok."
        404 -> "Kayıt bulunamadı. Listeyi yenileyip tekrar dene."
        409 -> "Bu e-posta zaten kayıtlı. Giriş yapmayı dene."
        in 500..599 -> "Sunucuda bir sorun oluştu. Biraz sonra tekrar dene."
        else -> "$action tamamlanamadı. Tekrar dene."
    }
    else -> "$action tamamlanamadı. Tekrar dene."
}
