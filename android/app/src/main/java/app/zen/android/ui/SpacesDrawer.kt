package app.zen.android.ui

import androidx.compose.foundation.layout.fillMaxHeight

import app.zen.android.browser.UrlInput
import androidx.compose.ui.composed
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import app.zen.android.browser.DragGap
import kotlinx.coroutines.delay
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import app.zen.android.sync.FolderItem
import app.zen.android.sync.LocalEdit
import app.zen.android.sync.SidebarItem
import app.zen.android.sync.Space
import app.zen.android.sync.SpacesState
import app.zen.android.sync.SyncStatus
import app.zen.android.sync.TabItem
import app.zen.android.sync.flattenTabs
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/** True when the sidebar text is light, i.e. desktop's zen-should-be-dark-mode. */
val LocalLightChrome = compositionLocalOf { true }

/** An opaque colour close to the gradient behind the rows, for rows that slide. */
val LocalRowBackdrop = compositionLocalOf { Color.Black }

/** vertical-tabs.css: --tab-background-color-selected. */
@Composable
fun selectedTabBackground(): Color = if (LocalLightChrome.current) Color.White.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.85f)

/** zen-theme.css: --zen-toolbar-element-bg. */
@Composable
fun toolbarElementBackground(): Color =
    MaterialTheme.colorScheme.onSurface.copy(alpha = if (LocalLightChrome.current) 0.15f else 0.08f)

@Composable
fun SpacesSidebar(
    vm: BrowserViewModel,
    spaces: List<Space>,
    status: SyncStatus,
    prefs: Preferences,
    essentials: List<TabItem>,
    dark: Boolean,
    onClose: () -> Unit,
    onPrivate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gestures = remember { SidebarGestures() }
    var renaming by remember { mutableStateOf<FolderItem?>(null) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    // One space opens at a time and stays open until folded; opening it makes it the space used last.
    val openSpace = vm.openSpace
    val open = spaces.firstOrNull { it.uuid == openSpace }
    LaunchedEffect(open) { if (open == null) gestures.listRect = Rect.Zero }
    fun toggle(space: Space) {
        val next = if (openSpace == space.uuid) null else space.uuid
        vm.expandSpace(next)
        if (next != null) vm.activeSpace = space.uuid
    }

    val shown = open ?: vm.themeSpace()
    val theme = shown?.theme
    val spec = remember(theme, dark) { ZenGradient.spec(theme, dark) }
    val chrome = remember(theme, dark) { ZenGradient.chrome(theme, dark) }
    val text by androidx.compose.animation.animateColorAsState(Color(chrome.text), tween(400), label = "sidebarText")
    val accent by androidx.compose.animation.animateColorAsState(Color(chrome.accent), tween(400), label = "sidebarAccent")
    val backdrop = Color(spec.stops[spec.stops.size / 2].second)
    val sidebarColors = MaterialTheme.colorScheme.copy(
        onSurface = text,
        onBackground = text,
        onSurfaceVariant = text.copy(alpha = text.alpha * 0.72f),
        primary = accent,
        onPrimary = if (accent.isLight()) Color.Black else Color.White,
    )
    val menuFor = { space: Space ->
        listOfNotNull(
            MenuAction("edit", "Rename Space") {
                vm.expandSpace(space.uuid)
                gestures.renameSpace = space.uuid
            },
            MenuAction("plus", "New Tab") {
                vm.activeSpace = space.uuid
                onClose()
                vm.openLauncher()
            },
            MenuAction("trash", "Clear Temporary Tabs", destructive = true) { vm.clearRegularTabs() }
                .takeIf { space.regularTabs.isNotEmpty() },
        )
    }

    val focusManager = LocalFocusManager.current
    val spaceMenu = remember { HoldMenuState() }
    Box(
        modifier
            .fillMaxSize()
            .onGloballyPositioned {
                origin = it.positionInRoot()
                gestures.sidebarRect = it.boundsInRoot()
            }
            .pointerInput(Unit) {
                // A touch anywhere but the space name being edited ends the rename, like clicking away on desktop.
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val title = gestures.editingTitle
                    if (title != null && !title.contains(origin + down.position)) focusManager.clearFocus()
                }
            }
            .closesReveal(gestures.reveal),
    ) {
        // The old colours stay fully opaque underneath while the new ones fade in on top, so the page never shows through.
        var under by remember { mutableStateOf(spec) }
        // Created at 0 in the same frame the colours change, so the new ones never flash at full strength first.
        val fadeIn = remember(spec) { Animatable(0f) }
        LaunchedEffect(spec) {
            if (spec == under) return@LaunchedEffect
            fadeIn.animateTo(1f, tween(400))
            under = spec
        }
        Box(Modifier.matchParentSize().zenSpaceBackground(under))
        if (spec != under) Box(Modifier.matchParentSize().graphicsLayer { alpha = fadeIn.value }.zenSpaceBackground(spec))

        MaterialTheme(colorScheme = sidebarColors, typography = MaterialTheme.typography) {
            CompositionLocalProvider(LocalLightChrome provides chrome.lightText, LocalRowBackdrop provides backdrop) {
                Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                    EssentialsGrid(vm, essentials, gestures, onClose)

                    if (spaces.isEmpty()) {
                        EmptySpaces(status, vm::beginLogin, Modifier.weight(1f))
                    } else {
                        // One scroll for the whole middle: an open space shows all its tabs and pushes the temporary ones down.
                        val scroll = rememberScrollState()
                        var viewport by remember { mutableStateOf(Rect.Zero) }
                        val edge = SidebarScroll(scroll) { viewport }
                        val pull = remember { PullState() }
                        val syncing = vm.status.collectAsStateWithLifecycle().value == SyncStatus.Syncing
                        BoxWithConstraints(
                            Modifier
                                .weight(1f)
                                .onGloballyPositioned { viewport = it.boundsInRoot() }
                                .pullToRefresh(pull, { scroll.value == 0 && open != null && gestures.held == null }, { vm.syncNow() }),
                        ) {
                            Column(
                                Modifier.fillMaxWidth().verticalScroll(scroll).heightIn(min = maxHeight),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    spaces.forEach { space ->
                                        key(space.uuid) {
                                            SpaceHeader(
                                                space,
                                                collapsed = space.uuid != openSpace,
                                                gestures,
                                                Modifier.holdMenu(spaceMenu) { menuFor(space) },
                                                onToggle = { toggle(space) },
                                                onRename = { vm.renameSpace(space.uuid, it) },
                                            )
                                            AnimatedVisibility(
                                                space.uuid == openSpace,
                                                enter = expandVertically(tween(260)) + fadeIn(tween(260)),
                                                exit = shrinkVertically(tween(260)) + fadeOut(tween(200)),
                                            ) {
                                                SpacePage(vm, space, prefs, gestures, edge, onClose, onRenameFolder = { renaming = it })
                                            }
                                        }
                                    }
                                }
                                val target = open ?: shown ?: spaces.first()
                                TemporaryTabs(vm, target, prefs, gestures, edge, onClose, onRenameFolder = { renaming = it }, Modifier.fillMaxWidth())
                            }
                            PullIndicator(pull, syncing, Modifier.align(Alignment.TopCenter))
                        }
                    }

                    SidebarFooter(status = status, onLibrary = { vm.openLibrary(it) }, onPrivate = onPrivate, onRetry = { vm.syncNow() })
                }
                HoldOverlay(gestures, origin)
                HoldMenuHost(spaceMenu)
            }
        }
    }

    renaming?.let { folder ->
        var name by remember(folder.id) { mutableStateOf(folder.name) }
        AlertDialog(
            onDismissRequest = { renaming = null },
            title = { Text("Rename folder") },
            text = { OutlinedTextField(name, { name = it }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    vm.renameFolder(folder.id, name)
                    renaming = null
                }) { Text("Rename") }
            },
            dismissButton = { TextButton(onClick = { renaming = null }) { Text("Cancel") } },
        )
    }
}

