plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.kikni.mpremote"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.kikni.mpremote"
        minSdk = 26
        targetSdk = 34
        versionCode = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()
        versionName = "1.0." + (System.getenv("GITHUB_RUN_NUMBER") ?: "0")
    }
    signingConfigs {
        create("rel") {
            storeFile = file("../signing/release.jks")
            storePassword = System.getenv("KS_PASS")?.takeIf { it.isNotEmpty() } ?: "mpremote"
            keyAlias = "mpremote"
            keyPassword = System.getenv("KS_PASS")?.takeIf { it.isNotEmpty() } ?: "mpremote"
        }
    }
    buildTypes { release { isMinifyEnabled = false; signingConfig = signingConfigs.getByName("rel") } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies { implementation("androidx.security:security-crypto:1.0.0") }
