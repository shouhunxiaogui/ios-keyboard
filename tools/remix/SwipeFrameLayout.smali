.class public final Lby/sss/shouhunxiaogui/SwipeFrameLayout;
.super Landroid/widget/FrameLayout;
.source "SwipeFrameLayout.java"



.field private static final KEY_ENABLED:Ljava/lang/String; = "swipe_enabled"

.field private static final MAX_POINTS:I = 0x400

.field private static final PREFS:Ljava/lang/String; = "ios_keyboard_settings"

.field private static final ROW0:Ljava/lang/String; = "qwertyuiop"

.field private static final ROW1:Ljava/lang/String; = "asdfghjkl"

.field private static final ROW2:Ljava/lang/String; = "zxcvbnm"

.field private static final SWIPE_START_DP:F = 12.0f



.field private final barBg:Landroid/graphics/Paint;

.field private final barText:Landroid/graphics/Paint;

.field private liveCenters:Z
.field private centersH:I

.field private centersValid:Z

.field private centersW:I

.field private final centersX:[F

.field private final centersY:[F

.field private chineseMode:Z

.field private volatile decodeGeneration:I

.field private final divider:Landroid/graphics/Paint;

.field private downX:F

.field private downY:F

.field private enLoaded:Z

.field private final enWords:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final executor:Ljava/util/concurrent/ExecutorService;

.field private lastLetter:I

.field private pathCount:I

.field private final pathX:[F

.field private final pathY:[F

.field private pendingDecode:Ljava/util/concurrent/Future;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/concurrent/Future<",
            "*>;"
        }
    .end annotation
.end field

.field private volatile preview:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final rawLetters:Ljava/lang/StringBuilder;

.field private spacing:F

.field private stepPx:F

.field private swiping:Z

.field private tracking:Z

.field private zhLoaded:Z

.field private final zhPinyin:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final zhWords:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field



.method public constructor <init>(Landroid/content/Context;)V
    .registers 5

    .line 75
    invoke-direct {p0, p1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 39
    new-instance p1, Ljava/util/ArrayList;

    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    iput-object p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->enWords:Ljava/util/List;

    .line 40
    new-instance p1, Ljava/util/ArrayList;

    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    iput-object p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->zhPinyin:Ljava/util/List;

    .line 41
    new-instance p1, Ljava/util/ArrayList;

    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    iput-object p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->zhWords:Ljava/util/List;

    .line 42
    const/4 p1, 0x0

    iput-boolean p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->enLoaded:Z

    .line 43
    iput-boolean p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->zhLoaded:Z

    .line 44
    iput-boolean p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->chineseMode:Z

    .line 46
    iput-boolean p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->tracking:Z

    .line 47
    iput-boolean p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->swiping:Z

    .line 48
    const/4 v0, 0x0

    iput v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->downX:F

    .line 49
    iput v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->downY:F

    .line 50
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    iput-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->rawLetters:Ljava/lang/StringBuilder;

    .line 51
    const/4 v0, -0x1

    iput v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->lastLetter:I

    .line 53
    const/16 v1, 0x1a

    new-array v2, v1, [F

    iput-object v2, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersX:[F

    .line 54
    new-array v1, v1, [F

    iput-object v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersY:[F

    .line 55
    const/high16 v1, 0x3f800000

    iput v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->spacing:F

    .line 56
    iput v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->stepPx:F

    .line 57
    iput-boolean p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersValid:Z

    .line 58
    iput v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersW:I

    .line 59
    iput v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersH:I

    .line 61
    const/16 v0, 0x400

    new-array v1, v0, [F

    iput-object v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathX:[F

    .line 62
    new-array v0, v0, [F

    iput-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathY:[F

    .line 63
    iput p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathCount:I

    .line 65
    invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;

    move-result-object v0

    iput-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->preview:Ljava/util/List;

    .line 66
    invoke-static {}, Ljava/util/concurrent/Executors;->newSingleThreadExecutor()Ljava/util/concurrent/ExecutorService;

    move-result-object v0

    iput-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->executor:Ljava/util/concurrent/ExecutorService;

    .line 67
    const/4 v0, 0x0

    iput-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pendingDecode:Ljava/util/concurrent/Future;

    .line 68
    iput p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->decodeGeneration:I

    .line 70
    new-instance v0, Landroid/graphics/Paint;

    const/4 v1, 0x1

    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V

    iput-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->barBg:Landroid/graphics/Paint;

    .line 71
    new-instance v0, Landroid/graphics/Paint;

    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V

    iput-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->barText:Landroid/graphics/Paint;

    .line 72
    new-instance v0, Landroid/graphics/Paint;

    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V

    iput-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->divider:Landroid/graphics/Paint;

    .line 76
    invoke-virtual {p0, p1}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->setClipChildren(Z)V

    .line 77
    iget-object p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->barText:Landroid/graphics/Paint;

    sget-object v0, Landroid/graphics/Paint$Align;->CENTER:Landroid/graphics/Paint$Align;

    invoke-virtual {p1, v0}, Landroid/graphics/Paint;->setTextAlign(Landroid/graphics/Paint$Align;)V

    .line 78
    return-void
.end method

.method static synthetic access$000(Lby/sss/shouhunxiaogui/SwipeFrameLayout;[F[FI[F[FFIZ)Ljava/util/List;
    .registers 9

    .line 29
    invoke-direct/range {p0 .. p8}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->decodeTop([F[FI[F[FFIZ)Ljava/util/List;

    move-result-object p0

    return-object p0
.end method

.method static synthetic access$100(Lby/sss/shouhunxiaogui/SwipeFrameLayout;)I
    .registers 1

    .line 29
    iget p0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->decodeGeneration:I

    return p0
.end method

.method static synthetic access$202(Lby/sss/shouhunxiaogui/SwipeFrameLayout;Ljava/util/List;)Ljava/util/List;
    .registers 2

    .line 29
    iput-object p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->preview:Ljava/util/List;

    return-object p1
.end method

.method private addLetter(FF)Z
    .registers 9

    .line 234
    invoke-direct {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->rebuildCenters()V

    .line 235
    nop

    .line 236
    nop

    .line 237
    const/4 v0, -0x1

    const v1, 0x7f7fffff

    const/4 v2, 0x0

    const/4 v3, 0x0

    :goto_b
    const/16 v4, 0x1a

    if-ge v3, v4, :cond_29

    .line 238
    iget-object v4, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersX:[F

    aget v4, v4, v3

    sub-float v4, p1, v4

    .line 239
    iget-object v5, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersY:[F

    aget v5, v5, v3

    sub-float v5, p2, v5

    .line 240
    mul-float v4, v4, v4

    mul-float v5, v5, v5

    add-float/2addr v4, v5

    .line 241
    cmpg-float v5, v4, v1

    if-gez v5, :cond_26

    move v0, v3

    move v1, v4

    .line 237
    :cond_26
    add-int/lit8 v3, v3, 0x1

    goto :goto_b

    .line 243
    :cond_29
    if-gez v0, :cond_2c

    return v2

    .line 244
    :cond_2c
    iget-object v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersX:[F

    aget v1, v1, v0

    sub-float/2addr p1, v1

    .line 245
    iget-object v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersY:[F

    aget v1, v1, v0

    sub-float/2addr p2, v1

    .line 246
    invoke-static {p1}, Ljava/lang/Math;->abs(F)F

    move-result p1

    iget v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->spacing:F

    const/high16 v3, 0x3f400000

    mul-float v1, v1, v3

    cmpl-float p1, p1, v1

    if-gtz p1, :cond_64

    invoke-static {p2}, Ljava/lang/Math;->abs(F)F

    move-result p1

    iget p2, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->stepPx:F

    const v1, 0x3f1eb852

    mul-float p2, p2, v1

    cmpl-float p1, p1, p2

    if-lez p1, :cond_54

    goto :goto_64

    .line 247
    :cond_54
    iget p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->lastLetter:I

    if-eq v0, p1, :cond_62

    .line 248
    iget-object p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->rawLetters:Ljava/lang/StringBuilder;

    add-int/lit8 p2, v0, 0x61

    int-to-char p2, p2

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 249
    iput v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->lastLetter:I

    .line 251
    :cond_62
    const/4 p1, 0x1

    return p1

    .line 246
    :cond_64
    :goto_64
    return v2
.end method

.method private addPoint(FF)V
    .registers 6

    .line 255
    iget v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathCount:I

    const/16 v1, 0x400

    if-lt v0, v1, :cond_7

    return-void

    .line 256
    :cond_7
    iget v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathCount:I

    if-lez v0, :cond_2b

    .line 257
    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathX:[F

    iget v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathCount:I

    add-int/lit8 v1, v1, -0x1

    aget v0, v0, v1

    sub-float v0, p1, v0

    .line 258
    iget-object v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathY:[F

    iget v2, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathCount:I

    add-int/lit8 v2, v2, -0x1

    aget v1, v1, v2

    sub-float v1, p2, v1

    .line 259
    mul-float v0, v0, v0

    mul-float v1, v1, v1

    add-float/2addr v0, v1

    const/high16 v1, 0x41800000

    cmpg-float v0, v0, v1

    if-gez v0, :cond_2b

    return-void

    .line 261
    :cond_2b
    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathX:[F

    iget v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathCount:I

    aput p1, v0, v1

    .line 262
    iget-object p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathY:[F

    iget v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathCount:I

    aput p2, p1, v0

    .line 263
    iget p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathCount:I

    add-int/lit8 p1, p1, 0x1

    iput p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathCount:I

    .line 264
    return-void
.end method

.method private canSwipe()Z
    .registers 10

    .line 95
    const/4 v0, 0x0

    :try_start_1
    invoke-virtual {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getContext()Landroid/content/Context;

    move-result-object v1

    instance-of v1, v1, Landroid/inputmethodservice/InputMethodService;

    if-nez v1, :cond_a

    return v0

    .line 96
    :cond_a
    invoke-virtual {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getContext()Landroid/content/Context;

    move-result-object v1

    .line 97
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v2

    const-string v3, "swipeEditor"

    new-array v4, v0, [Ljava/lang/Class;

    invoke-virtual {v2, v3, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v2

    .line 98
    new-array v3, v0, [Ljava/lang/Object;

    invoke-virtual {v2, v1, v3}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1
    :try_end_20
    .catchall {:try_start_1 .. :try_end_20} :catchall_9d

    .line 99
    if-nez v1, :cond_23

    return v0

    .line 100
    :cond_23
    nop

    .line 102
    const/4 v2, 0x1

    :try_start_25
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v3

    const-string v4, "getZh"

    new-array v5, v0, [Ljava/lang/Class;

    invoke-virtual {v3, v4, v5}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v3

    .line 103
    new-array v4, v0, [Ljava/lang/Object;

    invoke-virtual {v3, v1, v4}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    .line 104
    instance-of v4, v3, Ljava/lang/Boolean;

    if-eqz v4, :cond_45

    check-cast v3, Ljava/lang/Boolean;

    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v3
    :try_end_41
    .catchall {:try_start_25 .. :try_end_41} :catchall_47

    if-eqz v3, :cond_45

    const/4 v3, 0x1

    goto :goto_46

    :cond_45
    const/4 v3, 0x0

    .line 105
    :goto_46
    goto :goto_49

    :catchall_47
    move-exception v3

    const/4 v3, 0x0

    .line 106
    :goto_49
    :try_start_49
    iput-boolean v3, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->chineseMode:Z

    .line 107
    const/16 v3, 0x8

    new-array v4, v3, [Ljava/lang/String;

    const-string v5, "getNumeric"

    aput-object v5, v4, v0

    const-string v5, "getEmail"

    aput-object v5, v4, v2

    const-string v5, "getUri"

    const/4 v6, 0x2

    aput-object v5, v4, v6

    const-string v5, "getSecret"

    const/4 v6, 0x3

    aput-object v5, v4, v6

    const-string v5, "getPhone"

    const/4 v6, 0x4

    aput-object v5, v4, v6

    const-string v5, "getDecimal"

    const/4 v6, 0x5

    aput-object v5, v4, v6

    const-string v5, "getSigned"

    const/4 v6, 0x6

    aput-object v5, v4, v6

    const-string v5, "getDate"

    const/4 v6, 0x7

    aput-object v5, v4, v6

    .line 109
    const/4 v5, 0x0

    :goto_76
    if-ge v5, v3, :cond_9c

    aget-object v6, v4, v5
    :try_end_7a
    .catchall {:try_start_49 .. :try_end_7a} :catchall_9d

    .line 111
    :try_start_7a
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v7

    new-array v8, v0, [Ljava/lang/Class;

    invoke-virtual {v7, v6, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v6

    .line 112
    new-array v7, v0, [Ljava/lang/Object;

    invoke-virtual {v6, v1, v7}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v6

    .line 113
    instance-of v7, v6, Ljava/lang/Boolean;

    if-eqz v7, :cond_98

    check-cast v6, Ljava/lang/Boolean;

    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v6
    :try_end_94
    .catchall {:try_start_7a .. :try_end_94} :catchall_97

    if-eqz v6, :cond_98

    return v0

    .line 114
    :catchall_97
    move-exception v6

    :cond_98
    nop

    .line 109
    add-int/lit8 v5, v5, 0x1

    goto :goto_76

    .line 116
    :cond_9c
    return v2

    .line 117
    :catchall_9d
    move-exception v1

    .line 118
    return v0
.end method

.method private static collapse(Ljava/lang/String;)Ljava/lang/String;
    .registers 5

    .line 173
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 174
    nop

    .line 175
    const/4 v1, 0x0

    const/4 v2, 0x0

    :goto_8
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v3

    if-ge v1, v3, :cond_1b

    .line 176
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    move-result v3

    .line 177
    if-eq v3, v2, :cond_18

    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move v2, v3

    .line 175
    :cond_18
    add-int/lit8 v1, v1, 0x1

    goto :goto_8

    .line 179
    :cond_1b
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method private commitWord(Ljava/lang/String;Z)V
    .registers 4

    .line 447
    if-eqz p1, :cond_3c

    invoke-virtual {p1}, Ljava/lang/String;->length()I

    move-result v0

    if-nez v0, :cond_9

    goto :goto_3c

    .line 449
    :cond_9
    :try_start_9
    invoke-virtual {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getContext()Landroid/content/Context;

    move-result-object v0

    instance-of v0, v0, Landroid/inputmethodservice/InputMethodService;

    if-eqz v0, :cond_3a

    .line 450
    invoke-virtual {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getContext()Landroid/content/Context;

    move-result-object v0

    check-cast v0, Landroid/inputmethodservice/InputMethodService;

    invoke-virtual {v0}, Landroid/inputmethodservice/InputMethodService;->getCurrentInputConnection()Landroid/view/inputmethod/InputConnection;

    move-result-object v0

    .line 451
    if-eqz v0, :cond_3a

    if-eqz p2, :cond_20

    :goto_1f
    goto :goto_34

    :cond_20
    new-instance p2, Ljava/lang/StringBuilder;

    invoke-direct {p2}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string p2, " "

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    goto :goto_1f

    :goto_34
    const/4 p2, 0x1

    invoke-interface {v0, p1, p2}, Landroid/view/inputmethod/InputConnection;->commitText(Ljava/lang/CharSequence;I)Z
    :try_end_38
    .catchall {:try_start_9 .. :try_end_38} :catchall_39

    goto :goto_3a

    .line 453
    :catchall_39
    move-exception p1

    :cond_3a
    :goto_3a
    nop

    .line 454
    return-void

    .line 447
    :cond_3c
    :goto_3c
    return-void
.end method

.method private decodeTop([F[FI[F[FFIZ)Ljava/util/List;
    .registers 37
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "([F[FI[F[FFIZ)",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation

    .line 268
    move-object/from16 v0, p0

    move/from16 v1, p3

    move/from16 v2, p7

    new-instance v3, Ljava/util/ArrayList;

    invoke-direct {v3, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 271
    if-eqz p8, :cond_15

    .line 272
    invoke-direct {v0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->loadChinese()V

    .line 273
    iget-object v4, v0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->zhPinyin:Ljava/util/List;

    .line 274
    iget-object v5, v0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->zhWords:Ljava/util/List;

    goto :goto_1c

    .line 276
    :cond_15
    invoke-direct {v0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->loadEnglish()V

    .line 277
    iget-object v4, v0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->enWords:Ljava/util/List;

    .line 278
    iget-object v5, v0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->enWords:Ljava/util/List;

    .line 280
    :goto_1c
    const/4 v6, 0x2

    if-lt v1, v6, :cond_231

    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    move-result v7

    if-eqz v7, :cond_27

    goto/16 :goto_231

    .line 281
    :cond_27
    mul-float v7, p6, p6

    const/high16 v8, 0x3f800000

    invoke-static {v7, v8}, Ljava/lang/Math;->max(FF)F

    move-result v7

    .line 283
    const/16 v8, 0x1a

    new-array v9, v8, [Z

    .line 284
    new-array v10, v8, [Z

    .line 285
    const v11, 0x3faccccd

    mul-float v11, v11, p6

    mul-float v11, v11, v11

    .line 286
    const/4 v12, 0x0

    const/4 v13, 0x0

    :goto_3e
    if-ge v13, v8, :cond_7b

    .line 287
    aget v15, p1, v12

    aget v16, p4, v13

    sub-float v15, v15, v16

    .line 288
    aget v16, p2, v12

    aget v17, p5, v13

    sub-float v16, v16, v17

    .line 289
    mul-float v15, v15, v15

    mul-float v16, v16, v16

    add-float v15, v15, v16

    cmpg-float v15, v15, v11

    if-gtz v15, :cond_58

    const/4 v15, 0x1

    goto :goto_59

    :cond_58
    const/4 v15, 0x0

    :goto_59
    aput-boolean v15, v9, v13

    .line 290
    add-int/lit8 v15, v1, -0x1

    aget v16, p1, v15

    aget v17, p4, v13

    sub-float v16, v16, v17

    .line 291
    aget v15, p2, v15

    aget v17, p5, v13

    sub-float v15, v15, v17

    .line 292
    mul-float v16, v16, v16

    mul-float v15, v15, v15

    add-float v16, v16, v15

    cmpg-float v15, v16, v11

    if-gtz v15, :cond_75

    const/4 v14, 0x1

    goto :goto_76

    :cond_75
    const/4 v14, 0x0

    :goto_76
    aput-boolean v14, v10, v13

    .line 286
    add-int/lit8 v13, v13, 0x1

    goto :goto_3e

    .line 295
    :cond_7b
    new-array v11, v2, [F

    .line 296
    new-array v13, v2, [Ljava/lang/String;

    .line 297
    const/4 v15, 0x0

    :goto_80
    const v16, 0x7f7fffff

    if-ge v15, v2, :cond_8a

    aput v16, v11, v15

    add-int/lit8 v15, v15, 0x1

    goto :goto_80

    .line 298
    :cond_8a
    new-array v15, v1, [F

    .line 299
    new-array v14, v1, [F

    .line 301
    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v8

    .line 302
    nop

    :goto_93
    if-ge v12, v8, :cond_21f

    .line 303
    invoke-interface {v4, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v18

    move-object/from16 v6, v18

    check-cast v6, Ljava/lang/String;

    .line 304
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    move-result v0

    .line 305
    move-object/from16 v18, v4

    const/4 v4, 0x2

    if-ge v0, v4, :cond_ae

    move/from16 v19, v7

    move/from16 v20, v8

    const/16 v17, 0x0

    goto/16 :goto_212

    .line 306
    :cond_ae
    const/4 v4, 0x0

    invoke-virtual {v6, v4}, Ljava/lang/String;->charAt(I)C

    move-result v19

    add-int/lit8 v4, v19, -0x61

    .line 307
    move/from16 v19, v7

    add-int/lit8 v7, v0, -0x1

    invoke-virtual {v6, v7}, Ljava/lang/String;->charAt(I)C

    move-result v7

    add-int/lit8 v7, v7, -0x61

    .line 308
    if-ltz v4, :cond_20e

    move/from16 v20, v8

    const/16 v8, 0x1a

    if-ge v4, v8, :cond_210

    aget-boolean v21, v9, v4

    if-nez v21, :cond_cf

    const/16 v17, 0x0

    goto/16 :goto_212

    .line 309
    :cond_cf
    if-ltz v7, :cond_20b

    if-ge v7, v8, :cond_20b

    aget-boolean v8, v10, v7

    if-nez v8, :cond_db

    const/16 v17, 0x0

    goto/16 :goto_212

    .line 311
    :cond_db
    const/4 v8, 0x0

    invoke-virtual {v6, v8}, Ljava/lang/String;->charAt(I)C

    move-result v21

    .line 312
    add-int/lit8 v8, v21, -0x61

    .line 313
    if-ltz v8, :cond_208

    move/from16 v21, v4

    const/16 v4, 0x1a

    if-lt v8, v4, :cond_ee

    const/16 v17, 0x0

    goto/16 :goto_212

    .line 314
    :cond_ee
    aget v4, p4, v8

    aget v8, p5, v8

    .line 315
    move/from16 v22, v4

    const/4 v4, 0x0

    :goto_f5
    if-ge v4, v1, :cond_10c

    .line 316
    aget v23, p1, v4

    sub-float v23, v23, v22

    .line 317
    aget v24, p2, v4

    sub-float v24, v24, v8

    .line 318
    mul-float v23, v23, v23

    mul-float v24, v24, v24

    add-float v23, v23, v24

    div-float v23, v23, v19

    aput v23, v15, v4

    .line 315
    add-int/lit8 v4, v4, 0x1

    goto :goto_f5

    .line 320
    :cond_10c
    nop

    .line 321
    move-object v4, v14

    move-object v14, v15

    const/4 v8, 0x1

    :goto_110
    if-ge v8, v0, :cond_177

    .line 322
    invoke-virtual {v6, v8}, Ljava/lang/String;->charAt(I)C

    move-result v15

    .line 323
    move/from16 v22, v0

    add-int/lit8 v0, v15, -0x61

    .line 324
    if-ltz v0, :cond_173

    move-object/from16 v23, v4

    const/16 v4, 0x1a

    if-lt v0, v4, :cond_123

    goto :goto_175

    .line 325
    :cond_123
    add-int/lit8 v4, v8, -0x1

    invoke-virtual {v6, v4}, Ljava/lang/String;->charAt(I)C

    move-result v4

    if-ne v15, v4, :cond_12d

    const/4 v4, 0x1

    goto :goto_12e

    :cond_12d
    const/4 v4, 0x0

    .line 326
    :goto_12e
    aget v15, p4, v0

    aget v0, p5, v0

    .line 327
    nop

    .line 328
    move/from16 v24, v0

    const/4 v0, 0x0

    const v25, 0x7f7fffff

    :goto_139
    if-ge v0, v1, :cond_16a

    .line 329
    if-eqz v4, :cond_140

    move/from16 v26, v0

    goto :goto_142

    :cond_140
    add-int/lit8 v26, v0, -0x1

    .line 330
    :goto_142
    if-ltz v26, :cond_14c

    aget v27, v14, v26

    cmpg-float v27, v27, v25

    if-gez v27, :cond_14c

    aget v25, v14, v26

    .line 331
    :cond_14c
    cmpl-float v26, v25, v16

    if-nez v26, :cond_153

    .line 332
    aput v16, v23, v0

    goto :goto_167

    .line 334
    :cond_153
    aget v26, p1, v0

    sub-float v26, v26, v15

    .line 335
    aget v27, p2, v0

    sub-float v27, v27, v24

    .line 336
    mul-float v26, v26, v26

    mul-float v27, v27, v27

    add-float v26, v26, v27

    div-float v26, v26, v19

    add-float v26, v25, v26

    aput v26, v23, v0

    .line 328
    :goto_167
    add-int/lit8 v0, v0, 0x1

    goto :goto_139

    .line 339
    :cond_16a
    nop

    .line 321
    add-int/lit8 v8, v8, 0x1

    move-object v4, v14

    move/from16 v0, v22

    move-object/from16 v14, v23

    goto :goto_110

    .line 324
    :cond_173
    move-object/from16 v23, v4

    :goto_175
    const/4 v4, 0x0

    goto :goto_17a

    .line 321
    :cond_177
    move-object/from16 v23, v4

    const/4 v4, 0x1

    .line 341
    :goto_17a
    if-nez v4, :cond_180

    const/16 v17, 0x0

    goto/16 :goto_204

    .line 342
    :cond_180
    nop

    .line 343
    const v0, 0x7f7fffff

    const/4 v4, 0x0

    :goto_185
    if-ge v4, v1, :cond_192

    aget v6, v14, v4

    cmpg-float v6, v6, v0

    if-gez v6, :cond_18f

    aget v0, v14, v4

    :cond_18f
    add-int/lit8 v4, v4, 0x1

    goto :goto_185

    .line 344
    :cond_192
    cmpl-float v4, v0, v16

    if-nez v4, :cond_199

    const/16 v17, 0x0

    goto :goto_204

    .line 346
    :cond_199
    const/16 v17, 0x0

    aget v4, p1, v17

    aget v6, p4, v21

    sub-float/2addr v4, v6

    .line 347
    aget v6, p2, v17

    aget v8, p5, v21

    sub-float/2addr v6, v8

    .line 348
    add-int/lit8 v8, v1, -0x1

    aget v15, p1, v8

    aget v21, p4, v7

    sub-float v15, v15, v21

    .line 349
    aget v8, p2, v8

    aget v7, p5, v7

    sub-float/2addr v8, v7

    .line 350
    mul-float v4, v4, v4

    mul-float v6, v6, v6

    add-float/2addr v4, v6

    const v6, 0x3eb33333

    mul-float v4, v4, v6

    div-float v4, v4, v19

    add-float/2addr v0, v4

    .line 351
    mul-float v15, v15, v15

    mul-float v8, v8, v8

    add-float/2addr v15, v8

    mul-float v15, v15, v6

    div-float v15, v15, v19

    add-float/2addr v0, v15

    .line 352
    int-to-double v6, v12

    const-wide/high16 v21, 0x3ff0000000000000L

    invoke-static {v6, v7}, Ljava/lang/Double;->isNaN(D)Z

    add-double v6, v6, v21

    invoke-static {v6, v7}, Ljava/lang/Math;->log(D)D

    move-result-wide v6

    double-to-float v4, v6

    const v6, 0x3ca3d70a

    mul-float v4, v4, v6

    add-float/2addr v0, v4

    .line 354
    const/4 v4, 0x0

    :goto_1dd
    if-ge v4, v2, :cond_204

    .line 355
    aget v6, v11, v4

    cmpg-float v6, v0, v6

    if-gez v6, :cond_201

    .line 356
    add-int/lit8 v6, v2, -0x1

    :goto_1e7
    if-le v6, v4, :cond_1f6

    .line 357
    add-int/lit8 v7, v6, -0x1

    aget v8, v11, v7

    aput v8, v11, v6

    .line 358
    aget-object v7, v13, v7

    aput-object v7, v13, v6

    .line 356
    add-int/lit8 v6, v6, -0x1

    goto :goto_1e7

    .line 360
    :cond_1f6
    aput v0, v11, v4

    .line 361
    invoke-interface {v5, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    aput-object v0, v13, v4

    .line 362
    goto :goto_204

    .line 354
    :cond_201
    add-int/lit8 v4, v4, 0x1

    goto :goto_1dd

    .line 302
    :cond_204
    :goto_204
    move-object v15, v14

    move-object/from16 v14, v23

    goto :goto_212

    .line 313
    :cond_208
    const/16 v17, 0x0

    goto :goto_212

    .line 309
    :cond_20b
    const/16 v17, 0x0

    goto :goto_212

    .line 308
    :cond_20e
    move/from16 v20, v8

    :cond_210
    const/16 v17, 0x0

    .line 302
    :goto_212
    add-int/lit8 v12, v12, 0x1

    move-object/from16 v0, p0

    move-object/from16 v4, v18

    move/from16 v7, v19

    move/from16 v8, v20

    const/4 v6, 0x2

    goto/16 :goto_93

    .line 366
    :cond_21f
    const/16 v17, 0x0

    const/4 v12, 0x0

    :goto_222
    if-ge v12, v2, :cond_230

    .line 367
    aget-object v0, v13, v12

    if-eqz v0, :cond_22d

    aget-object v0, v13, v12

    invoke-interface {v3, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 366
    :cond_22d
    add-int/lit8 v12, v12, 0x1

    goto :goto_222

    .line 369
    :cond_230
    return-object v3

    .line 280
    :cond_231
    :goto_231
    return-object v3
.end method

.method private dp(F)F
    .registers 3

    .line 81
    invoke-virtual {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v0

    iget v0, v0, Landroid/util/DisplayMetrics;->density:F

    mul-float p1, p1, v0

    return p1
.end method

.method private isDark()Z
    .registers 4

    .line 398
    const/4 v0, 0x0

    :try_start_1
    invoke-virtual {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v1

    invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    move-result-object v1

    iget v1, v1, Landroid/content/res/Configuration;->uiMode:I
    :try_end_f
    .catchall {:try_start_1 .. :try_end_f} :catchall_17

    and-int/lit8 v1, v1, 0x30

    const/16 v2, 0x20

    if-ne v1, v2, :cond_16

    const/4 v0, 0x1

    :cond_16
    return v0

    .line 400
    :catchall_17
    move-exception v1

    .line 401
    return v0
.end method

.method private declared-synchronized loadChinese()V
    .registers 9

    monitor-enter p0

    .line 145
    :try_start_1
    iget-boolean v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->zhLoaded:Z
    :try_end_3
    .catchall {:try_start_1 .. :try_end_3} :catchall_9a

    if-eqz v0, :cond_7

    monitor-exit p0

    return-void

    .line 146
    :cond_7
    const/4 v0, 0x1

    :try_start_8
    iput-boolean v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->zhLoaded:Z
    :try_end_a
    .catchall {:try_start_8 .. :try_end_a} :catchall_9a

    .line 148
    :try_start_a
    invoke-virtual {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-virtual {v1}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    move-result-object v1

    const-string v2, "swipe_words_zh.txt"

    invoke-virtual {v1, v2}, Landroid/content/res/AssetManager;->open(Ljava/lang/String;)Ljava/io/InputStream;

    move-result-object v1

    .line 149
    new-instance v2, Ljava/io/BufferedReader;

    new-instance v3, Ljava/io/InputStreamReader;

    const-string v4, "UTF-8"

    invoke-direct {v3, v1, v4}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;Ljava/lang/String;)V

    invoke-direct {v2, v3}, Ljava/io/BufferedReader;-><init>(Ljava/io/Reader;)V

    .line 151
    :cond_24
    :goto_24
    invoke-virtual {v2}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    move-result-object v1

    if-eqz v1, :cond_92

    .line 152
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v1

    .line 153
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v3

    const/4 v4, 0x3

    if-ge v3, v4, :cond_36

    goto :goto_24

    .line 154
    :cond_36
    const/16 v3, 0x9

    invoke-virtual {v1, v3}, Ljava/lang/String;->indexOf(I)I

    move-result v3

    .line 155
    if-lez v3, :cond_24

    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v4

    sub-int/2addr v4, v0

    if-lt v3, v4, :cond_46

    goto :goto_24

    .line 156
    :cond_46
    const/4 v4, 0x0

    invoke-virtual {v1, v4, v3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/String;->toLowerCase()Ljava/lang/String;

    move-result-object v5

    .line 157
    add-int/lit8 v3, v3, 0x1

    invoke-virtual {v1, v3}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v1

    .line 158
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    move-result v3

    const/4 v6, 0x2

    if-lt v3, v6, :cond_24

    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v3

    if-ge v3, v6, :cond_6b

    goto :goto_24

    .line 159
    :cond_6b
    nop

    .line 160
    const/4 v3, 0x0

    :goto_6d
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    move-result v6

    if-ge v3, v6, :cond_83

    .line 161
    invoke-virtual {v5, v3}, Ljava/lang/String;->charAt(I)C

    move-result v6

    .line 162
    const/16 v7, 0x61

    if-lt v6, v7, :cond_84

    const/16 v7, 0x7a

    if-le v6, v7, :cond_80

    goto :goto_84

    .line 160
    :cond_80
    add-int/lit8 v3, v3, 0x1

    goto :goto_6d

    :cond_83
    const/4 v4, 0x1

    .line 164
    :cond_84
    :goto_84
    if-nez v4, :cond_87

    goto :goto_24

    .line 165
    :cond_87
    iget-object v3, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->zhPinyin:Ljava/util/List;

    invoke-interface {v3, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 166
    iget-object v3, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->zhWords:Ljava/util/List;

    invoke-interface {v3, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 167
    goto :goto_24

    .line 168
    :cond_92
    invoke-virtual {v2}, Ljava/io/BufferedReader;->close()V
    :try_end_95
    .catchall {:try_start_a .. :try_end_95} :catchall_96

    goto :goto_97

    .line 169
    :catchall_96
    move-exception v0

    :goto_97
    nop

    .line 170
    monitor-exit p0

    return-void

    .line 144
    :catchall_9a
    move-exception v0

    :try_start_9b
    monitor-exit p0
    :try_end_9c
    .catchall {:try_start_9b .. :try_end_9c} :catchall_9a

    goto :goto_9e

    :goto_9d
    throw v0

    :goto_9e
    goto :goto_9d
.end method

.method private declared-synchronized loadEnglish()V
    .registers 8

    monitor-enter p0

    .line 123
    :try_start_1
    iget-boolean v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->enLoaded:Z
    :try_end_3
    .catchall {:try_start_1 .. :try_end_3} :catchall_65

    if-eqz v0, :cond_7

    monitor-exit p0

    return-void

    .line 124
    :cond_7
    const/4 v0, 0x1

    :try_start_8
    iput-boolean v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->enLoaded:Z
    :try_end_a
    .catchall {:try_start_8 .. :try_end_a} :catchall_65

    .line 126
    :try_start_a
    invoke-virtual {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-virtual {v1}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    move-result-object v1

    const-string v2, "swipe_words.txt"

    invoke-virtual {v1, v2}, Landroid/content/res/AssetManager;->open(Ljava/lang/String;)Ljava/io/InputStream;

    move-result-object v1

    .line 127
    new-instance v2, Ljava/io/BufferedReader;

    new-instance v3, Ljava/io/InputStreamReader;

    const-string v4, "UTF-8"

    invoke-direct {v3, v1, v4}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;Ljava/lang/String;)V

    invoke-direct {v2, v3}, Ljava/io/BufferedReader;-><init>(Ljava/io/Reader;)V

    .line 129
    :goto_24
    invoke-virtual {v2}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    move-result-object v1

    if-eqz v1, :cond_5d

    .line 130
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/String;->toLowerCase()Ljava/lang/String;

    move-result-object v1

    .line 131
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v3

    const/4 v4, 0x2

    if-ge v3, v4, :cond_3a

    goto :goto_24

    .line 132
    :cond_3a
    nop

    .line 133
    const/4 v3, 0x0

    const/4 v4, 0x0

    :goto_3d
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v5

    if-ge v4, v5, :cond_53

    .line 134
    invoke-virtual {v1, v4}, Ljava/lang/String;->charAt(I)C

    move-result v5

    .line 135
    const/16 v6, 0x61

    if-lt v5, v6, :cond_54

    const/16 v6, 0x7a

    if-le v5, v6, :cond_50

    goto :goto_54

    .line 133
    :cond_50
    add-int/lit8 v4, v4, 0x1

    goto :goto_3d

    :cond_53
    const/4 v3, 0x1

    .line 137
    :cond_54
    :goto_54
    if-nez v3, :cond_57

    goto :goto_24

    .line 138
    :cond_57
    iget-object v3, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->enWords:Ljava/util/List;

    invoke-interface {v3, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 139
    goto :goto_24

    .line 140
    :cond_5d
    invoke-virtual {v2}, Ljava/io/BufferedReader;->close()V
    :try_end_60
    .catchall {:try_start_a .. :try_end_60} :catchall_61

    goto :goto_62

    .line 141
    :catchall_61
    move-exception v0

    :goto_62
    nop

    .line 142
    monitor-exit p0

    return-void

    .line 122
    :catchall_65
    move-exception v0

    :try_start_66
    monitor-exit p0
    :try_end_67
    .catchall {:try_start_66 .. :try_end_67} :catchall_65

    goto :goto_69

    :goto_68
    throw v0

    :goto_69
    goto :goto_68
.end method

.method private rebuildCenters()V
    .registers 22

    .line 183
    move-object/from16 v1, p0
    iget-boolean v0, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->liveCenters:Z
    if-eqz v0, :estimate
    iget-object v2, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersX:[F
    iget-object v3, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersY:[F
    const/16 v4, 0x10
    const/16 v5, 0x16
    const/4 v6, 0x0
    aget v7, v2, v5
    aget v8, v2, v4
    sub-float/2addr v7, v8
    aget v9, v3, v6
    aget v10, v3, v4
    sub-float/2addr v9, v10
    cmpl-float v8, v7, v6
    if-lez v8, :estimate
    cmpl-float v8, v9, v6
    if-lez v8, :estimate
    iput v7, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->spacing:F
    iput v9, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->stepPx:F
    return-void
    :estimate

    invoke-virtual {v1}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getWidth()I

    move-result v2

    .line 184
    invoke-virtual {v1}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getHeight()I

    move-result v3

    .line 185
    if-lez v2, :cond_171

    if-gtz v3, :cond_10

    goto/16 :goto_171

    .line 186
    :cond_10
    iget-boolean v0, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersValid:Z

    if-eqz v0, :cond_1d

    iget v0, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersW:I

    if-ne v0, v2, :cond_1d

    iget v0, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersH:I

    if-ne v0, v3, :cond_1d

    return-void

    .line 187
    :cond_1d
    iput v2, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersW:I

    iput v3, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersH:I

    const/4 v4, 0x1

    iput-boolean v4, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersValid:Z

    .line 189
    invoke-virtual {v1}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getContext()Landroid/content/Context;

    move-result-object v0

    .line 190
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v5

    invoke-virtual {v5}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    move-result-object v5

    .line 191
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v6

    invoke-virtual {v6}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v6

    iget v6, v6, Landroid/util/DisplayMetrics;->density:F

    .line 192
    const-string v7, "ios_keyboard_settings"

    const/4 v8, 0x0

    invoke-virtual {v0, v7, v8}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object v0

    .line 193
    const-string v7, "sizeProfile"

    invoke-interface {v0, v7, v4}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v7

    .line 195
    int-to-double v9, v2

    .line 196
    iget v0, v5, Landroid/content/res/Configuration;->screenHeightDp:I

    int-to-float v0, v0

    mul-float v0, v0, v6

    float-to-double v11, v0

    .line 197
    float-to-double v5, v6

    .line 198
    nop

    .line 200
    const-wide/16 v13, 0x0

    :try_start_52
    invoke-virtual {v1}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getRootWindowInsets()Landroid/view/WindowInsets;

    move-result-object v0

    .line 201
    if-eqz v0, :cond_5f

    invoke-virtual {v0}, Landroid/view/WindowInsets;->getSystemWindowInsetBottom()I

    move-result v0
    :try_end_5c
    .catchall {:try_start_52 .. :try_end_5c} :catchall_5e

    int-to-double v13, v0

    goto :goto_5f

    .line 202
    :catchall_5e
    move-exception v0

    :cond_5f
    :goto_5f
    nop

    .line 204
    cmpl-double v0, v9, v11

    if-gtz v0, :cond_78

    invoke-static {v11, v12}, Ljava/lang/Double;->isNaN(D)Z

    invoke-static {v5, v6}, Ljava/lang/Double;->isNaN(D)Z

    div-double v15, v11, v5

    const-wide v17, 0x407f400000000000L

    cmpg-double v0, v15, v17

    if-gez v0, :cond_76

    goto :goto_78

    :cond_76
    const/4 v0, 0x0

    goto :goto_79

    :cond_78
    :goto_78
    const/4 v0, 0x1

    .line 205
    :goto_79
    const/4 v15, 0x3

    if-ne v7, v4, :cond_84

    const-wide v16, 0x3ff0e147ae147ae1L

    move-wide/from16 v7, v16

    goto :goto_97

    :cond_84
    const/4 v8, 0x2

    if-ne v7, v8, :cond_8d

    const-wide v7, 0x3ff1d70a3d70a3d7L

    goto :goto_97

    :cond_8d
    if-ne v7, v15, :cond_95

    const-wide v7, 0x3ff2b851eb851eb8L

    goto :goto_97

    :cond_95
    const-wide/high16 v7, 0x3ff0000000000000L

    .line 208
    :goto_97
    if-eqz v0, :cond_b8

    .line 209
    invoke-static {v11, v12}, Ljava/lang/Double;->isNaN(D)Z

    invoke-static {v5, v6}, Ljava/lang/Double;->isNaN(D)Z

    div-double/2addr v11, v5

    const-wide v7, 0x3fb82d82194a53e1L

    mul-double v11, v11, v7

    const-wide/high16 v7, 0x4046000000000000L

    invoke-static {v7, v8, v11, v12}, Ljava/lang/Math;->min(DD)D

    move-result-wide v7

    const-wide/high16 v9, 0x4041000000000000L

    invoke-static {v9, v10, v7, v8}, Ljava/lang/Math;->max(DD)D

    move-result-wide v7

    .line 210
    const-wide/high16 v9, 0x4020000000000000L

    move-wide/from16 v19, v5

    goto :goto_110

    .line 212
    :cond_b8
    const-wide/high16 v17, 0x4008000000000000L

    invoke-static {v9, v10}, Ljava/lang/Double;->isNaN(D)Z

    mul-double v9, v9, v17

    const-wide v17, 0x4094240000000000L

    div-double v9, v9, v17

    const-wide v17, 0x3ff8cccccccccccdL

    invoke-static {v5, v6}, Ljava/lang/Double;->isNaN(D)Z

    move-wide/from16 v19, v5

    mul-double v4, v19, v17

    invoke-static {v9, v10, v4, v5}, Ljava/lang/Math;->min(DD)D

    move-result-wide v9

    const-wide v17, 0x3ff68f5c28f5c28fL

    invoke-static {v11, v12}, Ljava/lang/Double;->isNaN(D)Z

    mul-double v11, v11, v17

    const-wide v17, 0x408fa00000000000L

    div-double v11, v11, v17

    invoke-static {v4, v5, v11, v12}, Ljava/lang/Math;->min(DD)D

    move-result-wide v4

    invoke-static {v9, v10, v4, v5}, Ljava/lang/Math;->min(DD)D

    move-result-wide v4

    .line 213
    const-wide v9, 0x404b55566cf41f21L

    mul-double v9, v9, v7

    .line 214
    const-wide v11, 0x40525554c985f06fL

    mul-double v7, v7, v11

    const-wide v11, 0x3f50624dd2f1a9fcL

    invoke-static {v4, v5, v11, v12}, Ljava/lang/Math;->max(DD)D

    move-result-wide v4

    div-double/2addr v13, v4

    sub-double/2addr v7, v13

    const-wide/high16 v4, 0x4044000000000000L

    invoke-static {v7, v8, v4, v5}, Ljava/lang/Math;->max(DD)D

    move-result-wide v4

    move-wide v7, v9

    move-wide v9, v4

    .line 216
    :goto_110
    invoke-static/range {v19 .. v20}, Ljava/lang/Double;->isNaN(D)Z

    mul-double v7, v7, v19

    double-to-float v0, v7

    iput v0, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->stepPx:F

    .line 217
    invoke-static/range {v19 .. v20}, Ljava/lang/Double;->isNaN(D)Z

    mul-double v9, v9, v19

    double-to-float v0, v9

    .line 218
    int-to-float v2, v2

    const/high16 v4, 0x41200000

    div-float/2addr v2, v4

    iput v2, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->spacing:F

    .line 220
    const/4 v2, 0x0

    :goto_125
    if-ge v2, v15, :cond_170

    .line 221
    int-to-float v4, v3

    sub-float/2addr v4, v0

    const/high16 v5, 0x40600000

    int-to-float v6, v2

    sub-float/2addr v5, v6

    iget v6, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->stepPx:F

    mul-float v5, v5, v6

    sub-float/2addr v4, v5

    .line 222
    if-nez v2, :cond_137

    const-string v5, "qwertyuiop"

    goto :goto_13f

    :cond_137
    const/4 v5, 0x1

    if-ne v2, v5, :cond_13d

    const-string v5, "asdfghjkl"

    goto :goto_13f

    :cond_13d
    const-string v5, "zxcvbnm"

    .line 223
    :goto_13f
    if-nez v2, :cond_147

    const/high16 v6, 0x3f000000

    const/4 v6, 0x1

    const/high16 v7, 0x3f000000

    goto :goto_14f

    :cond_147
    const/4 v6, 0x1

    if-ne v2, v6, :cond_14d

    const/high16 v7, 0x3f800000

    goto :goto_14f

    :cond_14d
    const/high16 v7, 0x40000000

    .line 224
    :goto_14f
    const/4 v8, 0x0

    :goto_150
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    move-result v9

    if-ge v8, v9, :cond_16d

    .line 225
    invoke-virtual {v5, v8}, Ljava/lang/String;->charAt(I)C

    move-result v9

    .line 226
    add-int/lit8 v9, v9, -0x61

    .line 227
    iget-object v10, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersX:[F

    int-to-float v11, v8

    add-float/2addr v11, v7

    iget v12, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->spacing:F

    mul-float v11, v11, v12

    aput v11, v10, v9

    .line 228
    iget-object v10, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersY:[F

    aput v4, v10, v9

    .line 224
    add-int/lit8 v8, v8, 0x1

    goto :goto_150

    .line 220
    :cond_16d
    add-int/lit8 v2, v2, 0x1

    goto :goto_125

    .line 231
    :cond_170
    return-void

    .line 185
    :cond_171
    :goto_171
    return-void
.end method

.method private resetSwipeState()V
    .registers 3

    .line 457
    const/4 v0, 0x0

    iput-boolean v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->tracking:Z

    .line 458
    iput-boolean v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->swiping:Z

    .line 459
    iput v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathCount:I

    .line 460
    iget-object v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->rawLetters:Ljava/lang/StringBuilder;

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->setLength(I)V

    .line 461
    const/4 v0, -0x1

    iput v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->lastLetter:I

    .line 462
    invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;

    move-result-object v0

    iput-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->preview:Ljava/util/List;

    .line 463
    iget v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->decodeGeneration:I

    const/4 v1, 0x1

    add-int/2addr v0, v1

    iput v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->decodeGeneration:I

    .line 464
    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pendingDecode:Ljava/util/concurrent/Future;

    if-eqz v0, :cond_27

    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pendingDecode:Ljava/util/concurrent/Future;

    invoke-interface {v0, v1}, Ljava/util/concurrent/Future;->cancel(Z)Z

    const/4 v0, 0x0

    iput-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pendingDecode:Ljava/util/concurrent/Future;

    .line 465
    :cond_27
    invoke-virtual {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->invalidate()V

    .line 466
    return-void
.end method

.method private schedulePreview()V
    .registers 12

    .line 373
    iget v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathCount:I

    const/4 v1, 0x3

    if-ge v0, v1, :cond_6

    return-void

    .line 374
    :cond_6
    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathX:[F

    invoke-virtual {v0}, [F->clone()Ljava/lang/Object;

    move-result-object v0

    move-object v3, v0

    check-cast v3, [F

    .line 375
    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathY:[F

    invoke-virtual {v0}, [F->clone()Ljava/lang/Object;

    move-result-object v0

    move-object v4, v0

    check-cast v4, [F

    .line 376
    iget v5, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathCount:I

    .line 377
    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersX:[F

    invoke-virtual {v0}, [F->clone()Ljava/lang/Object;

    move-result-object v0

    move-object v6, v0

    check-cast v6, [F

    .line 378
    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersY:[F

    invoke-virtual {v0}, [F->clone()Ljava/lang/Object;

    move-result-object v0

    move-object v7, v0

    check-cast v7, [F

    .line 379
    iget v8, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->spacing:F

    .line 380
    iget-boolean v9, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->chineseMode:Z

    .line 381
    iget v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->decodeGeneration:I

    const/4 v1, 0x1

    add-int/lit8 v10, v0, 0x1

    iput v10, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->decodeGeneration:I

    .line 382
    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pendingDecode:Ljava/util/concurrent/Future;

    if-eqz v0, :cond_40

    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pendingDecode:Ljava/util/concurrent/Future;

    invoke-interface {v0, v1}, Ljava/util/concurrent/Future;->cancel(Z)Z

    .line 384
    :cond_40
    :try_start_40
    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->executor:Ljava/util/concurrent/ExecutorService;

    new-instance v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;
    :try_end_44
    .catchall {:try_start_40 .. :try_end_44} :catchall_51

    move-object v2, p0

    :try_start_45
    invoke-direct/range {v1 .. v10}, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;-><init>(Lby/sss/shouhunxiaogui/SwipeFrameLayout;[F[FI[F[FFZI)V

    invoke-interface {v0, v1}, Ljava/util/concurrent/ExecutorService;->submit(Ljava/lang/Runnable;)Ljava/util/concurrent/Future;

    move-result-object v0

    iput-object v0, v2, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pendingDecode:Ljava/util/concurrent/Future;
    :try_end_4e
    .catchall {:try_start_45 .. :try_end_4e} :catchall_4f

    goto :goto_53

    .line 393
    :catchall_4f
    move-exception v0

    goto :goto_53

    :catchall_51
    move-exception v0

    move-object v2, p0

    :goto_53
    nop

    .line 394
    return-void
.end method

.method private swipeEnabled()Z
    .registers 5

    .line 86
    const/4 v0, 0x1

    :try_start_1
    invoke-virtual {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getContext()Landroid/content/Context;

    move-result-object v1

    const-string v2, "ios_keyboard_settings"

    const/4 v3, 0x0

    invoke-virtual {v1, v2, v3}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object v1

    const-string v2, "swipe_enabled"

    .line 87
    invoke-interface {v1, v2, v0}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v0
    :try_end_12
    .catchall {:try_start_1 .. :try_end_12} :catchall_13

    .line 86
    return v0

    .line 88
    :catchall_13
    move-exception v1

    .line 89
    return v0
.end method



.method protected dispatchDraw(Landroid/graphics/Canvas;)V
    .registers 18

    .line 407
    move-object/from16 v1, p0

    invoke-super/range {p0 .. p1}, Landroid/widget/FrameLayout;->dispatchDraw(Landroid/graphics/Canvas;)V

    .line 409
    :try_start_5
    iget-boolean v0, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->swiping:Z

    if-nez v0, :cond_a

    return-void

    .line 410
    :cond_a
    iget-object v0, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->preview:Ljava/util/List;

    .line 411
    if-eqz v0, :cond_107

    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_16

    goto/16 :goto_107

    .line 412
    :cond_16
    invoke-direct {v1}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->isDark()Z

    move-result v2

    .line 413
    const/high16 v3, 0x42280000

    invoke-direct {v1, v3}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->dp(F)F

    move-result v8

    .line 414
    iget-object v3, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->barBg:Landroid/graphics/Paint;

    if-eqz v2, :cond_2a

    const-wide v4, 0xe629292bL

    goto :goto_2f

    :cond_2a
    const-wide v4, 0xf2d3d4dcL

    :goto_2f
    invoke-virtual {v3, v4, v5}, Landroid/graphics/Paint;->setColor(J)V

    .line 415
    invoke-virtual {v1}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getWidth()I

    move-result v3

    int-to-float v7, v3

    iget-object v9, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->barBg:Landroid/graphics/Paint;

    const/4 v5, 0x0

    const/4 v6, 0x0

    move-object/from16 v4, p1

    invoke-virtual/range {v4 .. v9}, Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V

    .line 416
    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v3

    const/4 v4, 0x3

    invoke-static {v4, v3}, Ljava/lang/Math;->min(II)I

    move-result v3

    .line 417
    invoke-virtual {v1}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getWidth()I

    move-result v4

    int-to-float v4, v4

    int-to-float v5, v3

    div-float/2addr v4, v5

    .line 418
    iget-object v5, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->barText:Landroid/graphics/Paint;

    if-eqz v2, :cond_56

    const/4 v6, -0x1

    goto :goto_58

    :cond_56
    const/high16 v6, -0x1000000

    :goto_58
    invoke-virtual {v5, v6}, Landroid/graphics/Paint;->setColor(I)V

    .line 419
    iget-object v5, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->barText:Landroid/graphics/Paint;

    const/4 v6, 0x0

    invoke-virtual {v5, v6}, Landroid/graphics/Paint;->setFakeBoldText(Z)V

    .line 420
    iget-object v5, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->barText:Landroid/graphics/Paint;

    invoke-virtual {v5}, Landroid/graphics/Paint;->getFontMetrics()Landroid/graphics/Paint$FontMetrics;

    .line 421
    const/4 v5, 0x0

    :goto_67
    const/high16 v7, 0x41200000

    const/4 v9, 0x1

    if-ge v5, v3, :cond_ce

    .line 422
    invoke-interface {v0, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Ljava/lang/String;

    .line 423
    const/high16 v11, 0x41800000

    invoke-direct {v1, v11}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->dp(F)F

    move-result v12

    .line 424
    iget-object v13, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->barText:Landroid/graphics/Paint;

    invoke-virtual {v13, v12}, Landroid/graphics/Paint;->setTextSize(F)V

    .line 425
    invoke-direct {v1, v11}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->dp(F)F

    move-result v11

    sub-float v11, v4, v11

    .line 426
    iget-object v13, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->barText:Landroid/graphics/Paint;

    invoke-virtual {v13, v10}, Landroid/graphics/Paint;->measureText(Ljava/lang/String;)F

    move-result v13

    .line 427
    cmpl-float v14, v13, v11

    if-lez v14, :cond_a2

    const/4 v14, 0x0

    cmpl-float v14, v11, v14

    if-lez v14, :cond_a2

    .line 428
    iget-object v14, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->barText:Landroid/graphics/Paint;

    invoke-direct {v1, v7}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->dp(F)F

    move-result v7

    mul-float v12, v12, v11

    div-float/2addr v12, v13

    invoke-static {v7, v12}, Ljava/lang/Math;->max(FF)F

    move-result v7

    invoke-virtual {v14, v7}, Landroid/graphics/Paint;->setTextSize(F)V

    .line 430
    :cond_a2
    iget-object v7, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->barText:Landroid/graphics/Paint;

    if-nez v5, :cond_a7

    goto :goto_a8

    :cond_a7
    const/4 v9, 0x0

    :goto_a8
    invoke-virtual {v7, v9}, Landroid/graphics/Paint;->setFakeBoldText(Z)V

    .line 431
    iget-object v7, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->barText:Landroid/graphics/Paint;

    invoke-virtual {v7}, Landroid/graphics/Paint;->getFontMetrics()Landroid/graphics/Paint$FontMetrics;

    move-result-object v7

    .line 432
    iget v9, v7, Landroid/graphics/Paint$FontMetrics;->descent:F

    iget v11, v7, Landroid/graphics/Paint$FontMetrics;->ascent:F

    sub-float/2addr v9, v11

    sub-float v9, v8, v9

    const/high16 v11, 0x40000000

    div-float/2addr v9, v11

    iget v7, v7, Landroid/graphics/Paint$FontMetrics;->ascent:F

    sub-float/2addr v9, v7

    .line 433
    int-to-float v7, v5

    const/high16 v11, 0x3f000000

    add-float/2addr v7, v11

    mul-float v7, v7, v4

    iget-object v11, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->barText:Landroid/graphics/Paint;

    move-object/from16 v12, p1

    invoke-virtual {v12, v10, v7, v9, v11}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V

    .line 421
    add-int/lit8 v5, v5, 0x1

    goto :goto_67

    .line 435
    :cond_ce
    move-object/from16 v12, p1

    if-le v3, v9, :cond_109

    .line 436
    iget-object v0, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->divider:Landroid/graphics/Paint;

    if-eqz v2, :cond_da

    const v2, 0x33ffffff

    goto :goto_dc

    :cond_da
    const/high16 v2, 0x33000000

    :goto_dc
    invoke-virtual {v0, v2}, Landroid/graphics/Paint;->setColor(I)V

    .line 437
    iget-object v0, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->divider:Landroid/graphics/Paint;

    const/high16 v2, 0x3f800000

    invoke-direct {v1, v2}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->dp(F)F

    move-result v2

    invoke-virtual {v0, v2}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 438
    nop

    :goto_eb
    if-ge v9, v3, :cond_109

    .line 439
    int-to-float v0, v9

    mul-float v11, v4, v0

    .line 440
    invoke-direct {v1, v7}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->dp(F)F

    move-result v12

    invoke-direct {v1, v7}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->dp(F)F

    move-result v0

    sub-float v14, v8, v0

    iget-object v15, v1, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->divider:Landroid/graphics/Paint;

    move v13, v11

    move-object/from16 v10, p1

    invoke-virtual/range {v10 .. v15}, Landroid/graphics/Canvas;->drawLine(FFFFLandroid/graphics/Paint;)V
    :try_end_102
    .catchall {:try_start_5 .. :try_end_102} :catchall_108

    .line 438
    add-int/lit8 v9, v9, 0x1

    move-object/from16 v12, p1

    goto :goto_eb

    .line 411
    :cond_107
    :goto_107
    return-void

    .line 443
    :catchall_108
    move-exception v0

    :cond_109
    nop

    .line 444
    return-void
.end method

.method public dispatchTouchEvent(Landroid/view/MotionEvent;)Z
    .registers 16

    .line 471
    :try_start_0
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    move-result v0

    .line 472
    const/4 v1, 0x0

    if-nez v0, :cond_49

    .line 473
    invoke-direct {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->swipeEnabled()Z

    move-result v0

    if-nez v0, :cond_15

    .line 474
    invoke-direct {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->resetSwipeState()V

    .line 475
    invoke-super {p0, p1}, Landroid/widget/FrameLayout;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z

    move-result p1

    return p1

    .line 477
    :cond_15
    invoke-direct {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->resetSwipeState()V

    .line 478
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    move-result v0

    iput v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->downX:F

    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    move-result v0

    iput v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->downY:F

    .line 479
    invoke-direct {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->canSwipe()Z

    move-result v0

    iput-boolean v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->tracking:Z

    .line 480
    iput-boolean v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersValid:Z

    .line 481
    iget-boolean v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->tracking:Z

    if-eqz v0, :cond_44

    .line 482
    iget v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->downX:F

    iget v2, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->downY:F

    invoke-direct {p0, v0, v2}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->addLetter(FF)Z

    move-result v0

    if-nez v0, :cond_3d

    .line 483
    iput-boolean v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->tracking:Z

    goto :goto_44

    .line 485
    :cond_3d
    iget v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->downX:F

    iget v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->downY:F

    invoke-direct {p0, v0, v1}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->addPoint(FF)V

    .line 488
    :cond_44
    :goto_44
    invoke-super {p0, p1}, Landroid/widget/FrameLayout;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z

    move-result p1

    return p1

    .line 490
    :cond_49
    const/4 v2, 0x2

    const/4 v3, 0x3

    const/4 v4, 0x1

    if-ne v0, v2, :cond_d6

    .line 491
    iget-boolean v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->swiping:Z

    if-eqz v0, :cond_74

    .line 492
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    move-result v0

    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    move-result v1

    invoke-direct {p0, v0, v1}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->addPoint(FF)V

    .line 493
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    move-result v0

    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    move-result v1

    invoke-direct {p0, v0, v1}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->addLetter(FF)Z

    .line 494
    iget v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathCount:I

    and-int/2addr v0, v3

    if-nez v0, :cond_70

    invoke-direct {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->schedulePreview()V

    .line 495
    :cond_70
    invoke-virtual {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->invalidate()V

    .line 496
    return v4

    .line 498
    :cond_74
    invoke-super {p0, p1}, Landroid/widget/FrameLayout;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z

    move-result v0

    .line 499
    iget-boolean v2, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->tracking:Z

    if-eqz v2, :cond_d5

    .line 500
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    move-result v2

    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    move-result v5

    invoke-direct {p0, v2, v5}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->addPoint(FF)V

    .line 501
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    move-result v2

    iget v5, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->downX:F

    sub-float/2addr v2, v5

    .line 502
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    move-result v5

    iget v6, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->downY:F

    sub-float/2addr v5, v6

    .line 503
    invoke-virtual {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->getContext()Landroid/content/Context;

    move-result-object v6

    invoke-virtual {v6}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v6

    invoke-virtual {v6}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v6

    iget v6, v6, Landroid/util/DisplayMetrics;->density:F

    const/high16 v7, 0x41400000

    mul-float v6, v6, v7

    .line 504
    mul-float v2, v2, v2

    mul-float v5, v5, v5

    add-float/2addr v2, v5

    mul-float v6, v6, v6

    cmpl-float v2, v2, v6

    if-lez v2, :cond_d5

    .line 505
    iput-boolean v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->tracking:Z

    .line 506
    iput-boolean v4, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->swiping:Z

    .line 507
    invoke-static {p1}, Landroid/view/MotionEvent;->obtain(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    move-result-object v0

    .line 508
    invoke-virtual {v0, v3}, Landroid/view/MotionEvent;->setAction(I)V

    .line 509
    invoke-super {p0, v0}, Landroid/widget/FrameLayout;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z

    .line 510
    invoke-virtual {v0}, Landroid/view/MotionEvent;->recycle()V

    .line 511
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    move-result v0

    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    move-result v1

    invoke-direct {p0, v0, v1}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->addLetter(FF)Z

    .line 512
    invoke-direct {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->schedulePreview()V

    .line 513
    invoke-virtual {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->invalidate()V

    .line 514
    return v4

    .line 517
    :cond_d5
    return v0

    .line 519
    :cond_d6
    if-ne v0, v4, :cond_145

    .line 520
    iget-boolean v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->swiping:Z

    if-eqz v0, :cond_13d

    .line 521
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    move-result v0

    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    move-result v2

    invoke-direct {p0, v0, v2}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->addPoint(FF)V

    .line 522
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    move-result v0

    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    move-result v2

    invoke-direct {p0, v0, v2}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->addLetter(FF)Z

    .line 523
    iget-boolean v13, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->chineseMode:Z

    .line 524
    iget-object v6, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathX:[F

    iget-object v7, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathY:[F

    iget v8, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->pathCount:I

    iget-object v9, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersX:[F

    iget-object v10, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersY:[F

    iget v11, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->spacing:F
    :try_end_100
    .catchall {:try_start_0 .. :try_end_100} :catchall_152

    const/4 v12, 0x3

    move-object v5, p0

    :try_start_102
    invoke-direct/range {v5 .. v13}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->decodeTop([F[FI[F[FFIZ)Ljava/util/List;

    move-result-object v0

    iput-object v0, v5, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->preview:Ljava/util/List;

    .line 525
    iget-object v0, v5, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->preview:Ljava/util/List;

    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    move-result v0

    const/4 v2, 0x0

    if-eqz v0, :cond_113

    move-object v0, v2

    goto :goto_11b

    :cond_113
    iget-object v0, v5, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->preview:Ljava/util/List;

    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    .line 526
    :goto_11b
    if-eqz v0, :cond_123

    invoke-virtual {v0}, Ljava/lang/String;->length()I

    move-result v1

    if-nez v1, :cond_136

    :cond_123
    if-nez v13, :cond_136

    .line 527
    iget-object v0, v5, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->rawLetters:Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    .line 528
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    move-result v1

    if-lez v1, :cond_135

    invoke-static {v0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->collapse(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    :cond_135
    move-object v0, v2

    .line 530
    :cond_136
    invoke-direct {p0, v0, v13}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->commitWord(Ljava/lang/String;Z)V

    .line 531
    invoke-direct {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->resetSwipeState()V

    .line 532
    return v4

    .line 534
    :cond_13d
    move-object v5, p0

    iput-boolean v1, v5, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->tracking:Z

    .line 535
    invoke-super {p0, p1}, Landroid/widget/FrameLayout;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z

    move-result p1

    return p1

    .line 537
    :cond_145
    move-object v5, p0

    if-ne v0, v3, :cond_154

    .line 538
    invoke-direct {p0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->resetSwipeState()V

    .line 539
    invoke-super {p0, p1}, Landroid/widget/FrameLayout;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z

    move-result p1
    :try_end_14f
    .catchall {:try_start_102 .. :try_end_14f} :catchall_150

    return p1

    .line 541
    :catchall_150
    move-exception v0

    goto :goto_154

    :catchall_152
    move-exception v0

    move-object v5, p0

    :cond_154
    :goto_154
    nop

    .line 542
    invoke-super {p0, p1}, Landroid/widget/FrameLayout;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z

    move-result p1

    return p1
.end method

.method public useCenters(Z)V
    .registers 2
    iput-boolean p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->liveCenters:Z
    return-void
.end method

.method public keyCenter(IFF)V
    .registers 5
    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersX:[F
    aput p2, v0, p1
    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->centersY:[F
    aput p3, v0, p1
    return-void
.end method
