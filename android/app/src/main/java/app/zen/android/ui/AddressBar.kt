package app.zen.android.ui

import androidx.compose.ui.platform.LocalDensity

import androidx.compose.animation.core.LinearEasing

import androidx.compose.ui.geometry.isSpecified

import androidx.compose.foundation.layout.widthIn

import androidx.compose.foundation.layout.BoxWithConstraints

import kotlinx.coroutines.delay

import kotlinx.coroutines.launch

import androidx.compose.animation.core.FastOutSlowInEasing

import androidx.compose.animation.core.Animatable

import app.zen.android.browser.PageRequest
import app.zen.android.browser.SiteUsage

import androidx.compose.material3.OutlinedButton

import androidx.compose.material3.Button

import androidx.compose.material3.Switch

import android.net.Uri

import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import app.zen.android.browser.NativeApp
import app.zen.android.browser.AppLinks
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import app.zen.android.browser.UrlInput
import app.zen.android.sync.TabItem
import kotlin.math.abs

/** Height of the bar while typing: a little taller than at rest, like desktop's open urlbar. */
val EditBarHeight = 64.dp

/** At rest the bar leaves this share of the screen width free on each side. */
const val BarSideInset = 0.05f

/** Left-edge insets (cutout, landscape navigation bar) the vertical bar sits over. */
val SideBarInsets: WindowInsets
    @Composable get() = WindowInsets.displayCutout.union(WindowInsets.navigationBars).only(WindowInsetsSides.Start)

/**
 * The floating bar. Editing the URL and the new-tab search are the same bar
 * morphing into its docked, taller form above the keyboard. In landscape it
 * rests as a vertical strip on the left edge and only the docked form slides
 * up while typing.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BottomChrome(
    vm: BrowserViewModel,
    editing: Boolean,
    onEditingChange: (Boolean) -> Unit,
    onSidebar: () -> Unit,
    recents: RecentsMenu,
    swipe: PageSwipe,
    menu: BarMenuState,
    landscape: Boolean,
    edgeColor: Color,
    modifier: Modifier,
) {
    val searching = vm.launcherOpen
    val finding = vm.findQuery != null
    val typing = editing || searching
    val active = typing || finding
    val focusManager = LocalFocusManager.current

    fun finish() {
        onEditingChange(false)
        vm.closeLauncher()
        vm.clearSuggestions()
        focusManager.clearFocus()
    }

    // Hiding the keyboard (back gesture, keyboard button) is how a phone says "blur".
    val imeVisible = WindowInsets.isImeVisible
    var imeSeen by remember { mutableStateOf(false) }
    LaunchedEffect(typing, imeVisible) {
        when {
            !typing -> imeSeen = false
            imeVisible -> imeSeen = true
            imeSeen -> {
                imeSeen = false
                finish()
            }
        }
    }

    // A web page's own text field took the keyboard: the bar steps aside with it. The bar's own keyboard,
    // still sliding away after editing ends, must not count, or the bar would blink out and back.
    val barKeyboard = remember { BooleanArray(1) }
    if (active && imeVisible) barKeyboard[0] = true
    if (!imeVisible) barKeyboard[0] = false
    val webKeyboard = imeVisible && !active && !barKeyboard[0]
    // Docks only once the keyboard is really up, so the bar never drops to the screen edge while waiting for it.
    val dock by animateFloatAsState(if (active && imeVisible) 1f else 0f, spring(dampingRatio = 0.9f, stiffness = 420f), label = "dock")
    Box(modifier.fillMaxSize()) {
        // Covers the whole screen from the first frame, whatever the bar's own width, and stays up without any suggestion.
        AnimatedVisibility(typing, enter = fadeIn(tween(120)), exit = fadeOut(tween(160))) {
            SuggestionsPanel(vm, inNewTab = searching, dock = if (landscape) 1f else dock) { onEditingChange(false) }
        }
        if (landscape) {
            AnimatedVisibility(
                visible = !active && !webKeyboard,
                modifier = Modifier.align(Alignment.CenterStart),
                enter = slideInHorizontally(spring(dampingRatio = 0.9f, stiffness = 420f)) { -it },
                exit = slideOutHorizontally(tween(160)) { -it },
            ) {
                SideBar(vm, edgeColor, onEdit = { onEditingChange(true) }, onSidebar, recents, menu)
            }
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedVisibility(
                visible = active || (!landscape && vm.chromeVisible && !webKeyboard),
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                AddressBar(vm, typing, searching, finding, if (landscape) 1f else dock, ::finish, { onEditingChange(true) }, onSidebar, recents, swipe, menu)
            }
        }
    }
}

@Composable
private fun AddressBar(
    vm: BrowserViewModel,
    editing: Boolean,
    searching: Boolean,
    finding: Boolean,
    dock: Float,
    onCancel: () -> Unit,
    onEdit: () -> Unit,
    onSidebar: () -> Unit,
    recents: RecentsMenu,
    swipe: PageSwipe,
    menu: BarMenuState,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val focus = remember { FocusRequester() }
    var field by remember { mutableStateOf(TextFieldValue("")) }
    val onSurface = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary

    fun done() {
        vm.clearSuggestions()
        focusManager.clearFocus()
        onCancel()
    }

    val top = lerp(BarMargin, 0.dp, dock)
    val bottom = lerp(barBottomMargin(), 0.dp, dock)
    val topCorner = lerp(26.dp, 14.dp, dock)
    val bottomCorner = lerp(26.dp, 0.dp, dock)

    GlassSurface(
        modifier = Modifier
            .padding(top = top, bottom = bottom)
            .fillMaxWidth(1f - 2 * BarSideInset * (1f - dock))
            .height(lerp(BarHeight, EditBarHeight, dock)),
        shape = RoundedCornerShape(topStart = topCorner, topEnd = topCorner, bottomStart = bottomCorner, bottomEnd = bottomCorner),
        tint = if (vm.privateMode) PrivateBar else null,
        solidity = dock,
    ) {
        if (!editing && !finding) LoadLine(vm.loading, vm.progress, accent, Modifier.align(Alignment.BottomCenter))
        Row(Modifier.fillMaxSize().padding(horizontal = lerp(0.dp, 6.dp, dock)), verticalAlignment = Alignment.CenterVertically) {
            if (finding) {
                FindContent(vm)
            } else if (editing) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    if (vm.privateMode) {
                        PrivateDisc("search-glass", null)
                    } else {
                        Icon(zenIcon("search-glass"), null, Modifier.size(18.dp), tint = onSurface.copy(alpha = 0.7f))
                    }
                }
                LaunchedEffect(searching) {
                    field = if (searching) TextFieldValue("") else TextFieldValue(vm.url, TextRange(0, vm.url.length))
                }
                // The keyboard waits until the welcome screen is gone.
                LaunchedEffect(searching, vm.showWelcome) {
                    if (!vm.launcherFromBack && !vm.showWelcome) focus.requestFocus()
                }
                BasicTextField(
                    value = field,
                    onValueChange = {
                        field = it
                        vm.suggest(it.text)
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = onSurface),
                    cursorBrush = SolidColor(accent),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go, autoCorrectEnabled = false),
                    keyboardActions = KeyboardActions(onGo = {
                        if (searching) vm.launch(field.text) else vm.navigate(field.text)
                        done()
                    }),
                    modifier = Modifier.weight(1f).focusRequester(focus).onFocusChanged { if (it.isFocused) vm.searchFieldFocused() },
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (field.text.isEmpty()) Text(if (searching) "Search…" else "Search or enter address", color = onSurface.copy(alpha = 0.5f))
                            inner()
                        }
                    },
                )
                if (!searching && vm.hasPage) {
                    BarButton(onClick = {
                        copyToClipboard(context, vm.url)
                        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                        vm.message = "Link copied"
                        done()
                    }) {
                        Icon(zenIcon("link"), "Copy link", Modifier.size(18.dp), tint = onSurface)
                    }
                }
                BarButton(onClick = {
                    if (field.text.isEmpty()) {
                        done()
                    } else {
                        field = TextFieldValue("")
                        vm.suggest("")
                    }
                }) {
                    Icon(zenIcon("close"), "Clear", Modifier.size(16.dp), tint = onSurface)
                }
            } else {
                SidebarButton(vm, onSidebar, recents)
                SwipingIdentity(
                    vm,
                    swipe,
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pageSwipe(vm, swipe)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onEdit() },
                )
                NewTabButton(vm)
                MenuButton(menu, badge = vm.update != null)
            }
        }
    }
}

/**
 * Landscape resting bar: a full-height strip on the left edge, painted like
 * the status bar (the page's own colour), title running sideways and icons
 * upright. Its content turns light or dark to stay readable on that colour.
 */
