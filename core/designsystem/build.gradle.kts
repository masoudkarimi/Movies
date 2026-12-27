plugins {
    id("ir.masoudkarimi.gradle.android.library")
    id("ir.masoudkarimi.gradle.android.library.compose")
}

android {
    namespace = "ir.masoudkarimi.core.designsystem"
}

dependencies {
    implementation(libs.coil)
}
