plugins { id("com.android.application") version "9.5.3" }

// The release workflow passes -PappVersion=1.2.3. Anything else is a local build.
val appVersion = providers.gradleProperty("appVersion").orNull

// Android only installs an update whose versionCode is higher: 1.2.3 -> 1002003.
fun versionCodeOf(version: String): Int {
    val (major, minor, patch) = version.split(".").map(String::toInt)
    require(minor < 1000 && patch < 1000) { "Version out of range: $version" }
    return major * 1_000_000 + minor * 1_000 + patch
}

android {
    namespace = "io.github.mjnitz02.vehiclemotiondots"
    buildToolsVersion = "36.0.0"

    // API 33 is Android 13, which is what the AYN Thor runs. Compiling against the
    // same level means a newer API can't slip in and crash there.
    compileSdk = 33

    defaultConfig {
        applicationId = "io.github.mjnitz02.vehiclemotiondots"
        minSdk = 33
        targetSdk = 33
        versionCode = appVersion?.let(::versionCodeOf) ?: 1
        versionName = appVersion ?: "dev"
    }

    buildTypes {
        // Its own app ID, so a test build installs next to the released app.
        debug { applicationIdSuffix = ".debug" }
        // Left unsigned here; `task release-sign` signs it.
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    lint {
        warningsAsErrors = true
        // These enforce Google Play's target API rules, and the app isn't going there.
        disable += listOf("ExpiredTargetSdkVersion", "OldTargetApi")
        // The app stores nothing, so there is nothing to back up.
        disable += "DataExtractionRules"
        // Dependabot handles updates. These would fail the build whenever one came out.
        disable += listOf("AndroidGradlePluginVersion", "GradleDependency", "NewerVersionAvailable")
    }
}

// Tests only. The app itself has no libraries.
dependencies { testImplementation("junit:junit:4.13.2") }