/** What the finger is holding: a row of the space, a folder, or an essential. */
sealed interface Held {
    val key: String
    val bounds: Rect
}

data class HeldTab(val tab: TabItem, val spaceUuid: String, override val bounds: Rect) : Held {
    override val key get() = tab.id
}

data class HeldFolder(val folder: FolderItem, val spaceUuid: String, override val bounds: Rect) : Held {
    override val key get() = folder.id
}

data class HeldEssential(val tab: TabItem, override val bounds: Rect) : Held {
    override val key get() = tab.id
}

/**
 * The iOS-style hold: after a long press a menu appears; sliding onto an
 * entry and lifting the finger runs it. Moving away from the menu instead
 * picks the item up so it can be dropped elsewhere (reorder, essentials).
 */
class SidebarGestures {
    var held by mutableStateOf<Held?>(null)
        private set
    var actions by mutableStateOf<List<MenuAction>>(emptyList())
        private set
    var menuOpen by mutableStateOf(false)
        private set
    val select = SlideSelect()
    var dragging by mutableStateOf(false)
        private set
    var pointer by mutableStateOf(Offset.Zero)
        private set
    var grab = Offset.Zero
        private set
    var renameSpace by mutableStateOf<String?>(null)
    /** The landing gap of a drag, shared by the space's pinned list and the fixed temporary list. */
    internal var gap by mutableStateOf<DropGap?>(null)
    var temporaryRect = Rect.Zero
    val reveal = RevealGroup()
    var editingTitle: Rect? = null
    var overEssentials by mutableStateOf(false)
    var essentialsRect = Rect.Zero
    var listRect = Rect.Zero
    var sidebarRect = Rect.Zero
    var menuRect = Rect.Zero
    val hitRects = mutableMapOf<String, Pair<Rect, Held>>()
    val rowRects = mutableMapOf<String, Rect>()
    private var start = Offset.Zero
    private var enteredMenu = false
    private var moved = false

    fun hit(point: Offset): Held? =
        hitRects.values.filter { it.first.contains(point) }.minByOrNull { it.first.height * it.first.width }?.let { (rect, h) ->
            when (h) {
                is HeldTab -> h.copy(bounds = rect)
                is HeldFolder -> h.copy(bounds = rect)
                is HeldEssential -> h.copy(bounds = rect)
            }
        }

    fun begin(target: Held, menu: List<MenuAction>, point: Offset) {
        held = target
        actions = menu
        select.reset()
        menuRect = Rect.Zero
        menuOpen = menu.isNotEmpty()
        dragging = false
        enteredMenu = false
        moved = false
        start = point
        pointer = point
        grab = point - target.bounds.topLeft
    }

    /** Returns true when the hovered menu entry changed, for a haptic tick. */
    fun move(point: Offset, slop: Float): Boolean {
        pointer = point
        if ((point - start).getDistance() > slop / 3) moved = true
        if (dragging) {
            overEssentials = held !is HeldEssential && essentialsRect.contains(point)
            return false
        }
        val inMenu = menuOpen && menuRect.contains(point)
        if (inMenu) enteredMenu = true
        val changed = menuOpen && select.hover(point)
        if (!inMenu && !enteredMenu && (point - start).getDistance() > slop) {
            menuOpen = false
            dragging = true
        }
        return changed
    }

