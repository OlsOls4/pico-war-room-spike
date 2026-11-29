# Wave 3 API Spike — PICO Spatial SDK: Views as Panels in 3D Space

**Date:** 29 Nov 2026 · **Research-only** (no source edited, no build, no emulator, no screenshots)
**SDK version checked:** PICO Spatial SDK **6.2.8** (War-Room BOM: `gradle/libs.versions.toml`, `spatialBom = "6.2.8"`)
**Emulator in play:** PICO Emulator 6.2.1 (per MEMORY.md; SDK docs are versioned 6.2.8)
**Verdict: FAIL** — see §6 for the exact blockers and what the fallback can and cannot do. Per Olly's steer (29 Nov — wants a *significant* spatial improvement, flat panel reads as boring), the verdict is assessed against the **ambitious** multi-panel room, not the minimal version — see the "Olly's steer" section below. The ambitious room is not achievable with this API, and the curved-panel fallback would still read as boring/flat.

## Verdict (up front)

**FAIL.** The PICO Spatial SDK 6.2.8 exposes **no API for hosting Android Views as panels in 3D space**, and its panel-placement model cannot express the Wave 3 goal (cards along a time axis, services along an arc, a wavefront boundary sweeping through space). The only panel APIs are **Compose-only**, and the only placement control for a panel is **relative to an anchor window** (above / below / left / right) — no 3D coordinates, no rotation, no arc, no curve. The curved-panel fallback is **not supported** either: the only curvature API found belongs to Meta's Spatial SDK, a different SDK. Details and file/line evidence below.

What is *not* the blocker: the emulator. The samples README states all samples except Spatial Mesh and Spatial ML run on the emulator (§5). The blocker is the API shape itself.

---

## Olly's steer — can the API deliver the AMBITIOUS version? (29 Nov 2026)

**Steer (Olly, direct):** *"Definitely keen to significantly improve spacial, it looks very boring at the moment."* He wants a significant spatial improvement, not a token one — the flat panel reads as boring. This section assesses the ambitious version against the API found above, and whether it can clear the spatial judge's bar ("the video must show a room, not a polished phone app").

**The ambitious version, as specified:** cause cards as physical panels placed in space along the time axis; six services as panels along an arc in causal order; the propagation wavefront visible sweeping through the room; the grab as a physical act.

**Assessment: the API does NOT support this version. Not partially — structurally.**

| Ambitious element | API support? |
|---|---|
| Cause cards as separate physical panels along the time axis | **No.** `WindowContainer` is the only standalone panel, and its `placement` is only Above/Below/Left/Right of an anchor window (`Placement.Orientation`, §1d). There is no time-axis line to lay cards along — no coordinates, no depth, no rotation. Three cards would stack as system-placed windows next to each other, not as a timeline in space. |
| Services as panels along an arc in causal order | **No.** Same reason: no arc, no angle, no free position. `Augment` can rotate (`rotation3D`) but is anchored to the main window, not free-standing. |
| Wavefront sweeping visibly through the room | **No panel mechanism for this.** The only thing that can move through 3D space under app control is ECS geometry inside a `Stage`/`SpatialView` (entities with `TransformComponent`) — coloured boundary geometry, not panels. That is a different build (see route (a) in §6), and it was not demonstrated by any sample as a UI wavefront. |
| Grab as a physical act | **No.** No grab API exists for `WindowContainer`s in the reviewed surface. `InteractableComponent`/`CollisionComponent` exist for ECS entities (3D models), not for panels. The GRAB button survives only as a tap inside a container — the current click fallback, not a physical grab. |
| "Significantly improved, not boring" | **Cannot be delivered by the panel API.** Multiple relative windows are still flat rectangles floating next to each other; the user cannot walk a time axis or watch a boundary cross the room. On video this reads as a multi-window desktop, not a room. |

