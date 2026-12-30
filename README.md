# CMFA Compose

基于 [Clash Meta for Android](https://github.com/MetaCubeX/ClashMetaForAndroid) 修改的版本：

- UI 全部改为 Jetpack Compose，提供三套可切换风格：**COUI（ColorOS 17）**、**Miuix** 与 **Material You（Material 3）**
- Miuix 侧包含官方 `GlassTopAppBar` 渐变模糊、玻璃下拉菜单、iOS 液态玻璃底栏、Monet 动态取色
- Material 3 Expressive 侧：动态取色、Material 3 形状/排版 token、MotionScheme.expressive、ListItem 分段分组、标准 Card/DropdownMenu/AlertDialog 与底部导航，17 个页面全部原生 Material 3
- 三套界面代码完全隔离（`com.itos.coui` / `top.yukonga.miuix` / `androidx.compose.material3`），切换即时生效
- 工具链升级：Gradle 9.9.1 / AGP 9.5.1 / Kotlin 2.5.0 / Material 3 1.5.0 / JDK 21 / compileSdk 37 / NDK 29.0.14206865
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

2. Install **OpenJDK 21**, **Android SDK 37** (platform `android-37.0`), **NDK 29.0.14206865**, **CMake** and **Golang**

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

5. Place `release.keystore` in the project root and create `signing.properties` with

   ```properties
   keystore.password=<keystore password>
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

COUI `17.0.3` 与 Miuix `0.9.5-rc07` 均已发布到 Maven Central，不再需要本机快照或 `publishToMavenLocal`。

```bash
./gradlew :app:assembleAlphaRelease -x downloadGeoFiles
```

`downloadGeoFiles` 会联网拉取 geoip/geosite/ASN/BundleMRS 资源；离线时加 `-x downloadGeoFiles` 并自备 `app/src/main/assets` 下的文件。
签名：在项目根目录放 `release.keystore` + `signing.properties`，两者都已被 `.gitignore` 忽略，**不要提交**。

### GitHub Actions 构建

1. 在 GitHub 仓库 `Settings → Secrets and variables → Actions` 添加：
   - `SIGNING_KEYSTORE_BASE64`：`release.keystore` 的 Base64 内容
   - `SIGNING_STORE_PASSWORD`
   - `SIGNING_KEY_ALIAS`
   - `SIGNING_KEY_PASSWORD`
2. 打开 `Actions → Build Pre-Release → Run workflow`。
3. 构建完成后，在本次运行的 Artifacts 中下载 `cmfa-compose-alpha-release`，或到 Releases 下载 APK。

说明：

- `Build Pre-Release` 会在 push `main` 时自动触发，并更新 `Prerelease-alpha` 预发布；同时上传 Actions Artifact。
- `Build Debug` 只用于 PR 和手动调试构建，不使用签名密钥，使用 debug 签名。
- `Build Release` 用于手动发布 Meta 正式版，同样需要上面的签名 Secrets。

### 关于 Go 内核源码

`core/src/foss/golang/clash` 是 [MetaCubeX/mihomo](https://github.com/MetaCubeX/mihomo) 的源码副本（GPL-3.0），
已随仓库一并提供，无需再初始化 submodule。
