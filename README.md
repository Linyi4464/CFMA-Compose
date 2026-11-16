# CMFA Compose

基于 [Clash Meta for Android](https://github.com/MetaCubeX/ClashMetaForAndroid) 修改的版本：

- UI 全部改为 Jetpack Compose，提供三套可切换风格：**COUI（ColorOS 17）**、**Miuix** 与 **Material You（Material 3）**
- Miuix 侧包含官方 `GlassTopAppBar` 渐变模糊、玻璃下拉菜单、iOS 液态玻璃底栏、Monet 动态取色
- Material You 侧按 Android 14+ 规范：动态取色、单卡分组 + 背景色缺口分隔、行内锚定弹出菜单，17 个页面全部原生 Material 3
- 三套界面代码完全隔离（`com.itos.coui` / `top.yukonga.miuix` / `androidx.compose.material3`），切换即时生效
- 工具链升级：Gradle 9.9.1 / AGP 9.5.1 / Kotlin 2.4.20 / JDK 21 / compileSdk 37
- 打包优化：R8 + 原生库压缩，arm64 安装包约 46MB

> 这是**非官方**修改版，与 MetaCubeX 无关。原版请访问上游仓库。
> 本项目按 **GPL-3.0** 分发，第三方组件许可见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

## 上游说明

A Graphical user interface of [Clash.Meta](https://github.com/MetaCubeX/Clash.Meta) for Android

### Feature

Feature of [Clash.Meta](https://github.com/MetaCubeX/Clash.Meta)
[<img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png"
     alt="Get it on F-Droid"
     height="80">](https://f-droid.org/packages/com.github.metacubex.clash.meta/)

### Requirement

- Android 5.0+ (minimum)
- Android 7.0+ (recommend)
- `armeabi-v7a` , `arm64-v8a`, `x86` or `x86_64` Architecture

### Build

1. Update submodules

   ```bash
   git submodule update --init --recursive
   ```

2. Install **OpenJDK 11**, **Android SDK**, **CMake** and **Golang**

3. Create `local.properties` in project root with

   ```properties
   sdk.dir=/path/to/android-sdk
   ```

4. (Optional) Custom app package name. Add the following configuration to `local.properties`.

   ```properties
   # config your ownn applicationId, or it will be 'com.github.metacubex.clash'
   custom.application.id=com.my.compile.clash
   # remove application id suffix, or the applicaion id will be 'com.github.metacubex.clash.alpha'
   remove.suffix=true

5. Create `signing.properties` in project root with

   ```properties
   keystore.path=/path/to/keystore/file
   keystore.password=<key store password>
   key.alias=<key alias>
   key.password=<key password>
   ```

6. Build

   ```bash
   ./gradlew app:assembleAlphaRelease
   ```

### Automation

APP package name is `com.github.metacubex.clash.meta`

- Toggle Clash.Meta service status
  - Send intent to activity `com.github.kr328.clash.ExternalControlActivity` with action `com.github.metacubex.clash.meta.action.TOGGLE_CLASH`
- Start Clash.Meta service
  - Send intent to activity `com.github.kr328.clash.ExternalControlActivity` with action `com.github.metacubex.clash.meta.action.START_CLASH`
- Stop Clash.Meta service
  - Send intent to activity `com.github.kr328.clash.ExternalControlActivity` with action `com.github.metacubex.clash.meta.action.STOP_CLASH`
- Import a profile
  - URL Scheme `clash://install-config?url=<encoded URI>` or `clashmeta://install-config?url=<encoded URI>`

### Contribution and Project Maintenance

#### Meta Kernel

- CMFA uses the kernel from `android-real` branch under `MetaCubeX/Clash.Meta`, which is a merge of the main `Alpha` branch and `android-open`.
  - If you want to contribute to the kernel, make PRs to `Alpha` branch of the Meta kernel repository.
  - If you want to contribute Android-specific patches to the kernel, make PRs to  `android-open` branch of the Meta kernel repository.

#### Maintenance

- When `MetaCubeX/Clash.Meta` kernel is updated to a new version, the `Update Dependencies` actions in this repo will be triggered automatically.
  - It will pull the new version of the meta kernel, update all the golang dependencies, and create a PR without manual intervention.
  - If there is any compile error in PR, you need to fix it before merging. Alternatively, you may merge the PR directly.
- Manually triggering `Build Pre-Release` actions will compile and publish a `PreRelease` version.
- Manually triggering `Build Release` actions will compile, tag and publish a `Release` version.
  - You must fill the blank `Release Tag` with the tag you want to release in the format of `v1.2.3`.
  - `versionName` and `versionCode` in `build.gradle.kts` will be automatically bumped to the tag you filled above.

## 构建说明

依赖里用到两个本机发布的快照（不在 Maven Central）：

- `top.yukonga.miuix.kmp:*:0.9.4-…-SNAPSHOT`（含 glass，需从 miuix main 源码构建）
- `io.github.itoseo:coui:0.1.0-SNAPSHOT`（需从 COUI-Kit 源码构建）

先分别 `publishToMavenLocal`，再构建：

```bash
./gradlew :app:assembleAlphaRelease -x downloadGeoFiles
```

`downloadGeoFiles` 会联网拉取 geoip/geosite/ASN/BundleMRS 资源；离线时加 `-x downloadGeoFiles` 并自备 `app/src/main/assets` 下的文件。
签名：在项目根目录放 `release.keystore` + `signing.properties`（格式见 `.github/workflows/build-release.yaml` 注释），**不要提交**。

### 关于 Go 内核源码

`core/src/foss/golang/clash` 是 [MetaCubeX/mihomo](https://github.com/MetaCubeX/mihomo) 的源码副本（GPL-3.0），
已随仓库一并提供，无需再初始化 submodule。