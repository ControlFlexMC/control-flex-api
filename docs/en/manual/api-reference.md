# API Reference

> Package: `com.ifels.controlflex.api`  
> Version: 0.9.3
> Thread model: All methods must be called from the client thread unless noted otherwise

## Type List

| Type | Description |
|------|-------------|
| `ControlFlexApi` | Static entry point, access all providers |
| `ButtonName` | Button/axis name constants |
| `IControlFlexPlugin` | SPI plugin interface |
| `ICompatAssetInstaller` | Asset installer (SPI callback parameter) |
| `IActionStateProvider` | Action state queries |
| `IInputProvider` | Controller input queries |
| `IControllerState` | Controller hardware state (live view) |
| `IControllerCapabilities` | Controller hardware capabilities |
| `IPlayerStateRegistry` | Third-party mod state push |
| `IInteractiveContextRegistrar` | Interactive overlay foreground/background declaration |
| `IStateAdaptationProvider` | Effective State adaptation config lookup |
| `IStateAdaptationInfo` | One effective adaptation entry |
| `StateAdaptationType` | DRIVING / HOLDING / CROSSHAIR |
| `StateMoveMode` | ANALOG / EIGHT_WAY / WASD |
| `InputMode` | Input mode (KEYBOARD_MOUSE / MIXED) |
| `ControllerType` | Controller type enum |

> **0.9.0 breaking change**: the `IInputInjector` interface and `ControlFlexApi.getInputInjector()` / `setInputInjector()` were removed. Harnesses that need synthetic gamepad input must stay on 0.8.x.

---

## ControlFlexApi

The single entry point for bridge mods. All methods return safe defaults when ControlFlex is not installed.

```java
public final class ControlFlexApi
```

### Availability

```java
boolean isAvailable()               // ControlFlex installed and fully initialized
boolean isControllerConnected()     // A controller is connected
```

### Provider Access

```java
IActionStateProvider getActionStateProvider()    // null if unavailable
IInputProvider getInputProvider()                // null if unavailable
IPlayerStateRegistry getPlayerStateRegistry()    // null if unavailable
IStateAdaptationProvider getStateAdaptationProvider()  // null if unavailable / too old
IInteractiveContextRegistrar getInteractiveContextRegistrar()  // null if unavailable
```

### Utilities

```java
String getApiVersion()    // e.g. "0.9.3"
void reloadGuides()       // Reload guide definitions
```

---

## State Adaptation Queries

```java
IStateAdaptationInfo getStateAdaptation(
        StateAdaptationType type,
        String targetId
);
```

Returns the **conflict-resolved effective entry**, or `null` when nothing
matches, the target is invalid, or matching entries have no conflict winner.

Target formats:

| Type | Target |
|------|--------|
| `DRIVING` | Entity type id, e.g. `mts:builder_seat`; optional `entity:` prefix |
| `HOLDING` | Item id, e.g. `minecraft:bow`; optional `item:` prefix |
| `CROSSHAIR` | `block:<id>` or `entity:<id>` |

The returned `IStateAdaptationInfo` contains the owning mod, entry name,
targets, override actions, defaults, layers, and for driving entries the
selected `StateMoveMode`.

---

## ButtonName

Name constants for `isButtonPressed(String)` and `getAxisValue(String)`.

```java
// Buttons
ButtonName.A, ButtonName.B, ButtonName.X, ButtonName.Y
ButtonName.DPAD_UP, ButtonName.DPAD_DOWN, ButtonName.DPAD_LEFT, ButtonName.DPAD_RIGHT
ButtonName.LEFT_BUMPER, ButtonName.RIGHT_BUMPER
ButtonName.LEFT_TRIGGER, ButtonName.RIGHT_TRIGGER
ButtonName.LEFT_STICK_CLICK, ButtonName.RIGHT_STICK_CLICK
ButtonName.BACK, ButtonName.START, ButtonName.GUIDE
ButtonName.PADDLE_1 ~ ButtonName.PADDLE_4
ButtonName.TOUCHPAD

// Stick directions (for isButtonPressed)
ButtonName.LEFT_STICK_UP, ButtonName.LEFT_STICK_DOWN
ButtonName.LEFT_STICK_LEFT, ButtonName.LEFT_STICK_RIGHT
ButtonName.RIGHT_STICK_UP, ButtonName.RIGHT_STICK_DOWN
ButtonName.RIGHT_STICK_LEFT, ButtonName.RIGHT_STICK_RIGHT

// Axes (for getAxisValue)
ButtonName.AXIS_LEFT_X, ButtonName.AXIS_LEFT_Y
ButtonName.AXIS_RIGHT_X, ButtonName.AXIS_RIGHT_Y
ButtonName.AXIS_LEFT_TRIGGER, ButtonName.AXIS_RIGHT_TRIGGER
```

---

## IControlFlexPlugin

SPI interface for bridge mods. Registered via `META-INF/services/`.

```java
String getModId()

// Lifecycle callbacks (in call order):
void onInstallCompatConfigs(ICompatAssetInstaller installer)   // Export compat JSON
void onInstallGuideAssets(ICompatAssetInstaller installer)     // Export guide JSON
void onControlFlexReady()                                       // ControlFlex is ready
void onControllerConnectionChanged(boolean connected)           // Controller plug/unplug

// Utility:
boolean requireApiVersion(String minVersion)  // Version check, returns false if unsatisfied
```

