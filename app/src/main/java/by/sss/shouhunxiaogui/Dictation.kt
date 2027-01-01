package by.sss.shouhunxiaogui

import android.Manifest
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import java.io.File
import java.io.IOException
import java.util.zip.ZipInputStream
import java.util.concurrent.Executors
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import android.app.Activity

import android.content.Intent
import android.content.pm.PackageManager
import android.os.*
import android.widget.Toast
import androidx.compose.runtime.*
import kotlin.math.*

class VoicePermissionActivity:Activity() {
    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        if(state?.getBoolean("asking")==true) { asking=true;return }
        frostPrompt("启用听写","轻点麦克风开始听写。中文和英文均在设备上离线识别，不保存录音。授权后，请返回输入框再轻点一次麦克风。","继续",cancel={finish()}) {
            if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED) approved()
            else {asking=true;requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO),31)}
        }
    }
    private var asking=false
    override fun onSaveInstanceState(state:Bundle) {state.putBoolean("asking",asking);super.onSaveInstanceState(state)}
    private fun approved() {options.edit().putBoolean("voiceAccepted",true).apply();finish()}
    override fun onRequestPermissionsResult(code:Int,permissions:Array<out String>,grants:IntArray) {
        super.onRequestPermissionsResult(code,permissions,grants)
        if(code==31 && grants.firstOrNull()==PackageManager.PERMISSION_GRANTED) approved()
        else { Toast.makeText(this,"未获得麦克风权限，可在应用权限中开启",Toast.LENGTH_SHORT).show();finish() }
    }
}