@Composable
private fun SideBar(vm: BrowserViewModel, color: Color, onEdit: () -> Unit, onSidebar: () -> Unit, recents: RecentsMenu, menu: BarMenuState) {
    val content = if (color.isLight()) Color(0xFF1A1A1E) else Color.White
    MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(onSurface = content)) {
        Column(
            Modifier
                .fillMaxHeight()
                .background(color)
                .windowInsetsPadding(SideBarInsets)
                .statusBarsPadding()
                .navigationBarsPadding()
                .width(BarHeight)
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SidebarButton(vm, onSidebar, recents)
            if (vm.hasPage) SiteIdentity(vm.url, vm.secure, Modifier.padding(bottom = 6.dp), vm.loading, vm.reloading, vm::openSiteInfo)
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onEdit() },
                contentAlignment = Alignment.Center,
            ) {
                TitleLabel(vm.title.ifBlank { UrlInput.display(vm.url) }, Modifier.sideways())
            }
            NewTabButton(vm)
            MenuButton(menu, badge = vm.update != null, landscape = true)
        }
    }
}

/** Lays the content out rotated a quarter turn counter-clockwise, so it reads bottom to top. */
private fun Modifier.sideways(): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(
        Constraints(minWidth = constraints.minHeight, maxWidth = constraints.maxHeight, minHeight = constraints.minWidth, maxHeight = constraints.maxWidth),
    )
    layout(placeable.height, placeable.width) {
        placeable.placeWithLayer(-(placeable.width - placeable.height) / 2, (placeable.width - placeable.height) / 2) { rotationZ = -90f }
    }
}

