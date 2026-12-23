# MRSU 1.1.4（33090）完整更新说明

本版与官方 KernelSU 发版流程一致：**重新编译 8 档 GKI 内核模块 → 内嵌进 `libksud.so` → 打包并签名管理器 APK**，同时随 Release 提供全部 `kernelsu.ko`、`ksud`、`ksuinit` 独立文件。版本号 `1.1.4`，versionCode `33090`，可直接覆盖安装 1.1.3 / 1.1.3-beta1 / 1.1.4 旧包。

---

## 一、内核同步与重编（本版核心）

### 1. 8 档 GKI 内核全部重新编译
由 CI 矩阵编译并内嵌进 `libksud.so`：
- `aarch64-android12-5.10` / `aarch64-android13-5.10` / `aarch64-android13-5.15` / `aarch64-android14-5.15`
- `aarch64-android14-6.1` / `aarch64-android15-6.6` / `aarch64-android16-6.12` / `aarch64-android17-6.18`
- 同时编译 x86_64 对应 8 档 GKI 模块，以及三个 Android 目标的 `ksud`（arm64 / x86_64 / riscv64）

arm64 `libksud.so` 由旧版 5,514,016 字节增至 5,814,032 字节，确认内嵌的为本次新编译内核，而非旧 ko。

### 2. 合入上游 KernelSU 内核侧修复（保留 MRSU 全部定制）
- `x86_64` / `arm64` syscall hook 与参数寄存器兼容修复（含 arm64 7.3+ 参数寄存器处理）
- preinit runner ELF 段对齐修复
- logd `getattr` 相关兼容修复
- `file_wrapper` 文件引用平衡（`fput(orig_file)`）
- ioctl 日志限流降噪
- inode `setxattr` LSM hook、SELinux hide、6.6.144 BTF 兼容、符号查找优化等不冲突内核修复
- **完整保留 MRSU 内核定制**：KPM 运行时（上游同期删除 KPM，未跟随删除）、`com.mingri.ru` 包名绑定、`KSU_EXPECTED_HASH` 签名校验、`boot_patch` 等提交级改动

### 3. ksud 安全修复同步
- `module.rs` / `module_config.rs`：`disable_module` 与 `clear_config` 增加 `module_id` 合法性校验
- `profile.rs`：`profile_path` 防 profile 名称导致的路径穿越
- 同步 `cli.rs` 对上述函数签名调整（`&str`）的全部调用

---

## 二、管理器同步上游 KernelSU 新功能

### 1. WebUI File interface
- JS 侧新增 `File`、`FileInputStream`、`FileOutputStream`、`RandomAccessFile` 完整文件读写接口
- 新增 `assets/webview/download.js` 与 `BlobDownloadHandler`，模块 WebUI 可将 Blob 下载落盘
- 配套更新 `DownloadManager`、`DownloadService`、`res/xml/filepaths.xml`（FileProvider 路径授权）、`SuperUserViewModel`、`RebootListPopupMiuix`
- 同步 `js/` 下 `index.d.ts`、`index.js`、`README.md`、`package.json` 类型与文档

### 2. WebUI pm interface
- 新增 `ui/webui/pm/KsuPm.kt` 与对应 JS 声明，模块 WebUI 可通过 `ksu.pm` 调用包管理接口

### 3. 模块刷写界面增强
- `FlashUiState` 新增 `actionInProgress`：点击重启/关闭后立即禁用 FAB 并显示进度，防止重复点击
- 热装（模块刷入）成功后新增「关闭」按钮，可直接退出刷写页
- Material 与 Miuix 两套 UI 同步适配
- `ModuleScreen.kt` 修正 `resort` 条件，刷完模块后正确重排列表

