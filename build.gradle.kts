plugins {
    // Plugins que se usan desde el catálogo de versiones (libs.***)
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false

    // Plugin de Google Services para Firebase (solo aquí lleva versión)
    id("com.google.gms.google-services") version "4.4.2" apply false
}
