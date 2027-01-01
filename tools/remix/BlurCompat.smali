.class public final Lby/sss/shouhunxiaogui/BlurCompat;
.super Ljava/lang/Object;
.source "BlurCompat.java"



.field public static final KEY_MASK_ALPHA:Ljava/lang/String; = "blur_mask_alpha"

.field public static final KEY_MASK_MODE:Ljava/lang/String; = "blur_mask"

.field public static final KEY_STRENGTH:Ljava/lang/String; = "blur_strength"

.field public static final PREFS:Ljava/lang/String; = "ios_keyboard_settings"

.field private static volatile sActive:Z

.field private static volatile sLastBg:I

.field private static volatile sLastRadius:I

.field private static volatile sLastSupported:Z

.field private static volatile sMaskAlpha:I

.field private static volatile sMaskMode:I

.field private static volatile sStrength:I

.field private static volatile sWindowManaged:Z



.method static constructor <clinit>()V
    .registers 2

    .line 20
    const/16 v0, 0x32

    sput v0, Lby/sss/shouhunxiaogui/BlurCompat;->sStrength:I

    .line 21
    const/16 v0, 0x46

    sput v0, Lby/sss/shouhunxiaogui/BlurCompat;->sMaskAlpha:I

    .line 22
    const/4 v0, 0x0

    sput v0, Lby/sss/shouhunxiaogui/BlurCompat;->sMaskMode:I

    .line 23
    sput-boolean v0, Lby/sss/shouhunxiaogui/BlurCompat;->sActive:Z

    .line 24
    sput-boolean v0, Lby/sss/shouhunxiaogui/BlurCompat;->sWindowManaged:Z

    .line 25
    const/high16 v1, -0x80000000

    sput v1, Lby/sss/shouhunxiaogui/BlurCompat;->sLastBg:I

    .line 26
    const/4 v1, -0x1

    sput v1, Lby/sss/shouhunxiaogui/BlurCompat;->sLastRadius:I

    .line 27
    sput-boolean v0, Lby/sss/shouhunxiaogui/BlurCompat;->sLastSupported:Z

    return-void
.end method

.method private constructor <init>()V
    .registers 1

    .line 29
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static apply(Landroid/inputmethodservice/InputMethodService;)V
    .registers 2

    .line 43
    const/4 v0, 0x1

    invoke-static {p0, v0}, Lby/sss/shouhunxiaogui/BlurCompat;->applyInternal(Landroid/inputmethodservice/InputMethodService;Z)V

    .line 44
    return-void
.end method

.method public static applyConfig(Landroid/inputmethodservice/InputMethodService;)V
    .registers 2

    .line 48
    const/4 v0, 0x0

    invoke-static {p0, v0}, Lby/sss/shouhunxiaogui/BlurCompat;->applyInternal(Landroid/inputmethodservice/InputMethodService;Z)V

    .line 49
    return-void
.end method

