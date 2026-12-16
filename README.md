# Better Fullscreen – inoffizieller Forge-Port (1.20.1, Forge 47)

Original von Bestsoft100: https://github.com/Bestsoft101/Better-Fullscreen (GPL-3.0, Stand 1.20.1-backport / 2.3.0_01).
Portiert im Dezember 2026. Dieser Port steht ebenfalls unter GPL-3.0 (siehe LICENSE.txt).
Der Teil "Borderless ohne Fullscreen-Optimierungen" stammt aus Cubes Without Borders (MIT).

## Bauen
1. JDK 17 installieren (z. B. Temurin 17), Internetverbindung nötig.
2. Windows: BUILD.bat doppelklicken. Sonst: `./gradlew build`
3. Ergebnis: build/libs/BetterFullscreen-2.3.0_01-forge-mc1.20.1.jar

## Unterschiede zum Fabric-Original
- Kein b100lib und kein Fabric API nötig; die Menüs sind normale Minecraft-Menüs.
- Konfiguration: Mods-Liste > Config, oder Strg + F11.
- Auflösungsauswahl ist eine einzelne Liste statt drei Spalten.
- Keine eigene Schaltfläche im Sodium/Embeddium-Videomenü. F11 und das Mod-Menü funktionieren trotzdem.
