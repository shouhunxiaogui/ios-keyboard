package by.sss.shouhunxiaogui

internal object Reference {
    const val width=1289f
    const val keyboard=1012f
    const val candidates=138f
    const val pitch=164f
    const val face=132f
    const val footer=218f
    const val footerCenter=98f
    const val bottomIconX=125f
    const val videoWidth=884f
    const val videoScale=3f*videoWidth/width
    const val circle=96f/videoScale
    const val globeSize=53f/videoScale
    const val micSize=56f/videoScale
    val presets=listOf("我","你","这","不","那","嘿","没","白","有","什么","一","在","怎么","可以","是","QQ")
    val initials=mapOf("sns" to listOf("说你是","是你说","遂宁市","是女生","是女神"),"wsm" to listOf("为什么","我什么"),"nsm" to listOf("你什么"),"zsm" to listOf("做什么"),"zmy" to listOf("怎么样"),"zgm" to listOf("在干嘛"),"nzgsm" to listOf("你在干什么"),"zj" to listOf("再见","自己"),"ky" to listOf("可以"))
    fun cell(text:String)=120f+54f*(text.length-1).coerceAtLeast(0)
    fun cell(choice:Choice)=if(choice.emoji) 156f else cell(choice.word)
    fun rows(list:List<Choice>):List<List<Choice>> {
        if(list.map {it.word}==presets) return listOf(list.take(6),list.subList(6,12),list.drop(12))
        val result=mutableListOf<List<Choice>>()
        var i=0
        while(i<list.size) {
            val cells=when(list[i].word.length) {1->6;2->4;3->3;else->2}
            val row=list.drop(i).take(cells).takeWhile {it.word.length<=(if(cells>=4) 2 else if(cells==3) 4 else 48)}
            result.add(row.ifEmpty {listOf(list[i])})
            i+=row.size.coerceAtLeast(1)
        }
        return result
    }
    fun layout(widthPx:Float,screenPx:Float,systemDensity:Float,navPx:Float,profile:Int=0):Frame {
        val compact=widthPx>screenPx || screenPx/systemDensity<500f
        val scale=if(compact) systemDensity else minOf(3f*widthPx/width,systemDensity*1.55f,screenPx*1.41f/keyboard)
        val zoom=if(compact) 1f else when(profile){1->1.055f;2->1.115f;3->1.17f;else->1f}
        val step=if(compact) (screenPx/systemDensity*.09445f).coerceIn(34f,44f) else pitch/3f*zoom
        val head=if(compact) 35f else candidates/3f*zoom
        val bottom=if(compact) 8f else (footer/3f*zoom-navPx/scale).coerceAtLeast(40f)
        return Frame(scale,step,head,bottom,if(compact) bottom/2 else minOf(footerCenter/3f*zoom,bottom-16f),compact,zoom)
    }
    data class Frame(val scale:Float,val step:Float,val head:Float,val bottom:Float,val iconY:Float,val compact:Boolean,val zoom:Float)
}
