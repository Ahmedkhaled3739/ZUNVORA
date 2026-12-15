import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import java.io.File
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.file.ArchiveOperations
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.FileSystemOperations
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

android {
  namespace = "com.zunvora.app"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.zunvora.app"
    minSdk = 24
    targetSdk = 36
    versionCode = 17
    versionName = "2.3.0"

    ndk {
      abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
    }

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  androidResources { noCompress += listOf("mp3", "ogg", "wav", "tmx", "tsx", "atlas", "p", "frag", "vert", "obj", "fnt") }
  sourceSets {
    getByName("main") {
      assets.setSrcDirs(listOf("src/main/native_assets"))
      jniLibs.srcDirs("src/main/jniLibs")
    }
  }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

val natives by configurations.creating

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  // Commented out material-icons-extended (replaced with lightweight ZunvoraIcons vectors to shrink DEX):
  // implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.kotlinx.serialization.json)
  implementation(libs.firebase.messaging)
  // Commented out unused multiplayer/sign-in dependencies to keep APK lean:
  // implementation(libs.firebase.firestore)
  // implementation(libs.firebase.database)
  // implementation(libs.firebase.auth)
  // implementation(libs.androidx.credentials)
  // implementation(libs.androidx.credentials.play.services)
  // implementation(libs.googleid)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)

  // Real open-source game engine dependencies (libGDX + Box2D + FreeType + Ashley + AI + Box2DLights + LibKTX)
  implementation(libs.gdx.core)
  implementation(libs.gdx.backend.android)
  implementation(libs.gdx.box2d)
  implementation(libs.gdx.freetype)
  implementation(libs.gdx.ai)
  implementation(libs.gdx.ashley)
  implementation(libs.gdx.box2dlights)
  implementation(libs.ktx.actors)
  implementation(libs.ktx.app)
  implementation(libs.ktx.ashley)
  implementation(libs.ktx.assets.async)
  implementation(libs.ktx.async)
  implementation(libs.ktx.box2d)
  implementation(libs.ktx.collections)
  // implementation(libs.ktx.freetype)
  implementation(libs.ktx.graphics)
  implementation(libs.ktx.inject)
  implementation(libs.ktx.i18n)
  implementation(libs.ktx.log)
  implementation(libs.ktx.math)
  implementation(libs.ktx.preferences)
  implementation(libs.ktx.scene2d)
  implementation(libs.ktx.style)
  implementation(libs.ktx.tiled)

  val gdxVer = libs.versions.gdx.get()
  for (abi in listOf("arm64-v8a", "armeabi-v7a", "x86_64")) {
    natives("com.badlogicgames.gdx:gdx-platform:$gdxVer:natives-$abi")
    natives("com.badlogicgames.gdx:gdx-box2d-platform:$gdxVer:natives-$abi")
    natives("com.badlogicgames.gdx:gdx-freetype-platform:$gdxVer:natives-$abi")
  }

  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  ksp(libs.androidx.room.compiler)
}

abstract class CopyNativesTask : DefaultTask() {
  @get:InputFiles abstract val nativeJars: ConfigurableFileCollection
  @get:OutputDirectory abstract val outputDir: DirectoryProperty
  @get:Inject abstract val fs: FileSystemOperations
  @get:Inject abstract val archives: ArchiveOperations

  @TaskAction
  fun copyNatives() {
    val outRoot = outputDir.get().asFile
    val abis = listOf("arm64-v8a", "armeabi-v7a", "x86_64")
    abis.forEach { File(outRoot, it).mkdirs() }
    nativeJars.files.forEach { jar ->
      val targetAbi = abis.firstOrNull { jar.name.contains("natives-$it") }
      if (targetAbi != null) {
        fs.copy {
          from(archives.zipTree(jar))
          into(File(outRoot, targetAbi))
          include("*.so")
        }
      }
    }
  }
}

val copyAndroidNatives by tasks.registering(CopyNativesTask::class) {
  nativeJars.from(natives)
  outputDir.set(layout.projectDirectory.dir("src/main/jniLibs"))
}

tasks.named("preBuild") {
  dependsOn(copyAndroidNatives)
}
