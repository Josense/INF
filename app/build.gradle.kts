plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotzilla)
}

android {
    namespace = "com.josense.inf"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.josense.inf"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        val amapKey = providers.gradleProperty("AMAP_API_KEY").orNull.orEmpty().trim()
        manifestPlaceholders["AMAP_API_KEY"] = amapKey
        buildConfigField("boolean", "HAS_AMAP_KEY", amapKey.isNotEmpty().toString())

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
        viewBinding = true
    }

    packaging {
        jniLibs {
            // Fix:ReactNative 集成和 EnrichedMarkdown 依赖造成的 so 库冲突问题
            pickFirsts += "**/libc++_shared.so"
        }
    }
}

dependencies {
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.window.size.class1)

    implementation(libs.androidx.navigation.compose)

    implementation(libs.kotlin.parcelize.runtime)
    implementation(libs.kotlin.serialization.json)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.service)

    // material icon
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    // 图片颜色分析
    implementation(libs.androidx.palette)
    //
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)
    // koin
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.koin.compose)
    implementation(libs.koin.compose.viewmodel)
    implementation(libs.koin.compose.viewmodel.navigation)

    // kotzilla
    implementation(libs.kotzilla.sdk.compose)

    // third-party libraries
    implementation(libs.amap)
    implementation(libs.enriched.markdown.compose)  // markdown
    implementation(libs.serpro69.kotlin.faker) // kotlin faker
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.adapter.rxjava3)

    // react-native 集成
    implementation(libs.inf.react.brownfieldlib)
    implementation(project(":jsi-demo"))

    // 图片加载
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // biometric
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.appcompat)

    // shadow
    implementation(libs.androidx.cardview)
    implementation(libs.boxshadow)
    implementation(libs.androidx.ui.graphics)

    // xml view
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.viewpager2)
    implementation(libs.google.material)

    // rx
    implementation(libs.rxkotlin)

    // a2ui
    implementation(libs.androidx.a2ui.compose.material3)
    implementation(libs.androidx.a2ui.compose.ui)
    implementation(libs.androidx.a2ui.compose.runtime)

    // remote compose
    implementation(libs.androidx.compose.remote.creation.compose)
    implementation(libs.androidx.compose.remote.player.core)
    implementation(libs.androidx.compose.remote.player.view)


    // btrace
    val enableBtrace = true
    if (enableBtrace) {
        implementation(libs.bytedance.btrace)
    } else {
        implementation(libs.bytedance.btrace.noop)
    }

    // timber 日志库
    implementation(libs.timber)

    // LeakCanary
    debugImplementation(libs.leakcanary.android)
    releaseImplementation(libs.leakcanary.android.release)

    // BlockCanary
    debugImplementation(libs.blockcanary.android)

    testImplementation(libs.junit)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // 查看 agp 源码
    compileOnly("com.android.tools.build:gradle:9.5.3")
}