### 4. 安全与兼容修复
- **KsuCli 防 shell 逃逸**：对 `moduleId`、`path`、`rules`、`pkg`、`id`、`template` 等拼入 root shell 的变量统一单引号转义，复用 MRSU 原有 `shellQuote(value)`
- **外链打开失败提示**：自定义 `UriHandler`，系统无法打开外链时弹 Toast（`external_link_open_failed`），不再静默无反应
- **x-zip MIME 支持**：`AndroidManifest.xml` 与 `IntentDispatcher.kt` 除 `application/zip` 外接受 `application/x-zip-compressed` 等变体，解决部分文件管理器无法「用 MRSU 打开模块 zip」的问题
- 西班牙语、巴西葡萄牙语（pt-BR）翻译更新

---

## 三、外观与体验调整

### 1. 默认壁纸恢复为原本的无壁纸纯色背景
- 删除内置浅色动漫壁纸 `assets/default_background.jpg`
- `AppBackgroundImage.BUILTIN_BACKGROUND_PATH` 改为空字符串
- `SettingsRepositoryImpl.appBackgroundPath`、`MainActivityUiState.appBackgroundPath` 默认值改为空路径
- 「恢复默认壁纸」改为清空壁纸路径；无壁纸时 `hasAppBackground("") = false`，完全跟随主题纯色，不再叠加壁纸与遮罩
- 主题商店 / 配色页中自行选择壁纸、卡片图片的功能不受影响；切换自定义壁纸后恢复默认不再有图片残留

### 2. 「工作中」状态卡还原为原本纯色
- 首页 `ActiveStatusCard` 去掉无用户自选图时回退到 `R.drawable.home_status_bg` 的逻辑
- Material 与 Miuix 两套 UI 均恢复纯色状态卡（Material = `primary`，Miuix = `secondaryContainer` / 深绿主题色）
- 用户自己选的卡片图片依然生效，按压动效、状态标签、装饰环等全部保留
- 无引用的 `home_status_bg.jpg` 由资源压缩自动剔出 APK

### 3. 主题商店错误详情可见
- `ThemeStoreViewModel.UiState` 新增 `errorDetail`：加载失败时显示首个失败镜像地址与错误信息
- `ThemeStoreScreen.ThemeStoreErrorMaterial` 展示该详情，便于区分设备额度已满、网络超时、镜像不可用等原因；未改动主题商店业务逻辑与镜像配置

---

## 四、沿用 1.1.3 的既有内容

公告弹窗「知道了 / 不再显示」双按钮（按公告 id 持久化）、首页显示参数框与统计卡/关于入口卡颜色统一、关于 MRSU 页面在壁纸+模糊下的白底白字修复、卡片默认不透明度 70%、首页隐藏「钩子类型」、主题商店与主题包/壁纸功能、双 UI（Material / Miuix）、KPM 页面与输出页渐显等均保持不变。

---

## 五、CI / 发版流程修复

- `profile.rs` 参数改为 `&str` 导致 `cli.rs` 编译失败 → 已修（9fd740ac）
- 移除在 macOS runner 长时间排队、阻塞发版的两个无关 `ksud-extra` 目标（ae420f72，不影响 Android）
- `rel-artifact.sh` 制品下载增加 4 次重试与 300s 超时（5e377917）
- `release.yml` 补齐 `actions/checkout`，确保发布步骤能调用本地制品传输脚本，并写入本更新说明

---

## 六、版本与签名校验

| 项 | 值 |
|---|---|
| 版本 | `1.1.4` / `33090` |
| 包名 | `com.mingri.ru` |
| 签名证书 SHA-256 | `5ccb0ad242b96baea99ebdf96d6ee01875781a3784693d4299319155c9843f2d` |
| APK SHA-256 | 以本 Release 资产页标注为准（v1.1.4 正式资产：`d555a70ccec01aede428973376638515d61634749f61e56a889c4abf5f619300`；同内容 CI 预览包：`808fdad635a36dabf92454dd5e867ad40afa85df2d22b556f9284e57c895a69d`，差异仅来自打包时间戳） |
| APK 大小 | 20,667,134 字节 |
| arm64 `libksud.so` | 5,814,032 字节（已内嵌新编译内核） |

> 说明：模块 WebUI 新 File / pm 接口需在 WebUI 中刷新后生效；内核侧更新需重新安装/刷入本版内核模块后生效。