### Lifecycle

```
ControlFlex startup
  └── initializeClient()
        → API providers injected (isAvailable() = true)
        → Built-in configs extracted to default/

  └── onKeyMappingsReady()
        └── SPI plugin discovery
              ├── plugin.onInstallCompatConfigs(installer)
              ├── plugin.onInstallGuideAssets(installer)
              └── plugin.onControlFlexReady()

  Runtime:
        └── plugin.onControllerConnectionChanged(connected)
```

---

## ICompatAssetInstaller

Asset installer provided by ControlFlex for exporting resources from the bridge mod's JAR.

```java
boolean install(String resourcePath, String fileName)
```

```java
@Override
public void onInstallCompatConfigs(ICompatAssetInstaller installer) {
    installer.install("/assets/mymod/compat/epicfight_keys.json", "epicfight_keys.json");
}
```

---

## IActionStateProvider

Query ControlFlex action states.

```java
boolean isGameActionActive(String actionId)
boolean isGuiActionActive(String actionId)
Set<String> getActiveGameActions()   // live view — do not cache across ticks
Set<String> getActiveGuiActions()    // live view — do not cache across ticks
```

**Action ID format**: `"modId:keyName"` (e.g. `"epicfight:key.epicfight.attack"`) or short names like `"attack"`, `"use"`.

---

## IInputProvider

```java
boolean isConnected()
IControllerState getControllerState()          // null if disconnected (live view, don't cache)
String getGamepadName()                        // null if disconnected
int getGamepadIndex()                          // -1 if disconnected
IControllerCapabilities getCapabilities()      // null if disconnected
```

---

## IControllerState

Live view of controller hardware state. Sticks -1.0~1.0, triggers 0.0~1.0. Y-axis positive = down.

```java
boolean isConnected()

// Sticks
float getLeftStickX() / getLeftStickY()
float getRightStickX() / getRightStickY()

// Triggers
float getLeftTrigger() / getRightTrigger()
boolean isLeftTriggerPressed() / isRightTriggerPressed()   // threshold 0.5

// Buttons (all camelCase)
boolean isButtonAPressed() / isButtonBPressed() / isButtonXPressed() / isButtonYPressed()
boolean isButtonBackPressed() / isButtonStartPressed() / isButtonGuidePressed()
boolean isLeftBumperPressed() / isRightBumperPressed()
boolean isLeftStickClicked() / isRightStickClicked()
boolean isDpadUpPressed() / isDpadDownPressed() / isDpadLeftPressed() / isDpadRightPressed()
boolean isPaddle1Pressed() ~ isPaddle4Pressed()
boolean isTouchpadPressed()
boolean isShiftLayerActive()

// String queries — prefer ButtonName constants
boolean isButtonPressed(String buttonName)
float getAxisValue(String axisName)
```

---

## IControllerCapabilities

```java
ControllerType getControllerType()   // XBOX / PLAYSTATION / NINTENDO_SWITCH / ...
boolean hasPaddles()
int getPaddleCount()
boolean hasTouchpad()
boolean hasGyro()
boolean hasRumble()
boolean hasAnalogTriggers()
boolean isNintendoLayout()
```

---

## ControllerType

Returned by `IControllerCapabilities.getControllerType()`. Use for platform-appropriate glyphs and layouts.

```java
UNKNOWN, XBOX, PLAYSTATION, NINTENDO_SWITCH, NINTENDO_WII_U,
GENERIC, STEAM_DECK, GOOGLE_STADIA
```

---

## InputMode

```java
KEYBOARD_MOUSE   // keyboard and mouse exclusively
MIXED            // a controller is connected
```

---

## IPlayerStateRegistry

Bridge mods push states for use in compat JSON `playerState` conditions.

```java
void setState(String stateKey, boolean active)  // thread-safe
boolean getState(String stateKey)               // client thread
void clearState(String stateKey)                // remove registration
```

**stateKey format**: `"modId:stateName"` (e.g. `"epicfight:battle_mode"`)

---

## IInteractiveContextRegistrar

Declare interactive overlays: **foreground** when an interactive overlay opens, **background** when it closes. ControlFlex records the class as the active overlay and switches stick behavior for the OVERLAY phase while it is active, and auto-clears on phase exit as a fallback.

```java
void notifyOverlayForeground(String className)   // interactive overlay came to the foreground
void notifyOverlayBackground(String className)   // it returned to the background (paired)
void clearAll()                                   // fallback for mod unload / world exit
```

**className** is the fully-qualified name of the interactive overlay — stick behavior for the class is resolved from ControlFlex compat configuration.

> **0.8.7 breaking change**: renamed from `notifyForeground`/`notifyBackground` (0.8.6). Mods compiled against the 0.8.6 names must be recompiled against this version.

**Client thread only**; null-check `ControlFlexApi.getInteractiveContextRegistrar()` when ControlFlex may be absent.

---

## Thread Model

| Interface | Constraint |
|-----------|-----------|
| `ControlFlexApi` | Client main thread |
| `IActionStateProvider` | Client main thread |
| `IInputProvider` / `IControllerState` | Client main thread (volatile-backed fields) |
| `IControllerCapabilities` | Client main thread |
| `IPlayerStateRegistry.setState()` | **Any thread** |
| `IPlayerStateRegistry.getState()` | Client main thread |
| `IInteractiveContextRegistrar` | Client main thread |