    /** Ends the gesture; a still finger leaves the menu open for taps. */
    fun release(): (() -> Unit)? {
        if (!moved) select.forget()
        val action = select.take()
        if (dragging || action != null || moved || !menuOpen) closeAll()
        return action
    }

    fun closeAll() {
        held = null
        menuOpen = false
        dragging = false
        select.reset()
        overEssentials = false
    }
}

private fun tabMenu(vm: BrowserViewModel, tab: TabItem, spaceUuid: String, context: android.content.Context): List<MenuAction> = listOfNotNull(
    MenuAction(if (tab.pinned) "unpin" else "pin", if (tab.pinned) "Unpin Tab" else "Pin Tab") { vm.setPinned(tab, !tab.pinned, spaceUuid) },
    MenuAction("essential-add", "Add to Essentials") { vm.addEssential(tab) }.takeUnless { vm.essentialsFull() },
    MenuAction("link", "Copy Link") {
        copyToClipboard(context, tab.url)
        vm.message = "Link copied"
    },
    MenuAction("share", "Share") { share(context, tab.url) },
    MenuAction("close", "Close Tab", destructive = true) { vm.closeTab(tab.id) },
)

@Composable
private fun EssentialsGrid(vm: BrowserViewModel, essentials: List<TabItem>, gestures: SidebarGestures, onClose: () -> Unit) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val slop = with(LocalDensity.current) { 28.dp.toPx() }
    var gridOrigin by remember { mutableStateOf(Offset.Zero) }
    val dropTarget = gestures.dragging && gestures.held !is HeldEssential
    val highlight by animateFloatAsState(if (dropTarget && gestures.overEssentials) 1f else 0f, label = "essentialsDrop")

    Box(
        Modifier
            .padding(start = 10.dp, end = 10.dp, top = 10.dp)
            .onGloballyPositioned {
                gridOrigin = it.positionInRoot()
                gestures.essentialsRect = it.boundsInRoot()
            }
            .clip(RoundedCornerShape(14.dp))
            .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = highlight), RoundedCornerShape(14.dp))
            .pointerInput(essentials) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val long = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
                    val target = gestures.hit(gridOrigin + long.position) as? HeldEssential ?: return@awaitEachGesture
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    gestures.begin(
                        target,
                        listOf(
                            MenuAction("essential-remove", "Remove from Essentials", destructive = true) { vm.removeEssential(target.tab.id) },
                            MenuAction("link", "Copy Link") {
                                copyToClipboard(context, target.tab.url)
                                vm.message = "Link copied"
                            },
                            MenuAction("share", "Share") { share(context, target.tab.url) },
                        ),
                        gridOrigin + long.position,
                    )
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        change.consume()
                        if (gestures.move(gridOrigin + change.position, slop)) haptics.performHapticFeedback(MenuHoverTick)
                        if (!change.pressed) break
                    }
                    val dropInList = gestures.dragging && gestures.listRect.contains(gestures.pointer)
                    gestures.release()?.invoke()
                    if (dropInList && vm.activeSpace != null) vm.essentialToSpace(target.tab)
                }
            },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (essentials.isEmpty()) {
                AnimatedVisibility(dropTarget, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    Box(Modifier.fillMaxWidth().height(46.dp).background(toolbarElementBackground()), contentAlignment = Alignment.Center) {
                        Text("Drop here to add to Essentials", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            essentials.chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { tab ->
                        EssentialTile(
                            tab,
                            selected = tab.id == vm.activeTab,
                            dimmed = gestures.dragging && gestures.held?.key == tab.id,
                            modifier = Modifier.weight(1f).onGloballyPositioned {
                                gestures.hitRects[tab.id] = it.boundsInRoot() to HeldEssential(tab, it.boundsInRoot())
                            },
                        ) {
                            vm.selectTab(tab)
                            onClose()
                        }
                    }
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun EssentialTile(tab: TabItem, selected: Boolean, dimmed: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val ring = rememberFaviconAccent(tab.url, tab.icon) ?: MaterialTheme.colorScheme.primary
    Box(
        modifier
            .height(46.dp)
            .graphicsLayer { alpha = if (dimmed) 0.35f else 1f }
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) selectedTabBackground() else toolbarElementBackground())
            .border(if (selected) 2.dp else 0.dp, if (selected) ring else Color.Transparent, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Favicon(tab.url, tab.icon, 20.dp) }
}

private sealed interface Row {
    val key: String
}

private data class ItemRow(val item: SidebarItem) : Row {
    override val key get() = item.id
}

private data object DividerRow : Row {
    override val key = "__divider"
}

internal val SidebarRowHeight = 46.dp
internal val SidebarIconSize = 20.dp
private val SidebarFolderIconSize = 24.dp
internal val SidebarIconGap = 12.dp

@Composable
internal fun sidebarText() = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp)

private data object NewTabRow : Row {
    override val key = "__newtab"
}

private fun rowsOf(space: Space): List<Row> =
    space.pinnedItems.map(::ItemRow) + DividerRow + space.regularTabs.map(::ItemRow) + NewTabRow

private fun itemOf(held: Held): SidebarItem = when (held) {
    is HeldTab -> held.tab
    is HeldFolder -> held.folder
    is HeldEssential -> held.tab
}

/** A gap opened at [target] (index among the rows without [heldKey]) for a dragged row [height] px tall. */
internal data class DropGap(val heldKey: String, val from: Int, val target: Int, val height: Float)

/** Where a dragged row would land: the edit to send, and its index among the other rows. */
private fun dropTarget(space: Space, rows: List<Row>, gestures: SidebarGestures, held: Held, y: Float): Pair<LocalEdit.MoveItem?, Int> {
    val ordered = rows.filter { it.key != held.key }
    val rects = ordered.map { gestures.rowRects[it.key] }
    var index = ordered.size
    for (i in ordered.indices) {
        val r = rects[i] ?: continue
        if (y < r.center.y) {
            index = i
            break
        }
    }
    val divider = ordered.indexOf(DividerRow)
    val newTab = ordered.indexOf(NewTabRow)
    // Folders always live in the pinned section, and "New Tab" always closes the list, under the thumb.
    if (held is HeldFolder && index > divider) index = divider
    if (index > newTab) index = newTab
    val moved = ordered.toMutableList().apply { add(index.coerceAtMost(size), ItemRow(itemOf(held))) }
    if (moved.map { it.key } == rows.map { it.key }) return null to index
    val pinned = moved.take(moved.indexOf(DividerRow)).map { it.key }
    val regular = moved.subList(moved.indexOf(DividerRow) + 1, moved.indexOf(NewTabRow)).map { it.key }
    val hiddenPinned = space.pinnedItems.map { it.id }.filter { id -> rows.none { it.key == id } }
    return LocalEdit.placing(space.uuid, held.key, hiddenPinned + pinned, regular) to index
}

@Composable
private fun SpacePage(
    vm: BrowserViewModel,
    space: Space,
    prefs: Preferences,
    gestures: SidebarGestures,
    edge: SidebarScroll,
    onClose: () -> Unit,
    onRenameFolder: (FolderItem) -> Unit,
) {
    val rows = remember(space) { rowsOf(space) }
    var listOrigin by remember { mutableStateOf(Offset.Zero) }
    val motion = rememberRowMotion(prefs, gestures)
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = WholeList)
            .onGloballyPositioned {
                listOrigin = it.positionInRoot()
                gestures.listRect = it.boundsInRoot()
            }
            .sidebarHold(vm, space, rows, prefs, gestures, edge, { listOrigin }, onRenameFolder),
        userScrollEnabled = false,
        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 8.dp),
    ) {
        items(rows.take(rows.indexOf(DividerRow)), key = { it.key }) { row -> SidebarRow(vm, row, rows, space, prefs, gestures, motion, onClose) }
    }
}

