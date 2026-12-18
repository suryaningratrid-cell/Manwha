plugins {
	alias(libs.plugins.dragon.library)
}

android {
	namespace = "org.elnix.dragonlauncher.services.island"
}

dependencies {
	implementation(libs.kotlin.stdlib)
	implementation(libs.androidx.annotation)
}
