import java.io.File

plugins {
    alias(libs.plugins.android.app)
    alias(libs.plugins.kotlin.compose)
}
android {
    namespace = "app.hopnhat"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig {
        applicationId = "app.hopnhat"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.0.1-m0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    flavorDimensions += listOf("mode", "edition")
    productFlavors {
        create("demo") {
            dimension = "mode"
            applicationIdSuffix = ".demo"
            buildConfigField("boolean", "IS_DEMO", "true")
        }
        create("live") {
            dimension = "mode"
            buildConfigField("boolean", "IS_DEMO", "false")
        }
        create("safe") { dimension = "edition" }
        create("full") { dimension = "edition" }
    }
    buildFeatures { compose = true; buildConfig = true }
    signingConfigs.getByName("debug") {
        storeFile = rootProject.file(".tools/debug.keystore")
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        create("benchmark") {
            initWith(getByName("release"))
            isDebuggable = false
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    testOptions.unitTests {
        isIncludeAndroidResources = true
        all {
            it.maxHeapSize = "2g"
            it.systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
            it.systemProperty("hopnhat.evidenceDir", rootProject.file("docs/evidence/local").absolutePath)
            it.jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED", "--add-opens=java.base/java.util=ALL-UNNAMED",
                "--add-opens=java.base/java.io=ALL-UNNAMED", "--add-opens=java.base/java.net=ALL-UNNAMED",
                "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED")
        }
    }
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:database"))
    implementation(project(":core:ui"))
    implementation(project(":feature:shell"))
    "demoImplementation"(project(":testing"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material)
    implementation(libs.activity.compose)
    implementation(libs.appcompat)
    implementation(libs.lifecycle.compose)
    implementation(libs.coroutines)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.test)
    debugImplementation(libs.compose.test.manifest)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.room.runtime)
    testImplementation(libs.compose.test)
    testImplementation(libs.compose.ui)
}

val generateDebugKeystore = tasks.register<Exec>("generateDebugKeystore") {
    val destination = rootProject.file(".tools/debug.keystore")
    val executable = if (System.getProperty("os.name").startsWith("Windows")) "keytool.exe" else "keytool"
    outputs.file(destination)
    onlyIf { !destination.exists() }
    doFirst { destination.parentFile.mkdirs() }
    commandLine(
        File(System.getProperty("java.home"), "bin/$executable").absolutePath,
        "-genkeypair", "-keystore", destination.absolutePath,
        "-storepass", "android", "-alias", "androiddebugkey", "-keypass", "android",
        "-dname", "CN=Android Debug,O=Android,C=US", "-keyalg", "RSA", "-keysize", "2048", "-validity", "10000",
    )
}
tasks.matching { it.name.startsWith("validateSigning") && (it.name.endsWith("Debug") || it.name.endsWith("Benchmark")) }
    .configureEach { dependsOn(generateDebugKeystore) }
