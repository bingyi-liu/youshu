package com.feiyu.youshu.ui.about

/**
 * 开源软件声明清单。
 * 只列实际打进 APK 的运行时依赖；测试依赖不上架，不列。
 */
data class OssLibrary(
    val name: String,
    val license: String,
    val url: String,
)

object OssLicenses {

    const val APACHE_2 = "Apache License 2.0"

    val libraries: List<OssLibrary> = listOf(
        OssLibrary(
            "AndroidX Core / Activity / Lifecycle",
            APACHE_2,
            "https://developer.android.com/jetpack/androidx",
        ),
        OssLibrary(
            "Jetpack Compose (UI / Foundation / Runtime)",
            APACHE_2,
            "https://developer.android.com/jetpack/compose",
        ),
        OssLibrary(
            "Material Components for Android",
            APACHE_2,
            "https://github.com/material-components/material-components-android",
        ),
        OssLibrary(
            "Navigation Compose",
            APACHE_2,
            "https://developer.android.com/jetpack/androidx/releases/navigation",
        ),
        OssLibrary(
            "Hilt (Dagger)",
            APACHE_2,
            "https://dagger.dev/hilt/",
        ),
        OssLibrary(
            "Room Persistence Library",
            APACHE_2,
            "https://developer.android.com/jetpack/androidx/releases/room",
        ),
        OssLibrary(
            "Kotlin Standard Library",
            APACHE_2,
            "https://kotlinlang.org/",
        ),
        OssLibrary(
            "Kotlin Coroutines",
            APACHE_2,
            "https://github.com/Kotlin/kotlinx.coroutines",
        ),
        OssLibrary(
            "Kotlinx Serialization",
            APACHE_2,
            "https://github.com/Kotlin/kotlinx.serialization",
        ),
        OssLibrary(
            "AndroidX Hilt Navigation Compose",
            APACHE_2,
            "https://developer.android.com/jetpack/androidx/releases/hilt",
        ),
    )
}