/** Horizontal drags walk the tabs with a full-page slide; an upward flick opens the new-tab search. */
private fun Modifier.pageSwipe(vm: BrowserViewModel, swipe: PageSwipe): Modifier = pointerInput(vm.activeTab) {
    val tracker = VelocityTracker()
    var total = Offset.Zero
    var horizontal: Boolean? = null
    detectDragGestures(
        onDragStart = {
            tracker.resetTracking()
            total = Offset.Zero
            horizontal = null
        },
        onDrag = { change, amount ->
            change.consume()
            tracker.addPosition(change.uptimeMillis, change.position)
            total += amount
            if (horizontal == null) horizontal = abs(total.x) >= abs(total.y)
            if (horizontal == true) swipe.drag(amount.x)
        },
        onDragEnd = {
            when (horizontal) {
                true -> swipe.release(tracker.calculateVelocity().x)
                false -> if (total.y < -48.dp.toPx()) vm.openLauncher()
                null -> Unit
            }
        },
        onDragCancel = { if (horizontal == true) swipe.release(0f) },
    )
}

/**
 * Favicon and title of the tab, riding along with the page while the bar is
 * swiped: the neighbour tab's identity slides in from the side it comes from.
 */
@Composable
private fun SwipingIdentity(vm: BrowserViewModel, swipe: PageSwipe, modifier: Modifier) {
    var slot by remember { mutableIntStateOf(1) }
    val shift = if (swipe.incoming) 0f else swipe.shift.value
    val offset = shift * slot / swipe.widthPx
    val neighbor = when {
        shift > 0f -> vm.neighbor(-1)?.let { it to offset - slot }
        shift < 0f -> vm.neighbor(1)?.let { it to offset + slot }
        else -> null
    }
    Box(modifier.clipsTitles().onSizeChanged { slot = it.width.coerceAtLeast(1) }, contentAlignment = Alignment.CenterStart) {
        Identity(
            vm.url,
            vm.secure,
            vm.title.ifBlank { UrlInput.display(vm.url) }.ifEmpty { "Search or enter address" },
            showIcon = vm.hasPage,
            loading = false,
            spinning = vm.reloading,
            onIcon = vm::openSiteInfo,
            modifier = Modifier.graphicsLayer {
                translationX = offset
                alpha = 1f - (kotlin.math.abs(offset) / slot).coerceIn(0f, 1f)
            },
        )
        neighbor?.let { (tab, x) ->
            Identity(
                tab.url,
                secure = !tab.url.startsWith("http:"),
                tab.title.ifBlank { UrlInput.display(tab.url) },
                showIcon = true,
                modifier = Modifier.graphicsLayer {
                    translationX = x
                    alpha = 1f - (kotlin.math.abs(x) / slot).coerceIn(0f, 1f)
                },
            )
        }
    }
}

/** Titles sliding past are cut at the slot's edges, with room at the start for the favicon's round ripple. */
private fun Modifier.clipsTitles(): Modifier = drawWithContent {
    val room = (BarRippleRadius - 11.dp).toPx()
    clipRect(left = -room) { this@drawWithContent.drawContent() }
}

@Composable
private fun Identity(url: String, secure: Boolean, title: String, showIcon: Boolean, modifier: Modifier, loading: Boolean = false, spinning: Boolean = false, onIcon: (() -> Unit)? = null) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (showIcon) SiteIdentity(url, secure, Modifier.padding(end = 7.dp), loading, spinning, onIcon)
        TitleLabel(title, Modifier)
    }
}

@Composable
private fun TitleLabel(title: String, modifier: Modifier) {
    Text(
        text = title,
        modifier = modifier,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

val SecureGreen = Color(0xFF2EB872)

/** The page's favicon with a small lock: green and closed on HTTPS, red and open otherwise. */
@Composable
private fun SiteIdentity(url: String, secure: Boolean, modifier: Modifier = Modifier, loading: Boolean = false, spinning: Boolean = false, onClick: (() -> Unit)? = null) {
    val web = url.startsWith("http")
    val safe = !web || secure
    val tap = if (onClick != null && web) {
        Modifier.barPress().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClickLabel = "Site settings", onClick = onClick)
    } else {
        Modifier
    }
    Box(modifier.then(tap).size(22.dp), contentAlignment = Alignment.Center) {
        Favicon(url, null, BarIconSize, loading = loading, spinning = spinning)
        if (web) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 3.dp, y = 3.dp)
                    .size(13.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (safe) SecureGreen else MaterialTheme.colorScheme.error),
                contentAlignment = Alignment.Center,
            ) {
                Icon(zenIcon(if (safe) "security" else "security-broken"), if (safe) "Secure" else "Not secure", Modifier.size(8.dp), tint = Color.White)
            }
        }
    }
}

