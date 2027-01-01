package io.github.neoruaa.glasmio.ui
import kotlin.math.roundToInt
import io.github.neoruaa.glasmio.core.*
import io.github.neoruaa.glasmio.glass.*
import io.github.neoruaa.glasmio.glass.render.ProvideGlassMaterialContext
import io.github.neoruaa.glasmio.glass.render.rememberGlassMaterialContext
import io.github.neoruaa.glasmio.icons.*
import android.os.Build
import android.view.SurfaceControl
import android.view.View
import io.github.neoruaa.glasmio.glass.render.SyncOverlayWindowDynamicRange
import android.window.SurfaceSyncGroup
import androidx.annotation.RequiresApi
import androidx.annotation.RestrictTo
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.LayerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.emptyBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import io.github.neoruaa.glasmio.glass.render.effects.blur
import io.github.neoruaa.glasmio.glass.render.shadow.Shadow
import com.kyant.capsule.ContinuousRoundedRectangle
import com.kyant.shapes.Capsule
import io.github.neoruaa.glasmio.glass.InteractiveHighlight
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
internal val LocalMenuItemColumns = staticCompositionLocalOf<MenuItemColumns?> { null }
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
val LocalGlasmioAlignMenusToToolbarEdge = staticCompositionLocalOf { false }
internal val MenuItemHorizontalInset = 16.dp
internal val MenuItemIconSize = 20.dp
internal val DefaultMenuItemHeight = 44.dp
internal val MenuItemCheckWidth = 20.dp
internal val MenuItemCheckSpacing = 2.dp
internal data class MenuLabelStyle(val textStyle: TextStyle, val strokeEm: Float = 0f)
internal val LocalMenuItemTitleStyle = compositionLocalOf<MenuLabelStyle?> { null }
internal val LocalMenuItemLongPressEnabled = compositionLocalOf { false }
internal val LocalMenuPreviewRadius = staticCompositionLocalOf { 0.dp }
@Composable
internal fun MenuLabel(text: String, style: MenuLabelStyle, color: Color, maxLines: Int = 1) {
    val layout = remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text,
        modifier = Modifier.drawWithContent {
            drawContent()
            if (style.strokeEm > 0f) layout.value?.let { result ->
                val width = result.layoutInput.style.fontSize.toPx() * style.strokeEm
                drawText(result, color = color, drawStyle = Stroke(width = width, join = StrokeJoin.Round))
            }
        },
        style = style.textStyle,
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { layout.value = it },
    )
}
internal fun Modifier.menuSelection(checked: Boolean?): Modifier =
    if (checked == null) this else semantics { selected = checked }
internal val MenuActionCheckSize = 15.dp
private val MenuActionCheckSpacing = 4.dp
internal val MenuActionCheckWidth = MenuActionCheckSize + MenuActionCheckSpacing
@Composable
internal fun MenuActionLabel(checked: Boolean?, content: @Composable () -> Unit) {
    if (checked == true) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MenuActionCheckSpacing)) {
            by.sss.shouhunxiaogui.Glyph("check", LocalGlassColors.current.content, MenuActionCheckSize)
            content()
        }
    } else {
        content()
    }
}
internal val LocalIosPopupMenuInteractive = staticCompositionLocalOf { true }
internal class MenuBackdropHost(val view: View, val isSettled: () -> Boolean)
internal class MenuScaleMotion(
    val isSettled: () -> Boolean,
) : () -> Float {
    var opensAbove by mutableStateOf(false)
    var pivotX by mutableFloatStateOf(.5f)
    var scale by mutableFloatStateOf(1f)
    var shift by mutableFloatStateOf(0f)
    private var transferred by mutableStateOf(false)
    val origin get() = TransformOrigin(pivotX, if (opensAbove) 1f else 0f)
    val offsetY get() = if (transferred) 0f else shift
    override fun invoke(): Float = if (transferred) 1f else scale
    fun transferTo(motion: LiquidMenuMorphMotion) {
        if (transferred || scale == 1f && shift == 0f) return
        motion.adoptMenuTransform(invoke(), Offset(origin.pivotFractionX, origin.pivotFractionY), offsetY)
        transferred = true
    }
}
internal val MenuMaximumHeight = 520.dp
internal fun limitedMenuHeight(height: Dp): Dp =
    if (height > MenuMaximumHeight + 24.dp) MenuMaximumHeight else height