**Curved-panel fallback — honest read:** the fallback as specified ("one wide curved panel with six causal zones") **does not exist in the PICO SDK** (§1f: `VolumeBasePanelType` = Default/Disabled only; curvature is Meta's SDK). The closest real fallback is one wide **flat** planar `WindowContainer` with six zones drawn inside it in 2D. That is the current flat UI in a window with a spatial frame around it. **It would still read as boring/flat** — it is the same polished phone app, larger, floating. It does not clear the judge's bar, and dressing it up as "a room with depth" would be dishonest. Do not build it expecting a Spatial jump.

**Can anything in the API clear the "room, not phone app" bar?** Only route (a) in §6 — a full Compose rewrite into a `Stage` where the room is real ECS 3D space (wavefront as moving boundary geometry, cause/service labels as `AttachmentPanel`s at `Vector3` positions). That is the *only* path in the reviewed API where position carries meaning and the shuffle test could pass. But it is unproven (no sample does it; attachment input/grab unverified; `AndroidView` bridge unverified), and it is a rewrite of the UI layer, not a Wave 3 panel-placement task. The panel-placement version of the ambitious room — the version this spike was asked to verify — is **not achievable with SDK 6.2.8**. If the council wants Spatial above ~5, it must either commit to route (a) with its own build-and-run spike on the Mac, or accept the flat ceiling and re-allocate effort to Innovation/Technical/Polish.

**Headline constraint (root top padding dp(80f), content below y=128):** this constraint belongs to the *flat* app path — the 128px system ActionBar is drawn by `Theme.Material` over `MainActivity`'s content (`MainActivity.kt` buildLayout comment). The spatial path replaces that entirely: launcher becomes `SpatialLaunchActivity` with `Theme.SpatialApp` and the `pico.spatial.windowcontainer.*` manifest meta-data (§2), so the 128px ActionBar — and the dp(80f) workaround for it — **do not carry over**. There is no equivalent documented overlay in the spatial path. Two caveats: (1) the spatial caption bar is a new unknown — `defaultCaptionBarType` controls "whether the caption bar should automatically hide" (API reference, `ContainerProperties`), and its height/overlay behaviour was not verified; (2) if any screen stays flat (e.g. a fallback main container kept as Views), the dp(80f) rule still applies to that screen. Net: no conflict with the headline constraint — the spatial path removes the thing the constraint works around — but do not delete the padding from any screen that remains a plain Activity.

---

## 1. The exact panel API — what exists, and what does not

There is **no** `SpatialPanel`, `Panel`, `XrPanel`, `PanelEntity`, or Views-hosting panel class in `com.pico.spatial.*` 6.2.8. The panel model is two containers plus two attachment mechanisms, all Compose-only:

### 1a. `WindowContainer` — the panel (Compose-only, one Activity each)

- **Declaration:** `fun SpatialAppScope.WindowContainer(id: String, form: Form? = null, defaultSize: WindowContainerSize? = null, resizeType: ContainerResizeType? = null, defaultResizeRestriction: ContainerResizeRestriction? = null, enableMaterialBackground: Boolean? = null, volumeAlignment: VolumeAlignment? = null, defaultVolumeBasePanelType: VolumeBasePanelType? = null, defaultCaptionBarType: CaptionBarType? = null, placement: PlacementContext.() -> Placement? = null, targetActivity: Class<out ComponentActivity>? = null, worldScale: WorldScale? = null, content: @Composable WindowContainerScope.() -> Unit)`
  - Source: PICO API reference 6.2.8, `com.pico.spatial.ui.foundation.dsl` — https://developer.picoxr.com/spatial-api/6.2.8/spatialui/foundation/com.pico.spatial.ui.foundation.dsl/-window-container.html (crawled 29 Nov 2026 16:09 UTC).
  - Key sentences from that page: *"WindowContainer is a window-like container provided by PICO OS. Currently, every WindowContainer is associated with a single android.app.Activity."* and *"Receives a Composable to display app content, will be called after WindowContainer is opened."*
- **Size:** `defaultSize: WindowContainerSize(width, height, depth)` in dp (see Main.kt below); resize via `resizeType: ContainerResizeType` (`Automatic` / `ContentMinSize` / `ContentSize`) and `Modifier.windowConstraints(...)` on the root node.
- **Position: relative only.** `placement: PlacementContext.() -> Placement?` — see §1d. There is no x/y/z, no `Transform`, no rotation parameter on `WindowContainer`.
- **Form:** `Form.Planar` (flat window) or `Form.Volumetric` (bounded 3D volume, `defaultSize` gains a depth). Values confirmed by the manifest comments in the sample (`WelcomeSpace/.../AndroidManifest.xml`, lines 44–52: `0: Automatic … 1: Planar … 2: Volumetric`) and by `Main.kt:45` (`form = Form.Volumetric`).
- **Opening/closing:** `com.pico.spatial.ui.platform.containers.LocalSpatialNavigator` — `spatialNavigator.openWindowContainer(id, tag, bundle)` / `closeWindowContainer(id, tag)` / `openStage(id, style)` (see §3 for the sample call sites). Multiple containers can be open at once (WelcomeSpace keeps the main planar container open while opening the volumetric display box; Spatial Audio runs a Stage + a planar Control Panel window — §3).

### 1b. `Stage` — the immersive room (Compose-only, 3D content via ECS, not panels)

- **Declaration:** `fun SpatialAppScope.Stage(id: String, immersion: Immersion? = null, brightness: Brightness? = null, upperLimbRenderMode: UpperLimbRenderMode? = null, targetActivity: Class<out ComponentActivity>? = null, content: @Composable StageScope.() -> Unit)` — same API reference, `SpatialAppScope` page.
- A Stage hosts 3D content through `SpatialView` + ECS entities (`com.pico.spatial.core.ecs.Entity`, `TransformComponent`), **not** through View panels. 2D UI inside a Stage is still Compose.

### 1c. `Augment` — floating Compose content anchored to the main window

- **Declaration:** `fun Augment(anchor: NormalizedPoint3D, alignment: AugmentContentAlignment, offset: DpOffset3D = DpOffset3D.Zero, rotation3D: Rotation3D? = null, followViewpoints: Set<ViewPoint> = ViewPoint.All, cornerRadius: Dp = …, enableMaterialBackground: Boolean = true, focusable: Boolean = true, windowSizeBehaviors: WindowSizeBehaviors = WindowSizeBehaviors.Adaptive, content: @Composable () -> Unit)` — `com.pico.spatial.ui.foundation.window.Augment` (API reference 6.2.8).
- *"A Augment is a container that can be placed around the main window."* Anchor is a normalised point relative to the WindowContainer's top-left corner: `(0,0,0)` top-left-back, `(1,1,1)` bottom-right-front. It **does** take `rotation3D` and a 3D offset — the closest thing to a free-floating panel — but it is (a) `@Composable` content only, and (b) **anchored to the main window**, not a free-standing panel at an arbitrary room coordinate. It cannot express "six service panels along an arc in causal order" independent of the main window.

### 1d. `Placement` — the whole positioning model for WindowContainers

- `class Placement` in `com.pico.spatial.ui.foundation.dsl`: *"Placement is used to describe the original position of a window container relative to anchorContainer when a new window container is created."* (API reference, `-placement/index.html`.)
- `Placement.Orientation` enum values (API reference, `-placement/-orientation/index.html`, full text): **None** ("no placement"), **Above** ("Above the anchor window"), **Below**, **Left** ("To left of the anchor window"), **Right**. That is the entire vocabulary. No coordinates, no depth, no angle, no arc.

### 1e. `SpatialView` + `AttachmentPanel` — the only free-3D-position UI mechanism (Compose-only, attachments, not panels)

- `com.pico.spatial.ui.foundation.content.SpatialView` takes `initial` / `update` / `attachments` lambdas. Inside `attachments`, `AttachmentPanel(id = …) { /* @Composable content */ }` attaches a small Compose surface to a 3D entity; its position is set in metres via ECS: `components.get<TransformComponent>()?.setPosition(Vector3(0f, 0.28f, 0.28f))`.
  - Evidence (on-machine sample): `step0/WelcomeSpace/app/src/main/java/com/pico/spatial/sample/welcomespace/ui/display/ItemDisplayVolume.kt:237` (`AttachmentPanel(id = ATTACHMENT_ID)` rendering a `Badge` + `Text` name tag), lines 194–199 (`attachments.entity(ATTACHMENT_ID)` … `setPosition(NAME_TAG_POSITION)`), lines 430–431 (`private val NAME_TAG_POSITION = Vector3(0f, 0.28f, 0.28f)`).
- This is the **only** place in the SDK surface reviewed where UI content gets a free `Vector3` position. But: content is Compose, it is an *attachment to a 3D entity inside one Volumetric WindowContainer* (a name tag on a furniture model), not a standalone panel; no sample uses multiple AttachmentPanels as primary UI; input/grab support for attachments is undocumented in the material reviewed. It is a follow-up research lead, not a proven API for the Wave 3 goal — see §6.

### 1f. What does NOT exist (negative results, checked)

- No `SpatialPanel` / `PanelEntity` / `XrPanel` / Views-panel class in PICO's 6.2.8 API reference or in any on-machine sample. The `SpatialPanel` + `PanelEntity.create(...)` + `SpatialAndroidViewPanel` hits in web search are **Google's Jetpack XR SDK** (`developer.android.com/develop/xr/jetpack-xr-sdk/ui-views`), a different SDK for Android XR devices — **not** PICO OS 6, and there is no evidence in the PICO docs or samples that PICO exposes Jetpack XR APIs. Do not code against those names for this app (the Step 0 log already flagged this exact confusion, `step0/STEP0-LOG.md` §09:13).
- No `AndroidView` / `ComposeView` mention anywhere in PICO's docs or the on-machine samples: `grep -rn -i "androidview|composeview|SpatialPanel|XrPanel"` over `WelcomeSpace/app/src` + `PICO-Spatial-SDK-Samples/readmes` + `step0/*.md` returned **zero** AndroidView/ComposeView/SpatialPanel hits (only `AttachmentPanel` at `ItemDisplayVolume.kt:237` and prose "panel" mentions in readmes). The standard Jetpack Compose interop `androidx.compose.ui.viewinterop.AndroidView` is therefore **unverified** for PICO WindowContainers — and note WelcomeSpace's own `app/build.gradle.kts` *excludes* `androidx.compose.ui`, `ui-graphics`, `ui-text` and `foundation` via `resolutionStrategy` (lines ~107–114), i.e. PICO ships its own Compose runtime; assuming stock Compose interop works inside it is unsafe without a build-and-run test.
- No curved-panel API in PICO 6.2.8: `VolumeBasePanelType` has exactly two entries — Default ("Default volume base panel appearance") and Disabled ("Disabled volume base panel state") (API reference, `-volume-base-panel-type/index.html`). The curved-panel API found in search (`IsdkCurvedPanel`, `fieldOfView`, `PanelShapeType.CYLINDER`) is **Meta's Spatial SDK** (`developers.meta.com`), not PICO's.

## 2. Can a plain `android.app.Activity` host spatial panels? No.

- **War-Room today:** `MainActivity : Activity()` — `war-room/app/src/main/java/com/pico/warroom/MainActivity.kt:99` (`class MainActivity : Activity()`), plain `android.app.Activity`, `setContentView(scroll)` with Views built in code. Manifest (`war-room/app/src/main/AndroidManifest.xml`): `android:theme="@android:style/Theme.Material"`, no spatial `<meta-data>`, no spatial activity.
- **What the SDK requires:** the spatial app is declared in the **Application**, not the Activity, and launched from a stub activity:
  - Launcher activity: `class LaunchActivity : SpatialLaunchActivity()` — `WelcomeSpace/.../platform/LaunchActivity.kt:21` (whole file; import `com.pico.spatial.ui.platform.stub.SpatialLaunchActivity`). `SpatialLaunchActivity` is the required base; its own superclass could not be verified on this machine (no `com.pico.spatial` AARs in this VM's Gradle cache — `~/.gradle/caches/modules-2/files-2.1/com.pico.spatial` does not exist — so no bytecode to inspect; the class is only evidenced by this import + subclass).
  - App entry: `SpatialApplication : Application()` calls `launch(::mainApp)` in `onCreate()` — `WelcomeSpace/.../platform/SpatialApplication.kt:28–34` (`import com.pico.spatial.ui.foundation.dsl.launch`). `launch` is described in the API reference as: *"Extension function for android platform, use Application as receiver to start a spatial app context"* (`dsl/index.html`, L25).
  - `mainApp(scope: SpatialAppScope)` declares `DefaultWindowContainer { … }`, extra `WindowContainer(…)`s and `Stage(…)` — `WelcomeSpace/.../Main.kt:28–62`.
  - Manifest: the launcher activity carries spatial `<meta-data>` — `pico.spatial.windowcontainer.id` (`MainPage`), `.style` (`1` = Planar), `.defaultsize` (`1280x720`), `.resizetype`, `.worldscaletype`, `.materialbackground` — `WelcomeSpace/.../AndroidManifest.xml:38–82`; `android:theme="@style/Theme.SpatialApp"`, `android:configChanges="screenSize|smallestScreenSize|screenLayout|orientation|density|uiMode|keyboardHidden|navigation|keyboard"`.
  - `targetActivity` on `WindowContainer`/`Stage` is typed `Class<out ComponentActivity>` — a plain `android.app.Activity` **cannot** be a target activity (it is not a `ComponentActivity`). War-Room's `MainActivity` therefore cannot host a WindowContainer as-is.
- **What changes:** (1) add a `SpatialApplication : Application()` calling `launch(::mainApp)`; (2) replace/augment the launcher with a `SpatialLaunchActivity` subclass + the `pico.spatial.windowcontainer.*` manifest meta-data + `Theme.SpatialApp`; (3) add the Compose toolchain War-Room entirely lacks today — `buildFeatures { compose = true }`, the Compose compiler plugin, `androidx.activity:activity-compose`, navigation-compose, and the spatial-ui Compose dependencies (WelcomeSpace `app/build.gradle.kts` is the template; War-Room's `gradle/libs.versions.toml` + `app/build.gradle.kts` contain **zero** Compose entries — verified by grep, no matches); (4) rewrite the UI layer from Views (`LinearLayout`/`TextView`/`Button` built in code) into `@Composable` content (or attempt the unverified `AndroidView` bridge). This is a shell + UI-stack rewrite, not an incremental addition. The pure-logic layers (`RoomState`, `Scorer`, `TimeAxis`, `IncidentGenerator`) are untouched by this — they carry no Android UI imports — but every pixel on screen would need re-expression in Compose.

## 3. Do the on-machine samples demonstrate Views-in-panels? No.

Samples present on this machine: `step0/PICO-Spatial-SDK-Samples/` (index repo: `README.md` + `readmes/` only — the 8 samples are separate repos; only **WelcomeSpace** is checked out in full under `step0/WelcomeSpace/`).

- **WelcomeSpace** (`step0/PICO-Spatial-SDK-Samples/readmes/WelcomeSpace_en.md`): "WindowContainers — Planar … Volumetric … Stage … Cross-container communication … Lifecycle management". Its UI is **100% Compose**: `Main.kt` declares `DefaultWindowContainer { PicoTheme { MainNavHost(Modifier.windowConstraints(width = 1280.dp, height = 720.dp)) } }` (lines 32–35), a volumetric `WindowContainer(id = "display_box", form = Form.Volumetric, …)` (lines 38–55), and `Stage(id = "room", immersion = Immersion(default = 100, min = 0, max = 100)) { PicoTheme { FullSpaceRoom() } }` (lines 57–62). No `android.view.View`, no `AndroidView`, no XML layout is used for spatial content anywhere in the sample.
- **Multi-container proof (the closest thing to "multiple panels"):** `FurnitureLibraryPage.kt:49–79` — `val spatialNavigator = LocalSpatialNavigator.current` (import `com.pico.spatial.ui.platform.containers.LocalSpatialNavigator`, line 35), then `spatialNavigator.openWindowContainer(WINDOW_CONTAINER_DISPLAY_BOX_ID, modelName, Bundle().apply { putString(…) })` on item select, and `closeWindowContainer(…)` on dispose (lines 50–58). `MainNavHost.kt:45,60` opens the Stage (`spatialNavigator.openStage(id = STAGE_ROOM_ID, style = StageStyle.Full)`). So **multiple WindowContainers + a Stage open simultaneously is demonstrated** — but each hosts Compose, each is one Activity, and each is placed only relative to its anchor.
- **Spatial Audio readme** (`readmes/SpatialAudio_en.md:9`): *"The immersive Stage renders the 3D scene … while a planar Control Panel window lets users enable/disable ambient audio and bird audio independently."* Same pattern: Stage + one planar window, Compose.
- **No sample** on this machine shows a View inside a panel, a panel at 3D coordinates, an arc of panels, or a curved panel. Grep over all sample sources + readmes (§1f) confirms zero hits.

## 4. Minimal integration sketch (what Wave 3 would have to build — shape only, no implementation)

If the council still wants the nearest achievable spatial version, the honest shape under the *actual* API is:

```kotlin
// 1. New Application class (replaces nothing yet; manifest android:name):
class WarRoomApplication : Application() {
    override fun onCreate() { super.onCreate(); launch(::warRoomApp) }
}
// 2. New launcher (replaces MainActivity as LAUNCHER; MainActivity's Views code is retired or bridged):
class LaunchActivity : SpatialLaunchActivity() // com.pico.spatial.ui.platform.stub.SpatialLaunchActivity
// 3. Manifest: launcher activity gets pico.spatial.windowcontainer.id/style/defaultsize/resizetype/
//    worldscaletype/materialbackground meta-data + Theme.SpatialApp (WelcomeSpace AndroidManifest.xml:38-82).
// 4. App entry — one container per card/service is declarable, but placement is relative-only:
fun warRoomApp(scope: SpatialAppScope) = with(scope) {
    DefaultWindowContainer { PicoTheme { /* main triage, Compose rewrite of MainActivity */ } }
    WindowContainer(id = "cause_c1", placement = { Placement(anchorContainer = …, orientation = …) },
        defaultSize = WindowContainerSize(560.dp, 720.dp), targetActivity = …::class.java) {
        PicoTheme { /* C1 card as Compose — or AndroidView(...) hosting the old card View: UNVERIFIED */ }
    }
    // … repeat for C2, C3 and the six services (9 extra containers = 9 extra Activities) …
    Stage(id = "room", immersion = Immersion(default = 100, min = 0, max = 100)) {
        PicoTheme { /* SpatialView room: ECS entities for the wavefront boundary; AttachmentPanels
                        positioned by TransformComponent.setPosition(Vector3(x, y, z)) are the only
                        free-3D-position UI — Compose content, small surfaces, input unverified */ }
    }
}
// 5. Runtime: LocalSpatialNavigator.current.openWindowContainer("cause_c1", tag, bundle) /
//    closeWindowContainer(...) to show/hide cards as the scrub/grab state changes.
```

Notes on the sketch: the `placement = { … }` lambda can only return Above/Below/Left/Right of an anchor — it **cannot** lay the three cause cards along the time axis or the six services along an arc. Each extra `WindowContainer` is a separate `Activity` (API doc, §1a), so 9 panels = 9 Activities plus the main one; the scrub-driven wavefront sweep across them has no API — it would have to be faked by opening/closing/re-placing containers, with system-controlled final positions. The GRAB button survives trivially (it is just a Compose `Button` / `AndroidView` button inside a container), but a *spatial* grab (hand/controller ray grabbing a panel in space) has no API in the reviewed surface — `InteractableComponent` + `CollisionComponent` exist for ECS entities (see `ItemDisplayVolume.kt:47–51,177–186`), not for WindowContainers.

## 5. Risks / gotchas

1. **Compose-only is the whole API.** Every content slot in the SDK (`WindowContainer`, `Stage`, `Augment`, `AttachmentPanel`) is `@Composable`. War-Room is a Views app with zero Compose dependencies; adopting spatial means adopting Compose and rewriting the UI layer. The `AndroidView` bridge that would preserve the existing card `LinearLayout`s is standard Jetpack Compose interop, **not** a PICO API, and is unverified against PICO's forked Compose runtime (WelcomeSpace excludes stock `androidx.compose.ui` — §1f).
2. **No free 3D placement for panels.** `Placement.Orientation` = None/Above/Below/Left/Right only. The arc, the time-axis line, and per-panel rotation are inexpressible for `WindowContainer`. The system, not the app, controls final container positions (cf. OpenXR spatial-container model: "A Spatial Container's position is controlled by the system").
3. **One Activity per WindowContainer.** 3 cause cards + 6 service panels as separate containers = 10 Activities; lifecycle, navigation, state sharing (the `RoomState` singleton would need to move to Application/Koin scope, as WelcomeSpace does with Koin scopes) and open/close churn are all new complexity. `SpatialContainer` doc: *"The name of the SpatialContainer. Different types of SpatialContainers can share the same name, the same type of SpatialContainers should use unique names when defined in android.app.Application scope."*
4. **No curved panels.** `VolumeBasePanelType` = Default/Disabled only. The curved-panel fallback as specified ("one wide curved panel with six causal zones") is **not supported** by any PICO API found. The nearest fallback is one wide **flat** planar `WindowContainer` with six zones drawn inside it in 2D — i.e. the current flat UI inside a spatial window. That does not move Spatial (Loop 2 judge: flat ceiling ~5; "a single flat panel with zones is not enough for 9").
5. **Emulator is fine; input is the open question.** Samples README (`PICO-Spatial-SDK-Samples/README.md:28,31`): *"Open the project in Android Studio and run it on the PICO Emulator or a PICO OS 6 device"*; *"All samples run on both the PICO Emulator and physical devices, except Spatial Mesh and Spatial ML, which require a physical PICO OS 6 device."* So WindowContainer/Stage/Augment run on emulator 6.2.1. But spatial *input* (hand/controller grab of a panel) is unproven here: the War-Room team already found `adb input tap` does not register on spatial UI (MEMORY.md, 29 Nov), and no sample demonstrates a grab on a WindowContainer.
6. **ActionBar evidence cuts both ways.** The 128px system ActionBar that hid War-Room's headline is a property of the *flat* app path (`Theme.Material`); a spatial app uses `Theme.SpatialApp` + `SpatialLaunchActivity`, so that specific bug would not carry over — but the spatial caption bar (`defaultCaptionBarType`, "whether the caption bar should automatically hide") is a new unknown to verify live.
7. **Evidence limits of this spike.** No `com.pico.spatial` AARs exist in this VM, so no bytecode/class-level check was possible; `SpatialLaunchActivity`'s superclass and the exact `launch()` signature are evidenced only by sample source + Dokka prose, not by decompilation. Nothing was built or run; all "runs on emulator" claims rest on the samples README, not a local run. A follow-up spike that actually builds the §4 sketch on the Mac (where the toolchain works) is the only way to confirm/reject the `AndroidView`-inside-`WindowContainer` bridge and the `AttachmentPanel`-arc idea.

## 6. Verdict rationale and what could still move Spatial

**FAIL**, because the task's PASS bar requires *"a concrete, documented API for hosting multiple Android Views panels in 3D space that a plain-or-spatial Activity can use in the PICO emulator (6.2.1)"* and:

| PASS requirement | Finding |
|---|---|
| Host **Android Views** as panels | No PICO API does this. All content slots are `@Composable`. No sample, doc, or grep hit shows a View in a panel. |
| **Multiple** panels | Demonstrated — but only as `WindowContainer`s (one Activity each) with relative placement, or as `Augment`s anchored to the main window. |
| **In 3D space** (time axis / arc / wavefront sweep) | Not expressible: `Placement.Orientation` is only Above/Below/Left/Right of an anchor. No coordinates, no rotation, no arc for panels. |
| Usable in the **emulator 6.2.1** | Yes for WindowContainer/Stage (README:31) — this leg passes, but it cannot rescue the other three. |
| Named classes/methods + sample/doc proof | Named: `SpatialAppScope.WindowContainer/Stage`, `SpatialLaunchActivity`, `launch`, `LocalSpatialNavigator`, `Augment`, `SpatialView`/`AttachmentPanel`. But they prove a **Compose-only, relative-placement** model — i.e. they prove the FAIL. |

**Blocker, stated plainly:** PICO's panel model is *windows managed by the system compositor*, not *panels placed by the app in 3D space*. The Wave 3 goal as specified (cards on a time axis, services on an arc, wavefront sweeping a boundary through the room) needs app-controlled 3D placement of UI surfaces, which the SDK does not offer for panels. The only app-controlled 3D positions in the SDK are ECS entity transforms — and the only UI that can ride on those is small Compose `AttachmentPanel`s, not Views panels.

**Curved-panel fallback: NOT supported.** No curvature parameter exists on any PICO panel/container API reviewed. What *is* supported as a fallback is a single wide flat planar `WindowContainer` with six 2D zones — which is the current flat UI in a window, and per the Loop 2 spatial judge cannot lift Spatial above ~5.

**What could still legitimately move Spatial (for the council, not this spike):**
- (a) **Full Compose rewrite + Stage + `SpatialView` room**: rebuild the triage as Compose inside a `Stage`, put the wavefront in as ECS entities (coloured boundary geometry that actually moves through 3D space as the scrubber moves), and use `AttachmentPanel`s for the cause/service labels at `Vector3` positions. This is the only route in the reviewed API where *position carries meaning* — but it is a rewrite plus an unproven attachment-arc, and the wavefront would be 3D geometry, not panels.
- (b) **Multiple relative WindowContainers** (main + C1/C2/C3 + services, opened/closed via `SpatialNavigator` as the scrub crosses thresholds): real multi-window spatial, demonstrable on the emulator, but positions are system-chosen relative slots, not a designed arc — likely Spatial 6–7 at best, and 10 Activities is heavy.
- (c) **Accept the flat ceiling (~5) and re-allocate** to Innovation/Technical/Polish, as the Loop 2 spatial judge already advised if the spike fails.

## Evidence index (files actually read)

- `spike-build/war-room/app/build.gradle.kts` (lines 32–46: spatial BOM + 7 artifacts, linked, never imported) and `war-room/gradle/libs.versions.toml` (`spatialBom = "6.2.8"`).
- `spike-build/war-room/app/src/main/java/com/pico/warroom/MainActivity.kt:99` (`class MainActivity : Activity()`); `war-room/app/src/main/AndroidManifest.xml` (Theme.Material, no spatial meta-data).
- `spike-build/step0/WelcomeSpace/app/src/main/java/com/pico/spatial/sample/welcomespace/Main.kt:28–62` (DefaultWindowContainer / WindowContainer display_box / Stage room); `platform/LaunchActivity.kt:21`; `platform/SpatialApplication.kt:28–34` (`launch(::mainApp)`); `app/src/main/AndroidManifest.xml:38–82` (spatial meta-data); `app/build.gradle.kts` (compose=true, compose compiler, activity-compose, Compose exclusions).
- `step0/WelcomeSpace/.../ui/display/ItemDisplayVolume.kt:237` (AttachmentPanel), `:194–199` (entity position), `:430–431` (NAME_TAG_POSITION Vector3).
- `step0/WelcomeSpace/.../ui/furniture/FurnitureLibraryPage.kt:35,49–79` (LocalSpatialNavigator open/closeWindowContainer); `ui/navigation/MainNavHost.kt:45,60` (openStage).
- `step0/PICO-Spatial-SDK-Samples/README.md:28,31` (emulator; Mesh/ML device-only); `readmes/WelcomeSpace_en.md` (WindowContainer/Stage/ECS); `readmes/SpatialAudio_en.md:9` (Stage + planar Control Panel).
- PICO API reference 6.2.8 (developer.picoxr.com, crawled 29 Nov 2026): `ui.foundation.dsl` index (WindowContainer/Stage signatures, `launch` prose), `-window-container.html`, `-placement/index.html`, `-placement/-orientation/index.html` (None/Above/Below/Left/Right), `-container-properties/index.html`, `ui.foundation.window/-augment.html`, `ui.platform.resize/-volume-base-panel-type/index.html` (Default/Disabled), `-spatial-app-scope/index.html`.
- Negative grep: `androidview|composeview|SpatialPanel|XrPanel` over WelcomeSpace sources + sample readmes + step0 docs — zero relevant hits; `grep compose` over War-Room gradle files + sources — zero hits.
- `step0/STEP0-LOG.md` §09:13 (Jetpack XR ≠ PICO; do not code against Jetpack XR names) and §09:40 (Linux/Primer blocker — why no AARs are on this VM); `council-loops/loop-2/judge-spatial.md` §5 (Wave 3 acceptance bar; flat ceiling ~5; curved-panel fallback "minimum" per Loop 1, but see §6 above — the API does not offer it).
