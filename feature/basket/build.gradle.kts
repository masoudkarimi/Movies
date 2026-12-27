plugins {
    id("ir.masoudkarimi.gradle.android.feature")
    id("ir.masoudkarimi.gradle.android.library.compose")
}

android {
    namespace = "ir.masoudkarimi.basket_screen"
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(projects.domain.basket)
}
