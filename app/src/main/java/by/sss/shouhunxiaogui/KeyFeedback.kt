package by.sss.shouhunxiaogui

import android.content.*
import android.media.*
import android.os.Build
import android.os.SystemClock
import android.view.HapticFeedbackConstants as H
import android.view.View

internal class KeyFeedback(private val context:Context) {
    private val audio=context.getSystemService(AudioManager::class.java)
    private val pool=SoundPool.Builder().setMaxStreams(3).setAudioAttributes(AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
    private val ready=mutableSetOf<Int>()
    private val ids:IntArray
    private var lastTap=0L
    private var lastSound=0L
    private var audible=false
    private var sound=false
    private var touch=false
    private var registered=false
    private val receiver=object:BroadcastReceiver(){override fun onReceive(c:Context,i:Intent){refresh()}}
    init {
        pool.setOnLoadCompleteListener {_,id,error->if(error==0)ready.add(id)}
        ids=intArrayOf(R.raw.letter,R.raw.erase,R.raw.action,R.raw.mode,R.raw.listen_on,R.raw.listen_off).map {pool.load(context,it,1)}.toIntArray()
        refresh()
        registered=runCatching {
            val filter=IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION)
            if(Build.VERSION.SDK_INT>=33)context.registerReceiver(receiver,filter,Context.RECEIVER_NOT_EXPORTED) else context.registerReceiver(receiver,filter)
            true
        }.getOrDefault(false)
    }
    fun refresh(){
        audible=audio?.ringerMode==AudioManager.RINGER_MODE_NORMAL
        touch=KeyboardPrefs.haptic(context);sound=KeyboardPrefs.sound(context)
    }
    fun cue(start:Boolean) {
        if(!context.options.getBoolean("voiceSounds",true) || audio?.ringerMode!=AudioManager.RINGER_MODE_NORMAL)return
        val id=ids[if(start)4 else 5]
        if(id in ready)pool.play(id,.75f*KeySound.scale(context),.75f*KeySound.scale(context),3,0,1f)
    }
    fun play(view:View?,key:String){
        val t=SystemClock.uptimeMillis()
        val kind=when(key) {
            "delete","repeat"->1
            "space"->3
            "enter"->2
            else->0
        }
        val id=ids[kind]
        if(sound && audible && t-lastSound>=19L && id in ready){
            lastSound=t
            val gain=.55f*KeySound.scale(context)
            pool.play(id,gain,gain,1,0,1f)
        }
        if(!touch || t-lastTap<if(key=="repeat")145L else 33L)return
        lastTap=t
        val effect=when {
            Build.VERSION.SDK_INT<27 -> H.KEYBOARD_TAP
            key=="hold" || key=="candidate" || key=="enter" -> H.KEYBOARD_TAP
            key=="shift" || kind==3 -> H.VIRTUAL_KEY_RELEASE
            key=="repeat" && Build.VERSION.SDK_INT>=29 -> H.TEXT_HANDLE_MOVE
            kind==1 -> H.KEYBOARD_RELEASE
            else -> H.KEYBOARD_PRESS
        }
        view?.performHapticFeedback(effect)
    }
    fun release(){
        if(registered)runCatching {context.unregisterReceiver(receiver)}
        pool.release()
    }
}
