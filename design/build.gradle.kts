plugins {
    kotlin("android")
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0"
}

android {
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":common"))
    implementation(project(":core"))
    implementation(project(":service"))

    implementation(libs.kotlin.coroutine)
    implementation(libs.androidx.core)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.coordinator)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.viewpager)
    implementation(libs.google.material)
    implementation(libs.zxing.core)

    // COUI：ColorOS 17 风格的 Compose 组件与视觉效果库
    implementation("io.github.itoseo:coui:17.0.3")
    implementation("androidx.compose.ui:ui:1.13.0")
    implementation("androidx.compose.foundation:foundation:1.13.0")
    implementation("androidx.activity:activity-compose:1.13.0")

    // Material You (Material 3)
    implementation("androidx.compose.material3:material3:1.5.0-alpha27")

    implementation("top.yukonga.miuix.kmp:miuix-ui:0.9.5-rc07")
    implementation("top.yukonga.miuix.kmp:miuix-preference:0.9.5-rc07")
    implementation("top.yukonga.miuix.kmp:miuix-blur:0.9.5-rc07")
    implementation("top.yukonga.miuix.kmp:miuix-icons-symbol:0.9.5-rc07")
    implementation("top.yukonga.miuix.kmp:miuix-glass:0.9.5-rc07")
}
