.class public final Lby/sss/shouhunxiaogui/KeySound;
.super Ljava/lang/Object;
.source "KeySound.java"



.field public static final KEY_VOLUME:Ljava/lang/String; = "key_sound_volume"



.method private constructor <init>()V
    .registers 1

    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static scale(Landroid/content/Context;)F
    .registers 4

    .line 12
    :try_start_0
    const-string v0, "ios_keyboard_settings"

    const/4 v1, 0x0

    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v0, "key_sound_volume"

    .line 13
    const/16 v2, 0x64

    invoke-interface {p0, v0, v2}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result p0
    :try_end_f
    .catchall {:try_start_0 .. :try_end_f} :catchall_1c

    .line 14
    if-gez p0, :cond_12

    goto :goto_13

    :cond_12
    move v1, p0

    .line 15
    :goto_13
    if-le v1, v2, :cond_16

    goto :goto_17

    :cond_16
    move v2, v1

    .line 16
    :goto_17
    int-to-float p0, v2

    const/high16 v0, 0x42c80000

    div-float/2addr p0, v0

    return p0

    .line 17
    :catchall_1c
    move-exception p0

    .line 18
    const/high16 p0, 0x3f800000

    return p0
.end method
