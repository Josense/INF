plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.josense.inf.jsi"
    compileSdk = 37

    defaultConfig {
        minSdk = 29
        externalNativeBuild {
            cmake {
                arguments += "-DANDROID_STL=c++_shared"
            }
        }
    }
    buildFeatures {
        prefab = true
    }
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
        }
    }
    packaging {
        // 这些运行库已随 React Native 和 Hermes AAR 打包，此模块只提供 libinf_jsi.so。
        jniLibs.excludes += setOf("**/libhermesvm.so", "**/libjsi.so", "**/libc++_shared.so")
    }
}

dependencies {
    implementation(libs.inf.react.brownfieldlib)
}
