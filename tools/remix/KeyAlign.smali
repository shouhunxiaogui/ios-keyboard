.class public final Lby/sss/shouhunxiaogui/KeyAlign;
.super Ljava/lang/Object;
.source "KeyAlign.java"



.method private constructor <init>()V
    .registers 1

    .line 4
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static label(Ljava/lang/String;)Ljava/lang/String;
    .registers 3

    .line 7
    if-eqz p0, :cond_39

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v0

    const/4 v1, 0x1

    if-ne v0, v1, :cond_39

    .line 8
    const/4 v0, 0x0

    invoke-virtual {p0, v0}, Ljava/lang/String;->charAt(I)C

    move-result v0

    .line 9
    const/16 v1, 0x3002

    if-eq v0, v1, :cond_25

    const v1, 0xff0c

    if-eq v0, v1, :cond_25

    const/16 v1, 0x3001

    if-eq v0, v1, :cond_25

    const v1, 0xff1f

    if-eq v0, v1, :cond_25

    const v1, 0xff01

    if-ne v0, v1, :cond_39

    .line 13
    :cond_25
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, " \u2009"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0

    .line 16
    :cond_39
    return-object p0
.end method
