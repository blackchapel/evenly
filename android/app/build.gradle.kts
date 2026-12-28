import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// MAJOR.MINOR lives in android/version.properties; the workflows add the rest.
val baseVersionName = Properties().apply {
    rootProject.file("version.properties").inputStream().use { load(it) }
}.getProperty("VERSION_NAME")

fun property(name: String) = project.findProperty(name) as String?

// Public values that differ per environment. Empty in local builds without them.
fun environment(name: String) = "\"" + (System.getenv(name) ?: "") + "\""

android {
    namespace = "vip.blackchapel.evenly"
    compileSdk = 35

    defaultConfig {
        applicationId = "vip.blackchapel.evenly"
        minSdk = 26
        targetSdk = 35
        versionCode = property("appVersionCode")?.toIntOrNull() ?: 1
        versionName = property("appVersionName") ?: baseVersionName
        buildConfigField("String", "SUPABASE_URL", environment("SUPABASE_URL"))
        buildConfigField("String", "SUPABASE_PUBLISHABLE_KEY", environment("SUPABASE_PUBLISHABLE_KEY"))
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", environment("GOOGLE_WEB_CLIENT_ID"))
    }

    signingConfigs {
        create("release") {
            val keystorePath = System.getenv("KEYSTORE_PATH")
            if (!keystorePath.isNullOrEmpty()) {
                storeFile = file(keystorePath)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        // Local builds always use the develop package, so they never touch the real app.
        debug {
            applicationIdSuffix = ".dev"
            resValue("string", "app_name", "Evenly Dev")
        }
        release {
            // ".dev" for test builds from the workflow, empty for production.
            val suffix = property("appIdSuffix").orEmpty()
            applicationIdSuffix = suffix
            resValue("string", "app_name", if (suffix.isEmpty()) "Evenly" else "Evenly Dev")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.navigation:navigation-compose:2.8.3")

    testImplementation("junit:junit:4.13.2")
}
