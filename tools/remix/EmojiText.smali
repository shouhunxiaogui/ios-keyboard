.class public final Lby/sss/shouhunxiaogui/EmojiText;
.super Ljava/lang/Object;
.source "EmojiText.java"



.field private static final MAP:Ljava/util/Map;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field



.method static constructor <clinit>()V
    .registers 19

    .line 9
    new-instance v0, Ljava/util/HashMap;

    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    sput-object v0, Lby/sss/shouhunxiaogui/EmojiText;->MAP:Ljava/util/Map;

    .line 12
    const-string v0, "mua"

    const-string v1, "\ud83d\ude18"

    invoke-static {v0, v1}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 13
    const-string v0, "muah"

    invoke-static {v0, v1}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 14
    const-string v0, "kiss"

    invoke-static {v0, v1}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 15
    const-string v0, "love"

    const-string v2, "\u2764\ufe0f"

    invoke-static {v0, v2}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 16
    const-string v0, "heart"

    invoke-static {v0, v2}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 17
    const-string v0, "happy"

    const-string v3, "\ud83d\ude0a"

    invoke-static {v0, v3}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 18
    const-string v0, "smile"

    invoke-static {v0, v3}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 19
    const-string v0, "sad"

    const-string v4, "\ud83d\ude22"

    invoke-static {v0, v4}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 20
    const-string v0, "cry"

    const-string v5, "\ud83d\ude2d"

    invoke-static {v0, v5}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 21
    const-string v0, "laugh"

    const-string v6, "\ud83d\ude02"

    invoke-static {v0, v6}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 22
    const-string v0, "lol"

    invoke-static {v0, v6}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 23
    const-string v0, "ok"

    const-string v6, "\ud83d\udc4d"

    invoke-static {v0, v6}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 24
    const-string v0, "thanks"

    const-string v7, "\ud83d\ude4f"

    invoke-static {v0, v7}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 25
    const-string v0, "thank"

    invoke-static {v0, v7}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 26
    const-string v0, "sorry"

    const-string v8, "\ud83d\ude14"

    invoke-static {v0, v8}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 27
    const-string v0, "good"

    invoke-static {v0, v6}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 28
    const-string v0, "bad"

    const-string v8, "\ud83d\udc4e"

    invoke-static {v0, v8}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 29
    const-string v0, "cool"

    const-string v9, "\ud83d\ude0e"

    invoke-static {v0, v9}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 30
    const-string v0, "wow"

    const-string v9, "\ud83d\ude2e"

    invoke-static {v0, v9}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 31
    const-string v0, "angry"

    const-string v9, "\ud83d\ude21"

    invoke-static {v0, v9}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 32
    const-string v0, "fire"

    const-string v10, "\ud83d\udd25"

    invoke-static {v0, v10}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 33
    const-string v11, "hot"

    invoke-static {v11, v10}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 34
    const-string v11, "cold"

    const-string v12, "\ud83e\udd76"

    invoke-static {v11, v12}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 35
    const-string v11, "food"

    const-string v12, "\ud83c\udf54"

    invoke-static {v11, v12}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 36
    const-string v11, "coffee"

    const-string v12, "\u2615"

    invoke-static {v11, v12}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 37
    const-string v11, "beer"

    const-string v13, "\ud83c\udf7a"

    invoke-static {v11, v13}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 38
    const-string v11, "sleep"

    const-string v14, "\ud83d\ude34"

    invoke-static {v11, v14}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 39
    const-string v11, "night"

    const-string v15, "\ud83c\udf19"

    invoke-static {v11, v15}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 40
    const-string v11, "hello"

    move-object/from16 v16, v8

    const-string v8, "\ud83d\udc4b"

    invoke-static {v11, v8}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 41
    const-string v11, "hi"

    invoke-static {v11, v8}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 42
    const-string v11, "bye"

    invoke-static {v11, v8}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 43
    const-string v8, "yes"

    const-string v11, "\u2705"

    invoke-static {v8, v11}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 44
    const-string v8, "no"

    move-object/from16 v17, v6

    const-string v6, "\u274c"

    invoke-static {v8, v6}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 45
    invoke-static {v0, v10}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 46
    const-string v0, "rose"

    const-string v8, "\ud83c\udf39"

    invoke-static {v0, v8}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 47
    const-string v0, "cake"

    const-string v10, "\ud83c\udf82"

    invoke-static {v0, v10}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 48
    const-string v0, "party"

    move-object/from16 v18, v10

    const-string v10, "\ud83c\udf89"

    invoke-static {v0, v10}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 49
    const-string v0, "gift"

    const-string v10, "\ud83c\udf81"

    invoke-static {v0, v10}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 50
    const-string v0, "star"

    const-string v10, "\u2b50"

    invoke-static {v0, v10}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 51
    const-string v0, "sun"

    const-string v10, "\u2600\ufe0f"

    invoke-static {v0, v10}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 52
    const-string v0, "moon"

    invoke-static {v0, v15}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 53
    const-string v0, "rain"

    const-string v10, "\ud83c\udf27\ufe0f"

    invoke-static {v0, v10}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 54
    const-string v0, "snow"

    const-string v10, "\u2744\ufe0f"

    invoke-static {v0, v10}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 55
    const-string v0, "music"

    const-string v10, "\ud83c\udfb5"

    invoke-static {v0, v10}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 56
    const-string v0, "phone"

    const-string v10, "\ud83d\udcf1"

    invoke-static {v0, v10}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 57
    const-string v0, "money"

    const-string v10, "\ud83d\udcb0"

    invoke-static {v0, v10}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 58
    const-string v0, "check"

    invoke-static {v0, v11}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 59
    const-string v0, "cross"

    invoke-static {v0, v6}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 60
    const-string v0, "eyes"

    const-string v6, "\ud83d\udc40"

    invoke-static {v0, v6}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 61
    const-string v0, "think"

    const-string v6, "\ud83e\udd14"

    invoke-static {v0, v6}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 62
    const-string v0, "shy"

    invoke-static {v0, v3}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 63
    const-string v0, "blush"

    invoke-static {v0, v3}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 64
    const-string v0, "\u5f00\u5fc3"

    invoke-static {v0, v3}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 65
    const-string v0, "\u5feb\u4e50"

    const-string v3, "\ud83d\ude04"

    invoke-static {v0, v3}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 66
    const-string v0, "\u7b11"

    invoke-static {v0, v3}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 67
    const-string v0, "\u54ed"

    invoke-static {v0, v5}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 68
    const-string v0, "\u96be\u8fc7"

    invoke-static {v0, v4}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 69
    const-string v0, "\u559c\u6b22"

    const-string v3, "\ud83d\ude0d"

    invoke-static {v0, v3}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 70
    const-string v0, "\u7231"

    invoke-static {v0, v2}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 71
    const-string v0, "\u7231\u5fc3"

    invoke-static {v0, v2}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 72
    const-string v0, "\u4eb2\u4eb2"

    invoke-static {v0, v1}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 73
    const-string v0, "\u62b1\u62b1"

    const-string v1, "\ud83e\udd17"

    invoke-static {v0, v1}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 74
    const-string v0, "\u665a\u5b89"

    invoke-static {v0, v15}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 75
    const-string v0, "\u65e9\u5b89"

    const-string v1, "\ud83c\udf05"

    invoke-static {v0, v1}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 76
    const-string v0, "\u8c22\u8c22"

    invoke-static {v0, v7}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 77
    const-string v0, "\u597d\u7684"

    const-string v1, "\ud83d\udc4c"

    invoke-static {v0, v1}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 78
    const-string v0, "\u53ef\u4ee5"

    const-string v1, "\ud83d\udc4c"

    invoke-static {v0, v1}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 79
    const-string v0, "\u751f\u6c14"

    invoke-static {v0, v9}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 80
    const-string v0, "\u9707\u60ca"

    const-string v1, "\ud83d\ude31"

    invoke-static {v0, v1}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 81
    const-string v0, "\u56f0"

    invoke-static {v0, v14}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 82
    const-string v0, "\u52a0\u6cb9"

    const-string v1, "\ud83d\udcaa"

    invoke-static {v0, v1}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 83
    const-string v0, "\u5496\u5561"

    invoke-static {v0, v12}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 84
    const-string v0, "\u5564\u9152"

    invoke-static {v0, v13}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 85
    const-string v0, "\u73ab\u7470"

    invoke-static {v0, v8}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 86
    const-string v0, "\u751f\u65e5"

    move-object/from16 v1, v18

    invoke-static {v0, v1}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 87
    const-string v0, "\u8d5e"

    move-object/from16 v1, v17

    invoke-static {v0, v1}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 88
    const-string v0, "\u8e29"

    move-object/from16 v1, v16

    invoke-static {v0, v1}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 89
    const-string v0, "\u8c22\u8c22"

    invoke-static {v0, v7}, Lby/sss/shouhunxiaogui/EmojiText;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 90
    return-void
