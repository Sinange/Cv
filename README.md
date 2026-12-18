# SinangeFT

Desktop LAN file transfer client built in Java Swing (`cv.clientForm`), authored by Sinange Brian.

## Features
- Connect to a peer/gateway over TCP (`netstat -r` gateway detection or manual port, default `3000`).
- Multi-file selection and background transfer via `SwingWorker` (`Fshare` and `Freceiver`) with progress bar updates.
- Received file list (`jList1`) with double-click opening via `java.awt.Desktop`.
- System tray integration (`Open` / `Exit`) and saved preferences in `<user.home>/cv/pref.properties`.

## Downloads & Artifacts
Download prebuilt binaries from the **Releases** page rather than cloning build outputs from Git:
- **Windows installer:** `SinangeFT-<version>.exe`
- **Linux package:** `sinangeft_<version>_amd64.deb` (or `SinangeFT-linux-app-image.tar.gz`)
- **Portable JAR:** `CV.jar`

## Building from Source
1. Open the NetBeans project (`CV`) or compile `src/cv/*.java` against your target JDK.
2. Package the application JAR as `CV.jar` with main class `cv.CV`.

### Windows (`jpackage`)
Stage `CV.jar` in a separate folder (do not pass `.` as `--input`):
```powershell
mkdir jp_input
copy CV.jar jp_input\
jpackage --input jp_input --name SinangeFT --vendor "Sinange Brian" --description "File transfer App" --main-jar CV.jar --main-class cv.CV --type exe --icon cv.ico --win-dir-chooser --win-shortcut --win-menu --win-menu-group "SinangeFT"
```
## run the file
 Double Click SinangeFT-1.0.exe 

###Linux
```bash
mkdir -p /tmp/jp-in
cp CV.jar /tmp/jp-in/
jpackage --input /tmp/jp-in --name SinangeFT --vendor "Sinange Brian" --description "File transfer App" --main-jar CV.jar --main-class cv.CV --type deb --icon logo.png --linux-shortcut
```
## run the file
sudo apt install ./sinangeft_*.deb
