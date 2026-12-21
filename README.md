<!-- calidad:inicio -->
![Calidad](https://img.shields.io/badge/Calidad-sin%20c%C3%B3digo-lightgrey) ![Aprobar](https://img.shields.io/badge/Aprobar-no-red) ![Destacar](https://img.shields.io/badge/Destacar-no-lightgrey)

**Calidad (7 dimensiones):** sin código en `main` (no evaluable).
<!-- calidad:fin -->

# app-kmp

App Android de **Turnos**, hecha con Kotlin Multiplatform y Compose Multiplatform. Es el cliente de los dos servicios del proyecto: el de **catálogo** (profesionales y categorías) y el de **turnos** (cuentas, turnos libres y reservas). Nunca habla con la cátedra: todo pasa por esos servicios.

## Tecnologías

| Tecnología | Versión | Para qué |
|---|---|---|
| Kotlin Multiplatform | 2.2.20 | Lenguaje y código compartido en `commonMain` |
| Compose Multiplatform | 1.9.0 | Pantallas con Material 3 |
| Voyager | 1.1.0-beta03 | Navegación: cada pantalla es una clase `Screen` |
| Android Gradle Plugin | 8.13.0 | Compilación Android (SDK 36, mínimo 24) |
| Kover | 0.9.1 | Cobertura de las pruebas |
| Gradle | 8.14.3 | Build, con el wrapper (`./gradlew`) |

Las versiones son las del ejemplo de la cátedra y están todas en `gradle/libs.versions.toml`.

## Requisitos

- JDK 21.
- Android SDK con la plataforma 36. Android Studio lo instala; por terminal, se indica su ubicación en `local.properties` (`sdk.dir=/ruta/al/Android/Sdk`) o con la variable `ANDROID_HOME`. `local.properties` no se versiona.
- Un emulador o un teléfono con Android 7.0 (API 24) o superior para ejecutar la app.
- No hace falta instalar Gradle: `./gradlew` descarga la versión correcta. En Windows se usa `gradlew.bat`.

## Compilar y probar

```bash
./gradlew :composeApp:assembleDebug   # compila el APK de debug
./gradlew :composeApp:installDebug    # lo instala en el emulador o teléfono conectado
./gradlew check                       # corre las pruebas y lint
./gradlew koverHtmlReport             # reporte de cobertura en composeApp/build/reports/kover/html
```

El APK queda en `composeApp/build/outputs/apk/debug/composeApp-debug.apk`. También se puede abrir la carpeta en Android Studio y ejecutar la configuración `composeApp`.

## Integración continua

En cada pull request y en cada push a `dev` y `main`, GitHub Actions compila el APK, corre `check` (pruebas y lint) y genera el reporte de cobertura de Kover, que queda como artefacto de la corrida. Ver `.github/workflows/build.yml`.

## Estructura

```
composeApp/
├── build.gradle.kts                 configuración del módulo: solo Android
└── src/
    ├── commonMain/kotlin/ar/edu/um/prog2/yanez/turnos/
    │   ├── App.kt                   raíz de la app: tema y navegación
    │   └── screens/                 pantallas, una clase Screen por archivo
    ├── commonTest/                  pruebas
    └── androidMain/                 MainActivity, manifiesto y recursos de Android
```

- Paquete y `applicationId`: `ar.edu.um.prog2.yanez.turnos`.
- La app sigue el patrón **MVVM**: cada pantalla dibuja el estado de su `ViewModel` y le manda los eventos del usuario. Las pantallas no llaman a los servicios.
- La raíz (`App`) y las pantallas son **clases**, no funciones sueltas.
