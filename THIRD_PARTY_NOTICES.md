# Third-party notices — CMFA Compose

CMFA Compose 是基于 **Clash Meta for Android (CMFA)** 的修改版（UI 重构 + 工具链升级）。
本项目整体按 **GNU General Public License v3.0** 分发，见根目录 `LICENSE`。
下面列出主要第三方组件及其许可，发布二进制时请一并保留。

## 上游与内核

| 组件 | 许可 | 说明 |
| --- | --- | --- |
| [MetaCubeX/ClashMetaForAndroid](https://github.com/MetaCubeX/ClashMetaForAndroid) | GPL-3.0 | 本项目在其基础上修改：界面改为 Compose（COUI / Miuix 两套风格）、工具链升级、打包体积优化 |
| [MetaCubeX/mihomo](https://github.com/MetaCubeX/mihomo) | GPL-3.0 | `core/src/main/go` 子模块，编译为 `libclash.so` |

GPL-3.0 具有传染性：修改后的整体（含链接 mihomo 内核的 APK）必须以 GPL-3.0 发布，
并向使用者提供对应源码（即本仓库）。

## UI 库

| 组件 | 许可 | 说明 |
| --- | --- | --- |
| [ItosEO/COUI-Kit](https://github.com/ItosEO/COUI-Kit) | MPL-2.0 | ColorOS 17 风格组件；本项目使用本机构建的 `0.1.0-SNAPSHOT`（`work/m2`），未修改其源码 |
| [compose-miuix-ui/miuix](https://github.com/compose-miuix-ui/miuix) | Apache-2.0 | Miuix 组件库；本项目使用本机构建的 `0.9.4-…-SNAPSHOT`（含 glass 模块），未修改其源码 |
| [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) | Apache-2.0 | iOS 液态玻璃底栏，经 miuix demo 适配后移植到 `shell/…/liquid/` |

MPL-2.0 只要求「被 MPL 覆盖文件」的源码可得；本项目以二进制依赖方式使用 COUI，未改动其源文件。
Apache-2.0 要求保留版权与 NOTICE，上述仓库的许可文本请随分发保留。

## 其他运行时依赖

- AndroidX / Jetpack Compose / Room / Kotlin 生态：Apache-2.0
- Google Play Services / ML Kit 条码扫描（二维码分享）：Google APIs 服务条款
- materialkolor（miuix 的 Monet 取色实现）：Apache-2.0
- 规则数据（`geoip.metadb`、`geosite.dat`、`ASN.mmdb`、`BundleMRS.7z`）：来自 [MetaCubeX/meta-rules-dat](https://github.com/MetaCubeX/meta-rules-dat)

## 发布建议

1. 仓库 License 选择 **GNU GPL v3.0**（GitHub 会自动识别根目录 `LICENSE`）
2. 保留上游 `NOTICE`，并把本文件一并保留
3. README 注明「基于 CMFA 修改，非官方版本」，避免误导为 MetaCubeX 官方发布
4. 只分发自己构建的 APK 时，在发布页给出对应源码 tag / 仓库地址