internal val LocalMenuBackdropHost = staticCompositionLocalOf<MenuBackdropHost?> { null }
internal data class MenuSurfaceReveal(
    val progress: Float,
    val cornerRadius: Dp,
    val contentWidth: Dp,
    val surfaceOutset: Dp,
    val headingHeight: Dp,
    val headingOffset: Dp,
) {
    val contentInset: Dp get() = 10.dp * progress
    fun contentClip(menuShape: Shape): Shape = object : Shape {
        override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline = with(density) {
            val menu = menuShape.createOutline(size, layoutDirection, density)
            val inset = contentInset.roundToPx().toFloat()
            val heading = Rect(
                Offset(inset, inset + headingOffset.roundToPx()),
                Size(contentWidth.roundToPx().toFloat(), headingHeight.roundToPx().toFloat()),
            )
            val visibleHeading = heading.intersect(Rect(Offset.Zero, size))
            if (visibleHeading.isEmpty) return@with menu
            val headingPath = Path().apply { addRect(visibleHeading) }
            val menuPath = Path().apply { addOutline(menu) }
            Outline.Generic(Path.combine(PathOperation.Union, menuPath, headingPath))
        }
    }
}
internal val LocalMenuSurfaceReveal = compositionLocalOf<MenuSurfaceReveal?> { null }
private const val MenuDragReadyProgress = 0.5f
@Composable
internal fun rememberMenuBackdropHost(isSettled: () -> Boolean): MenuBackdropHost {
    val parent = LocalMenuBackdropHost.current
    val view = parent?.view ?: LocalView.current
    val latestSettled by rememberUpdatedState(isSettled)
    return remember(view, parent) {
        MenuBackdropHost(view) { latestSettled() && parent?.isSettled?.invoke() != false }
    }
}
private val DropdownMorphSpring = spring<Float>(
    dampingRatio = 0.8f,
    stiffness = 438.64908f,
    visibilityThreshold = 0.001f,
)
private val PopupMenuShadowMargin = NavigationGlassMaterial.RegularMedium.let {
    it.shadowRadius * 1.5f + it.shadowOffsetY + 1.dp
}
private val PopupMenuOvershootMarginStart = maxOf(64.dp, PopupMenuShadowMargin)
private val PopupMenuOvershootMarginVertical = maxOf(32.dp, PopupMenuShadowMargin)
internal val MenuSeparatorHeight = 20.dp
internal data class MenuItemColumns(val checks:Boolean,val icons:Boolean)
internal val PopupMenuWidth = 238.dp
internal val GlassMenuCornerRadius = 34.dp
private const val PopupMenuOvershootScale = 1.15f
@Composable
internal fun menuSafeViewport(viewportBounds: Rect?): IntRect {
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val safe = WindowInsets.glasmioSafeDrawing
    return menuSafeViewport(
        LocalWindowInfo.current.containerSize,
        IntRect(
            safe.getLeft(density, direction), safe.getTop(density),
            safe.getRight(density, direction), safe.getBottom(density),
        ),
        viewportBounds,
    )
}
internal fun menuSafeViewport(window: IntSize, insets: IntRect, viewport: Rect?): IntRect {
    val width = window.width.coerceAtLeast(1)
    val height = window.height.coerceAtLeast(1)
    val safeLeft = insets.left.coerceIn(0, width - 1)
    val safeTop = insets.top.coerceIn(0, height - 1)
    val safeRight = (width - insets.right).coerceIn(safeLeft + 1, width)
    val safeBottom = (height - insets.bottom).coerceIn(safeTop + 1, height)
    val left = viewport?.left?.roundToInt()?.coerceIn(safeLeft, safeRight - 1) ?: safeLeft
    val top = viewport?.top?.roundToInt()?.coerceIn(safeTop, safeBottom - 1) ?: safeTop
    val right = viewport?.right?.roundToInt()?.coerceIn(left + 1, safeRight) ?: safeRight
    val bottom = viewport?.bottom?.roundToInt()?.coerceIn(top + 1, safeBottom) ?: safeBottom
    return IntRect(left, top, right, bottom)
}
internal class IosPopupPositionProvider(
    private val targetMenuHeightPx: Int,
    private val targetMenuWidthPx: Int,
    private val horizontalInsetPx: Int,
    private val viewport: IntRect,
    private val forceBelowAnchor: Boolean,
    private val centerHorizontally: Boolean,
    private val viewportCenterXPx: Int?,
    private val alignToAnchorStart: Boolean,
    private val anchorAlignment: Alignment.Horizontal,
    private val horizontalOvershootMarginPx: Int,
    private val visualHostWidthPx: Int,
    private val visualHostHeightPx: Int,
    private val anchorOvershootVerticalPx: Int,
    initialOpensAbove: Boolean? = null,
    private val topBarSide: Alignment.Horizontal? = null,
    private val topBarExtraInsetPx: Int = 0,
    private val alignToToolbarEdge: Boolean = false,
    private val sharedPlacementBounds: IntRect? = null,
    private val controlWindow: IntSize? = null,
    private val density: Float = 1f,
    private val onAnchorOriginResolved: (Float) -> Unit,
    private val onDirectionResolved: (opensAbove: Boolean) -> Unit,
) : PopupPositionProvider {
    private var opensAbove: Boolean? = initialOpensAbove
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val resolvedDirection = if (forceBelowAnchor) {
            false
        } else {
            opensAbove ?: run {
                val above = if (controlWindow != null) {
                    anchorBounds.top + anchorBounds.bottom > controlWindow.height
                } else {
                    val roomBelow = viewport.bottom - anchorBounds.top
                    val roomAbove = anchorBounds.bottom - viewport.top
                    roomBelow < targetMenuHeightPx && roomAbove > roomBelow
                }
                above.also {
                    opensAbove = it
                    onDirectionResolved(it)
                }
            }
        }
        val inset = horizontalInsetPx.coerceAtMost(
            ((viewport.width - targetMenuWidthPx) / 2).coerceAtLeast(0),
        )
        val toolbarOnLeft = topBarSide?.let { it.align(0, viewport.width, layoutDirection) == 0 }
        val alignLeft = if (layoutDirection == LayoutDirection.Ltr) alignToAnchorStart else !alignToAnchorStart
        val requestedLeft = if (centerHorizontally) {
            (viewportCenterXPx ?: windowSize.width / 2) - targetMenuWidthPx / 2
        } else if (toolbarOnLeft != null && (sharedPlacementBounds != null || alignToToolbarEdge || !alignToAnchorStart)) {
            val placement = sharedPlacementBounds ?: anchorBounds
            if (toolbarOnLeft) placement.left else placement.right - targetMenuWidthPx
        } else if (controlWindow != null && !alignToAnchorStart) {
            val center = (anchorBounds.left + anchorBounds.right) * 0.5f
            val offset = center - controlWindow.width * 0.5f
            val tolerance = maxOf(2f * density, 0.05f * controlWindow.width)
            when {
                offset < -tolerance -> anchorBounds.left
                offset > tolerance -> anchorBounds.right - targetMenuWidthPx
                else -> (center - targetMenuWidthPx * 0.5f).roundToInt()
            }
        } else if (alignLeft) {
            anchorBounds.left
        } else {
            anchorBounds.right - targetMenuWidthPx
        }
        val minLeft = viewport.left + inset
        val maxLeft = (viewport.right - targetMenuWidthPx - inset).coerceAtLeast(minLeft)
        val toolbarOffset = when {
            centerHorizontally -> 0
            toolbarOnLeft == true -> topBarExtraInsetPx
            toolbarOnLeft == false -> -topBarExtraInsetPx
            else -> 0
        }
        val anchoredLeft = requestedLeft.coerceIn(minLeft, maxLeft)
        val menuLeft = (anchoredLeft + toolbarOffset).coerceIn(minLeft, maxLeft)
        val anchorX = if (toolbarOnLeft != null) {
            anchorBounds.left + anchorBounds.width / 2f
        } else {
            (anchorBounds.left + anchorAlignment.align(0, anchorBounds.width, layoutDirection)).toFloat()
        }
        onAnchorOriginResolved((anchorX - menuLeft) / targetMenuWidthPx.coerceAtLeast(1))
        val menuLeftInHost = if (layoutDirection == LayoutDirection.Rtl) {
            horizontalOvershootMarginPx
        } else {
            visualHostWidthPx - targetMenuWidthPx
        }
        val x = menuLeft - menuLeftInHost
        val menuTopInHost = if (resolvedDirection) {
            visualHostHeightPx - targetMenuHeightPx
        } else anchorOvershootVerticalPx
        val requestedTop = when {
            forceBelowAnchor -> anchorBounds.bottom
            resolvedDirection -> anchorBounds.bottom - targetMenuHeightPx
            else -> anchorBounds.top
        }
        val menuTop = requestedTop.coerceIn(viewport.top, (viewport.bottom - targetMenuHeightPx).coerceAtLeast(viewport.top))
        val y = menuTop - menuTopInHost
        return IntOffset(x, y)
    }
}
@Composable
fun GlasmioContextMenu(
    visible: Boolean,
    modifier: Modifier = Modifier,
    backdrop: Backdrop = LocalBlurBackdrop.current,
    animationProgress: Float = 1f,
    transformOriginProgress: Float = animationProgress,
    menuAlpha: Float = animationProgress,
    contentAlpha: Float = animationProgress,
    shadowAlpha: Float = animationProgress,
    highlightAlpha: Float? = null,
    opensAbove: Boolean = false,
    itemCount: Int = 1,
    compact: Boolean = false,
    heightOverride: androidx.compose.ui.unit.Dp? = null,
    menuWidth: androidx.compose.ui.unit.Dp = PopupMenuWidth,
    menuScale: () -> Float = { 1f },
    exportChildBackdrop: Boolean = true,
    initialTransformOrigin: TransformOrigin? = null,
    onMenuBoundsChanged: ((androidx.compose.ui.geometry.Rect) -> Unit)? = null,
    morphMotion: LiquidMenuMorphMotion? = null,
    morphSourceAcquired: Boolean = true,
    morphSourcePortal: ToolbarMenuPortal? = null,
    morphSourceHasGlassBackground: Boolean = true,
    morphShaderPrograms: LiquidMenuShaderPrograms? = null,
    onMorphReady: ((Rect) -> Unit)? = null,
    morphSourceMaterial: NavigationGlassMaterial? = null,
    morphSourceFrostRadius: androidx.compose.ui.unit.Dp? = null,
    morphSourceMaterialPaint: (androidx.compose.ui.graphics.drawscope.DrawScope.(Float) -> Unit)? = null,
    morphSourceMaterialEffect: ((Float) -> android.graphics.RenderEffect)? = null,
    morphSourceUsesShadowLift: Boolean = true,
    morphSourceUsesInnerShadows: Boolean = true,
    morphSourceNativeMaterial: GlassMaterialSource? = null,
    morphSourceBackdrop: Backdrop? = null,
    popoverMotion: Boolean = false,
    content: @Composable ColumnScope.(LayerBackdrop) -> Unit,
) {
    if (!visible) return
    val currentContent by rememberUpdatedState(content)
    val panelMotion = LocalMenuPanelMotion.current
    val isInteractive = LocalIosPopupMenuInteractive.current
    val layoutReady = { morphMotion?.isExpandedSettled ?: (animationProgress == 1f && menuAlpha == 1f) }
    val panel = if (panelMotion != null) {
        rememberMenuPanelFlex(panelMotion, opensAbove) {
            isInteractive && if (morphMotion != null) {
                morphSourceAcquired && morphMotion.initialized &&
                    morphMotion.frame.contentProgress >= MenuDragReadyProgress
            } else {
                menuAlpha >= MenuDragReadyProgress
            }
        }
    } else null
    val reveal = LocalMenuSurfaceReveal.current
    val contentInset = reveal?.contentInset ?: 10.dp
    val menuContentInset = with(LocalDensity.current) { contentInset.roundToPx().toFloat() }
    val selection = rememberMenuDragSelectionLayer {
        if (panel == null || !layoutReady() || menuScale() != 1f) null
        else panel.bounds.topLeft + Offset(menuContentInset, menuContentInset)
    }
    val currentSelection by rememberUpdatedState(selection)
    val retainedContent = remember {
        movableContentOf<ColumnScope, LayerBackdrop> { scope, childBackdrop ->
            CompositionLocalProvider(LocalOverscrollFactory provides null) {
                MenuDragSelectionContent(currentSelection) { currentContent(scope, childBackdrop) }
            }
        }
    }
    val animationScope = rememberCoroutineScope()
    val interactiveHighlight = remember(animationScope) {
        InteractiveHighlight(animationScope = animationScope)
    }
    val panelGesture = if (panelMotion != null && isInteractive) Modifier.menuPanelDrag(panelMotion) else Modifier
    val progress = animationProgress.coerceIn(0f, 1f)
    val menuHeight = heightOverride ?: with(LocalDensity.current) { paddedMenuHeight(DefaultMenuItemHeight.roundToPx() * itemCount) }
    val radius = reveal?.cornerRadius ?: GlassMenuCornerRadius
    var menuScreenOrigin by remember { mutableStateOf<Offset?>(null) }
    val menuShape = remember(radius) { ContinuousRoundedRectangle(radius) }
    val transitionScale = if (popoverMotion) popoverMotionScale(animationProgress)
        else 0.2f + 0.8f * animationProgress
    val startOrigin = initialTransformOrigin ?: TransformOrigin(1f, if (opensAbove) 1f else 0f)
    val originProgress = transformOriginProgress.coerceIn(0f, 1f)
    val transitionOrigin = TransformOrigin(
        pivotFractionX = startOrigin.pivotFractionX +
            (0.5f - startOrigin.pivotFractionX) * originProgress,
        pivotFractionY = startOrigin.pivotFractionY +
            (0.5f - startOrigin.pivotFractionY) * originProgress,
    )
    val menuScaleOrigin = (menuScale as? MenuScaleMotion)?.origin ?: startOrigin
    val appearance = LocalGlassAppearance.current
    val innerShadows = rememberNavigationInnerShadows(true)
    val pressProgress = remember(interactiveHighlight) {
        derivedStateOf { interactiveHighlight.pressProgress }
    }
    val childBackdrop = rememberLayerBackdrop()
    var samplingCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val samplingCoordinatesProvider = remember { { samplingCoordinates } }
    val popupBackdrop = if (appearance.usesBackdrop) {
        val host = rememberMenuBackdropHost {
            val motionSettled = if (morphMotion == null) animationProgress == 1f && menuAlpha == 1f
                else morphMotion.isExpandedSettled && morphSourceAcquired
            motionSettled && !interactiveHighlight.isPressed &&
                interactiveHighlight.pressProgress == 0f && interactiveHighlight.offset == Offset.Zero &&
                panel?.isSettled != false
        }
        rememberSettledBackdrop(backdrop, host.view, host.isSettled)
    } else backdrop
    val samplingBackdrop = if (appearance.usesBackdrop) {
        rememberStationaryBackdrop(popupBackdrop, samplingCoordinatesProvider)
    } else {
        emptyBackdrop()
    }
    val materialContext = rememberGlassMaterialContext(inheritLuminance = false)
    val colors = materialContext.colors
    val menuLayerBlock: GraphicsLayerScope.() -> Unit = {
        val resolvedMenuScale = menuScale()
        if (panel != null) panel.applyTo(this) else {
            transformOrigin = startOrigin
            applyGlassDragScale(
                pressProgress = interactiveHighlight.pressProgress,
                offset = interactiveHighlight.offset,
            )
        }
        val dragScaleX = scaleX
        val dragScaleY = scaleY
        val dragTranslationX = translationX
        val dragTranslationY = translationY
        val dragPivotX = transformOrigin.pivotFractionX * size.width
        val dragPivotY = transformOrigin.pivotFractionY * size.height
        val transitionPivotX = transitionOrigin.pivotFractionX * size.width
        val transitionPivotY = transitionOrigin.pivotFractionY * size.height
        transformOrigin = transitionOrigin
        scaleX = transitionScale * dragScaleX * resolvedMenuScale
        scaleY = transitionScale * dragScaleY * resolvedMenuScale
        translationX = resolvedMenuScale * transitionScale * (
            dragTranslationX + (1f - dragScaleX) * (dragPivotX - transitionPivotX)
        ) + (1f - resolvedMenuScale) * (menuScaleOrigin.pivotFractionX * size.width - transitionPivotX)
        translationY = resolvedMenuScale * transitionScale * (
            dragTranslationY + (1f - dragScaleY) * (dragPivotY - transitionPivotY)
        ) + (1f - resolvedMenuScale) * (menuScaleOrigin.pivotFractionY * size.height - transitionPivotY)
    }
    val popupHostWidth = if (compact) menuWidth else PopupMenuOvershootMarginStart * 2 + menuWidth * PopupMenuOvershootScale
    val popupHostHeight = if (compact) menuHeight else PopupMenuOvershootMarginVertical * 2 + menuHeight * PopupMenuOvershootScale
    Box(
        modifier
            .wrapContentSize(androidx.compose.ui.AbsoluteAlignment.TopLeft, unbounded = true)
            .requiredSize(width = popupHostWidth, height = popupHostHeight)
            .graphicsLayer {
                alpha = if (morphMotion != null && (!morphMotion.initialized || !morphSourceAcquired || menuScreenOrigin == null)) 0f else menuAlpha.coerceIn(0f, 1f)
                val blurPx = if (morphMotion == null && !popoverMotion) (8.dp * (1f - progress)).coerceAtLeast(0.dp).toPx() else 0f
                clip = blurPx > 0.01f
                renderEffect = if (blurPx > 0.01f) {
                    createAnimatedBlurComposeRenderEffect(blurPx, android.graphics.Shader.TileMode.DECAL)
                } else null
            },
    ) {
        Box(
            Modifier
                .align(if (opensAbove) Alignment.TopStart else Alignment.BottomStart)
                .size(
                    width = if (compact) menuWidth else PopupMenuOvershootMarginStart + menuWidth * PopupMenuOvershootScale,
                    height = if (compact) menuHeight else PopupMenuOvershootMarginVertical + menuHeight * PopupMenuOvershootScale,
                ),
        ) {
            Box(
                Modifier
                    .align(if (opensAbove) Alignment.BottomEnd else Alignment.TopEnd)
                    .size(width = menuWidth, height = menuHeight)
                    .onGloballyPositioned { coordinates ->
                        if (reveal == null) samplingCoordinates = coordinates
                        val origin = coordinates.localToScreen(Offset.Zero)
                        val bounds = Rect(origin, Size(coordinates.size.width.toFloat(), coordinates.size.height.toFloat()))
                        menuScreenOrigin = origin
                        panel?.bounds = bounds
                        onMorphReady?.invoke(bounds)
                        onMenuBoundsChanged?.invoke(bounds)
                    }
                    .then(panelGesture),
            ) {
                if (morphMotion != null && morphMotion.initialized && menuScreenOrigin != null) {
                    LiquidMenuMorphSurface(
                        motion = morphMotion,
                        screenOrigin = menuScreenOrigin!!,
                        backdrop = popupBackdrop,
                        exportChildBackdrop = exportChildBackdrop,
                        sourcePortal = morphSourcePortal,
                        sourceHasGlassBackground = morphSourceHasGlassBackground,
                        sourceMaterial = morphSourceMaterial,
                        sourceFrostRadius = morphSourceFrostRadius,
                        sourceMaterialPaint = morphSourceMaterialPaint,
                        sourceMaterialEffect = morphSourceMaterialEffect,
                        sourceUsesShadowLift = morphSourceUsesShadowLift,
                        sourceUsesInnerShadows = morphSourceUsesInnerShadows,
                        sourceNativeMaterial = morphSourceNativeMaterial,
                        sourceBackdrop = morphSourceBackdrop?.takeUnless { it === backdrop },
                        materialContext = materialContext,
                        shaderPrograms = morphShaderPrograms,
                        menuScale = menuScale,
                        transformOrigin = startOrigin,
                        menuScaleOrigin = menuScaleOrigin,
                        highlight = interactiveHighlight,
                        contentModifier = selection?.modifier ?: Modifier,
                        panelTransform = panel?.let { flex ->
                            {
                                flex.applyTo(this, morphMotion.frame.contentProgress)
                                if (menuScale is MenuScaleMotion) translationY += menuScale.offsetY / menuScale()
                            }
                        },
                        content = { childBackdrop -> retainedContent(this, childBackdrop) },
                    )
                } else if (morphMotion != null) {
                    val contents = Modifier.clip(SkiaConvexShape(menuShape)).padding(contentInset)
                        .graphicsLayer { alpha = contentAlpha.coerceIn(0f, 1f) }
                        .then(selection?.modifier ?: Modifier)
                    Column(Modifier.fillMaxSize().then(contents)) {
                        ProvideGlassMaterialContext(materialContext) {
                            retainedContent(this, childBackdrop)
                        }
                    }
                } else {
                    val surface = Modifier.navigationGlassBackground(
                        backdrop = samplingBackdrop,
                        exportedBackdrop = childBackdrop.takeIf { exportChildBackdrop && appearance.usesBackdrop },
                        shape = { menuShape },
                        containerColor = colors.container,
                        navigationMaterial = true,
                        innerShadows = innerShadows,
                        isDark = colors.isDark,
                        materialContext = materialContext,
                        blurRadius = NavigationGlassMaterial.RegularMedium.frostRadius,
                        appearance = appearance,
                        material = NavigationGlassMaterial.RegularMedium,
                        pressProgressState = pressProgress,
                        highlightAlphaMultiplier = highlightAlpha ?: progress,
                        shadowAlpha = shadowAlpha,
                        layerBlock = menuLayerBlock,
                    )
                    val contentClip = remember(menuShape, reveal) { reveal?.contentClip(menuShape) ?: menuShape }
                    val contents = Modifier.clip(SkiaConvexShape(contentClip)).padding(contentInset)
                        .then(
                            if (reveal != null) Modifier.wrapContentWidth(androidx.compose.ui.AbsoluteAlignment.Left, unbounded = true)
                                .width(reveal.contentWidth)
                            else Modifier,
                        )
                        .graphicsLayer { alpha = contentAlpha.coerceIn(0f, 1f) }
                        .then(selection?.modifier ?: Modifier)
                    val rowContent: @Composable ColumnScope.() -> Unit = {
                        ProvideGlassMaterialContext(materialContext) {
                            retainedContent(this, childBackdrop)
                        }
                    }
                    if (reveal == null) {
                        val press = if (panel == null) interactiveHighlight.modifier.then(interactiveHighlight.gestureModifier)
                            else Modifier
                        Column(Modifier.fillMaxSize().then(surface).then(press).then(contents), content = rowContent)
                    } else {
                        Box(Modifier.fillMaxSize()) {
                            Spacer(
                                Modifier.matchParentSize()
                                    .drawWithContent {
                                        val room = PopupMenuShadowMargin.toPx() *
                                            (1f - reveal.surfaceOutset / 10.dp).let { it * it }
                                        clipRect(-room, -room, size.width + room, size.height + room) {
                                            this@drawWithContent.drawContent()
                                        }
                                    }
                                    .layout { measurable, constraints ->
                                        val padding = reveal.surfaceOutset.roundToPx()
                                        val width = constraints.maxWidth
                                        val height = constraints.maxHeight
                                        val glass = measurable.measure(Constraints.fixed(width + 2 * padding, height + 2 * padding))
                                        layout(width, height) { glass.place(-padding, -padding) }
                                    }
                                    .onGloballyPositioned { samplingCoordinates = it }
                                    .graphicsLayer {
                                        alpha = reveal.progress
                                    }
                                    .then(surface),
                            )
                            Column(
                                Modifier.matchParentSize().graphicsLayer(menuLayerBlock).then(contents),
                                content = rowContent,
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun GlasmioMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    itemCount: Int,
    modifier: Modifier = Modifier,
    backdrop: Backdrop = LocalBlurBackdrop.current,
    keepAnchorVisible: Boolean = false,
    forceBelowAnchor: Boolean = false,
    fullScreen: Boolean = false,
    centerHorizontally: Boolean = false,
    alignToAnchorStart: Boolean = false,
    expandFromAnchor: Alignment.Horizontal? = null,
    externalAnchorBounds: androidx.compose.ui.geometry.Rect? = null,
    menuWidth: androidx.compose.ui.unit.Dp = PopupMenuWidth,
    menuScale: () -> Float = { 1f },
    exportChildBackdrop: Boolean = true,
    heightOverride: androidx.compose.ui.unit.Dp? = null,
    onMenuBoundsChanged: ((androidx.compose.ui.geometry.Rect) -> Unit)? = null,
    onMenuAlphaChanged: ((Float) -> Unit)? = null,
    menuAnchorState: GlasmioMenuAnchorState? = null,
    onClosed: (() -> Unit)? = null,
    overlayContent: @Composable BoxScope.(() -> Float) -> Unit = {},
    anchor: @Composable (onClick: () -> Unit) -> Unit,
    morphFromAnchor: Boolean = true,
    viewportBounds: Rect? = null,
    anchorEnabled: Boolean = true,
    separatorCount: Int = 0,
    reserveCheckmarkSpace: Boolean = false,
    popoverMotion: Boolean = false,
    content: @Composable ColumnScope.(LayerBackdrop, close: () -> Unit) -> Unit,
) {
    var anchorSize by remember { mutableStateOf(IntSize.Zero) }
    var popupAlive by remember { mutableStateOf(false) }
    var transitionStarted by remember { mutableStateOf(false) }
    var opensAbove by remember { mutableStateOf(false) }
    var anchorFractionX by remember { mutableFloatStateOf(1f) }
    val progress = remember { Animatable(0f) }
    val localMenuAnchor = rememberGlasmioMenuAnchorState()
    val previewRadius = LocalMenuPreviewRadius.current
    val sourceAnchor = menuAnchorState ?: localMenuAnchor
    val localTopBarSide = LocalGlasmioTopBarAnchorSide.current
    val alignToToolbarEdge = LocalGlasmioAlignMenusToToolbarEdge.current
    val ownsLocalAnchor = menuAnchorState == null && externalAnchorBounds == null
    val usesLayoutAnchor = menuAnchorState != null && (externalAnchorBounds == null || sourceAnchor.topBarSide != null)
    val toolbarGroup = LocalIosToolbarActionGroup.current
    LaunchedEffect(localMenuAnchor, menuAnchorState, externalAnchorBounds, toolbarGroup) {
        if (menuAnchorState == null && externalAnchorBounds != null) {
            localMenuAnchor.bind(toolbarGroup, externalAnchorBounds)
        }
    }
    LaunchedEffect(sourceAnchor, toolbarGroup) {
        if (toolbarGroup != null || morphFromAnchor) kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            sourceAnchor.prewarmShaders()
        }
    }
    val hostView = LocalView.current
    var popupView by remember { mutableStateOf<View?>(null) }
    val density = LocalDensity.current
    val liquidMotion = remember { LiquidMenuMorphMotion() }
    val usesAnchorMorph = morphFromAnchor && !popoverMotion
    var windowScreenOffset by remember { mutableStateOf(Offset.Zero) }
    DisposableEffect(sourceAnchor) { onDispose { sourceAnchor.release() } }
    val morphSourceBounds = remember { arrayOfNulls<Rect>(1) }
    var usesMorph by remember { mutableStateOf(false) }
    val visibilityProgress by remember(liquidMotion, sourceAnchor) {
        derivedStateOf {
            when {
                !usesMorph -> progress.value.coerceIn(0f, 1f)
                !sourceAnchor.isAcquired -> 0f
                else -> liquidMotion.frame.contentProgress
            }
        }
    }
    var surfaceReady by remember { mutableStateOf(false) }
    var previewComposed by remember { mutableStateOf(false) }
    var measuredMorphTarget by remember { mutableStateOf<Rect?>(null) }
    var positionAnchorBounds by remember { mutableStateOf<Rect?>(null) }
    var sharedPlacementBounds by remember { mutableStateOf<IntRect?>(null) }
    var positionTopBarSide by remember { mutableStateOf<Alignment.Horizontal?>(null) }
    val resolvedFullScreen = fullScreen || usesMorph
    val viewport = if (popupAlive) menuSafeViewport(viewportBounds) else null
    fun closingAnchorBounds() = if (sourceAnchor.closesToOriginalCenter) null
    else sourceAnchor.liveBounds?.takeUnless { it.isEmpty } ?: positionAnchorBounds.takeIf { usesLayoutAnchor }
    fun updateClosingSource(source: Rect, through: Rect?) {
        liquidMotion.updateSource(
            source.translate(windowScreenOffset),
            through = (through?.takeUnless { it.isEmpty } ?: positionAnchorBounds ?: source)
                .translate(windowScreenOffset),
        )
    }
    LaunchedEffect(expanded) {
        if (expanded) {
            transitionStarted = true
            if (!popupAlive) {
                surfaceReady = false
                previewComposed = false
                measuredMorphTarget = null
                if (usesAnchorMorph) sourceAnchor.retainOpeningPress()
                positionAnchorBounds = if (usesLayoutAnchor) {
                    snapshotFlow { sourceAnchor.layoutBounds?.takeUnless { it.isEmpty } }.first { it != null }
                } else {
                    val toolbarBounds = if (alignToToolbarEdge && sourceAnchor.topBarSide != null) {
                        sourceAnchor.layoutBounds?.takeUnless { it.isEmpty }
                    } else null
                    toolbarBounds ?: externalAnchorBounds
                }
                if (usesAnchorMorph) {
                    val source = snapshotFlow { sourceAnchor.bounds?.takeUnless { it.isEmpty } }.first { it != null }!!
                    val screen = IntArray(2)
                    val window = IntArray(2)
                    hostView.getLocationOnScreen(screen)
                    hostView.getLocationInWindow(window)
                    windowScreenOffset = Offset((screen[0] - window[0]).toFloat(), (screen[1] - window[1]).toFloat())
                    morphSourceBounds[0] = source.translate(windowScreenOffset)
                    usesMorph = true
                }
                positionTopBarSide = sourceAnchor.topBarSide ?: localTopBarSide
                sharedPlacementBounds = sourceAnchor.sharedLayoutBounds?.takeUnless { it.isEmpty || positionTopBarSide == null }?.let {
                    IntRect(it.left.roundToInt(), it.top.roundToInt(), it.right.roundToInt(), it.bottom.roundToInt())
                }
            }
            popupAlive = true
            if (morphSourceBounds[0] != null) {
                snapshotFlow { surfaceReady }.first { it }
                if (sourceAnchor.isAcquired && !sourceAnchor.isLiveSourceHidden) {
                    popupView?.alpha = 0f
                    sourceAnchor.release()
                }
                if (!sourceAnchor.isAcquired || !liquidMotion.initialized) {
                    try {
                        morphSourceBounds[0] = sourceAnchor.acquire(hideSource = false)?.translate(windowScreenOffset)
                            ?: morphSourceBounds[0]
                        val through = sourceAnchor.previewBounds?.takeUnless { it.isEmpty }
                            ?: positionAnchorBounds?.takeUnless { it.isEmpty }
                        liquidMotion.initialize(
                            morphSourceBounds[0]!!,
                            requireNotNull(measuredMorphTarget),
                            with(density) { GlassMenuCornerRadius.toPx() },
                            density.density,
                            through = through?.translate(windowScreenOffset) ?: morphSourceBounds[0]!!,
                            sourceCornerRadius = if (sourceAnchor.sourceHasGlassBackground) Float.POSITIVE_INFINITY
                                else with(density) { previewRadius.toPx() },
                        )
                        if (sourceAnchor.isAcquired) {
                            snapshotFlow { previewComposed }.first { it }
                            val view = snapshotFlow { popupView }.first { it != null }!!
                            showMenuAnchorPreview(hostView, view, sourceAnchor)
                        }
                    } finally {
                        sourceAnchor.releaseOpeningPress()
                    }
                }
                liquidMotion.updateTarget(requireNotNull(measuredMorphTarget), with(density) { GlassMenuCornerRadius.toPx() })
                liquidMotion.setOpeningDirection(opensAbove && !forceBelowAnchor)
                liquidMotion.animateTo(true)
            } else {
                progress.animateTo(1f, if (popoverMotion) popoverMotionSpring(true) else DropdownMorphSpring)
            }
        } else {
            sourceAnchor.releaseOpeningPress()
            if (popupAlive) {
                if (morphSourceBounds[0] == null) {
                    progress.animateTo(0f, if (popoverMotion) popoverMotionSpring(false) else DropdownMorphSpring)
                } else if (sourceAnchor.isLiveSourceHidden && liquidMotion.initialized) {
                    if (sourceAnchor.closesToOriginalCenter) {
                        liquidMotion.closeWithoutButton(
                            positionAnchorBounds?.translate(windowScreenOffset) ?: requireNotNull(morphSourceBounds[0]),
                        )
                    } else {
                        closingAnchorBounds()?.let { updateClosingSource(it, sourceAnchor.previewBounds) }
                    }
                    liquidMotion.setOpeningDirection(opensAbove && !forceBelowAnchor)
                    (menuScale as? MenuScaleMotion)?.transferTo(liquidMotion)
                    liquidMotion.animateTo(false)
                }
            }
            val closingView = popupView
            if (closingView != null && sourceAnchor.isLiveSourceHidden && !sourceAnchor.closesToOriginalCenter &&
                (sourceAnchor.isGroupedSource || sourceAnchor.portal != null)
            ) {
                restoreMenuAnchor(hostView, closingView, sourceAnchor)
            }
            sourceAnchor.release()
            popupAlive = false
            morphSourceBounds[0] = null
            usesMorph = false
            surfaceReady = false
            previewComposed = false
            if (transitionStarted) {
                transitionStarted = false
                onClosed?.invoke()
            }
        }
    }
    LaunchedEffect(sourceAnchor, popupAlive, usesMorph, expanded) {
        if (popupAlive && usesMorph && !expanded) {
            snapshotFlow { closingAnchorBounds() to sourceAnchor.previewBounds }
                .collect { (source, through) ->
                    if (source != null) updateClosingSource(source, through)
                }
        }
    }
    LaunchedEffect(popupAlive, usesMorph, expanded) {
        if (popupAlive && usesMorph && expanded) {
            snapshotFlow { measuredMorphTarget.takeIf { sourceAnchor.isLiveSourceHidden } }.collect { target ->
                if (target != null && liquidMotion.initialized) {
                    liquidMotion.animateToTarget(target, with(density) { GlassMenuCornerRadius.toPx() })
                }
            }
        }
    }
    val currentAlphaCallback by androidx.compose.runtime.rememberUpdatedState(onMenuAlphaChanged)
    LaunchedEffect(sourceAnchor) {
        snapshotFlow { visibilityProgress }
            .collect { currentAlphaCallback?.invoke(it) }
    }
    val anchorFadePaint = remember { Paint() }
    Box(modifier.onSizeChanged { anchorSize = it }
        .then(if (ownsLocalAnchor) {
            Modifier.glasmioMenuAnchor(localMenuAnchor, onOpenMenu = if (anchorEnabled) ({
                if (!expanded) onExpandedChange(true)
            }) else null)
        } else Modifier)) {
        Box(
            Modifier
                .drawWithContent {
                    val alpha = if (!ownsLocalAnchor && sourceAnchor.isLiveSourceHidden && !sourceAnchor.isGroupedSource && sourceAnchor.portal != null) {
                        0f
                    } else if (keepAnchorVisible || usesMorph) {
                        1f
                    } else {
                        1f - visibilityProgress
                    }
                    when {
                        alpha <= 0f -> Unit
                        alpha >= 1f -> drawContent()
                        else -> {
                            anchorFadePaint.alpha = alpha
                            drawContext.canvas.saveLayer(
                                androidx.compose.ui.geometry.Rect(
                                    left = 0f,
                                    top = 0f,
                                    right = size.width,
                                    bottom = size.height,
                                ),
                                anchorFadePaint,
                            )
                            drawContent()
                            drawContext.canvas.restore()
                        }
                    }
                },
        ) {
            val contactMemberActive = LocalBottomControlContactMemberActive.current
            CompositionLocalProvider(
                LocalToolbarActionSeparation provides { 0f },
                LocalBottomControlContactMemberActive provides { contactMemberActive() && !sourceAnchor.isLiveSourceHidden },
            ) {
                anchor { if (anchorEnabled) onExpandedChange(!expanded) }
            }
        }
        if (viewport != null && (anchorSize != IntSize.Zero || positionAnchorBounds != null)) {
            val requestedHeight = heightOverride ?: with(density) {
                paddedMenuHeight(DefaultMenuItemHeight.roundToPx() * itemCount + MenuSeparatorHeight.roundToPx() * separatorCount)
            }
            val menuHeight = minOf(requestedHeight, with(density) { viewport.height.toDp() })
            val resolvedMenuWidth = minOf(menuWidth, with(density) { viewport.width.toDp() })
            val targetMenuHeightPx = with(density) { menuHeight.roundToPx() }
            val targetMenuWidthPx = with(density) { resolvedMenuWidth.roundToPx() }
            val horizontalInsetPx = with(density) { 12.dp.roundToPx() }
            val topBarExtraInsetPx = with(density) { 8.dp.roundToPx() }
            val visualHostWidthPx = with(density) {
                (PopupMenuOvershootMarginStart + resolvedMenuWidth * PopupMenuOvershootScale).roundToPx()
            }
            val visualHostHeightPx = with(density) {
                (
                    PopupMenuOvershootMarginVertical +
                        menuHeight * PopupMenuOvershootScale
                ).roundToPx()
            }
            val viewportCenterXPx = viewportBounds?.center?.x?.roundToInt()
            val controlWindow = LocalWindowInfo.current.containerSize.takeIf {
                usesMorph && positionTopBarSide == null && !forceBelowAnchor &&
                    (ownsLocalAnchor || usesLayoutAnchor || menuAnchorState != null && expandFromAnchor == null)
            }
            val positionProvider = remember(
                targetMenuHeightPx,
                targetMenuWidthPx,
                horizontalInsetPx,
                positionTopBarSide,
                sharedPlacementBounds,
                controlWindow,
                density.density,
                alignToToolbarEdge,
                topBarExtraInsetPx,
                viewport,
                forceBelowAnchor,
                centerHorizontally,
                viewportCenterXPx,
                alignToAnchorStart,
                expandFromAnchor,
                popoverMotion,
                visualHostWidthPx,
                visualHostHeightPx,
            ) {
                IosPopupPositionProvider(
                    targetMenuHeightPx = targetMenuHeightPx,
                    targetMenuWidthPx = targetMenuWidthPx,
                    horizontalInsetPx = horizontalInsetPx,
                    viewport = viewport,
                    forceBelowAnchor = forceBelowAnchor,
                    centerHorizontally = centerHorizontally,
                    viewportCenterXPx = viewportCenterXPx,
                    alignToAnchorStart = alignToAnchorStart,
                    anchorAlignment = if (popoverMotion) Alignment.CenterHorizontally else expandFromAnchor ?: Alignment.Start,
                    horizontalOvershootMarginPx = with(density) { PopupMenuOvershootMarginStart.roundToPx() },
                    visualHostWidthPx = visualHostWidthPx,
                    visualHostHeightPx = visualHostHeightPx,
                    anchorOvershootVerticalPx = with(density) {
                        PopupMenuOvershootMarginVertical.roundToPx()
                    },
                    initialOpensAbove = opensAbove.takeIf { surfaceReady },
                    topBarSide = positionTopBarSide,
                    topBarExtraInsetPx = topBarExtraInsetPx,
                    alignToToolbarEdge = alignToToolbarEdge,
                    sharedPlacementBounds = sharedPlacementBounds,
                    controlWindow = controlWindow,
                    density = density.density,
                    onAnchorOriginResolved = { anchorFractionX = it },
                ) { resolved ->
                    opensAbove = resolved
                    if (menuScale is MenuScaleMotion) menuScale.opensAbove = resolved && !forceBelowAnchor
                }
            }
            var resolvedFullScreenMenuOffset by remember(resolvedFullScreen) {
                mutableStateOf<IntOffset?>(null)
            }
            val popupPositionProvider = remember(positionProvider, positionAnchorBounds, resolvedFullScreen) {
                object : PopupPositionProvider {
                    override fun calculatePosition(
                        anchorBounds: IntRect,
                        windowSize: IntSize,
                        layoutDirection: LayoutDirection,
                        popupContentSize: IntSize,
                    ): IntOffset {
                        val requestedAnchor = positionAnchorBounds?.let {
                            IntRect(it.left.roundToInt(), it.top.roundToInt(), it.right.roundToInt(), it.bottom.roundToInt())
                        } ?: anchorBounds
                        val menuOffset = positionProvider.calculatePosition(
                            requestedAnchor,
                            windowSize,
                            layoutDirection,
                            popupContentSize,
                        )
                        return if (resolvedFullScreen) {
                            resolvedFullScreenMenuOffset = menuOffset
                            IntOffset.Zero
                        } else {
                            menuOffset
                        }
                    }
                }
            }
            val menuBackdropHost = rememberMenuBackdropHost {
                val scaleSettled = (menuScale as? MenuScaleMotion)?.isSettled?.invoke() != false
                val transitionSettled = if (usesMorph) liquidMotion.isExpandedSettled
                    else !progress.isRunning && progress.value == 1f
                expanded && visibilityProgress == 1f && transitionSettled && scaleSettled
            }
            val currentOnExpandedChange by rememberUpdatedState(onExpandedChange)
            val dismissPopup = remember { { currentOnExpandedChange(false) } }
            val popupProperties = if (expanded) remember {
                PopupProperties(focusable = true, clippingEnabled = false)
            } else PassivePopupProperties
            StableMenuPopup(
                popupPositionProvider = popupPositionProvider,
                onDismissRequest = dismissPopup,
                properties = popupProperties,
            ) {
                val view = LocalView.current
                SyncOverlayWindowDynamicRange(hostView = hostView)
                DisposableEffect(view) {
                    if (usesMorph) view.alpha = 0f
                    popupView = view
                    onDispose { if (popupView === view) popupView = null }
                }
                ProvideMenuDragTargets(
                    drag = sourceAnchor.dragSelection,
                    isReady = {
                        expanded && if (usesMorph) {
                            sourceAnchor.isAcquired && liquidMotion.initialized &&
                                liquidMotion.frame.contentProgress >= MenuDragReadyProgress
                        } else {
                            visibilityProgress >= MenuDragReadyProgress
                        }
                    },
                ) {
                    Box(
                        if (resolvedFullScreen) Modifier.fillMaxSize().menuLongPressGestures() else Modifier,
                        contentAlignment = androidx.compose.ui.AbsoluteAlignment.TopLeft,
                    ) {
                        Box(
                            Modifier.matchParentSize().clickable(
                                interactionSource = null,
                                indication = null,
                            ) { dismissPopup() },
                        )
                        val columns = LocalMenuItemColumns.current
                        CompositionLocalProvider(
                            LocalIosPopupMenuInteractive provides expanded,
                            LocalMenuBackdropHost provides menuBackdropHost,
                            LocalGlasmioTopBarAnchorSide provides null,
                            LocalBottomControlContact provides null,
                            LocalMenuItemColumns provides if (reserveCheckmarkSpace) {
                                MenuItemColumns(checks = true, icons = columns?.icons ?: true)
                            } else columns,
                        ) {
                            if (!resolvedFullScreen || resolvedFullScreenMenuOffset != null) {
                                GlasmioContextMenu(
                                    visible = true,
                                    modifier = if (resolvedFullScreen) {
                                        Modifier.absoluteOffset { resolvedFullScreenMenuOffset ?: IntOffset.Zero }
                                    } else Modifier,
                                    backdrop = backdrop,
                                    animationProgress = if (usesMorph) 1f else progress.value,
                                    transformOriginProgress = if (usesMorph) 1f else 0f,
                                    menuAlpha = if (usesMorph) 1f else visibilityProgress,
                                    contentAlpha = 1f,
                                    shadowAlpha = 1f,
                                    opensAbove = opensAbove,
                                    itemCount = itemCount,
                                    heightOverride = menuHeight,
                                    menuScale = menuScale,
                                    exportChildBackdrop = exportChildBackdrop,
                                    initialTransformOrigin = if (popoverMotion || expandFromAnchor != null) {
                                        val horizontalPivot = if (popoverMotion) {
                                            val inset = (PopoverPointerInset / resolvedMenuWidth).coerceIn(0f, 0.5f)
                                            anchorFractionX.coerceIn(inset, 1f - inset)
                                        } else anchorFractionX
                                        val tipDepth = if (popoverMotion) PopoverPointerDepth / menuHeight else 0f
                                        TransformOrigin(horizontalPivot, if (opensAbove) 1f + tipDepth else -tipDepth)
                                    } else null,
                                    menuWidth = resolvedMenuWidth,
                                    onMenuBoundsChanged = onMenuBoundsChanged,
                                    morphMotion = liquidMotion.takeIf { usesMorph },
                                    morphSourceAcquired = sourceAnchor.isAcquired,
                                    morphSourcePortal = sourceAnchor.portal.takeUnless { sourceAnchor.closesToOriginalCenter },
                                    morphSourceHasGlassBackground = sourceAnchor.sourceHasGlassBackground && !sourceAnchor.closesToOriginalCenter,
                                    morphSourceMaterial = sourceAnchor.sourceMaterial,
                                    morphSourceFrostRadius = sourceAnchor.sourceFrostRadius,
                                    morphSourceMaterialPaint = sourceAnchor.sourceMaterialPaint,
                                    morphSourceMaterialEffect = sourceAnchor.sourceMaterialEffect,
                                    morphSourceUsesShadowLift = sourceAnchor.sourceUsesShadowLift,
                                    morphSourceUsesInnerShadows = sourceAnchor.sourceUsesInnerShadows,
                                    morphSourceNativeMaterial = sourceAnchor.sourceNativeMaterial,
                                    morphSourceBackdrop = sourceAnchor.sourceBackdrop,
                                    popoverMotion = popoverMotion,
                                    morphShaderPrograms = sourceAnchor.shaderPrograms,
                                    onMorphReady = { target ->
                                        if (usesMorph) measuredMorphTarget = target
                                        surfaceReady = true
                                    },
                                ) { childBackdrop ->
                                    content(childBackdrop) { dismissPopup() }
                                }
                                if (usesMorph && sourceAnchor.isAcquired && liquidMotion.initialized) {
                                    SideEffect { previewComposed = true }
                                }
                            }
                            overlayContent { visibilityProgress }
                        }
                    }
                }
            }
        }
    }
}
private suspend fun showMenuAnchorPreview(sourceView: View, popupView: View, anchor: GlasmioMenuAnchorState) {
    withTimeoutOrNull(250L) {
        if (Build.VERSION.SDK_INT >= 34 && syncMenuAnchorWindows(sourceView, popupView) {
                Snapshot.withMutableSnapshot { anchor.hideLiveSource() }
                popupView.alpha = 1f
            }
        ) return@withTimeoutOrNull
        awaitMenuWindowFrame(popupView) { popupView.alpha = 1f }
    }
    Snapshot.withMutableSnapshot { anchor.hideLiveSource() }
}
private suspend fun restoreMenuAnchor(sourceView: View, popupView: View, anchor: GlasmioMenuAnchorState) {
    withTimeoutOrNull(250L) {
        if (Build.VERSION.SDK_INT >= 34 && syncMenuAnchorWindows(sourceView, popupView) {
                Snapshot.withMutableSnapshot { anchor.restoreLiveSource() }
                popupView.alpha = 0f
            }
        ) return@withTimeoutOrNull
        awaitMenuWindowFrame(sourceView) { Snapshot.withMutableSnapshot { anchor.restoreLiveSource() } }
    }
    popupView.alpha = 0f
}
private suspend fun awaitMenuWindowFrame(view: View, update: () -> Unit) {
    val tree = view.viewTreeObserver
    val handler = view.handler
    if (handler == null || !view.isShown || !view.isHardwareAccelerated || !tree.isAlive) {
        update()
        return
    }
    suspendCancellableCoroutine { continuation ->
        val committed = Runnable { continuation.resume(Unit) }
        tree.registerFrameCommitCallback(committed)
        continuation.invokeOnCancellation {
            handler.post { if (tree.isAlive) tree.unregisterFrameCommitCallback(committed) }
        }
        update()
        view.invalidate()
    }
}
@RequiresApi(34)
private suspend fun syncMenuAnchorWindows(sourceView: View, popupView: View, handoff: () -> Unit): Boolean {
    if (!sourceView.isShown || !popupView.isShown || sourceView.rootView === popupView.rootView) return false
    val sourceSurface = sourceView.rootSurfaceControl ?: return false
    val popupSurface = popupView.rootSurfaceControl ?: return false
    return suspendCancellableCoroutine { continuation ->
        val sync = SurfaceSyncGroup("GlasmioMenuAnchor")
        try {
            if (sync.add(sourceSurface, null) && sync.add(popupSurface, null)) {
                SurfaceControl.Transaction().use { transaction ->
                    transaction.addTransactionCommittedListener(sourceView.context.mainExecutor) {
                        continuation.resume(true)
                    }
                    sync.addTransaction(transaction)
                }
                handoff()
                popupView.invalidate()
            } else continuation.resume(false)
            sourceView.invalidate()
        } finally {
            sync.markSyncReady()
        }
    }
}
@Composable
private fun StableMenuPopup(
    popupPositionProvider: PopupPositionProvider,
    onDismissRequest: () -> Unit,
    properties: PopupProperties,
    content: @Composable () -> Unit,
) {
    Popup(
        popupPositionProvider = popupPositionProvider,
        onDismissRequest = onDismissRequest,
        properties = properties,
        content = content,
    )
}
@Composable
fun GlasmioMenuItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    systemName: String? = null,
    destructive: Boolean = false,
    backdrop: Backdrop = LocalGlassBackdrop.current,
    enabled: Boolean = true,
    iconTint: Color? = null,
    fontWeight: FontWeight? = null,
    subtitle: String? = null,
    rowHeight: androidx.compose.ui.unit.Dp? = null,
    reserveIconSpace: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    GlasmioMenuItem(
        title = title,
        onClick = onClick,
        checked = null,
        modifier = modifier,
        systemName = systemName,
        destructive = destructive,
        backdrop = backdrop,
        enabled = enabled,
        iconTint = iconTint,
        fontWeight = fontWeight,
        subtitle = subtitle,
        rowHeight = rowHeight,
        reserveIconSpace = reserveIconSpace,
        trailing = trailing,
    )
}
@Composable
fun GlasmioMenuItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    systemName: String? = null,
    destructive: Boolean = false,
    backdrop: Backdrop = LocalGlassBackdrop.current,
    enabled: Boolean = true,
    iconTint: Color? = null,
    fontWeight: FontWeight? = null,
    subtitle: String? = null,
    rowHeight: androidx.compose.ui.unit.Dp? = null,
    icon: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)? = null,
) = GlasmioMenuItem(
    title = title,
    onClick = onClick,
    modifier = modifier,
    systemName = systemName,
    destructive = destructive,
    backdrop = backdrop,
    enabled = enabled,
    iconTint = iconTint,
    fontWeight = fontWeight,
    subtitle = subtitle,
    rowHeight = rowHeight,
    icon = icon,
    checked = null,
    trailing = trailing,
)
@Composable
fun GlasmioMenuItem(
    title: String,
    onClick: () -> Unit,
    checked: Boolean?,
    modifier: Modifier = Modifier,
    systemName: String? = null,
    destructive: Boolean = false,
    backdrop: Backdrop = LocalGlassBackdrop.current,
    enabled: Boolean = true,
    iconTint: Color? = null,
    fontWeight: FontWeight? = null,
    subtitle: String? = null,
    rowHeight: androidx.compose.ui.unit.Dp? = null,
    icon: (@Composable () -> Unit)? = null,
    reserveIconSpace: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val interactive = LocalIosPopupMenuInteractive.current
    val longPressEnabled = LocalMenuItemLongPressEnabled.current
    val highlight = rememberMenuItemHighlight()
    val clickModifier = if (interactive && enabled) {
        val click = Modifier.clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
        if (!longPressEnabled) click.then(highlight.gestureModifier)
        else {
            val longClick = {
                highlight.endPress()
                onClick()
            }
            click.semantics { onLongClick { longClick(); true } }.menuLongPressTarget(highlight, longClick)
        }
    } else Modifier
    MenuItemRow(
        modifier = modifier,
        height = rowHeight ?: menuItemHeight(DefaultMenuItemHeight, title, subtitle),
        behavior = Modifier
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
            .semantics(mergeDescendants = true) {
                if (!enabled) disabled()
                if (checked != null) selected = checked
            }
            .menuDragTarget(interactive && enabled, onClick, Capsule()) { highlight.pressProgress }
            .then(clickModifier),
    ) {
        val columns = LocalMenuItemColumns.current
        if (checked != null || columns?.checks == true) {
            Box(Modifier.width(MenuItemCheckWidth).clearAndSetSemantics {}, contentAlignment = Alignment.CenterStart) {
                if (checked == true) by.sss.shouhunxiaogui.Glyph("check", LocalGlassColors.current.accent, 17.dp)
            }
            Spacer(Modifier.width(MenuItemCheckSpacing))
        }
        if (columns?.icons != false && (reserveIconSpace || icon != null || systemName != null)) {
            Box(Modifier.width(MenuItemIconSize).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
                if (icon != null) {
                    icon()
                } else if (systemName != null) {
                    by.sss.shouhunxiaogui.Glyph(systemName, iconTint ?: if (destructive) LocalGlassColors.current.destructive else LocalGlassColors.current.content, MenuItemIconSize)
                }
            }
            Spacer(Modifier.width(12.dp))
        }
        MenuItemLabels(title, Modifier.weight(1f), subtitle, fontWeight, destructive)
        trailing?.invoke()
    }
}
@Composable
fun GlasmioMenuSwitchItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    MenuItemRow(
        modifier = modifier,
        height = menuItemHeight(DefaultMenuItemHeight, title, subtitle = null),
        behavior = Modifier.graphicsLayer { alpha = if (enabled) 1f else 0.45f },
    ) {
        MenuItemLabels(title, Modifier.weight(1f))
        GlasmioSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.semantics { contentDescription = title },
            enabled = enabled && LocalIosPopupMenuInteractive.current,
        )
    }
}
@Composable
private fun MenuItemRow(
    modifier: Modifier,
    height: Dp,
    behavior: Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier.fillMaxWidth().height(height).then(behavior).padding(horizontal = MenuItemHorizontalInset),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
@Composable
private fun MenuItemLabels(
    title: String,
    modifier: Modifier,
    subtitle: String? = null,
    fontWeight: FontWeight? = null,
    destructive: Boolean = false,
) {
    val colors = LocalGlassColors.current
    Column(modifier) {
        val titleStyle = LocalMenuItemTitleStyle.current
        val titleColor = if (destructive) colors.destructive else colors.content
        val maxLines = if ('\n' in title) 2 else 1
        if (titleStyle == null) {
            Text(title, style = IosTypography.body, fontWeight = fontWeight, maxLines = maxLines,
                overflow = TextOverflow.Ellipsis, color = titleColor)
        } else {
            val labelStyle = if (fontWeight == null) titleStyle else {
                titleStyle.copy(textStyle = titleStyle.textStyle.copy(fontWeight = fontWeight))
            }
            MenuLabel(title, labelStyle, titleColor, maxLines)
        }
        subtitle?.let {
            Text(
                it, style = MaterialTheme.typography.bodySmall,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = colors.secondaryContent,
            )
        }
    }
}
internal fun menuItemHeight(base: androidx.compose.ui.unit.Dp, title: String, subtitle: String?): androidx.compose.ui.unit.Dp =
    base + (if (subtitle != null) 12.dp else 0.dp) + (if ('\n' in title) 20.dp else 0.dp)
internal fun Density.paddedMenuHeight(contentHeightPx: Int): Dp =
    (contentHeightPx + 2 * 10.dp.roundToPx()).toDp()
internal fun menuContentHeight(
    rowHeights: List<androidx.compose.ui.unit.Dp>,
    separatorCount: Int,
    separatorHeight: androidx.compose.ui.unit.Dp = MenuSeparatorHeight,
): androidx.compose.ui.unit.Dp =
    20.dp + rowHeights.fold(0.dp) { total, height -> total + height } + separatorHeight * separatorCount
internal val PassivePopupProperties = PopupProperties(
    flags = android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
        android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
    dismissOnBackPress = false,
    dismissOnClickOutside = false,
    excludeFromSystemGesture = false,
)
internal val PopoverPointerDepth = 9.dp
internal val PopoverPointerInset = 16.dp
internal fun popoverMotionSpring(expanded: Boolean) = spring<Float>(
    dampingRatio = if (expanded) 0.8f else 0.85f,
    stiffness = if (expanded) 332f else 284f,
    visibilityThreshold = 0.002f,
)

internal fun popoverMotionScale(progress: Float): Float = 0.02f + 0.98f * progress
