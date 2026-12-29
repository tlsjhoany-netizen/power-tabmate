# Power Tabmate — primera versión

Proyecto inicial para Android + receptor Bluetooth en Windows.

## Qué incluye
- App Android nativa en Kotlin + Jetpack Compose.
- Conexión Bluetooth Classic RFCOMM con un PC previamente emparejado.
- Panel táctil con botones de atajos.
- Control central de zoom: arrastra hacia arriba para acercar y hacia abajo para alejar.
- Receptor Windows en C# que escucha comandos Bluetooth y los convierte en atajos.

## Requisitos
- Android 8.0 o posterior (recomendado Android 12+).
- Windows 10/11 con Bluetooth.
- Android Studio reciente.
- .NET 8 SDK para compilar el receptor.

## Preparación
1. En Windows, abre Configuración > Bluetooth y dispositivos y empareja el celular con el PC.
2. Abre `windows/PowerTabmateReceiver.sln` en Visual Studio o compila el proyecto con `dotnet build`.
3. Ejecuta el receptor en Windows y acepta la conexión Bluetooth si Windows lo solicita.
4. Abre el proyecto `android/` en Android Studio.
5. Instala la app en el celular, concede permiso de dispositivos cercanos y elige el PC en la lista de dispositivos emparejados.
6. Pulsa Conectar.

## Importante sobre Clip Studio Paint
Los atajos pueden variar según la versión y la configuración de Clip Studio Paint.
Esta versión usa atajos de teclado configurables en el receptor:
- Undo: Ctrl+Z
- Redo: Ctrl+Y
- Zoom in/out: Ctrl + / Ctrl -
- Full screen: F11 (si tu instalación no usa F11, cambia el mapeo en `MainForm.cs`).

Puedes personalizar los atajos desde `windows/MainForm.cs`.

## Limitaciones de esta primera versión
- Es una base funcional para probar el enlace Bluetooth y los comandos; todavía no es un APK firmado ni una app publicada.
- El control central de zoom envía pasos de zoom al arrastrar; no es todavía un zoom analógico continuo.
- La pantalla completa depende del atajo configurado en Clip Studio Paint.
- Para usarla, el receptor de Windows debe permanecer abierto.

## Compilar Android
Abre la carpeta `android/` en Android Studio y espera a que Gradle sincronice.
Luego selecciona Build > Build APK(s).

## Compilar Windows
Desde la carpeta `windows/PowerTabmateReceiver`:
```powershell
dotnet restore
dotnet build
dotnet run
```
