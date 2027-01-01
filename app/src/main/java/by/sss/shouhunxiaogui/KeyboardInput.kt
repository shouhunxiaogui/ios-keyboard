package by.sss.shouhunxiaogui

import android.icu.text.BreakIterator
import android.os.SystemClock
import android.text.InputType as T
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo as E
import android.view.inputmethod.InputConnection
import androidx.compose.runtime.*
import java.util.Locale

internal class KeyboardInput(private val service:EditorHost, info:E) {
    private val type = info.inputType
    private val cls = type and T.TYPE_MASK_CLASS
    private val kind = type and T.TYPE_MASK_VARIATION
    val phone = cls == T.TYPE_CLASS_PHONE
    val numeric = cls == T.TYPE_CLASS_NUMBER || phone || cls == T.TYPE_CLASS_DATETIME
    val date = cls == T.TYPE_CLASS_DATETIME
    val signed = !phone && !date && type and T.TYPE_NUMBER_FLAG_SIGNED != 0
    val decimal = !phone && !date && type and T.TYPE_NUMBER_FLAG_DECIMAL != 0
    val secret = (cls == T.TYPE_CLASS_NUMBER && kind == T.TYPE_NUMBER_VARIATION_PASSWORD) || (cls == T.TYPE_CLASS_TEXT && kind in listOf(T.TYPE_TEXT_VARIATION_PASSWORD,T.TYPE_TEXT_VARIATION_WEB_PASSWORD,T.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD))
    val email = cls == T.TYPE_CLASS_TEXT && kind in listOf(T.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,T.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS)
    val uri = cls == T.TYPE_CLASS_TEXT && kind == T.TYPE_TEXT_VARIATION_URI
    private val fieldId=info.fieldId
    private val fieldPackage=info.packageName
    private val vivoSearch=fieldPackage in setOf("com.vivo.globalsearch","com.vivo.smartsearch","com.vivo.search","com.bbk.launcher2","com.vivo.launcher","com.bbk.launcher3","com.vivo.globalsearch.lite") && (cls==T.TYPE_CLASS_TEXT || type==T.TYPE_NULL) && !secret && !email
    val scene=if(vivoSearch) Scene.SEARCH else SceneDetector.detect(type,info.imeOptions and E.IME_MASK_ACTION,info.hintText?.toString()?.takeIf {it.isNotBlank()} ?: info.actionLabel?.toString().orEmpty())
    val localComposition=scene==Scene.SEARCH && (vivoSearch || type==T.TYPE_NULL)
    fun sameField(other:E)=other.fieldId==fieldId && other.packageName==fieldPackage && other.inputType==type && other.imeOptions and E.IME_MASK_ACTION==action
    val direct = secret || numeric || scene!=Scene.SEARCH && (scene==Scene.LOGIN || email || uri || type==T.TYPE_NULL)
    val privateMode = direct || scene==Scene.SEARCH || info.imeOptions and E.IME_FLAG_NO_PERSONALIZED_LEARNING != 0
    val predict = !direct && type and T.TYPE_TEXT_FLAG_NO_SUGGESTIONS == 0
    private val action = if (info.imeOptions and E.IME_FLAG_NO_ENTER_ACTION != 0) E.IME_ACTION_NONE else info.imeOptions and E.IME_MASK_ACTION
    private val custom = if (info.actionLabel != null && info.imeOptions and E.IME_FLAG_NO_ENTER_ACTION == 0) info.actionId else 0
    val enter = if(custom != 0) info.actionLabel.toString() else when(action) {
        E.IME_ACTION_DONE -> "完成"
        E.IME_ACTION_NEXT -> "下一项"
        E.IME_ACTION_PREVIOUS -> "上一项"
        E.IME_ACTION_GO -> "前往"
        E.IME_ACTION_SEND -> "发送"
        E.IME_ACTION_SEARCH -> "搜索"
        else -> ""
    }
    var hasText by mutableStateOf(info.initialSelStart>0 || info.initialSelEnd>0)
        private set
    val sendEnabled get() = secret || enter!="发送" || hasText
    fun checkContent() {
        if (enter!="发送" || secret) return
        val c=ic ?: return
        hasText= !c.getTextBeforeCursor(1,0).isNullOrEmpty() || !c.getTextAfterCursor(1,0).isNullOrEmpty() || !c.getSelectedText(0).isNullOrEmpty()
    }
    private val ic get() = if (service.input === this) service.connection else null
    val manager=CandidateManager(service,this)
    val composing by derivedStateOf {raw.isNotEmpty()}
    private val shifts = ShiftState()
    var zh by mutableStateOf(!direct && service.flag("zh",true))
        private set
    var shift by mutableIntStateOf(0)
        private set
    var raw by mutableStateOf("")
        private set
    var word by mutableStateOf("")
        private set
    var previous by mutableStateOf("")
        private set
    private var lastSpace = -1000L
    private var undo:Pair<String,String>? = null
    private val boundaries by lazy { BreakIterator.getCharacterInstance(Locale.ROOT) }

