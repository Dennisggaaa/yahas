import java.util.Properties
plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
val vp=Properties().apply { rootProject.file("version.properties").inputStream().use(::load) }
val major=vp.getProperty("major","1").toInt(); val minor=vp.getProperty("minor","0").toInt()
val offset=vp.getProperty("versionCodeOffset","0").toInt()
val run=providers.environmentVariable("GITHUB_RUN_NUMBER").orNull?.toIntOrNull()
val buildNo=run?:1
val code=buildNo+offset
require(code in 1..2_100_000_000)
val name="$"+"major.$"+"minor.$"+"buildNo"+if(run==null)"-local" else ""
val sha=providers.environmentVariable("GITHUB_SHA").orNull?.take(7)?:"local"
android {
 namespace="com.heyyo.swing"; compileSdk=35
 defaultConfig { applicationId="com.heyyo.swing"; minSdk=26; targetSdk=35; versionCode=code; versionName=name; buildConfigField("String","GIT_SHA","\"$"+"sha\""); buildConfigField("int","PROTOCOL_VERSION","1") }
 buildFeatures { buildConfig=true }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" }
 buildTypes { debug { applicationIdSuffix=".debug" }; release { isMinifyEnabled=true; proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"),"proguard-rules.pro") } }
}
dependencies { implementation("androidx.core:core-ktx:1.15.0"); implementation("androidx.appcompat:appcompat:1.7.0"); testImplementation("junit:junit:4.13.2") }
