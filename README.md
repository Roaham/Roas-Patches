# Roa's Patches

Parches de **Morphe** para mejorar **GitHub Mobile (`com.github.android`)** con estética **Catppuccin Mocha / `system24`** (acento Mauve `#cba6f7`, bordes rectos `0px`, tipografía monoespaciada), feed diario de repositorios en tendencia, puente a funciones exclusivas de navegador y un menú de ajustes modular.

### Añadir a Morphe Manager

Pulsa para añadir esta fuente: https://morphe.software/add-source?github=Roaham/Roas-Patches

## Parches incluidos

<!-- PATCHES_START EXPANDED -->

| Parche | Por defecto | Qué hace |
| --- | --- | --- |
| **Trending & Discovery Feed** | Sí | Feed diario/semanal/mensual con selector de fuente (`GitHub Trending`, `OSS Insight`, `GitHub Search API`, `Hacker News`), filtro por lenguaje, caché de 15 min y acciones rápidas (`app`, `web`, `clone`, `zip`). |
| **Browser Features Bridge** | Sí | Mejora la `WebViewActivity` interna con barra inferior TUI (`←`, `→`, `↻`, `pc/mob`, `css/raw`, `ext`, `url`), CSS Catppuccin Mocha opcional, User-Agent de escritorio y Hub web (`github.dev`, `Code Search`, `Settings`, `Actions`, `Insights`, `Network Graph`, `DeepWiki`, `Star History`, descarga `.zip`). |
| **TUI Quick Dock** | Sí | Dock flotante contraíble `[gh+]` (`trend · web · cfg`) con posición configurable y menú de ajustes en tiempo de ejecución. |
| **Catppuccin Mocha Theme** | Sí | Reemplaza la paleta oscura XML de GitHub Mobile (`res/values-night/colors.xml`) por Catppuccin Mocha con color de acento configurable (`Mauve`, `Lavender`, `Pink`, `Blue`, `Teal`) y opción `AMOLED`. |
| **Remove tracking permissions** | Sí | Elimina permisos de seguimiento (`AD_ID`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `BIND_GET_INSTALL_REFERRER_SERVICE`) del `AndroidManifest.xml`. |
| **Unlock developer settings shortcut** | No | Añade accesos dentro del menú de ajustes para abrir `DeveloperSettingsActivity` y `TestingSettingsActivity` internos de GitHub. |

<!-- PATCHES_END -->

## Compatibilidad verificada

- **GitHub Mobile (`com.github.android`)**: `v1.289.1` (versionCode `961`, `minSdk 32`, XAPK) + soporte experimental para futuras versiones.
- Certificado original SHA-256: `df08c9f2d809189d9d506497c15745a7395a41536efb433e3aee1aedbe11b261`.

## Menú de ajustes modular

Funciona a dos niveles:
1. **En Morphe Manager / CLI (tiempo de parcheo):** activa o desactiva cada parche de forma independiente (y configura las opciones del tema).
2. **Dentro de la app (`Ajustes → roa's patches :: ajustes`):** solo aparecen las opciones de los parches realmente aplicados (reescrito automáticamente en `finalize` sobre `RoaSettings.getIncludedSettings()`).

## Compilar y parchear en local

Requiere **JDK 17** y Android SDK.

```bash
# Compilar el bundle .mpp y validar API Android (AnimalSniffer)
JAVA_HOME=/usr/lib/jvm/java-17-openjdk ./gradlew buildAndroid

# Resultado en: patches/build/libs/patches-*.mpp
```

Parchear con `morphe-desktop`:

```bash
java -jar morphe-desktop-2.9.0-all.jar patch \
  --validate \
  -p patches/build/libs/patches-1.0.0.mpp \
  -o GitHub_patched.apk \
  GitHub_1.289.1_APKPure.xapk
```

## Licencia

Roa's Patches está licenciado bajo [GNU General Public License v3.0](LICENSE).