/** The sidebar's single scroll, and the visible part of it, so a drag near its edges scrolls everything. */
private class SidebarScroll(val state: ScrollState, val viewport: () -> Rect)

/** Lists inside the sidebar scroll show every row: a bound this tall only keeps lazy layout from refusing the unbounded column. */
// Constraints cannot hold more than ~262k px, so this stays far below that on any screen density.
internal val WholeList = 10_000.dp

/**
 * The phone's temporary tabs are one list shared by every space, so they sit
 * under the spaces. [space] is where a swipe or drag pins them: the open space, else the one used last.
 */
@Composable
private fun TemporaryTabs(
    vm: BrowserViewModel,
    space: Space,
    prefs: Preferences,
    gestures: SidebarGestures,
    edge: SidebarScroll,
    onClose: () -> Unit,
    onRenameFolder: (FolderItem) -> Unit,
    modifier: Modifier,
) {
    val rows = remember(space) { rowsOf(space) }
    var listOrigin by remember { mutableStateOf(Offset.Zero) }
    val motion = rememberRowMotion(prefs, gestures)
    LaunchedEffect(rows) { gestures.gap = null }
    // New tabs join at the bottom, next to the thumb; keep them in view.
    LaunchedEffect(space.regularTabs.size) {
        withFrameNanos { }
        edge.state.scrollTo(edge.state.maxValue)
    }
    LazyColumn(
        userScrollEnabled = false,
        modifier = modifier
            .heightIn(max = WholeList)
            .onGloballyPositioned {
                listOrigin = it.positionInRoot()
                gestures.temporaryRect = it.boundsInRoot()
            }
            .sidebarHold(vm, space, rows, prefs, gestures, edge, { listOrigin }, onRenameFolder),
        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 12.dp),
    ) {
        items(rows.drop(rows.indexOf(DividerRow)), key = { it.key }) { row -> SidebarRow(vm, row, rows, space, prefs, gestures, motion, onClose) }
    }
}

/** How rows move: no entrance animation on first layout, and no placement spring while folders or drags move them by hand. */
private class RowMotion(val settled: Boolean, val quietPlacement: Boolean)

@Composable
private fun rememberRowMotion(prefs: Preferences, gestures: SidebarGestures): RowMotion {
    var settled by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        withFrameNanos { }
        settled = true
    }
    // Kept after the drop until the moved rows arrive from the store, so nothing jumps back meanwhile.
    LaunchedEffect(gestures.gap != null, gestures.dragging) {
        if (gestures.gap != null && !gestures.dragging) {
            delay(1200)
            gestures.gap = null
        }
    }
    // Folders resize their own item and drags shift rows by hand; a placement spring on top would make
    // rows trail behind at their own pace, so it only plays for other changes (a tab closing, a sync).
    var quietPlacement by remember { mutableStateOf(false) }
    LaunchedEffect(prefs.expandedFolders, gestures.dragging, gestures.gap) {
        quietPlacement = true
        delay(400)
        quietPlacement = gestures.dragging || gestures.gap != null
    }
    return RowMotion(settled, quietPlacement)
}

