package by.sss.shouhunxiaogui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.AtomicFile
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.AndroidViewModel
import java.io.File
import kotlinx.coroutines.*
import kotlin.math.*

internal class SettingsArt(private val app:Application):AndroidViewModel(app) {
    private val io=CoroutineScope(SupervisorJob()+Dispatchers.Main.immediate)
    private val store=AtomicFile(File(app.filesDir,"settings-wallpaper.png"))
    var photo by mutableStateOf<ImageBitmap?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    init {
        update {
            if(store.baseFile.isFile)store.openRead().use {BitmapFactory.decodeStream(it)} else null
        }
    }
    private fun update(load:()->Bitmap?) {
        if(busy)return
        busy=true
        io.launch {
            try {
                photo=withContext(Dispatchers.IO){load()?.asImageBitmap()}
            } catch(e:CancellationException) {
                throw e
            } catch(e:Exception) {
                Toast.makeText(app,"无法读取或保存这张图片，原背景已保留",Toast.LENGTH_SHORT).show()
            } finally {busy=false}
        }
    }
    fun reset()=update {store.delete();null}
    fun select(uri:Uri)=update {
        require(uri.scheme=="content")
        val bitmap=decode(uri)
        val out=store.startWrite()
        try {
            check(bitmap.compress(Bitmap.CompressFormat.PNG,100,out))
            store.finishWrite(out)
        } catch(e:Throwable) {store.failWrite(out);throw e}
        bitmap
    }
    private fun decode(uri:Uri):Bitmap {
        val resolver=app.contentResolver
        if(Build.VERSION.SDK_INT>=28) {
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver,uri)) {decoder,info,_->
                val w=info.size.width
                val h=info.size.height
                val ratio=scale(w,h)
                decoder.setTargetSize(max(1,(w*ratio).roundToInt()),max(1,(h*ratio).roundToInt()))
                decoder.allocator=ImageDecoder.ALLOCATOR_SOFTWARE
            }
        }
        fun stream()=requireNotNull(resolver.openInputStream(uri))
        val opts=BitmapFactory.Options().apply {inJustDecodeBounds=true}
        stream().use {BitmapFactory.decodeStream(it,null,opts)}
        val ratio=scale(opts.outWidth,opts.outHeight)
        opts.inJustDecodeBounds=false
        while(opts.inSampleSize.coerceAtLeast(1)*ratio<1f)opts.inSampleSize=opts.inSampleSize.coerceAtLeast(1)*2
        val orientation=runCatching {stream().use {ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION,1)}}.getOrDefault(1)
        val bmp=stream().use {requireNotNull(BitmapFactory.decodeStream(it,null,opts))}
        val transform=Matrix().apply {
            when(orientation){
                2->setScale(-1f,1f)
                3->setRotate(180f)
                4->setScale(1f,-1f)
                5->{setRotate(90f);postScale(-1f,1f)}
                6->setRotate(90f)
                7->{setRotate(-90f);postScale(-1f,1f)}
                8->setRotate(-90f)
                else->return bmp
            }
        }
        return Bitmap.createBitmap(bmp,0,0,bmp.width,bmp.height,transform,true)
    }
    private fun scale(w:Int,h:Int):Double {
        require(w>0 && h>0 && w.toLong()*h<=200000000L)
        return minOf(1.0,2880.0/max(w,h),sqrt(4400000.0/w/h))
    }
    override fun onCleared() {io.cancel()}
}

internal val LocalArt=staticCompositionLocalOf<ImageBitmap?> {null}
internal val LocalWash=compositionLocalOf {30}

@Composable internal fun SettingsWallpaper(ink:Ink,modifier:Modifier,raw:Boolean=false) {
    val photo=LocalArt.current
    val wash=LocalWash.current.coerceIn(0,100)/100f
    Box(modifier.background(if(ink.dark)Color(0xff101217) else Color(0xffe9f1fb))) {
        if(photo!=null)Image(photo,null,Modifier.matchParentSize(),contentScale=ContentScale.Crop)
        else Image(painterResource(R.drawable.settings_wallpaper),null,Modifier.matchParentSize(),contentScale=ContentScale.Crop)
        if(!raw)Box(Modifier.matchParentSize().background(if(ink.dark)Color.Black.copy(alpha=.28f+.72f*wash) else Color.White.copy(alpha=wash)))
    }
}
