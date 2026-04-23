plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.bjhanmiit.MO"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.bjhanmiit.MO"
        minSdk = 28//集成美团外卖H5页面，美团必须Android7.0 以上
        targetSdk = 36
        versionCode = 20
        versionName = "1.4.3"
         ndk {
              // 设置百度定位SDK支持的SO库架构（开发者可以根据需要，选择一个或多个平台的so）
              abiFilters.addAll(listOf("armeabi", "armeabi-v7a", "arm64-v8a"/*, "x86", "x86_64"*/))

          }


        buildConfigField("String","releaseHostUrl","\"https://mo.mamiaimall.com/\"")
        //buildConfigField("String","debugHostUrl","\"https://testmo.mamiaimall.com/\"")
        buildConfigField("String","debugHostUrl","\"https://mo.mamiaimall.com/\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }

    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true//默认false 禁用
    }


    android.applicationVariants.all {
        // 编译类型
        val buildType = this.buildType.name

        outputs.all {
            // 判断是否是输出 apk 类型
            if (this is com.android.build.gradle.internal.api.ApkVariantOutputImpl) {
                this.outputFileName = "mo_${defaultConfig.versionName}_${versionCode}_${buildType}.apk"

            }
        }
    }
}

dependencies {

    implementation("androidx.core:core-ktx:1.13.0")//1.13.0
    implementation("androidx.activity:activity-ktx:1.9.3")//1.9.2
    implementation("androidx.appcompat:appcompat:1.7.0")//1.6.1
    implementation("com.google.android.material:material:1.12.0")//1.11.0
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")//2.1.4
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")//2.7.0

    implementation("com.github.getActivity:XXPermissions:21.0")//18.6
    implementation("io.github.cymchad:BaseRecyclerViewAdapterHelper4:4.1.7")//4.1.4
    implementation("com.github.donkingliang:GroupedRecyclerViewAdapter:2.4.3")
    implementation("com.github.liangjingkanji:BRV:1.5.8")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.retrofit2:converter-scalars:2.9.0")



    implementation(platform("com.squareup.okhttp3:okhttp-bom:4.11.0"))
    implementation("com.squareup.okhttp3:okhttp")
    implementation("com.squareup.okhttp3:logging-interceptor")

    implementation("androidx.viewpager2:viewpager2:1.1.0")//1.0.0
    implementation("com.tencent:mmkv:2.2.2")//1.3.2

    implementation("com.qmuiteam:qmui:2.1.0")
    implementation("com.blankj:utilcodex:1.31.1")
    implementation(files("libs/lib_wwapi-3.0.0.7.aar"))
    implementation(files("libs/photoview.aar"))

    implementation("io.github.lucksiege:pictureselector:v3.11.3")
    implementation(files("libs/luban.aar"))//可以压缩content Uri的图片
    implementation("io.github.lucksiege:compress:v3.11.3")
    implementation("io.github.lucksiege:camerax:v3.11.3")
    implementation("com.rubensousa:decorator:2.1.0")
    implementation("io.coil-kt:coil:2.6.0")
    implementation("io.coil-kt:coil-video:2.6.0")
    implementation("com.github.li-xiaojun:XPopup:2.10.0")//2.9.19
    implementation("com.github.getActivity:TitleBar:10.8")//10.5
    implementation("org.greenrobot:eventbus:3.3.1")
    implementation("io.github.azhon:appupdate:4.3.6")//4.3.2

    implementation("com.baidu.lbsyun:BaiduMapSDK_Location_All:9.6.5")//9.6.4
    implementation("com.baidu.lbsyun:BaiduMapSDK_Map:7.6.5.1")//7.6.4
    implementation("com.baidu.lbsyun:BaiduMapSDK_Search:7.6.5.1")//7.6.4
    implementation("com.baidu.lbsyun:BaiduMapSDK_Util:7.6.5.1")//7.6.4

    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("io.github.scwang90:refresh-layout-kernel:2.1.1")//2.0.6
    implementation("io.github.scwang90:refresh-header-classics:2.1.1")//2.0.6

    implementation("androidx.media3:media3-exoplayer:1.3.0")
    implementation("androidx.media3:media3-exoplayer-dash:1.3.0")
    implementation("androidx.media3:media3-ui:1.3.0")
    implementation("androidx.navigation:navigation-fragment-ktx:2.9.5")
    implementation("androidx.navigation:navigation-ui-ktx:2.9.5")
    implementation("androidx.activity:activity:1.13.0")

    val dialogxVersion = "0.0.49"//0.0.48
    implementation("com.github.kongzue.DialogX:DialogX:${dialogxVersion}")
    implementation("com.github.kongzue.DialogX:DialogXKongzueStyle:${dialogxVersion}")
    implementation("com.github.kongzue.DialogX:DialogXIOSStyle:${dialogxVersion}")

    val cameraxVersion = "1.3.1"
    implementation("androidx.camera:camera-core:${cameraxVersion}")
    implementation("androidx.camera:camera-camera2:${cameraxVersion}")
    implementation("androidx.camera:camera-lifecycle:${cameraxVersion}")
    implementation("androidx.camera:camera-video:${cameraxVersion}")
    implementation("androidx.camera:camera-view:${cameraxVersion}")
    implementation("androidx.camera:camera-extensions:${cameraxVersion}")
    implementation("androidx.concurrent:concurrent-futures-ktx:1.1.0")

    implementation("com.aliyun.dpa:oss-android-sdk:2.9.21")//2.9.18
//    implementation("com.aliyun.video.android:upload:1.6.6")//1.6.5
    implementation(files("libs/vod_upload_1.6.7.aar"))

    implementation ("com.github.CarGuo.GSYVideoPlayer:gsyvideoplayer-java:v10.0.0")
    implementation ("com.github.CarGuo.GSYVideoPlayer:gsyvideoplayer-exo2:v10.0.0")

    implementation("com.umeng.umsdk:common:9.8.6")
    implementation("com.umeng.umsdk:asms:1.8.7.2")
    implementation("com.umeng.umsdk:uyumao:1.1.4")
    implementation("com.umeng.umsdk:apm:2.0.4")
    implementation("com.github.lihangleo2:ShadowLayout:3.4.1")


    implementation("com.github.huangyanbin:SmartTable:2.2.0")










}