@Composable
private fun LazyItemScope.SidebarRow(
    vm: BrowserViewModel,
    row: Row,
    rows: List<Row>,
    space: Space,
    prefs: Preferences,
    gestures: SidebarGestures,
    motion: RowMotion,
    onClose: () -> Unit,
) {
    val gap = gestures.gap
    val lifted = (gestures.held?.key == row.key && gestures.dragging) || gap?.heldKey == row.key
    val shift = gap?.let { g ->
        if (row.key == g.heldKey) return@let 0f
        val index = rows.filter { it.key != g.heldKey }.indexOf(row)
        DragGap.slots(index, g.from, g.target) * g.height
    } ?: 0f
    val offset by animateFloatAsState(shift, if (gap != null) spring(dampingRatio = 0.9f, stiffness = 700f) else snap(), label = "gap")
    val modifier = Modifier
        .then(if (motion.settled) Modifier.animateItem(placementSpec = if (motion.quietPlacement) null else spring(stiffness = Spring.StiffnessMediumLow, visibilityThreshold = IntOffset.VisibilityThreshold)) else Modifier)
        .onGloballyPositioned { gestures.rowRects[row.key] = it.boundsInRoot() }
        .graphicsLayer {
            translationY = offset
            alpha = if (!motion.settled || lifted) 0f else 1f
        }
    when (row) {
        is ItemRow -> Box(modifier) {
            when (val item = row.item) {
                is TabItem -> SwipeTab(vm, item, space.uuid, depth = 0, gestures = gestures, onOpen = onClose)
                is FolderItem -> FolderEntry(vm, item, space.uuid, prefs, gestures, onClose)
            }
        }
        DividerRow -> Row(modifier.fillMaxWidth().height(28.dp).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(1.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)))
            if (space.regularTabs.isNotEmpty()) {
                val muted = MaterialTheme.colorScheme.onSurfaceVariant
                Row(
                    Modifier.padding(start = 6.dp).clip(RoundedCornerShape(6.dp)).clickable { vm.clearRegularTabs() }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(zenIcon("dart-down"), null, Modifier.size(14.dp), tint = muted)
                    Text("Clear", Modifier.padding(start = 5.dp), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = muted)
                }
            }
        }
        // Laid out exactly like a tab row, so its icon and label line up with the tabs above.
        NewTabRow -> Row(
            modifier.fillMaxWidth().height(SidebarRowHeight).clip(RoundedCornerShape(10.dp)).clickable {
                onClose()
                vm.openLauncher()
            }.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(SidebarIconSize), contentAlignment = Alignment.Center) {
                Icon(zenIcon("plus"), null, Modifier.size(SidebarIconSize - 2.dp), tint = MaterialTheme.colorScheme.onSurface)
            }
            Text("New Tab", Modifier.padding(start = SidebarIconGap), style = sidebarText(), color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/**
 * The hold gesture of a sidebar list: a long press opens the item's menu;
 * sliding away picks it up, and the rows of both lists open a gap where it
 * would land. [rows] is the whole column (pinned items, separator, temporary tabs).
 */
private fun Modifier.sidebarHold(
    vm: BrowserViewModel,
    space: Space,
    rows: List<Row>,
    prefs: Preferences,
    gestures: SidebarGestures,
    edgeScroll: SidebarScroll,
    origin: () -> Offset,
    onRenameFolder: (FolderItem) -> Unit,
): Modifier = composed {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val slop = with(LocalDensity.current) { 28.dp.toPx() }
    pointerInput(space, rows, prefs.expandedFolders) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val long = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
            val target = gestures.hit(origin() + long.position) ?: return@awaitEachGesture
            if (target is HeldEssential) return@awaitEachGesture
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            val menu = when (target) {
                is HeldTab -> tabMenu(vm, target.tab, space.uuid, context)
                is HeldFolder -> listOf(
                    MenuAction("folder", if (target.folder.id in prefs.expandedFolders) "Collapse Folder" else "Expand Folder") {
                        vm.settings.toggleFolder(target.folder.id)
                    },
                    MenuAction("edit", "Rename Folder") { onRenameFolder(target.folder) },
                )
                is HeldEssential -> emptyList()
            }
            gestures.begin(target, menu, origin() + long.position)
            var edit: LocalEdit.MoveItem? = null
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                change.consume()
                val point = origin() + change.position
                if (gestures.move(point, slop)) haptics.performHapticFeedback(MenuHoverTick)
                if (gestures.dragging) {
                    val own = edgeScroll.viewport()
                    val edge = 48.dp.toPx()
                    if (point.y < own.top + edge && point.y > own.top) edgeScroll.state.dispatchRawDelta(-14f)
                    if (point.y > own.bottom - edge && point.y < own.bottom) edgeScroll.state.dispatchRawDelta(14f)
                    val inside = gestures.listRect.contains(point) || gestures.temporaryRect.contains(point)
                    if (inside && !gestures.overEssentials) {
                        val (next, index) = dropTarget(space, rows, gestures, target, point.y)
                        edit = next
                        val height = gestures.rowRects[target.key]?.takeIf { rows.any { it.key == target.key } }?.height ?: target.bounds.height
                        gestures.gap = DropGap(target.key, rows.indexOfFirst { it.key == target.key }, index, height)
                    } else {
                        edit = null
                        gestures.gap = null
                    }
                }
                if (!change.pressed) break
            }
            val toEssentials = gestures.dragging && gestures.overEssentials
            if (edit == null || toEssentials) gestures.gap = null
            val chosen = gestures.release()
            when {
                chosen != null -> chosen()
                toEssentials && target is HeldTab -> vm.addEssential(target.tab)
                edit != null -> vm.move(edit!!)
            }
        }
    }
}