.method private static applyInternal(Landroid/inputmethodservice/InputMethodService;Z)V
    .registers 11

    .line 52
    if-nez p0, :cond_3

    return-void

    .line 54
    :cond_3
    const-string v0, "ios_keyboard_settings"

    const/4 v1, 0x0

    invoke-virtual {p0, v0, v1}, Landroid/inputmethodservice/InputMethodService;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object v0

    .line 55
    const-string v2, "blur_strength"

    const/16 v3, 0x32

    invoke-interface {v0, v2, v3}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v2

    const/16 v3, 0x64

    invoke-static {v2, v1, v3}, Lby/sss/shouhunxiaogui/BlurCompat;->clampInt(III)I

    move-result v2

    sput v2, Lby/sss/shouhunxiaogui/BlurCompat;->sStrength:I

    .line 56
    const-string v2, "blur_mask_alpha"

    const/16 v4, 0x46

    invoke-interface {v0, v2, v4}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v2

    invoke-static {v2, v1, v3}, Lby/sss/shouhunxiaogui/BlurCompat;->clampInt(III)I

    move-result v2

    sput v2, Lby/sss/shouhunxiaogui/BlurCompat;->sMaskAlpha:I

    .line 57
    const-string v2, "blur_mask"

    invoke-interface {v0, v2, v1}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    const/4 v2, 0x2

    invoke-static {v0, v1, v2}, Lby/sss/shouhunxiaogui/BlurCompat;->clampInt(III)I

    move-result v0

    sput v0, Lby/sss/shouhunxiaogui/BlurCompat;->sMaskMode:I

    .line 59
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v3, 0x1f

    if-ge v0, v3, :cond_40

    .line 60
    sput-boolean v1, Lby/sss/shouhunxiaogui/BlurCompat;->sActive:Z

    .line 61
    sput-boolean v1, Lby/sss/shouhunxiaogui/BlurCompat;->sWindowManaged:Z

    .line 62
    return-void

    .line 66
    :cond_40
    :try_start_40
    const-string v0, "window"

    invoke-virtual {p0, v0}, Landroid/inputmethodservice/InputMethodService;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/view/WindowManager;

    .line 67
    const/4 v3, 0x1

    if-eqz v0, :cond_67

    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 68
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v5

    const-string v6, "isCrossWindowBlurEnabled"

    new-array v7, v1, [Ljava/lang/Class;

    invoke-virtual {v5, v6, v7}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v5

    new-array v6, v1, [Ljava/lang/Object;

    invoke-virtual {v5, v0, v6}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    .line 67
    invoke-virtual {v4, v0}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_67

    const/4 v0, 0x1

    goto :goto_68

    :cond_67
    const/4 v0, 0x0

    .line 70
    :goto_68
    invoke-virtual {p0}, Landroid/inputmethodservice/InputMethodService;->getWindow()Landroid/app/Dialog;

    move-result-object v4

    if-nez v4, :cond_6f

    return-void

    .line 71
    :cond_6f
    invoke-virtual {p0}, Landroid/inputmethodservice/InputMethodService;->getWindow()Landroid/app/Dialog;

    move-result-object v4

    invoke-virtual {v4}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    move-result-object v4

    .line 72
    if-nez v4, :cond_7a

    return-void

    .line 74
    :cond_7a
    if-nez p1, :cond_80

    sget-boolean v5, Lby/sss/shouhunxiaogui/BlurCompat;->sWindowManaged:Z

    if-nez v5, :cond_a7

    .line 75
    :cond_80
    invoke-virtual {v4}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    move-result-object v5

    .line 76
    if-nez v5, :cond_87

    return-void

    .line 78
    :cond_87
    invoke-virtual {v4}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 81
    iget v6, v5, Landroid/view/WindowManager$LayoutParams;->flags:I

    and-int/lit8 v6, v6, -0x5

    iput v6, v5, Landroid/view/WindowManager$LayoutParams;->flags:I
    :try_end_90
    .catchall {:try_start_40 .. :try_end_90} :catchall_188

    .line 86
    :try_start_90
    invoke-virtual {v5, v1}, Landroid/view/WindowManager$LayoutParams;->setFitInsetsTypes(I)V
    :try_end_93
    .catchall {:try_start_90 .. :try_end_93} :catchall_94

    .line 87
    :goto_93
    goto :goto_96

    :catchall_94
    move-exception v6

    goto :goto_93

    .line 88
    :goto_96
    const/4 v6, 0x3

    :try_start_97
    iput v6, v5, Landroid/view/WindowManager$LayoutParams;->layoutInDisplayCutoutMode:I

    .line 90
    invoke-virtual {v4, v5}, Landroid/view/Window;->setAttributes(Landroid/view/WindowManager$LayoutParams;)V

    .line 92
    invoke-virtual {v4, v1}, Landroid/view/Window;->setDecorFitsSystemWindows(Z)V

    .line 93
    invoke-virtual {v4, v1}, Landroid/view/Window;->setNavigationBarColor(I)V

    .line 94
    invoke-virtual {v4, v1}, Landroid/view/Window;->setNavigationBarContrastEnforced(Z)V

    .line 95
    sput-boolean v3, Lby/sss/shouhunxiaogui/BlurCompat;->sWindowManaged:Z
    :try_end_a7
    .catchall {:try_start_97 .. :try_end_a7} :catchall_188

    .line 101
    :cond_a7
    :try_start_a7
    invoke-virtual {v4}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v5

    .line 102
    invoke-virtual {p0}, Landroid/inputmethodservice/InputMethodService;->getResources()Landroid/content/res/Resources;

    move-result-object v6

    invoke-virtual {v6}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v6

    .line 103
    nop

    .line 104
    iget v7, v6, Landroid/util/DisplayMetrics;->widthPixels:I

    iget v8, v6, Landroid/util/DisplayMetrics;->heightPixels:I

    if-le v7, v8, :cond_c7

    .line 105
    iget v6, v6, Landroid/util/DisplayMetrics;->widthPixels:I

    int-to-float v6, v6

    const v7, 0x3deb851f

    mul-float v6, v6, v7

    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    move-result v6

    goto :goto_c8

    .line 104
    :cond_c7
    const/4 v6, 0x0

    .line 107
    :goto_c8
    invoke-virtual {v5}, Landroid/view/View;->getPaddingLeft()I

    move-result v7

    if-ne v7, v6, :cond_d4

    invoke-virtual {v5}, Landroid/view/View;->getPaddingRight()I

    move-result v7

    if-eq v7, v6, :cond_e1

    .line 108
    :cond_d4
    invoke-virtual {v5}, Landroid/view/View;->getPaddingTop()I

    move-result v7

    invoke-virtual {v5}, Landroid/view/View;->getPaddingBottom()I

    move-result v8

    invoke-virtual {v5, v6, v7, v6, v8}, Landroid/view/View;->setPadding(IIII)V
    :try_end_df
    .catchall {:try_start_a7 .. :try_end_df} :catchall_e0

    goto :goto_e1

    .line 110
    :catchall_e0
    move-exception v5

    :cond_e1
    :goto_e1
    nop

    .line 112
    :try_start_e2
    invoke-virtual {p0}, Landroid/inputmethodservice/InputMethodService;->getResources()Landroid/content/res/Resources;

    move-result-object v5

    invoke-virtual {v5}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    move-result-object v5

    iget v5, v5, Landroid/content/res/Configuration;->uiMode:I

    and-int/lit8 v5, v5, 0x30

    const/16 v6, 0x20

    if-ne v5, v6, :cond_f4

    const/4 v5, 0x1

    goto :goto_f5

    :cond_f4
    const/4 v5, 0x0

    .line 114
    :goto_f5
    if-eqz v5, :cond_fb

    const v5, -0xd6d6d5

    goto :goto_fe

    :cond_fb
    const v5, -0x2c2b24

    .line 116
    :goto_fe
    if-eqz v0, :cond_106

    sget v6, Lby/sss/shouhunxiaogui/BlurCompat;->sStrength:I

    if-lez v6, :cond_106

    const/4 v6, 0x1

    goto :goto_107

    :cond_106
    const/4 v6, 0x0

    .line 117
    :goto_107
    nop

    .line 118
    nop

    .line 119
    if-eqz v6, :cond_149

    .line 120
    invoke-virtual {p0}, Landroid/inputmethodservice/InputMethodService;->getResources()Landroid/content/res/Resources;

    move-result-object p0

    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object p0

    iget p0, p0, Landroid/util/DisplayMetrics;->density:F

    .line 121
    sget v7, Lby/sss/shouhunxiaogui/BlurCompat;->sStrength:I

    int-to-float v7, v7

    const v8, 0x3f19999a

    mul-float v7, v7, v8

    mul-float p0, p0, v7

    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    move-result p0

    invoke-static {v3, p0}, Ljava/lang/Math;->max(II)I

    move-result p0

    .line 123
    sget v7, Lby/sss/shouhunxiaogui/BlurCompat;->sMaskMode:I

    const v8, 0xffffff

    if-ne v7, v3, :cond_12f

    .line 124
    goto :goto_136

    .line 125
    :cond_12f
    sget v7, Lby/sss/shouhunxiaogui/BlurCompat;->sMaskMode:I

    if-ne v7, v2, :cond_135

    .line 126
    const/4 v8, 0x0

    goto :goto_136

    .line 128
    :cond_135
    and-int/2addr v8, v5

    .line 130
    :goto_136
    sget v2, Lby/sss/shouhunxiaogui/BlurCompat;->sMaskAlpha:I

    int-to-float v2, v2

    const/high16 v5, 0x437f0000

    mul-float v2, v2, v5

    const/high16 v5, 0x42c80000

    div-float/2addr v2, v5

    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    move-result v2

    .line 131
    shl-int/lit8 v2, v2, 0x18

    or-int v5, v2, v8

    goto :goto_14a

    .line 119
    :cond_149
    const/4 p0, 0x0

    .line 134
    :goto_14a
    if-nez p1, :cond_154

    sget v2, Lby/sss/shouhunxiaogui/BlurCompat;->sLastBg:I

    if-ne v5, v2, :cond_154

    sget-boolean v2, Lby/sss/shouhunxiaogui/BlurCompat;->sLastSupported:Z

    if-eq v0, v2, :cond_15e

    .line 135
    :cond_154
    new-instance v2, Landroid/graphics/drawable/ColorDrawable;

    invoke-direct {v2, v5}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    invoke-virtual {v4, v2}, Landroid/view/Window;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 136
    sput v5, Lby/sss/shouhunxiaogui/BlurCompat;->sLastBg:I

    .line 138
    :cond_15e
    if-nez p1, :cond_168

    sget p1, Lby/sss/shouhunxiaogui/BlurCompat;->sLastRadius:I

    if-ne p0, p1, :cond_168

    sget-boolean p1, Lby/sss/shouhunxiaogui/BlurCompat;->sLastSupported:Z

    if-eq v0, p1, :cond_183

    .line 139
    :cond_168
    const-class p1, Landroid/view/Window;

    const-string v2, "setBackgroundBlurRadius"

    new-array v5, v3, [Ljava/lang/Class;

    sget-object v7, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    aput-object v7, v5, v1

    invoke-virtual {p1, v2, v5}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object p1

    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    new-array v3, v3, [Ljava/lang/Object;

    aput-object v2, v3, v1

    invoke-virtual {p1, v4, v3}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 140
    sput p0, Lby/sss/shouhunxiaogui/BlurCompat;->sLastRadius:I

    .line 142
    :cond_183
    sput-boolean v0, Lby/sss/shouhunxiaogui/BlurCompat;->sLastSupported:Z

    .line 144
    sput-boolean v6, Lby/sss/shouhunxiaogui/BlurCompat;->sActive:Z
    :try_end_187
    .catchall {:try_start_e2 .. :try_end_187} :catchall_188

    .line 151
    goto :goto_196

    .line 145
    :catchall_188
    move-exception p0

    .line 146
    sput-boolean v1, Lby/sss/shouhunxiaogui/BlurCompat;->sActive:Z

    .line 147
    sput-boolean v1, Lby/sss/shouhunxiaogui/BlurCompat;->sWindowManaged:Z

    .line 148
    const/high16 p0, -0x80000000

    sput p0, Lby/sss/shouhunxiaogui/BlurCompat;->sLastBg:I

    .line 149
    const/4 p0, -0x1

    sput p0, Lby/sss/shouhunxiaogui/BlurCompat;->sLastRadius:I

    .line 150
    sput-boolean v1, Lby/sss/shouhunxiaogui/BlurCompat;->sLastSupported:Z

    .line 152
    :goto_196
    return-void
.end method

.method public static clampInt(III)I
    .registers 3

    .line 32
    if-ge p0, p1, :cond_4

    move p0, p1

    goto :goto_7

    :cond_4
    if-le p0, p2, :cond_7

    move p0, p2

    :cond_7
    :goto_7
    return p0
.end method

.method public static getMaskAlpha()I
    .registers 1

    .line 38
    sget v0, Lby/sss/shouhunxiaogui/BlurCompat;->sMaskAlpha:I

    return v0
.end method

.method public static getMaskMode()I
    .registers 1

    .line 39
    sget v0, Lby/sss/shouhunxiaogui/BlurCompat;->sMaskMode:I

    return v0
.end method

.method public static getStrength()I
    .registers 1

    .line 37
    sget v0, Lby/sss/shouhunxiaogui/BlurCompat;->sStrength:I

    return v0
.end method

.method public static isBlurActive()Z
    .registers 1

    .line 35
    sget-boolean v0, Lby/sss/shouhunxiaogui/BlurCompat;->sActive:Z

    return v0
.end method

.method public static isLandscape()Z
    .registers 3

    .line 156
    const/4 v0, 0x0

    :try_start_1
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    move-result-object v1

    invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    move-result-object v1

    .line 157
    iget v2, v1, Landroid/content/res/Configuration;->screenWidthDp:I

    iget v1, v1, Landroid/content/res/Configuration;->screenHeightDp:I
    :try_end_d
    .catchall {:try_start_1 .. :try_end_d} :catchall_11

    if-le v2, v1, :cond_10

    const/4 v0, 0x1

    :cond_10
    return v0

    .line 158
    :catchall_11
    move-exception v1

    .line 159
    return v0
.end method

.method public static isWindowManaged()Z
    .registers 1

    .line 36
    sget-boolean v0, Lby/sss/shouhunxiaogui/BlurCompat;->sWindowManaged:Z

    return v0
.end method

.method public static keyLabelSize(I)I
    .registers 2

    .line 171
    invoke-static {}, Lby/sss/shouhunxiaogui/BlurCompat;->isLandscape()Z

    move-result v0

    if-nez v0, :cond_7

    return p0

    .line 172
    :cond_7
    const/16 v0, 0x18

    if-ne p0, v0, :cond_e

    const/16 p0, 0x14

    return p0

    .line 173
    :cond_e
    const/16 v0, 0x16

    if-ne p0, v0, :cond_15

    const/16 p0, 0x12

    return p0

    .line 174
    :cond_15
    const/16 v0, 0xf

    if-ne p0, v0, :cond_1c

    const/16 p0, 0xd

    return p0

    .line 175
    :cond_1c
    const/16 v0, 0x1a

    if-ne p0, v0, :cond_23

    const/16 p0, 0x15

    return p0

    .line 176
    :cond_23
    return p0
.end method

.method public static keyLabelSizeDouble(D)D
    .registers 5

    .line 180
    invoke-static {}, Lby/sss/shouhunxiaogui/BlurCompat;->isLandscape()Z

    move-result v0

    if-eqz v0, :cond_f

    const-wide/high16 v0, 0x402f000000000000L

    cmpl-double v2, p0, v0

    if-nez v2, :cond_f

    const-wide/high16 p0, 0x402b000000000000L

    return-wide p0

    .line 181
    :cond_f
    return-wide p0
.end method

.method public static maybeGlobe(Ljava/lang/String;)Ljava/lang/String;
    .registers 2

    .line 164
    const-string v0, "emoji"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_11

    invoke-static {}, Lby/sss/shouhunxiaogui/BlurCompat;->isLandscape()Z

    move-result v0

    if-eqz v0, :cond_11

    .line 165
    const-string p0, "globe"

    return-object p0

    .line 167
    :cond_11
    return-object p0
.end method