internal class Dictation(private val service:IOSKeyboardService) {
    private val main=Handler(Looper.getMainLooper())
    private val queue=Executors.newSingleThreadExecutor()
    private var model:Model?=null
    private var loaded=""
    private var owner:KeyboardInput?=null
    private var preview=""
    @Volatile private var serial=0
    @Volatile private var stopping=false
    private var closed=false
    private var announced=false
    private fun closeSound(){if(announced){announced=false;service.voiceCue(false)}}
    private val unload=Runnable {
        if(!closed && !active)queue.execute {model?.close();model=null;loaded=""}
    }
    var active by mutableStateOf(false)
        private set
    var partial by mutableStateOf("")
        private set
    var status by mutableStateOf("")
        private set
    var processing by mutableStateOf(false)
        private set
    private fun valid(id:Int)=serial==id && active && owner===service.input && service.isInputViewShown
    private fun post(id:Int,block:()->Unit) {main.post {if(valid(id))block()}}
    private fun prepare(language:String,id:Int):File {
        val root=File(service.noBackupFilesDir,if(language=="cn") "vosk-cn-022" else "vosk-en-015")
        if(File(root,"am/final.mdl").isFile && File(root,"ready").isFile)return root
        val dir=File(root.parentFile,root.name+".tmp")
        dir.deleteRecursively();check(dir.mkdirs())
        val prefix=dir.canonicalPath+File.separator
        try {
            ZipInputStream(service.assets.open("voice/$language.zip").buffered(65536)).use {z->
                while(true) {
                    if(serial!=id || stopping)throw InterruptedException()
                    val entry=z.nextEntry ?: break
                    val path=entry.name.substringAfter('/',"")
                    if(path.isEmpty() || entry.isDirectory)continue
                    val file=File(dir,path)
                    check(file.canonicalPath.startsWith(prefix))
                    file.parentFile?.mkdirs()
                    file.outputStream().buffered(65536).use {out->z.copyTo(out,65536)}
                }
            }
            check(File(dir,"am/final.mdl").length()>1000000 && File(dir,"graph/HCLr.fst").isFile)
            File(dir,"ready").createNewFile()
            if(root.exists())root.deleteRecursively()
            check(dir.renameTo(root));return root
        } finally {if(dir.exists())dir.deleteRecursively()}
    }
    private fun load(language:String,id:Int):Model {
        if(loaded==language)model?.let {return it}
        model?.close();model=null;loaded=""
        val path=prepare(language,id)
        if(id!=serial || stopping)throw InterruptedException()
        return Model(path.absolutePath).also {model=it;loaded=language}
    }
    fun begin() {
        if(active || closed)return
        val editor=service.input ?: return
        if(editor.secret || editor.numeric || editor.scene==Scene.LOGIN || !service.isInputViewShown)return
        if(service.checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED || !service.options.getBoolean("voiceAccepted",false)) {
            runCatching { service.startActivity(Intent(service,VoicePermissionActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.onFailure {Toast.makeText(service,"请在键盘设置中授权麦克风",Toast.LENGTH_LONG).show()}
            return
        }
        main.removeCallbacks(unload)
        owner=editor;stopping=false;processing=false;active=true;status="准备离线听写，首次加载请稍候…"
        val language=if(editor.zh) "cn" else "en"
        val id=++serial
        val timeout=Runnable {if(valid(id))fail("听写启动超时，请检查可用存储空间")}
        main.postDelayed(timeout,45000)
        queue.execute {
            try {
                val data=load(language,id)
                if(id!=serial || stopping)throw InterruptedException()
                Recognizer(data,16000f).use {decoder->
                    main.removeCallbacks(timeout)
                    val result=listen(id,decoder,language)
                    post(id) {
                        if(result.isBlank())cancel()
                        else {
                            val ok=service.currentInputConnection?.commitText(result,1)==true
                            if(ok){preview="";editor.dictationCommitted(result);cancel()}
                            else fail("当前输入框不接受听写内容")
                        }
                    }
                }
            } catch(ex:InterruptedException) {post(id){cancel()}}
            catch(ex:SecurityException) {post(id){fail("录音被系统拒绝，请检查麦克风权限和隐私开关")}}
            catch(ex:LinkageError) {post(id){fail("当前架构无法加载离线语音引擎")}}
            catch(ex:Exception) {post(id){fail(if(ex is IOException) "离线语音模型加载失败，请检查剩余空间" else "无法录音，请关闭其他录音应用并检查麦克风权限")}}
        }
    }
    private fun listen(id:Int,decoder:Recognizer,language:String):String {
        val mono=AudioFormat.CHANNEL_IN_MONO
        val fmt=AudioFormat.ENCODING_PCM_16BIT
        val minimum=AudioRecord.getMinBufferSize(16000,mono,fmt)
        check(minimum>0)
        val recorder=AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,16000,mono,fmt,maxOf(minimum*3,32000))
        val block=ShortArray(1600)
        var committed="";var draft="";var last=""
        val separator=if(language=="cn") "" else " "
        fun parse(json:String,key:String):String {
            val text=JSONObject(json).optString(key).trim()
            return if(language=="cn")text.replace(Regex("(?<=[一-鿿]) +(?=[一-鿿])"),"") else text
        }
        try {
            if(id!=serial || stopping)throw InterruptedException()
            check(recorder.state==AudioRecord.STATE_INITIALIZED)
            recorder.startRecording();check(recorder.recordingState==AudioRecord.RECORDSTATE_RECORDING)
            post(id){
                if(!stopping) {announced=true;service.voiceCue(true)}
                status=if(language=="cn") "正在听写 · 中文" else "Listening · English"
                main.postDelayed({if(valid(id))stop()},60000)
            }
            var silence=0
            val start=SystemClock.elapsedRealtime()
            while(id==serial && !stopping && SystemClock.elapsedRealtime()-start<61000) {
                val n=recorder.read(block,0,block.size)
                if(id!=serial || stopping)break
                check(n>0)
                var power=0.0
                for(j in 0 until n)power+=block[j].toDouble()*block[j]
                silence=if(power==0.0)silence+n else 0
                if(silence>64000){post(id){fail("麦克风没有音频，请检查系统录音限制")};throw InterruptedException()}
                if(decoder.acceptWaveForm(block,n)) {
                    val s=parse(decoder.result,"text")
                    if(s.isNotBlank())committed=(committed+separator+s).trim()
                    draft=""
                } else draft=parse(decoder.partialResult,"partial")
                val display=(committed+separator+draft).trim()
                val changed=display!=last
                last=display
                post(id) {
                    if(changed && display.isNotBlank()) {
                        partial=display
                        val c=service.currentInputConnection
                        if(c!=null && c.getSelectedText(0).isNullOrEmpty()) {
                            if(preview.isNotEmpty() && c.getTextBeforeCursor(preview.length,0)?.toString()!=preview) {
                                fail("输入位置已改变，已停止听写")
                            } else if(c.setComposingText(display,1)) preview=display
                        }
                    }
                }
            }
            if(id!=serial)throw InterruptedException()
            val tail=parse(decoder.finalResult,"text")
            return (committed+separator+tail.ifBlank {draft}).trim()
        } finally {
            runCatching {recorder.stop()};recorder.release();block.fill(0)
        }
    }
    fun keepDraft() {
        if(!active)return
        val text=preview
        val editor=owner
        if(text.isNotEmpty() && editor!=null && editor===service.input) {
            val c=service.currentInputConnection
            preview=""
            c?.finishComposingText()
            editor.dictationCommitted(text)
        }
        cancel()
    }
    fun stop() {
        if(!active || processing)return
        processing=true;stopping=true;closeSound();status="正在完成听写…"
        val id=serial
        main.postDelayed({if(valid(id))fail("识别超时，请重试")},7500)
    }
    private fun fail(reason:String) {cancel();Toast.makeText(service,reason,Toast.LENGTH_LONG).show()}
    fun cancel() {
        serial++;stopping=true;closeSound();main.removeCallbacksAndMessages(null)
        if(!closed) main.postDelayed(unload,90000)
        if(preview.isNotEmpty() && owner!=null && service.input===owner) {
            service.currentInputConnection?.let { c->
                if(c.getSelectedText(0).isNullOrEmpty() && c.getTextBeforeCursor(preview.length,0)?.toString()==preview)c.commitText("",1)
                c.finishComposingText()
            }
        }
        owner=null;preview="";partial="";status="";processing=false;active=false
    }
    fun destroy() {
        closed=true;cancel()
        queue.execute {model?.close();model=null};queue.shutdown()
    }
}

