# CityBuilder 2.5D (v0.0.6.1 alpha)

2.5D isometric city-builder strategy game written in pure Java 21.

## Download ([Releases](../../releases))
* **Windows:** `CityBuilder25D-Windows.zip` -> extract and run `CityBuilder25D.exe`
* **Linux (Ubuntu/Mint/Debian):** `sudo apt install ./CityBuilder25D-Linux.deb`
* **Android:** `CityBuilder25D-Android.apk`

## Linux Flatpak Installation & Troubleshooting
1. **Standard install:**
```bash
flatpak install -y ./CityBuilder25D.flatpak && flatpak run io.github.citybuilder25d
```
2. **If user-scope is required:**
```bash
flatpak remote-add --user --if-not-exists flathub https://flathub.org
flatpak install --user -y ./CityBuilder25D.flatpak && flatpak run io.github.citybuilder25d
```
3. **If `org.freedesktop.Platform/23.08` is missing:**
```bash
flatpak install -y flathub org.freedesktop.Platform//23.08
flatpak install -y ./CityBuilder25D.flatpak && flatpak run io.github.citybuilder25d
```
4. **If Flathub fails (`GPG verification enabled / no summary found`):**
```bash
flatpak remote-delete --user flathub 2>/dev/null || true
flatpak update --appstream && flatpak install -y ./CityBuilder25D.flatpak
```
*(Note: On Debian/Ubuntu/Mint, `CityBuilder25D-Linux.deb` works natively without external Flatpak runtimes).*
