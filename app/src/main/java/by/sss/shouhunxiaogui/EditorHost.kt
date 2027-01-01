package by.sss.shouhunxiaogui

import android.view.inputmethod.InputConnection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

internal interface EditorHost {
    val scope:CoroutineScope
    val engine:Deferred<CandidateRanker>
    val input:KeyboardInput?
    val connection:InputConnection?
    val hints:EmojiHints get()=EmojiHints.empty
    val width:Int
    fun flag(key:String,default:Boolean=true):Boolean
    fun setLanguage(zh:Boolean)
    fun learned():Map<String,Usage>
    fun phrases():Map<String,String>
    fun recordPair(key:String) {}
    fun record(word:String)
}

internal class AndroidEditorHost(private val service:IOSKeyboardService):EditorHost {
    override val scope get()=service.scope
    override val engine get()=service.engine
    override val input get()=service.input
    override val connection get()=service.currentInputConnection
    override val hints get()=service.hints
    override val width get()=service.resources.configuration.screenWidthDp
    override fun flag(key:String,default:Boolean)=service.options.getBoolean(key,default)
    override fun setLanguage(zh:Boolean)=service.options.edit().putBoolean("zh",zh).apply()
    override fun learned()=UserLexicon.read(service)
    override fun phrases()=UserLexicon.entries(service)
    override fun recordPair(key:String)=record(key)
    override fun record(word:String){
        scope.launch(Dispatchers.IO){ if(flag("learning",true)) UserLexicon.learn(service,word) }
    }
}
