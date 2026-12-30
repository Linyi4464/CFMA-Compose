import java.util.Properties
import java.time.LocalDate
import java.time.format.DateTimeFormatter

plugins {
    kotlin("android")
    id("com.android.library")
    id("kotlinx-serialization")
}

val golangDir = file("src/foss/golang")
val nativeDir = file("src/main/cpp")
val goSourceDir = file("src/main/golang/native")

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use(this::load)
}
val goRoot = localProperties.getProperty("go.root") ?: System.getenv("GOROOT") ?: "go"
val sdkDir = System.getenv("ANDROID_HOME") ?: System.getenv("ANDROID_SDK_ROOT") ?: ""
val ndkRoot = file(localProperties.getProperty("ndk.dir") ?: "$sdkDir/ndk/29.0.14206865")
val hostOs = System.getProperty("os.name").lowercase()
val isWindows = hostOs.contains("windows")
val isMac = hostOs.contains("mac") || hostOs.contains("darwin")
val ndkHostTag = when {
    isWindows -> "windows-x86_64"
    isMac -> listOf("darwin-arm64", "darwin-x86_64")
        .firstOrNull { File(ndkRoot, "toolchains/llvm/prebuilt/$it").exists() }
        ?: "darwin-x86_64"
    else -> "linux-x86_64"
}
val executableSuffix = if (isWindows) ".exe" else ""
val compilerSuffix = if (isWindows) ".cmd" else ""
val goExecutable = if (goRoot == "go") "go" else File(goRoot, "bin/go$executableSuffix").absolutePath
val ndkBin = File(ndkRoot, "toolchains/llvm/prebuilt/$ndkHostTag/bin")
val sysroot = File(ndkRoot, "toolchains/llvm/prebuilt/$ndkHostTag/sysroot")

data class GoAbi(
    val abi: String,
    val goArch: String,
    val clangPrefix: String,
    val target: String,
    val goArm: String? = null,
)

val goAbis = listOf(
    GoAbi("arm64-v8a", "arm64", "aarch64-linux-android31", "aarch64-none-linux-android31"),
    GoAbi("armeabi-v7a", "arm", "armv7a-linux-androideabi31", "armv7a-none-linux-androideabi31", "7"),
    GoAbi("x86", "386", "i686-linux-android31", "i686-none-linux-android31"),
    GoAbi("x86_64", "amd64", "x86_64-linux-android31", "x86_64-none-linux-android31"),
)

android {
    sourceSets {
        getByName("main") {
            jniLibs.srcDir("build/generated/jniLibs")
        }
    }
}

dependencies {
    implementation(project(":common"))

    implementation(libs.androidx.core)
    implementation(libs.kotlin.coroutine)
    implementation(libs.kotlin.serialization.json)
}

fun requestedAbis(): List<GoAbi> {
    val filter = (project.findProperty("android.injected.build.abi") as? String)
        ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
    return goAbis.filter { filter == null || it.abi in filter }
}

fun requestedFlavor(): String {
    val requested = gradle.startParameter.taskNames.joinToString(" ").lowercase()
    return if (requested.contains("meta")) "meta" else "alpha"
}

fun requestedBuildType(): String {
    val requested = gradle.startParameter.taskNames.joinToString(" ").lowercase()
    return if (requested.contains("release")) "release" else "debug"
}

fun runCommand(args: List<String>, workDir: File, env: Map<String, String>) {
    val process = ProcessBuilder(args)
        .directory(workDir)
        .redirectErrorStream(true)
        .apply {
            environment().clear()
            environment().putAll(env)
        }
        .start()
    process.inputStream.bufferedReader().forEachLine { logger.lifecycle("[native] $it") }
    val code = process.waitFor()
    if (code != 0) {
        throw GradleException("command failed ($code): ${args.joinToString(" ")}")
    }
}

/**
 * 取代旧的 golang-android 插件与 CMake 构建：直接调用 NDK 的 clang 交叉编译
 * mihomo 内核与 JNI 桥接库，产物放入 build/generated/jniLibs 由 AGP 打包。
 */
