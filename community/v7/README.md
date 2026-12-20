# MaxCloner V7 社区修改版

基于 [MaxCloner 4.1.0](https://github.com/ashiquesheriefofficial-max/MaxCloner) 的非官方测试版。补丁作用于 MaxCloner 宿主，下载包中不含第三方云盘客户端或账号数据。

## 下载安装

| 版本 | 适用设备 |
| --- | --- |
| [MaxCloner_V7_ARM64.apk](https://github.com/shansifanss-sys/MaxCloner/raw/refs/heads/v7-community/community/v7/MaxCloner_V7_ARM64.apk) | 大多数近年的 64 位安卓手机 |
| [MaxCloner_V7_Universal.apk](https://github.com/shansifanss-sys/MaxCloner/raw/refs/heads/v7-community/community/v7/MaxCloner_V7_Universal.apk) | 同时包含 ARM64 和 ARMv7 原生库 |

二选一。包名为 `com.maxcloner.app.camfix4`，版本为 `4.1.0-v7`（413）。使用社区测试签名。只有包名和签名均匹配时才能覆盖安装。安装冲突时请先保留原应用和数据，卸载宿主会删除其中的分身。

安装前可比对 [SHA256SUMS](SHA256SUMS)。本版签名证书的 SHA-256 指纹为 `ab3c0660eead7e19c6475e56bebb3f1af39004f8672d44f627488e0866249f11`。

## 主要修改

- 相机与联网权限检查使用宿主的实际权限状态。拒绝系统相机权限后，分身不应获得相机访问权。
- 改进桌面快捷方式创建流程，并提供桌面小组件。最终能否添加仍取决于系统桌面和用户确认。
- 针对移动云盘增加网页兼容模式和本地诊断，保留原版加载方式。复制诊断前请自行检查设备和应用信息。
- 补齐 Android 17 的服务连接回调，转发会话对象和断开状态，同时保留旧版回调。

## 源码与验证范围

本目录中的 APK 是之前构建并签名的 V7 测试包。对应的早期源码补丁及后续字节码和资源差异见 [补丁说明](patches/README.md)。当前分支的 Gradle 工程包含面向上游整理的通用源码改动，直接编译该工程不会逐字节生成这两个 APK，也不包含移动云盘专用的全部逻辑。

上游源码移植版已在 JVM 上使用 Android 17 的服务连接 Stub 和模拟 Binder、Parcel 做回归测试，并通过权限参数单元测试。未完成全机型验证。请优先在测试环境使用。宿主能够访问分身内的数据，请避免在不受信任的环境中使用敏感账号。

## 许可

本版本按 [Apache License 2.0](LICENSE) 分发。请随再分发的副本保留 [NOTICE](NOTICE)、许可证和相应修改说明。

## English

This unofficial test build targets camera and network checks, launcher shortcuts, app-specific WebView compatibility and the Android 17 service callback. Choose one APK above and verify the checksum before installation. Removing the host erases its clones. The archived APKs include app-specific changes beyond the general source port. See the [patch notes](patches/README.md) for the precise base and verification limits.