/** Tap opens the sidebar; holding it shows recent tabs, and sliding onto one then lifting the finger opens it (like iOS). */
@Composable
private fun SidebarButton(vm: BrowserViewModel, onSidebar: () -> Unit, recents: RecentsMenu) {
    val haptics = LocalHapticFeedback.current
    var origin by remember { mutableStateOf(Offset.Zero) }
    Box(
        Modifier
            .size(sidebarButtonWidth(vm.privateMode), 48.dp)
            .barPress()
            .clip(RoundedCornerShape(24.dp))
            .onGloballyPositioned { origin = it.positionInRoot() }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    var lifted = false
                    val tapped = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                        val up = waitForUpOrCancellation()
                        lifted = true
                        up != null
                    }
                    if (lifted) {
                        if (tapped == true) onSidebar()
                        return@awaitEachGesture
                    }
                    val items = vm.recentTabs()
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (items.isEmpty()) {
                        onSidebar()
                        return@awaitEachGesture
                    }
                    recents.show(items)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.first()
                        change.consume()
                        if (recents.hover(origin + change.position)) haptics.performHapticFeedback(MenuHoverTick)
                        if (!change.pressed) break
                    }
                    recents.release()?.let { vm.selectTab(it) }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (vm.privateMode) {
            PrivateDisc("privateBrowsing", "Private tabs")
        } else {
            Icon(zenIcon("sidebar"), "Spaces", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/** Private mode's mark in the bar: a white glyph on a purple disc, so the black bar never passes for the normal one. */
@Composable
fun PrivateDisc(icon: String, description: String?) {
    Box(Modifier.size(36.dp).background(PrivatePurple, CircleShape), contentAlignment = Alignment.Center) {
        Icon(zenIcon(icon), description, Modifier.size(20.dp), tint = Color.White)
    }
}

class RecentsMenu {
    var items by mutableStateOf<List<TabItem>>(emptyList())
        private set
    var open by mutableStateOf(false)
        private set
    var hovered by mutableStateOf<String?>(null)
        private set
    val bounds = mutableMapOf<String, Rect>()

    fun show(list: List<TabItem>) {
        bounds.clear()
        items = list
        hovered = null
        open = true
    }

    /** Returns true when the finger moved onto a different tab. */
    fun hover(point: Offset): Boolean {
        val id = bounds.entries.firstOrNull { it.value.contains(point) }?.key
        val changed = id != null && id != hovered
        hovered = id
        return changed
    }

    fun release(): TabItem? {
        open = false
        return items.firstOrNull { it.id == hovered }
    }
}

private val SitePopoverWidth = 290.dp

/** The bar's favicon centre from its start: the sidebar button, then half the 22dp icon. */
private fun faviconCentre(privateMode: Boolean) = sidebarButtonWidth(privateMode) + 11.dp

/** Start tails count from the bottom; a distance past the top pins the tail to the popover's top, beside the strip's favicon. */
private val SiteTailAtTop = 4000.dp

private const val BackgroundFlightMillis = 800

/**
 * A link opened in the background: the link menu turns into a small preview of the new tab, shrinks, then slides
 * off to the right, where the next tab lives.
 */
@Composable
fun BackgroundTabFlight(vm: BrowserViewModel) {
    val progress = remember { Animatable(1f) }
    var url by remember { mutableStateOf("") }
    var from by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }
    // Starts at the current count, so a rotation (which rebuilds the screen) never replays it.
    var seen by remember { mutableIntStateOf(vm.backgroundOpens) }
    LaunchedEffect(vm.backgroundOpens) {
        if (vm.backgroundOpens == seen) return@LaunchedEffect
        seen = vm.backgroundOpens
        url = vm.lastBackgroundUrl
        from = vm.contextMenuBounds
        progress.snapTo(0f)
        progress.animateTo(1f, tween(BackgroundFlightMillis, easing = LinearEasing))
    }
    if (progress.value >= 1f || from.isEmpty) return
    var origin by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() }) {
        val screenWidth = constraints.maxWidth.toFloat()
        val t = progress.value
        fun phase(start: Float, end: Float) = FastOutSlowInEasing.transform(((t - start) / (end - start)).coerceIn(0f, 1f))
        val morph = phase(0f, 0.35f)
        val shrink = phase(0.2f, 0.6f)
        val slide = phase(0.5f, 1f)
        Surface(
            Modifier
                .offset { androidx.compose.ui.unit.IntOffset((from.left - origin.x).toInt(), (from.top - origin.y).toInt()) }
                .size(with(density) { from.width.toDp() }, with(density) { from.height.toDp() })
                .graphicsLayer {
                    val s = 1f - 0.5f * shrink
                    scaleX = s
                    scaleY = s
                    translationX = (screenWidth - from.left + origin.x) * slide
                },
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = 16.dp,
        ) {
            Box {
                // The menu's own header, fading out as the page preview takes over.
                Text(
                    url,
                    Modifier.padding(horizontal = 20.dp, vertical = 18.dp).graphicsLayer { alpha = 1f - morph },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                PagePreview(url, Modifier.graphicsLayer { alpha = morph })
            }
        }
    }
}

