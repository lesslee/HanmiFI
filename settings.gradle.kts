pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven { url = uri("https://jitpack.io") }
        maven { url = uri("https://maven.aliyun.com/nexus/content/repositories/releases") }
        maven { url = uri("https://repo1.maven.org/maven2/") }//友盟统计仓库

    }

}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven { url = uri("https://jitpack.io") }
        maven { url = uri("https://maven.aliyun.com/nexus/content/repositories/releases") }
        maven { url = uri("https://repo1.maven.org/maven2/") }//友盟统计仓库
        mavenCentral()
    }
}

rootProject.name = "HanmiFI"
include(":app")
 