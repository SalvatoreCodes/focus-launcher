import java.io.File
import java.io.StringReader
import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
}

val releaseVersionName = providers.gradleProperty("versionName").orElse("1.4.0")
val releaseVersionCode = providers.gradleProperty("versionCode").map { it.toInt() }.orElse(5)

data class ReleaseSigningConfig(
  val storeFile: File,
  val storePassword: String,
  val keyAlias: String,
  val keyPassword: String,
)

fun resolveReleaseSigning(): ReleaseSigningConfig? {
  val envPath = providers.environmentVariable("ANDROID_KEYSTORE_PATH").orNull
  val envStorePass = providers.environmentVariable("ANDROID_KEYSTORE_PASSWORD").orNull
  val envAlias = providers.environmentVariable("ANDROID_KEY_ALIAS").orNull
  val envKeyPass = providers.environmentVariable("ANDROID_KEY_PASSWORD").orNull

  if (!envPath.isNullOrBlank() &&
    !envStorePass.isNullOrBlank() &&
    !envAlias.isNullOrBlank() &&
    !envKeyPass.isNullOrBlank()
  ) {
    val file = File(envPath)
    if (file.isFile) {
      return ReleaseSigningConfig(
        storeFile = file,
        storePassword = envStorePass,
        keyAlias = envAlias,
        keyPassword = envKeyPass,
      )
    }
  }

  val signingDir = rootProject.layout.projectDirectory.dir(".signing")
  val propsText = providers.fileContents(signingDir.file("signing.properties")).asText.orNull
    ?.removePrefix("\uFEFF")
    ?: return null

  val props = Properties().apply { load(StringReader(propsText)) }
  val storeFileName = props.getProperty("storeFile")?.trim().orEmpty()
  val storePass = props.getProperty("storePassword")?.trim().orEmpty()
  val alias = props.getProperty("keyAlias")?.trim().orEmpty()
  val keyPass = props.getProperty("keyPassword")?.trim().orEmpty()

  if (storeFileName.isEmpty() || storePass.isEmpty() || alias.isEmpty() || keyPass.isEmpty()) {
    return null
  }

  val localFile = signingDir.file(storeFileName).asFile
  return if (localFile.isFile) {
    ReleaseSigningConfig(
      storeFile = localFile,
      storePassword = storePass,
      keyAlias = alias,
      keyPassword = keyPass,
    )
  } else {
    null
  }
}

val releaseSigning = resolveReleaseSigning()

android {
  namespace = "com.salvatorecodes.focuslauncher"
  compileSdk = 36
  defaultConfig {
    applicationId = "com.salvatorecodes.focuslauncher"
    minSdk = 26
    targetSdk = 36
    versionCode = releaseVersionCode.get()
    versionName = releaseVersionName.get()
  }

  if (releaseSigning != null) {
    signingConfigs {
      create("release") {
        storeFile = releaseSigning.storeFile
        storePassword = releaseSigning.storePassword
        keyAlias = releaseSigning.keyAlias
        keyPassword = releaseSigning.keyPassword
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      if (releaseSigning != null) {
        signingConfig = signingConfigs.getByName("release")
      }
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    aidl = false
    buildConfig = false
    shaders = false
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)

  // Tooling
  debugImplementation(libs.androidx.compose.ui.tooling)

  // Instrumented tests
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Local tests
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)

  // Instrumented tests: jUnit rules and runners
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)
}
