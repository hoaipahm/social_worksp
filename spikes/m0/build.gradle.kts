plugins { alias(libs.plugins.android.app) }

android {
    namespace = "app.hopnhat.m0lab"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig {
        applicationId = "app.hopnhat.m0lab"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1-m0-lab"
    }
    signingConfigs.getByName("debug") { storeFile = rootProject.file(".tools/debug.keystore") }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    sourceSets.getByName("main").jniLibs.srcDir(rootProject.file(".tools/tdlib-android/jniLibs"))
    sourceSets.getByName("main").assets.srcDir(rootProject.file(".tools/tdlib-android/licenses"))
    packaging.resources.pickFirsts += listOf("META-INF/LICENSE.md", "META-INF/NOTICE.md")
    testOptions.unitTests {
        isIncludeAndroidResources = true
        all {
            it.maxHeapSize = "1g"
            it.systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
        }
    }
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation(libs.androidx.core)
    implementation(libs.coroutines)
    implementation("org.eclipse.angus:jakarta.mail:2.0.5")
    implementation("org.eclipse.angus:angus-activation:2.0.3")
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}
tasks.matching { it.name == "validateSigningDebug" }.configureEach {
    dependsOn(":app:generateDebugKeystore")
}