    private var noCorrection=false
    private val auto get() = !zh && !direct && service.flag("auto_capitalize")
    private fun before(size:Int) = if (secret) "" else ic?.getTextBeforeCursor(size,0)?.toString().orEmpty()
    fun refresh() {
        checkContent()
        if (raw.isNotEmpty()) {manager.start();return}
        word = ""
        previous = ""
        manager.start()
        shift = shifts.reset(auto && ((ic?.getCursorCapsMode(T.TYPE_TEXT_FLAG_CAP_SENTENCES) ?: 0) != 0))
    }
    fun dictationCommitted(text:String) {
        resetHistory()
        manager.committed(text)
        checkContent()
    }
    fun toggleShift() {
        shift = shifts.tap(SystemClock.uptimeMillis())
    }
    fun language(chinese:Boolean) {
        if (direct) return
        flush()
        zh = chinese
        service.setLanguage(zh)
        shifts.mode = 0
        resetHistory()
        refresh()
    }
    private fun resetHistory() {
        undo = null
        lastSpace = -1000L
        word = ""
        previous = ""
    }
    fun selectionChanged(start:Int,end:Int,composingEnd:Int) {
        if(enter=="发送") { if(start>0 || end>0) hasText=true else checkContent() }
        if (raw.isNotEmpty() && (start!=end || composingEnd>=0 && end!=composingEnd)) {
            raw = ""
            manager.removed("")
            ic?.finishComposingText()
        }
        if(start!=end) resetHistory()
        if(raw.isEmpty())manager.sync()
    }
    fun finish() {
        manager.reset()
        if(raw.isNotEmpty() && !localComposition) ic?.finishComposingText()
        raw = ""
        resetHistory()
    }
    private fun compose(s:String) {
        raw = s
        if (!localComposition) if (s.isEmpty()) ic?.commitText("",1) else ic?.setComposingText(s,1)
        manager.update()
    }
    private inline fun batch(block:(InputConnection)->Unit) {
        val c=ic ?: return
        c.beginBatchEdit()
        try { block(c) } finally { c.endBatchEdit() }
    }
    private fun replaceSuffix(old:String, new:String):Boolean {
        if (old.isEmpty() || before(old.length)!=old || !ic?.getSelectedText(0).isNullOrEmpty()) return false
        batch { if (!it.deleteSurroundingText(old.length,0)) return false; it.commitText(new,1) }
        return true
    }
    fun choose(choice:Choice) {
        if(service.input!==this || choice.used>raw.length)return
        val composingChoice=raw.isNotEmpty()
        val value = choice.word
        if(raw.isNotEmpty()) {
            val tail = raw.drop(choice.used)
            batch {
                it.commitText(value,1)
                raw = tail
                if(!localComposition && tail.isNotEmpty()) it.setComposingText(tail,1)
            }
        } else if(word.isNotEmpty() && !zh) {
            if(!replaceSuffix(word,if(choice.emoji) value else "$value ")) { refresh();return }
        } else ic?.commitText(if(zh) value else "$value ",1)
        resetHistory()
        previous = value
        manager.committed(value,zh && !choice.emoji && (composingChoice || choice.used==0))
        shift = shifts.reset()
    }
    fun flush(literal:Boolean=false) {
        if(raw.isEmpty()) return
        val first = manager.top()
        choose(if(!literal && first!=null && first.used==raw.length) first else Choice(raw,raw.length))
    }
    fun showReading(code:String,text:String) {
        if(!localComposition && raw==code && code.isNotEmpty())ic?.setComposingText(text,1)
    }
    fun separateNine() {
        if(raw.isEmpty()){type("，",true);return}
        val length=manager.pinned.ifEmpty {manager.syllables.firstOrNull().orEmpty()}.length.coerceAtMost(raw.length)
        val first=manager.values.firstOrNull {it.used==length && !it.emoji && it.word.length==1 && !it.word.first().isDigit()}
        if(first!=null)choose(first) else space()
    }
    fun clearNine() {
        if(raw.isNotEmpty() && raw.all {it.isDigit()}){manager.clearPin();compose("")}
    }
    fun nineDigit(d:Char) {
        if(!zh || direct || d !in '2'..'9')return
        if(raw.length>=48 || raw.any {it !in '2'..'9'})flush()
        if(manager.pinned.isNotEmpty() && !((raw+d).startsWith(NineDecoder.encode(manager.pinned)) || NineDecoder.encode(manager.pinned).startsWith(raw+d)))manager.clearPin()
        undo=null;lastSpace=-1000L
        compose(raw+d)
    }
    fun type(value:String, exact:Boolean=false) {
        val c = ic ?: return
        lastSpace = -1000L
        noCorrection=false
        undo = null
        if(!exact && zh && shift==0 && value.length==1 && value[0] in 'a'..'z') {
            if(raw.length>=48) flush()
            compose(raw+value)
            return
        }
        flush()
        val v = if(!exact && !direct && service.flag("smart_punctuation") && value in listOf("\"","'")) {
            val left = before(1).lastOrNull()?.isLetterOrDigit()!=true
            if (value=="'") (if(left) "‘" else "’") else (if(left) "“" else "”")
        } else value
        if (type == T.TYPE_NULL && v.length==1 && v[0].isDigit()) key(KeyEvent.KEYCODE_0 + (v[0]-'0')) else c.commitText(v,1)
        if (!zh && predict && v.length==1 && v[0].isLetter()) {
            word=(word+v).takeLast(40)
        } else { word=""; previous="" }
        if(!direct)manager.committed(v)
        shift=shifts.reset(auto && v in listOf("。","！","？","\n"))
    }
    fun space() {
        if(raw.isNotEmpty()) { choose(manager.top() ?: Choice(raw,raw.length));return }
        val now = SystemClock.uptimeMillis()
        val was = word
        val fixed = (if(!direct && !zh && service.flag("emojiWords") && was.isNotEmpty()) EmojiText.map(was) else null) ?: if(!noCorrection && predict && !zh && service.flag("autocorrect")) Typing.correct(was) else null
        undo=null
        noCorrection=false
        val double = !direct && service.flag("period") && now-lastSpace in 1..350 && Typing.period(before(3),now-lastSpace)
        when {
            double && replaceSuffix(" ",if(zh) "。" else ". ") -> lastSpace=-1000L
            fixed!=null && replaceSuffix(was,"$fixed ") -> { undo = "$fixed " to was; lastSpace=now }
            else -> { ic?.commitText(" ",1); lastSpace=now }
        }
        previous=fixed ?: was
        word=""
        if(!direct)manager.committed(" ")
        shift=shifts.reset(auto && (double || (ic?.getCursorCapsMode(T.TYPE_TEXT_FLAG_CAP_SENTENCES) ?: 0)!=0))
    }
    fun paste(value:String) {
        if(secret || numeric || value.isEmpty() || service.input!==this)return
        flush()
        resetHistory()
        ic?.commitText(value,1)
        manager.removed("")
        checkContent()
    }
    fun clearField() {
        if(service.input!==this)return
        manager.reset()
        raw=""
        resetHistory()
        batch { c->
            c.finishComposingText()
            if(c.performContextMenuAction(android.R.id.selectAll))c.commitText("",1)
            if(!secret && (!c.getTextBeforeCursor(1,0).isNullOrEmpty() || !c.getTextAfterCursor(1,0).isNullOrEmpty() || !c.getSelectedText(0).isNullOrEmpty())) {
                if(!c.getSelectedText(0).isNullOrEmpty())c.commitText("",1)
                c.deleteSurroundingText(100000000,100000000)
            }
        }
        refresh()
    }
    fun erase() {
        if(raw.isNotEmpty()) { manager.clearPin();compose(raw.dropLast(1));return }
        val revert=undo
        resetHistory()
        if(revert!=null && replaceSuffix(revert.first,revert.second)) { word=revert.second; noCorrection=true; return }
        val c=ic ?: return
        if(secret || type==T.TYPE_NULL) { key(KeyEvent.KEYCODE_DEL);return }
        if (!c.getSelectedText(0).isNullOrEmpty()) { c.commitText("",1);manager.removed("");return }
        val s=before(100)
        if(s.isEmpty()) {key(KeyEvent.KEYCODE_DEL);manager.removed("");return}
        boundaries.setText(s)
        val at=boundaries.preceding(s.length)
        boundaries.setText("")
        if(at<0 || !c.deleteSurroundingText(s.length-at,0)) key(KeyEvent.KEYCODE_DEL)
        else if(!zh && predict) word=s.take(at).takeLastWhile { it in 'a'..'z' || it in 'A'..'Z' }.takeLast(40)
        manager.removed(s.take(at.coerceAtLeast(0)))
        shift=shifts.reset(auto && at==0)
    }
    private fun key(code:Int,select:Boolean=false) {
        val c=ic ?: return
        val t=SystemClock.uptimeMillis()
        val down=KeyEvent(t,t,KeyEvent.ACTION_DOWN,code,0,if(select) KeyEvent.META_SHIFT_ON else 0)
        c.sendKeyEvent(down)
        c.sendKeyEvent(KeyEvent.changeAction(down,KeyEvent.ACTION_UP))
    }
    fun move(x:Int,y:Int,select:Boolean) {
        flush(true)
        resetHistory()
        repeat(kotlin.math.abs(x).coerceAtMost(10)) { key(if(x<0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT,select) }
        repeat(kotlin.math.abs(y).coerceAtMost(5)) { key(if(y<0) KeyEvent.KEYCODE_DPAD_UP else KeyEvent.KEYCODE_DPAD_DOWN,select) }
    }
    fun submit() {
        if(raw.isNotEmpty()) { flush(raw.first() !in '2'..'9'); return }
        resetHistory()
        if(!sendEnabled) return
        manager.sync()
        if(enter.isNotEmpty() && ic?.performEditorAction(if(custom!=0) custom else action)==true) return
        key(KeyEvent.KEYCODE_ENTER)
        shift=shifts.reset(auto)
    }
}