.end method

.method private constructor <init>()V
    .registers 1

    .line 92
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static map(Ljava/lang/String;)Ljava/lang/String;
    .registers 4

    .line 100
    const/4 v0, 0x0

    if-nez p0, :cond_4

    return-object v0

    .line 101
    :cond_4
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p0

    .line 102
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v1

    if-eqz v1, :cond_31

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v1

    const/16 v2, 0x10

    if-le v1, v2, :cond_17

    goto :goto_31

    .line 103
    :cond_17
    sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-virtual {p0, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v0

    .line 104
    sget-object v1, Lby/sss/shouhunxiaogui/EmojiText;->MAP:Ljava/util/Map;

    invoke-interface {v1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    .line 105
    if-nez v0, :cond_30

    sget-object v0, Lby/sss/shouhunxiaogui/EmojiText;->MAP:Ljava/util/Map;

    invoke-interface {v0, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    move-object v0, p0

    check-cast v0, Ljava/lang/String;

    .line 106
    :cond_30
    return-object v0

    .line 102
    :cond_31
    :goto_31
    return-object v0
.end method

.method private static put(Ljava/lang/String;Ljava/lang/String;)V
    .registers 3

    .line 95
    sget-object v0, Lby/sss/shouhunxiaogui/EmojiText;->MAP:Ljava/util/Map;

    invoke-interface {v0, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 96
    return-void
.end method