/** A sketch of a page still loading: its site, then grey lines where the text will be. */
@Composable
private fun PagePreview(url: String, modifier: Modifier) {
    val line = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Favicon(url, null, 24.dp)
            Text(
                UrlInput.display(url),
                Modifier.padding(start = 12.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        listOf(1f, 0.92f, 0.97f, 0.6f).forEach { width ->
            Box(Modifier.padding(top = 14.dp).fillMaxWidth(width).height(10.dp).clip(RoundedCornerShape(5.dp)).background(line))
        }
    }
}

/** Tapping the favicon shows what the site may do here, like desktop's site panel. */
@Composable
fun SitePopover(vm: BrowserViewModel, landscape: Boolean, modifier: Modifier) {
    fun close() {
        vm.siteInfoOpen = false
    }
    LaunchedEffect(vm.url) { close() }
    val ask = vm.requests.current as? PageRequest.Permission
    if (vm.siteInfoOpen) {
        androidx.activity.compose.BackHandler { close() }
        Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { close() })
    }
    AnimatedVisibility(
        vm.siteInfoOpen || ask != null,
        modifier = modifier,
        enter = scaleIn(spring(dampingRatio = 0.8f, stiffness = 1000f), initialScale = 0.7f, transformOrigin = TransformOrigin(0.15f, 1f)) + fadeIn(tween(80)),
        exit = scaleOut(tween(90), targetScale = 0.85f, transformOrigin = TransformOrigin(0.15f, 1f)) + fadeOut(tween(90)),
    ) {
        val bubble = if (landscape) BubbleShape(TailSide.Start, SiteTailAtTop) else BubbleShape(TailSide.Bottom, SitePopoverWidth - faviconCentre(vm.privateMode))
        Surface(
            Modifier.width(SitePopoverWidth),
            shape = bubble,
            color = if (vm.privateMode) PrivateBar else MaterialTheme.colorScheme.surfaceContainerHigh,
            border = if (vm.privateMode) PrivateRim else null,
            contentColor = if (vm.privateMode) Color.White else MaterialTheme.colorScheme.onSurface,
            shadowElevation = 14.dp,
        ) {
            val muted = LocalContentColor.current.copy(alpha = 0.6f)
            Column(Modifier.padding(bubble.contentPadding).verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
                if (ask != null) {
                    PermissionAsk(ask) { vm.requests.resolved() }
                    if (!vm.siteInfoOpen) return@Column
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                }
                Row(Modifier.padding(horizontal = 18.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    SiteIdentity(vm.url, vm.secure)
                    Column(Modifier.padding(start = 14.dp)) {
                        Text(Uri.parse(vm.url).host.orEmpty(), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            if (vm.secure) "Connection secure" else "Connection not secure",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (vm.secure) SecureGreen else MaterialTheme.colorScheme.error,
                        )
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                Text("Permissions", Modifier.padding(horizontal = 18.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium, color = muted)
                if (vm.sitePermissions.isEmpty()) {
                    Text("This site asks before using anything.", Modifier.padding(horizontal = 18.dp, vertical = 6.dp), style = MaterialTheme.typography.bodyMedium, color = muted)
                }
                vm.sitePermissions.forEach { row ->
                    Row(
                        Modifier.fillMaxWidth().clickable { vm.setSitePermission(row, !row.allowed) }.padding(horizontal = 18.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(row.label, style = MaterialTheme.typography.bodyLarge)
                            Text(if (row.allowed) "Allowed" else "Blocked", style = MaterialTheme.typography.bodySmall, color = muted)
                        }
                        Switch(row.allowed, { vm.setSitePermission(row, it) })
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                @Composable
                fun Action(label: String, icon: String, tint: Color = Color.Unspecified, subtitle: String? = null, closes: Boolean = true, run: () -> Unit) {
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            if (closes) close()
                            run()
                        }.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(zenIcon(icon), null, Modifier.size(18.dp), tint = if (tint == Color.Unspecified) LocalContentColor.current else tint)
                        Column(Modifier.padding(start = 16.dp)) {
                            Text(label, color = tint, style = MaterialTheme.typography.bodyLarge)
                            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = muted)
                        }
                    }
                }
                if (vm.sitePermissions.isNotEmpty()) {
                    Action("Reset permissions", "reload") { vm.sitePermissions.forEach { vm.setSitePermission(it, null) } }
                }
                // Stays open so the size can be seen dropping.
                Action(
                    "Clear cookies and site data",
                    "trash",
                    tint = MaterialTheme.colorScheme.error,
                    subtitle = vm.siteBytes?.let { "Uses ${SiteUsage.label(it)}" },
                    closes = false,
                ) { vm.clearSiteData() }
            }
        }
    }
}

/**
 * A site's request rides in the favicon's popover instead of a modal: the page stays usable,
 * and the answer is remembered so the site stops asking (changed later from the same popover).
 */
@Composable
private fun PermissionAsk(request: PageRequest.Permission, onDone: () -> Unit) {
    fun answer(allow: Boolean) {
        request.answer(allow, request.canRemember)
        onDone()
    }
    Column(Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
        Text(request.message, style = MaterialTheme.typography.bodyLarge)
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton({ answer(false) }, Modifier.weight(1f)) { Text("Block") }
            Button({ answer(true) }, Modifier.weight(1f)) { Text("Allow") }
        }
    }
}

@Composable
fun RecentsPopover(recents: RecentsMenu, modifier: Modifier) {
    AnimatedVisibility(
        recents.open,
        modifier = modifier,
        enter = scaleIn(spring(dampingRatio = 0.75f, stiffness = 500f), initialScale = 0.5f, transformOrigin = TransformOrigin(0.1f, 1f)) + fadeIn(tween(120)),
        exit = scaleOut(tween(140), targetScale = 0.7f, transformOrigin = TransformOrigin(0.1f, 1f)) + fadeOut(tween(140)),
    ) {
        Surface(
            Modifier.width(290.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 16.dp,
        ) {
            Column(Modifier.padding(6.dp)) {
                Text(
                    "Recent tabs",
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                // Newest sits at the bottom, right under the finger.
                recents.items.asReversed().forEach { tab ->
                    val hovered = recents.hovered == tab.id
                    val scale by animateFloatAsState(if (hovered) 1.03f else 1f, label = "recentScale")
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (hovered) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f) else Color.Transparent)
                            .onGloballyPositioned { recents.bounds[tab.id] = it.boundsInRoot() }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Favicon(tab.url, tab.icon, 18.dp)
                        Text(
                            tab.title,
                            Modifier.padding(start = 12.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (hovered) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppIcon(app: NativeApp) {
    val bitmap = remember(app.packageName) { app.icon?.toBitmap(64, 64)?.asImageBitmap() }
    if (bitmap != null) androidx.compose.foundation.Image(bitmap, null, Modifier.size(20.dp))
}

/** The bar's glyphs and the page favicon share one size, so the row reads evenly. */
val BarIconSize = 18.dp

/** Bar buttons keep a 48dp-tall touch target but sit closer together than Material's 48dp squares. */
private val BarButtonWidth = 46.dp

/** As wide as the bar is tall in private mode, so the icon's purple disc sits evenly in the bar's round end. */
private fun sidebarButtonWidth(privateMode: Boolean) = if (privateMode) BarHeight else BarButtonWidth

/** The landscape strip's "⋮" centre, above the menu's bottom (strip padding 4dp + half a button, minus the menu's 8dp lift). */
private val MenuTailFromBottom = 20.dp

class BarMenuState {
    var open by mutableStateOf(false)
    val select = SlideSelect()
}

/** "+" opens the new-tab search; holding it names it, like any icon-only button. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewTabButton(vm: BrowserViewModel) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above, 8.dp),
        tooltip = { PlainTooltip { Text("New tab") } },
        state = rememberTooltipState(),
    ) {
        BarButton(onClick = vm::openLauncher, width = BarButtonWidth) {
            Icon(zenIcon("plus"), "New tab", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/** Tap toggles the "⋮" menu; holding it opens the menu and the finger can slide onto an entry, like iOS. */
@Composable
private fun MenuButton(menu: BarMenuState, badge: Boolean, landscape: Boolean = false) {
    val haptics = LocalHapticFeedback.current
    var origin by remember { mutableStateOf(Offset.Zero) }
    val open by animateFloatAsState(if (menu.open) 1f else 0f, tween(160), label = "menuOpen")
    // In the floating bar the highlight sits in its rounded end, so its right corners share the bar's centre.
    val highlight = if (landscape) RoundedCornerShape(12.dp) else RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp, topEnd = BarHeight / 2 - 5.dp, bottomEnd = BarHeight / 2 - 5.dp)
    Box(
        Modifier
            .size(if (landscape) 48.dp else BarButtonWidth + 2.dp, 48.dp)
            .barPress()
            .padding(start = 3.dp, end = 5.dp, top = 3.dp, bottom = 3.dp)
            .clip(highlight)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f * open))
            .onGloballyPositioned { origin = it.positionInRoot() }
            .pointerInput(menu) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    var lifted = false
                    val tapped = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                        val up = waitForUpOrCancellation()
                        lifted = true
                        up != null
                    }
                    if (lifted) {
                        if (tapped == true) menu.open = !menu.open
                        return@awaitEachGesture
                    }
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    menu.select.reset()
                    menu.open = true
                    val moved = followHeldFinger(down.id, { origin }, menu.select, haptics)
                    val action = menu.select.take()
                    if (action != null) action() else if (moved) menu.open = false
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(zenIcon("menu"), if (badge) "More, update available" else "More", Modifier.size(18.dp).rotate(90f), tint = MaterialTheme.colorScheme.onSurface)
        if (badge) UpdateDot(Modifier.align(Alignment.Center).offset(x = 10.dp, y = (-7).dp))
    }
}

/** The "⋮" menu, anchored just above the bar (the system dropdown keeps a 48dp gap from screen edges). */
@Composable
fun BarMenu(vm: BrowserViewModel, menu: BarMenuState, landscape: Boolean, modifier: Modifier) {
    val context = LocalContext.current
    fun close() {
        menu.open = false
    }
    if (menu.open) {
        androidx.activity.compose.BackHandler { close() }
        Box(
            Modifier
                .fillMaxSize()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { close() },
        )
    }
    val highlight = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    val defaultBrowser = rememberDefaultBrowser()
    LaunchedEffect(menu.open) { if (menu.open) defaultBrowser.refresh() }
    var nativeApp by remember { mutableStateOf<NativeApp?>(null) }
    LaunchedEffect(menu.open, vm.url) {
        if (menu.open) nativeApp = withContext(Dispatchers.Default) { if (vm.hasPage) AppLinks.find(context, vm.url) else null }
    }
    val bubble = if (landscape) BubbleShape(TailSide.Start, MenuTailFromBottom) else BubbleShape(TailSide.Bottom, (BarButtonWidth + 2.dp) / 2)
    AnimatedVisibility(
        menu.open,
        modifier = modifier,
        enter = scaleIn(spring(dampingRatio = 0.8f, stiffness = 1000f), initialScale = 0.7f, transformOrigin = TransformOrigin(0.9f, 1f)) + fadeIn(tween(80)),
        exit = scaleOut(tween(90), targetScale = 0.85f, transformOrigin = TransformOrigin(0.9f, 1f)) + fadeOut(tween(90)),
    ) {
        Surface(
            Modifier.width(250.dp),
            shape = bubble,
            color = if (vm.privateMode) PrivateBar else MaterialTheme.colorScheme.surfaceContainerHigh,
            border = if (vm.privateMode) PrivateRim else null,
            contentColor = if (vm.privateMode) Color.White else MaterialTheme.colorScheme.onSurface,
            shadowElevation = 14.dp,
        ) {
            Column(Modifier.padding(bubble.contentPadding).verticalScroll(rememberScrollState()).padding(vertical = 6.dp)) {
                // A disabled entry is dimmed, ignores taps and slides, and leaves the menu open.
                @Composable
                fun Nav(icon: String, label: String, enabled: Boolean = true, action: () -> Unit) {
                    val run = {
                        close()
                        action()
                    }
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .then(if (enabled) Modifier.slideTarget(menu.select, label, run) else Modifier)
                            .background(if (enabled && menu.select.hovered == label) highlight else Color.Transparent)
                            // Still swallows the tap when disabled, so it never reaches the backdrop that closes the menu.
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = if (enabled) LocalIndication.current else null,
                            ) { if (enabled) run() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(zenIcon(icon), label, Modifier.size(18.dp).graphicsLayer { alpha = if (enabled) 1f else 0.3f })
                    }
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Nav("back", "Back", enabled = vm.canGoBack) { vm.goBack() }
                    Nav("forward", "Forward", enabled = vm.canGoForward) { vm.goForward() }
                    Nav(if (vm.loading) "close" else "reload", if (vm.loading) "Stop" else "Reload", enabled = vm.hasPage) { vm.reload() }
                    Nav("share", "Share", enabled = vm.hasPage) { share(context, vm.url) }
                }
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                @Composable
                fun Item(label: String, icon: String, leading: (@Composable () -> Unit)? = null, tint: Color = Color.Unspecified, action: () -> Unit) {
                    val run = {
                        close()
                        action()
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .slideTarget(menu.select, label, run)
                            .background(if (menu.select.hovered == label) highlight else Color.Transparent)
                            .clickable(onClick = run)
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val iconTint = if (tint == Color.Unspecified) LocalContentColor.current else tint
                        if (leading != null) Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) { leading() } else Icon(zenIcon(icon), null, Modifier.size(18.dp), tint = iconTint)
                        Text(label, Modifier.padding(start = 16.dp), color = tint, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                nativeApp?.let { app ->
                    Item("Open in ${app.label}", "", leading = { AppIcon(app) }) {
                        if (!AppLinks.open(context, vm.url, app)) vm.message = "${app.label} could not open this page"
                    }
                }
                Item("New private tab", "privateBrowsing") { vm.startPrivateBrowsing() }
                Item("Find in page", "search-page") { vm.startFind() }
                Item("Downloads", "downloads") { vm.openLibrary(LibraryTab.DOWNLOADS) }
                Item(if (vm.isDesktopMode()) "Mobile site" else "Desktop site", "screen") { vm.toggleDesktopMode() }
                Item("Settings", "settings") { vm.showSettings = true }
                // Last, so they sit right above the thumb that opened the menu.
                if (!defaultBrowser.isDefault) Item("Set as default browser", "open") { defaultBrowser.ask() }
                vm.update?.let { update ->
                    Item("Update to ${update.version}", "downloads", tint = UpdateOrange) { installUpdate(context, vm, update) }
                }
            }
        }
    }
}

@Composable
private fun SuggestionsPanel(vm: BrowserViewModel, inNewTab: Boolean, dock: Float, onDone: () -> Unit) {
    // The panel runs on behind the bar, in the bar's own colour, so the two read as one sheet.
    Surface(
        Modifier.fillMaxSize(),
        color = glassTopColor(if (vm.privateMode) PrivateBar else null),
        contentColor = if (vm.privateMode) Color.White else MaterialTheme.colorScheme.onSurface,
    ) {
        // The list ends right above the bar, which is still on its way down to the keyboard at first.
        val barSpace = lerp(BarMargin + BarHeight + barBottomMargin(), EditBarHeight, dock)
        // Best match sits at the bottom, right above the bar and the thumb.
        val reveal = remember { RevealGroup() }
        Box(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().padding(bottom = barSpace),
            contentAlignment = Alignment.BottomCenter,
        ) {
        AnimatedVisibility(
            visible = vm.privateMode && inNewTab && vm.suggestions.isEmpty(),
            modifier = Modifier.align(Alignment.Center),
            enter = fadeIn(tween(300)) + scaleIn(tween(300), initialScale = 0.92f),
            exit = fadeOut(tween(250)) + scaleOut(tween(250), targetScale = 0.92f),
        ) {
            PrivateWatermark()
        }
        Column(Modifier.closesReveal(reveal).verticalScroll(rememberScrollState(), reverseScrolling = true).padding(vertical = 6.dp)) {
            vm.suggestions.asReversed().forEach { suggestion ->
                key(suggestion.dismissKey) {
                    SwipeRow(
                        key = suggestion.dismissKey,
                        group = reveal,
                        reveal = SwipeAction("trash", "Remove suggestion", DestructiveRed) { vm.dismissSuggestion(suggestion) },
                        commitStart = null,
                        commitEnd = null,
                    ) {
                        SuggestionRow(suggestion) {
                            vm.pick(suggestion, inNewTab)
                            onDone()
                        }
                    }
                }
            }
        }
        }
    }
}

/** A large private glyph pressed into the empty search: a faint highlight above a dim body reads as embossed. */
@Composable
private fun PrivateWatermark() {
    Box {
        Icon(zenIcon("privateBrowsing"), null, Modifier.size(160.dp).offset(y = (-1.5).dp), tint = Color.White.copy(alpha = 0.05f))
        Icon(zenIcon("privateBrowsing"), null, Modifier.size(160.dp), tint = Color.White.copy(alpha = 0.08f))
    }
}

/** Names private mode where there is nothing else to show: an empty search, or no page open. */
@Composable
fun PrivateLabel(modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(zenIcon("privateBrowsing"), null, Modifier.size(22.dp), tint = Color.White.copy(alpha = 0.85f))
        Text("Private", Modifier.padding(start = 10.dp), color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.titleMedium)
    }
}

/** One result row, styled like desktop's urlbar: "Title — url", "Switch to Tab →", or a search term. */
@Composable
fun SuggestionRow(suggestion: Suggestion, onClick: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (suggestion) {
            is Suggestion.OpenTab -> {
                Favicon(suggestion.tab.url, suggestion.tab.icon, 18.dp)
                Text(suggestion.tab.title, Modifier.weight(1f).padding(start = 16.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Switch to Tab", Modifier.padding(start = 8.dp), style = MaterialTheme.typography.labelMedium, color = muted)
                Box(
                    Modifier.padding(start = 8.dp).size(22.dp).clip(RoundedCornerShape(5.dp)).background(muted.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center,
                ) { Icon(zenIcon("arrow-right"), null, Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurface) }
            }
            is Suggestion.Visited -> {
                Favicon(suggestion.visit.url, null, 18.dp)
                Text(
                    buildAnnotatedString {
                        append(suggestion.visit.title)
                        withStyle(SpanStyle(color = muted)) { append(" — " + suggestion.visit.url.removePrefix("https://").removePrefix("www.")) }
                    },
                    Modifier.padding(start = 16.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            is Suggestion.Search -> {
                Icon(zenIcon(if (suggestion.recent) "history" else "search-glass"), null, Modifier.size(16.dp), tint = muted)
                Text(suggestion.text, Modifier.padding(start = 18.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** Find in page: the bar itself turns into the find field, with the match count and arrows. */
@Composable
private fun RowScope.FindContent(vm: BrowserViewModel) {
    val focus = remember { FocusRequester() }
    val onSurface = MaterialTheme.colorScheme.onSurface
    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Icon(zenIcon("search-page"), null, Modifier.size(18.dp), tint = onSurface)
    }
    BasicTextField(
        value = vm.findQuery.orEmpty(),
        onValueChange = { vm.find(it) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardActions = KeyboardActions(onSearch = { vm.find(vm.findQuery.orEmpty()) }),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        modifier = Modifier.weight(1f).focusRequester(focus),
        decorationBox = { inner ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (vm.findQuery.isNullOrEmpty()) Text("Find in page", color = onSurface.copy(alpha = 0.5f))
                inner()
            }
        },
    )
    Text(vm.findResult, style = MaterialTheme.typography.labelMedium, color = onSurface.copy(alpha = 0.7f))
    BarButton(onClick = { vm.find(vm.findQuery.orEmpty(), backwards = true) }) { Icon(Icons.Default.KeyboardArrowUp, "Previous", tint = onSurface) }
    BarButton(onClick = { vm.find(vm.findQuery.orEmpty()) }) { Icon(Icons.Default.KeyboardArrowDown, "Next", tint = onSurface) }
    BarButton(onClick = vm::endFind) { Icon(zenIcon("close"), "Close find", Modifier.size(16.dp), tint = onSurface) }
    LaunchedEffect(Unit) { focus.requestFocus() }
}

/** A thin line along the bar's bottom edge that follows the real progress, then fills and fades when the page is ready. */
@Composable
private fun LoadLine(loading: Boolean, progress: Int, color: Color, modifier: Modifier) {
    val width by androidx.compose.animation.core.animateFloatAsState(
        if (loading) (progress / 100f).coerceIn(0.08f, 0.95f) else 1f,
        tween(if (loading) 400 else 200),
        label = "loadWidth",
    )
    val alpha by androidx.compose.animation.core.animateFloatAsState(if (loading) 1f else 0f, tween(if (loading) 120 else 450, delayMillis = if (loading) 0 else 150), label = "loadAlpha")
    if (alpha == 0f) return
    Box(modifier.fillMaxWidth().height(2.5.dp).padding(horizontal = 18.dp).graphicsLayer { this.alpha = alpha }) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(width).background(color, RoundedCornerShape(2.dp)))
    }
}
