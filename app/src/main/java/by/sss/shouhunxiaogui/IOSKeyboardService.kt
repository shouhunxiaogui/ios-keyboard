package by.sss.shouhunxiaogui

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import android.content.Intent
import android.view.inputmethod.InputMethodSubtype
import androidx.compose.runtime.*
import kotlinx.coroutines.*

private class KeyboardViewOwner : LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)
    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry get() = savedStateController.savedStateRegistry
    override val viewModelStore = ViewModelStore()

    fun start() {
        savedStateController.performAttach()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
    }

    fun stop() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        viewModelStore.clear()
    }
}

class IOSKeyboardService : InputMethodService() {
    internal val strokes by lazy { scope.async(Dispatchers.IO){ StrokeIndex(assets.open("stroke.lex").use {it.readBytes()}) } }
    internal var swipeHost:SwipeFrameLayout?=null
    internal var allowSwipe=false
    internal var deleteZone=androidx.compose.ui.geometry.Rect.Zero
    private var startsOnDelete=false
    fun swipeEditor():Any?=input?.takeIf {allowSwipe && !startsOnDelete && !it.direct && !it.composing && shown && !speech.active}
    internal val edits=DeleteGate()
    internal val clips=ClipShelf()
    internal var showClips by mutableStateOf(false)
    internal var clearStrokes:(()->Unit)?=null
    internal var modern by mutableStateOf(true)
        private set
    internal var optics by mutableStateOf(Optics())
        private set
    private fun windowStyle() {
        val win=window?.window ?: return
        if(!modern) {
            BlurCompat.apply(this)
            blurActive=BlurCompat.isWindowManaged()
            return
        }
        val metrics=resources.displayMetrics
        val inset=if(metrics.widthPixels>metrics.heightPixels)(metrics.widthPixels*.115f).toInt() else 0
        val decor=win.decorView
        decor.setPadding(inset,decor.paddingTop,inset,decor.paddingBottom)
        win.clearFlags(android.view.WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        if(android.os.Build.VERSION.SDK_INT>=30) {
            win.attributes=win.attributes.apply {
                setFitInsetsTypes(0)
                layoutInDisplayCutoutMode=android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
            win.setDecorFitsSystemWindows(false)
            win.navigationBarColor=android.graphics.Color.TRANSPARENT
            win.isNavigationBarContrastEnforced=false
        }
        win.setFormat(android.graphics.PixelFormat.TRANSLUCENT)
        win.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        if(android.os.Build.VERSION.SDK_INT>=31)runCatching {win.setBackgroundBlurRadius(0)}
        blurActive=false
    }
    private fun syncAppearance(db:android.content.SharedPreferences) {
        val data=db.all
        modern=data[ThemeKey]!=false
        optics=Optics.read(data)
    }
    private val lookListener=android.content.SharedPreferences.OnSharedPreferenceChangeListener {db,key->
        if(key==null || key==ThemeKey || key.startsWith("lg"))syncAppearance(db)
        if(shown && (key==null || key==ThemeKey || (!modern && key.startsWith("blur_"))))windowStyle()
    }
    internal var blurActive by mutableStateOf(false)
    private fun editingEnded() {
        allowSwipe=false
        edits.discard()
        showClips=false
        clearStrokes=null
        deleteZone=androidx.compose.ui.geometry.Rect.Zero
    }
    private val hostBridge=AndroidEditorHost(this)
    internal val speech by lazy { Dictation(this) }
    internal val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var view: ComposeView? = null
    private var owner: KeyboardViewOwner? = null
    private var feedback: KeyFeedback? = null
    internal lateinit var engine:Deferred<CandidateRanker>
        private set
    internal var hints=EmojiHints.empty
        private set
    internal var catalog by mutableStateOf<List<EmojiEntry>>(emptyList())
        private set
    internal var input by mutableStateOf<KeyboardInput?>(null)
        private set
    private var shown by mutableStateOf(false)
    override fun onCreate() {
        super.onCreate()
        syncAppearance(options)
        options.registerOnSharedPreferenceChangeListener(lookListener)
        feedback = KeyFeedback(this)
        engine=scope.async(Dispatchers.IO) {openEngine(applicationContext)}
        scope.launch {
            val (entries,index)=withContext(Dispatchers.IO) {
                val items=EmojiCatalog.load(applicationContext)
                items to EmojiHints(items)
            }
            hints=index
            catalog=entries
            input?.manager?.update()
        }
    }
    override fun onEvaluateFullscreenMode() = false
    private fun dispose() {
        view?.disposeComposition()
        view = null
        swipeHost=null
        owner?.stop()
        owner = null
    }
    override fun onCreateInputView(): View {
        dispose()
        val o = KeyboardViewOwner().also { it.start() }
        owner = o
        windowStyle()
        val host = object:FrameLayout(this) {
            override fun dispatchTouchEvent(event:android.view.MotionEvent):Boolean {
                if(event.actionMasked==android.view.MotionEvent.ACTION_DOWN) {
                    startsOnDelete=deleteZone.contains(androidx.compose.ui.geometry.Offset(event.x,event.y))
                    if(!startsOnDelete)edits.flush()
                }
                return super.dispatchTouchEvent(event)
            }
        }
        val swipe=SwipeFrameLayout(this)
        swipeHost=swipe
        host.addView(swipe,FrameLayout.LayoutParams(-1,-2))
        for (v in listOfNotNull(window?.window?.decorView,host)) {
            v.setViewTreeLifecycleOwner(o)
            v.setViewTreeSavedStateRegistryOwner(o)
            v.setViewTreeViewModelStoreOwner(o)
        }
        val canvas = ComposeView(this)
        view = canvas
        canvas.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
        swipe.addView(canvas,FrameLayout.LayoutParams(-1,-2))
        canvas.setContent {
            val editor = input
            if (editor != null && shown) key(editor) { IOSKeyboard(this@IOSKeyboardService,editor) }
        }
        return host
    }
    override fun onStartInput(attribute:EditorInfo?,restarting:Boolean) {
        speech.cancel()
        super.onStartInput(attribute,restarting)
        if(restarting && attribute!=null && input?.sameField(attribute)==true && input?.raw?.isNotEmpty()==true)return
        editingEnded()
        input?.manager?.close()
        input = attribute?.let { KeyboardInput(hostBridge,it) }
    }
    override fun onStartInputView(info:EditorInfo?,restarting:Boolean) {
        super.onStartInputView(info,restarting)
        syncAppearance(options)
        if (input == null && info != null) input=KeyboardInput(hostBridge,info)
        windowStyle()
        if(!options.getBoolean("clipDouble",false))clips.clear()
        feedback?.refresh()
        input?.refresh()
        shown=true
    }
    override fun onCurrentInputMethodSubtypeChanged(newSubtype:InputMethodSubtype?) {
        super.onCurrentInputMethodSubtypeChanged(newSubtype)
        val lang=newSubtype?.languageTag?.ifBlank { newSubtype.locale }?.take(2) ?: return
        speech.keepDraft()
        if (lang=="zh" || lang=="en") {
            options.edit().putBoolean("zh",lang=="zh").apply()
            input?.language(lang=="zh")
        }
    }
    override fun onUpdateSelection(a:Int,b:Int,c:Int,d:Int,start:Int,end:Int) {
        super.onUpdateSelection(a,b,c,d,start,end)
        if(!speech.active) input?.selectionChanged(c,d,end)
    }
    override fun onFinishInputView(finishingInput:Boolean) {
        speech.cancel()
        editingEnded()
        shown=false
        input?.finish()
        super.onFinishInputView(finishingInput)
    }
    override fun onFinishInput() {
        speech.cancel()
        input?.finish()
        editingEnded()
        input?.manager?.close()
        input=null
        super.onFinishInput()
    }
    override fun onDestroy() {
        editingEnded()
        options.unregisterOnSharedPreferenceChangeListener(lookListener)
        clips.clear()
        speech.destroy()
        scope.cancel()
        feedback?.release()
        feedback=null
        dispose()
        super.onDestroy()
    }
    internal fun tick(id:String) { if(shown) feedback?.play(view,id) }
    internal fun nextKeyboard() {
        if(android.os.Build.VERSION.SDK_INT>=28) switchToNextInputMethod(false)
        else window?.window?.attributes?.token?.let { (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).switchToNextInputMethod(it,false) }
    }
    internal fun picker() = (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
    internal fun settings(author:Boolean=false) {
        startActivity(Intent(this,MainActivity::class.java).putExtra("author",author).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP))
    }
    internal fun voiceCue(start:Boolean){feedback?.cue(start)}
    internal fun dictate() { speech.begin() }
    override fun onWindowHidden() {
        speech.cancel()
        super.onWindowHidden()
    }
}
