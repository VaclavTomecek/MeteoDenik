package cz.utb.meteodenik.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileNotFoundException

/**
 * Načte obrázek z content:// adresy (SAF) přes ContentResolver.
 * Čtení jde přes hranici procesu a blokuje vlákno — proto Dispatchers.IO.
 * Bez platného grantu na adresu vyhodí SecurityException.
 */
suspend fun nactiBitmapu(
    context: Context,
    uri: Uri,
    maxRozmerPx: Int = 1024
): Bitmap = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver

    // 1. průchod: jen rozměry, bez načtení pixelů do paměti
    val rozmery = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    // (decodeStream tu vrací vždy null – výsledek jsou jen outWidth/outHeight v `rozmery`)
    (resolver.openInputStream(uri) ?: throw FileNotFoundException("Nelze otevřít $uri"))
        .use { BitmapFactory.decodeStream(it, null, rozmery) }

    // 2. průchod: zmenšené dekódování – fotka z foťáku by jinak zabrala desítky MB
    var zmenseni = 1
    while (rozmery.outWidth / (zmenseni * 2) >= maxRozmerPx ||
        rozmery.outHeight / (zmenseni * 2) >= maxRozmerPx
    ) zmenseni *= 2
    val volby = BitmapFactory.Options().apply { inSampleSize = zmenseni }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, volby) }
        ?: throw FileNotFoundException("Obrázek $uri se nepodařilo dekódovat")
}
