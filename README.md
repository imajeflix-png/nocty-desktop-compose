# NOCTY Desktop Compose

Compose Multiplatform desktop foundation inspired by NOCTY Android business/state models, without Android UI code or Android Dynamic Island/blur implementations.

## Native overlay hook

`ui/island/IslandOverlay.kt` defines the transparent overlay window boundary. Windows-specific JNA click-through can be added to the overlay window handle; the structure is kept separate from the main custom-titlebar window.