/** Tap to open the space and show its pinned tabs (one space open at a time); hold for Rename and the rest. */
@Composable
private fun SpaceHeader(space: Space, collapsed: Boolean, gestures: SidebarGestures, modifier: Modifier, onToggle: () -> Unit, onRename: (String) -> Unit) {
    var editing by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(gestures.renameSpace) {
        if (gestures.renameSpace == space.uuid) {
            editing = true
            gestures.renameSpace = null
        }
    }
    var field by remember(space.name) { mutableStateOf(TextFieldValue(space.name)) }
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val chevron by animateFloatAsState(if (collapsed) 0f else 90f, tween(300, easing = FolderEasingCurve), label = "spaceChevron")
    val onSurface = MaterialTheme.colorScheme.onSurface

    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (collapsed) Color.Transparent else selectedTabBackground())
            .clickable(enabled = !editing, onClick = onToggle)
            .padding(start = 6.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val aura = remember(space.theme) { space.theme?.colors.orEmpty().map { Color(it) } }
        Box(Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)).spaceAura(aura), contentAlignment = Alignment.Center) {
            ZenIconView(space.icon, 18.dp, onSurface) {
                Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(onSurface))
            }
        }
        if (editing) {
            fun commit() {
                if (!editing) return
                editing = false
                focused = false
                gestures.editingTitle = null
                focusManager.clearFocus()
                if (field.text.isNotBlank() && field.text != space.name) onRename(field.text)
            }
            LaunchedEffect(Unit) {
                field = TextFieldValue(space.name, TextRange(0, space.name.length))
                focus.requestFocus()
            }
            BasicTextField(
                value = field,
                onValueChange = { field = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(color = onSurface, fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
                cursorBrush = SolidColor(onSurface),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { commit() }),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 6.dp)
                    .focusRequester(focus)
                    .onGloballyPositioned { gestures.editingTitle = it.boundsInRoot() }
                    .onFocusChanged {
                        if (it.isFocused) focused = true else if (focused) commit()
                    },
            )
        } else {
            Text(
                space.name,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                fontWeight = FontWeight.SemiBold,
                color = onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = 6.dp),
            )
        }
        val pinned = space.pinnedItems.sumOf { it.flattenTabs().size }
        if (pinned > 0) Text("$pinned", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Icon(Icons.Default.KeyboardArrowRight, if (collapsed) "Open space" else "Close space", Modifier.padding(start = 6.dp).size(22.dp).rotate(chevron), tint = onSurface)
    }
}

