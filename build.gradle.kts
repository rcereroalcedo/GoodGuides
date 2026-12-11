// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // Firebase: lee el archivo google-services.json del proyecto
    alias(libs.plugins.google.services) apply false
}