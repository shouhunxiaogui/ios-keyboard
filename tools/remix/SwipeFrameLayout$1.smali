.class Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;
.super Ljava/lang/Object;
.source "SwipeFrameLayout.java"


.implements Ljava/lang/Runnable;



.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lby/sss/shouhunxiaogui/SwipeFrameLayout;->schedulePreview()V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation



.field final synthetic this$0:Lby/sss/shouhunxiaogui/SwipeFrameLayout;

.field final synthetic val$count:I

.field final synthetic val$cx:[F

.field final synthetic val$cy:[F

.field final synthetic val$gen:I

.field final synthetic val$sp:F

.field final synthetic val$xs:[F

.field final synthetic val$ys:[F

.field final synthetic val$zh:Z



.method constructor <init>(Lby/sss/shouhunxiaogui/SwipeFrameLayout;[F[FI[F[FFZI)V
    .registers 10
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()V"
        }
    .end annotation

    .line 384
    iput-object p1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->this$0:Lby/sss/shouhunxiaogui/SwipeFrameLayout;

    iput-object p2, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$xs:[F

    iput-object p3, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$ys:[F

    iput p4, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$count:I

    iput-object p5, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$cx:[F

    iput-object p6, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$cy:[F

    iput p7, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$sp:F

    iput-boolean p8, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$zh:Z

    iput p9, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$gen:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method



.method public run()V
    .registers 10

    .line 386
    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->this$0:Lby/sss/shouhunxiaogui/SwipeFrameLayout;

    iget-object v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$xs:[F

    iget-object v2, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$ys:[F

    iget v3, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$count:I

    iget-object v4, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$cx:[F

    iget-object v5, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$cy:[F

    iget v6, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$sp:F

    const/4 v7, 0x3

    iget-boolean v8, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$zh:Z


    invoke-static/range {v0 .. v8}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->access$000(Lby/sss/shouhunxiaogui/SwipeFrameLayout;[F[FI[F[FFIZ)Ljava/util/List;

    move-result-object v0

    .line 387
    iget v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->val$gen:I

    iget-object v2, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->this$0:Lby/sss/shouhunxiaogui/SwipeFrameLayout;


    invoke-static {v2}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->access$100(Lby/sss/shouhunxiaogui/SwipeFrameLayout;)I

    move-result v2

    if-ne v1, v2, :cond_29

    .line 388
    iget-object v1, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->this$0:Lby/sss/shouhunxiaogui/SwipeFrameLayout;


    invoke-static {v1, v0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->access$202(Lby/sss/shouhunxiaogui/SwipeFrameLayout;Ljava/util/List;)Ljava/util/List;

    .line 389
    iget-object v0, p0, Lby/sss/shouhunxiaogui/SwipeFrameLayout$1;->this$0:Lby/sss/shouhunxiaogui/SwipeFrameLayout;

    invoke-virtual {v0}, Lby/sss/shouhunxiaogui/SwipeFrameLayout;->postInvalidate()V

    .line 391
    :cond_29
    return-void
.end method