@Composable
private fun FolderEntry(
    vm: BrowserViewModel,
    folder: FolderItem,
    spaceUuid: String,
    prefs: Preferences,
    gestures: SidebarGestures,
    onClose: () -> Unit,
    depth: Int = 0,
) {
    val expanded = folder.id in prefs.expandedFolders
    val containsActive = folder.items.any { child -> child.flattenTabs().any { it.id == vm.activeTab } }
    // One timing for the icon, the chevron and the rows, so the whole folder opens as one piece.
    val chevron by animateFloatAsState(if (expanded) 90f else 0f, tween(300, easing = FolderEasingCurve), label = "chevron")
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .height(SidebarRowHeight)
                .onGloballyPositioned { gestures.hitRects[folder.id] = it.boundsInRoot() to HeldFolder(folder, spaceUuid, it.boundsInRoot()) }
                .clip(RoundedCornerShape(10.dp))
                .clickable { vm.settings.toggleFolder(folder.id) }
                .padding(start = (10 + depth * 14).dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FolderIcon(folder.icon, open = expanded, active = !expanded && containsActive, size = SidebarFolderIconSize)
            Text(
                folder.name,
                Modifier.weight(1f).padding(start = SidebarIconGap - (SidebarFolderIconSize - SidebarIconSize)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = sidebarText(),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Icon(Icons.Default.KeyboardArrowRight, if (expanded) "Collapse" else "Expand", Modifier.size(20.dp).rotate(chevron), tint = MaterialTheme.colorScheme.onSurface)
        }
        folder.items.forEach { child ->
            val active = child.flattenTabs().any { it.id == vm.activeTab }
            AnimatedVisibility(
                expanded || active,
                enter = expandVertically(tween(300, easing = FolderEasingCurve)) + fadeIn(tween(300)),
                exit = shrinkVertically(tween(300, easing = FolderEasingCurve)) + fadeOut(tween(200)),
            ) {
                when (child) {
                    is TabItem -> SwipeTab(vm, child, spaceUuid, depth + 1, gestures, onClose)
                    is FolderItem -> FolderEntry(vm, child, spaceUuid, prefs, gestures, onClose, depth + 1)
                }
            }
        }
    }
}

/**
 * Left-to-right pins a temporary tab or unpins a pinned one. Right-to-left
 * unpins a pinned tab, or archives a temporary one at once (with an undo notice).
 */
@Composable
private fun SwipeTab(vm: BrowserViewModel, tab: TabItem, spaceUuid: String, depth: Int, gestures: SidebarGestures, onOpen: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    SwipeRow(
        key = tab.id,
        group = gestures.reveal,
        reveal = null,
        // Pinning and unpinning move the tab to the other list, so the row leaves instead of springing back first.
        commitStart = SwipeAction(if (tab.pinned) "unpin" else "pin", if (tab.pinned) "Unpin" else "Pin", accent, slidesOut = true) { vm.setPinned(tab, !tab.pinned, spaceUuid) },
        commitEnd = if (tab.pinned) {
            SwipeAction("unpin", "Unpin", accent, slidesOut = true) { vm.setPinned(tab, false, spaceUuid) }
        } else {
            SwipeAction("archive", "Archive tab", DestructiveRed, slidesOut = true) { vm.archiveTab(tab.id) }
        },
        modifier = Modifier.onGloballyPositioned { gestures.hitRects[tab.id] = it.boundsInRoot() to HeldTab(tab, spaceUuid, it.boundsInRoot()) },
        unfolds = tab.id in vm.returning,
    ) {
        val onClick = {
            vm.selectTab(tab)
            onOpen()
        }
        if (tab.pinned) {
            TabRow(tab, depth, tab.id == vm.activeTab, detour = vm.pinnedDetour(tab), loading = vm.isLoading(tab.id), onReset = { vm.resetPinnedTab(tab) }, onClick = onClick)
        } else {
            PreviewTabRow(tab, vm.thumbnails[tab.id], tab.id == vm.activeTab, vm.isLoading(tab.id), onClick)
        }
    }
}

/** A temporary tab with a picture of its page, so tabs that all show the same site can be told apart. */
@Composable
private fun PreviewTabRow(tab: TabItem, thumbnail: androidx.compose.ui.graphics.ImageBitmap?, selected: Boolean, loading: Boolean, onClick: () -> Unit) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    Row(
        Modifier
            .fillMaxWidth()
            .height(PreviewRowHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) selectedTabBackground() else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(76.dp, 50.dp).clip(RoundedCornerShape(8.dp)).background(onSurface.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            if (thumbnail != null) {
                androidx.compose.foundation.Image(thumbnail, null, Modifier.fillMaxSize(), alignment = Alignment.TopCenter, contentScale = androidx.compose.ui.layout.ContentScale.Crop)
            } else {
                Favicon(tab.url, tab.icon, 22.dp)
            }
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Favicon(tab.url, tab.icon, 16.dp, loading = loading)
                Text(
                    tab.title.ifBlank { UrlInput.display(tab.url) },
                    Modifier.padding(start = 8.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = sidebarText(),
                    color = onSurface,
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                )
            }
            Text(UrlInput.display(tab.url), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private val PreviewRowHeight = 62.dp

@Composable
private fun TabRow(tab: TabItem, depth: Int, selected: Boolean, detour: TabItem? = null, loading: Boolean = false, onReset: () -> Unit = {}, onClick: () -> Unit) {
    val background = if (selected) selectedTabBackground() else Color.Transparent
    Row(
        Modifier
            .fillMaxWidth()
            .height(SidebarRowHeight)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(start = (10 + depth * 14).dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Like desktop: the pinned icon, a slash, then the page shown now; tapping left of the slash goes back to the pin.
        if (detour != null) {
            Box(
                Modifier.fillMaxHeight().clickable(onClickLabel = "Back to pinned page", onClick = onReset),
                contentAlignment = Alignment.Center,
            ) { Favicon(tab.url, tab.icon, SidebarIconSize) }
            Box(
                Modifier.padding(horizontal = 7.dp).size(2.dp, 14.dp).rotate(15f).clip(RoundedCornerShape(1.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)),
            )
        }
        val shown = detour ?: tab
        // Loading is passed so a missing icon is fetched again once the page settles.
        Favicon(shown.url, shown.icon, SidebarIconSize, loading = loading)
        Text(
            shown.title.ifBlank { UrlInput.display(shown.url) },
            Modifier.padding(start = SidebarIconGap),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = sidebarText(),
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
        )
    }
}

private fun Color.over(under: Color): Color {
    val a = alpha + under.alpha * (1 - alpha)
    if (a == 0f) return Color.Transparent
    fun ch(c: Float, u: Float) = (c * alpha + u * under.alpha * (1 - alpha)) / a
    return Color(ch(red, under.red), ch(green, under.green), ch(blue, under.blue), a)
}

/** The lifted preview, the hold menu and the drop line, drawn above the sidebar. */
@Composable
private fun BoxScope.HoldOverlay(gestures: SidebarGestures, origin: Offset) {
    val held = gestures.held ?: return
    val density = LocalDensity.current
    val backdrop = LocalRowBackdrop.current
    val menuVisible = gestures.menuOpen

    if (menuVisible) {
        Box(
            Modifier
                .matchParentSize()
                .background(Color.Black.copy(alpha = 0.25f))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { gestures.closeAll() },
        )
    }

    val local = if (gestures.dragging) gestures.pointer - gestures.grab - origin else held.bounds.topLeft - origin
    val lift by animateFloatAsState(if (gestures.dragging || menuVisible) 1.03f else 1f, spring(dampingRatio = 0.6f, stiffness = 600f), label = "lift")
    Box(
        Modifier
            .zIndex(2f)
            .offset { IntOffset(local.x.roundToInt(), local.y.roundToInt()) }
            .size(with(density) { held.bounds.width.toDp() }, with(density) { held.bounds.height.toDp() })
            .graphicsLayer {
                scaleX = lift
                scaleY = lift
                shadowElevation = 14f
                shape = RoundedCornerShape(10.dp)
                clip = true
            }
            .background(selectedTabBackground().over(backdrop)),
    ) { HeldPreview(held) }

    var menuHeight by remember { mutableIntStateOf(0) }
    val gap = with(density) { 6.dp.toPx() }
    val below = held.bounds.bottom - origin.y + gap
    val limit = gestures.sidebarRect.bottom - origin.y - with(density) { 56.dp.toPx() }
    val fitsBelow = below + menuHeight <= limit
    val menuY = if (fitsBelow) below else held.bounds.top - origin.y - menuHeight - gap
    val menuX = (held.bounds.left - origin.x + with(density) { 8.dp.toPx() }).coerceAtLeast(0f)
    val pivot = TransformOrigin(0.1f, if (fitsBelow) 0f else 1f)
    AnimatedVisibility(
        menuVisible,
        modifier = Modifier.zIndex(3f).offset { IntOffset(menuX.roundToInt(), menuY.roundToInt()) },
        enter = scaleIn(spring(dampingRatio = 0.72f, stiffness = 520f), initialScale = 0.6f, transformOrigin = pivot) + fadeIn(tween(120)),
        exit = scaleOut(tween(140), targetScale = 0.8f, transformOrigin = pivot) + fadeOut(tween(140)),
    ) {
        MenuCard(
            gestures.actions,
            gestures.select,
            Modifier.onGloballyPositioned {
                menuHeight = it.size.height
                gestures.menuRect = it.boundsInRoot()
            },
        ) { action ->
            gestures.closeAll()
            action.run()
        }
    }
}

@Composable
private fun HeldPreview(held: Held) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    when (held) {
        is HeldEssential -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Favicon(held.tab.url, held.tab.icon, 20.dp) }
        is HeldTab -> Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Favicon(held.tab.url, held.tab.icon, SidebarIconSize)
            Text(held.tab.title, Modifier.padding(start = SidebarIconGap), maxLines = 1, overflow = TextOverflow.Ellipsis, color = onSurface, style = sidebarText())
        }
        is HeldFolder -> Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            FolderIcon(held.folder.icon, open = false, active = false, size = SidebarFolderIconSize)
            Text(held.folder.name, Modifier.padding(start = SidebarIconGap - (SidebarFolderIconSize - SidebarIconSize)), maxLines = 1, overflow = TextOverflow.Ellipsis, color = onSurface, style = sidebarText())
        }
    }
}

@Composable
private fun SidebarFooter(status: SyncStatus, onLibrary: (LibraryTab) -> Unit, onPrivate: () -> Unit, onRetry: () -> Unit) {
    val tint = MaterialTheme.colorScheme.onSurface
    Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onLibrary(LibraryTab.HISTORY) }) { Icon(zenIcon("library"), "History", Modifier.size(20.dp), tint = tint) }
        IconButton(onClick = { onLibrary(LibraryTab.DOWNLOADS) }) { Icon(zenIcon("downloads"), "Downloads", Modifier.size(20.dp), tint = tint) }
        Spacer(Modifier.weight(1f))
        // Sync runs on its own, like desktop; only a failure shows up here.
        if (status is SyncStatus.Failed) {
            IconButton(onClick = onRetry) { Icon(Icons.Default.Warning, "Sync failed: ${status.message}", Modifier.size(20.dp), tint = Color(0xFFFFB347)) }
        }
        IconButton(onClick = onPrivate) { Icon(zenIcon("privateBrowsing"), "Private tabs", Modifier.size(20.dp), tint = tint) }
    }
}