val buildNativeLibraries = tasks.register("buildNativeLibraries") {
    group = "build"
    description = "Build libclash.so (Go) and libbridge.so (JNI) for the requested ABI"

    outputs.upToDateWhen { false }

    doLast {
        val versionDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
        val versionTemplate = File(nativeDir, "version.h.in").readText()
        File(nativeDir, "version.h").writeText(
            versionTemplate.replace("@GIT_VERSION@", "unknown_nogit_$versionDate")
        )

        val flavor = requestedFlavor()
        val buildType = requestedBuildType()
        val variantDir = "$flavor${if (buildType == "debug") "Debug" else "Release"}"
        val tags = if (buildType == "debug") "foss,with_gvisor,cmfa,debug" else "foss,with_gvisor,cmfa"
        val baseEnv = System.getenv().toMutableMap()
        if (goRoot != "go") {
            baseEnv["GOROOT"] = goRoot
        }
        baseEnv["GOPATH"] = localProperties.getProperty("go.path")
            ?: System.getenv("GOPATH")
            ?: System.getenv("HOME")?.let { "$it/go" }
            ?: "$goRoot/../go-home"
        baseEnv["GOPROXY"] = System.getenv("GOPROXY") ?: "https://proxy.golang.org,direct"
        baseEnv["GOTOOLCHAIN"] = "local"

        requestedAbis().forEach { abi ->
            val goOut = File(layout.buildDirectory.get().asFile, "outputs/golang/$variantDir/${abi.abi}")
            goOut.mkdirs()

            runCommand(
                listOf(
                    goExecutable, "build", "-buildmode", "c-shared", "-trimpath",
                    "-ldflags", "-s -w",
                    "-o", File(goOut, "libclash.so").absolutePath,
                    "-tags", tags, "cfa/native",
                ),
                golangDir,
                baseEnv + mapOf(
                    "GOOS" to "android",
                    "GOARCH" to abi.goArch,
                    "CGO_ENABLED" to "1",
                    "CC" to File(ndkBin, "${abi.clangPrefix}-clang$compilerSuffix").absolutePath,
                    "CXX" to File(ndkBin, "${abi.clangPrefix}-clang++$compilerSuffix").absolutePath,
                ) + (abi.goArm?.let { mapOf("GOARM" to it) } ?: emptyMap()),
            )

            val objDir = File(layout.buildDirectory.get().asFile, "generated/native/$variantDir/${abi.abi}")
            objDir.mkdirs()

            val common = listOf(
                "--target=${abi.target}",
                "--sysroot=${sysroot.absolutePath}",
                "-Dbridge_EXPORTS",
                "-I${goOut.absolutePath}",
                "-I${goSourceDir.absolutePath}",
                "-g", "-DANDROID", "-fPIC", "-fdata-sections", "-ffunction-sections",
                "-funwind-tables", "-fstack-protector-strong", "-no-canonical-prefixes",
                "-D_FORTIFY_SOURCE=2", "-Wformat", "-Werror=format-security",
            )
            val compiler = File(ndkBin, "${abi.clangPrefix}-clang$compilerSuffix").absolutePath
            val sources = listOf("main.c", "jni_helper.c", "bridge_helper.c")
            val objects = sources.map { name ->
                val obj = File(objDir, "$name.o")
                runCommand(
                    listOf(compiler) + common + listOf("-o", obj.absolutePath, "-c", File(nativeDir, name).absolutePath),
                    objDir,
                    baseEnv,
                )
                obj.absolutePath
            }

            val jniDir = File(layout.buildDirectory.get().asFile, "generated/jniLibs/${abi.abi}")
            jniDir.mkdirs()

            runCommand(
                listOf(
                    compiler,
                    "--target=${abi.target}",
                    "--sysroot=${sysroot.absolutePath}",
                    "-fPIC", "-g", "-DANDROID",
                    "-static-libstdc++", "-Wl,--build-id=sha1", "-Wl,--no-undefined",
                    "-shared", "-Wl,-soname,libbridge.so",
                    "-o", File(jniDir, "libbridge.so").absolutePath,
                ) + objects + listOf(
                    "-L${goOut.absolutePath}", "-llog", "-lclash", "-latomic", "-lm",
                ),
                objDir,
                baseEnv,
            )

            File(goOut, "libclash.so").copyTo(File(jniDir, "libclash.so"), overwrite = true)
        }
    }
}

tasks.named("preBuild") {
    dependsOn(buildNativeLibraries)
}
