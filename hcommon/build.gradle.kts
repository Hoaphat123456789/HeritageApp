import com.android.build.api.dsl.BuildType
import java.text.SimpleDateFormat
import java.util.Date

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

fun BuildType.stringConfigField(key: String, value: String) =
    this.buildConfigField("String", key, "\"$value\"")

fun BuildType.booleanConfigField(key: String, value: Boolean) =
    this.buildConfigField("Boolean", key, value.toString())

android {
    namespace = "com.hh.app.libbase"
    compileSdk = 35

    defaultConfig {
        minSdk = 24
        val versionName = "1.0.0"
        val versionCode = 100

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")

        val simpleDateFormat = SimpleDateFormat("dd.M.yyyy")
        val formattedDate = simpleDateFormat.format(Date())
        base.archivesName.set("Ar_Drawing_vName${versionName}_vCode${versionCode}_$formattedDate")
    }

    buildTypes {
        val devMode = "DEV_MODE"
        debug {
            booleanConfigField("build_debug", true)
            booleanConfigField(devMode, true)
            isMinifyEnabled = false
        }

        release {
            booleanConfigField("build_debug", false)
            booleanConfigField(devMode, false)

            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    buildFeatures {
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        viewBinding = true
        //noinspection DataBindingWithoutKapt
        dataBinding = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)

    // Kotlin Coroutines
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)

    // Retrofit
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // OkHttp
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)


    // ViewModel
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    // LiveData
    implementation(libs.androidx.lifecycle.livedata.ktx)

    // Navigation component
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    // Dimen sdp, ssp
    implementation(libs.sdp)
    implementation(libs.ssp)


    // glide library
    implementation(libs.glide)

    //log
    implementation(libs.timber)

    //    update app
    implementation(libs.app.update)
    implementation(libs.app.update.ktx)
    // DataStore
    implementation (libs.androidx.datastore.preferences)
}