@Composable
private fun EmptySpaces(status: SyncStatus, onSignIn: () -> Unit, modifier: Modifier) {
    Column(
        modifier.fillMaxWidth().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ZenLogo(Modifier.size(56.dp))
        Spacer(Modifier.height(18.dp))
        if (status == SyncStatus.SignedOut) {
            Text("Your spaces live here", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(
                "Sign in with your Mozilla account to bring your Zen spaces, pinned tabs and folders from desktop.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, bottom = 18.dp),
                textAlign = TextAlign.Center,
            )
            Button(onClick = onSignIn) { Text("Sign in") }
        } else {
            Text(
                "No spaces yet. Turn on “Sync your sidebar across devices” in Zen desktop.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun ZenLogo(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurface) {
    androidx.compose.foundation.Canvas(modifier) {
        val c = center
        val unit = size.minDimension / 600f
        listOf(300f to 54f, 200f to 38.5f, 115f to 23f).forEach { (r, w) ->
            drawCircle(color, radius = (r - w / 2) * unit, center = c, style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * unit))
        }
    }
}

/** Soft glows of the space's colours behind its icon, each from its own corner, instead of a hard diagonal gradient. */
private fun Modifier.spaceAura(colors: List<Color>): Modifier = if (colors.isEmpty()) this else drawBehind {
    val spots = listOf(Offset(0.2f, 0.2f), Offset(0.85f, 0.8f), Offset(0.2f, 0.9f), Offset(0.85f, 0.15f))
    drawRect(colors.first().copy(alpha = 0.22f))
    colors.take(spots.size).forEachIndexed { i, c ->
        val at = Offset(size.width * spots[i].x, size.height * spots[i].y)
        drawCircle(Brush.radialGradient(listOf(c.copy(alpha = 0.75f), c.copy(alpha = 0f)), center = at, radius = size.minDimension * 0.85f), radius = size.minDimension * 0.85f, center = at)
    }
}
