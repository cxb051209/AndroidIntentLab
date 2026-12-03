# Android Intent 实验（实验四）

> 一个 Kotlin 编写的 Android 实验工程，覆盖 **Photo Picker 图片选择与预览** 与 **隐式 Intent 工具箱** 两个实验。
> 已在 Android Studio 2025.3 + 模拟器上实际编译、运行并验证，含实测结果记录（见[第五章](#五运行效果验证)）。

---

## 目录

- [一、实验环境](#一实验环境)
- [二、工程结构](#二工程结构)
- [三、实验一：Photo Picker 图片选择与预览](#三实验一photo-picker-图片选择与预览)
- [四、实验二：使用隐式 Intent 调用系统应用](#四实验二使用隐式-intent-调用系统应用)
- [五、运行效果验证](#五运行效果验证)
- [六、运行方法](#六运行方法)
- [七、常见问题](#七常见问题)
- [八、实验总结](#八实验总结)

---

## 一、实验环境

| 项目 | 版本 / 说明 |
| --- | --- |
| 语言 | Kotlin（由 AGP 9.x 内置编译支持） |
| Gradle | 9.4.1（Wrapper） |
| Android Gradle Plugin | 9.2.0 |
| compileSdk / targetSdk | 36.1 / 36 |
| minSdk | 24（Android 7.0） |
| UI 方案 | 传统 View 系统 + ViewBinding + Material Components |
| 核心依赖 | `androidx.activity:activity-ktx:1.8.0`（Activity Result API / Photo Picker） |

> 说明：AGP 9.x 已内置 Kotlin 编译支持，因此无需再单独声明 `org.jetbrains.kotlin.android` 插件。
> minSdk 设为 24，Photo Picker 在 Android 13+ 为系统内置；低版本通过 `androidx.activity` + Google Play 服务向后兼容。

---

## 二、工程结构

```
AndroidIntentLab/
├── settings.gradle.kts
├── build.gradle.kts              # 顶层插件版本声明
├── gradle.properties
├── app/
│   ├── build.gradle.kts          # 模块依赖与编译配置
│   └── src/main/
│       ├── AndroidManifest.xml   # 组件注册 + <queries> 可见性声明
│       ├── java/com/example/intentlab/
│       │   ├── MainActivity.kt           # 入口：显式 Intent 跳两个实验
│       │   ├── PhotoPickerActivity.kt    # 实验一
│       │   ├── IntentToolboxActivity.kt  # 实验二
│       │   └── MailPreviewActivity.kt    # 验证辅助：显示邮件 Intent 预填内容（可选删除）
│       └── res/
│           ├── layout/           # 4 个界面布局
│           ├── values/           # strings / colors / themes
│           └── mipmap/           # 矢量启动图标
├── gradle/wrapper/               # Gradle Wrapper（保证版本一致）
├── local.properties              # 指向本机 SDK（不提交）
├── docs/screenshots/             # 实测运行截图（见第五章）
└── README.md                     # 本实验报告
```

---

## 三、实验一：Photo Picker 图片选择与预览

### 3.1 实验目的

1. 理解跨应用 Activity 的启动与交互；
2. 理解系统图片选择器与隐式 Intent 的关联；
3. 掌握 Activity 返回结果的基本机制；
4. 理解 URI 与媒体资源访问的关系；
5. 了解 Android 的媒体访问隐私保护机制。

### 3.2 实验任务

点击按钮进入系统照片选择器 → 选择一张图片后返回 → 原页面显示选中图片；再次选择时更新预览内容。

### 3.3 关键原理

**Activity Result API**：以「契约（Contract）+ 回调」取代已废弃的 `startActivityForResult()` / `onActivityResult()`。在 Activity 创建阶段用 `registerForActivityResult()` 注册，得到启动器后调用 `launch()`。

**PickVisualMedia 契约**：对应系统照片选择器。Android 13+ 使用系统内置 Photo Picker，用户只授权选中的图片，应用**无需申请任何存储权限**；低版本由 Play 服务提供兼容实现。

**URI 与隐私**：回调返回 `content://` 形式的 Uri，系统随结果授予**临时读取权限**，应用通过 `ImageView.setImageURI(uri)` 即可访问，无需 `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` 权限——这正是 Android 媒体访问隐私保护的体现。

### 3.4 关键代码

注册契约（必须在 STARTED 之前、作为属性初始化）：

```kotlin
private val pickMedia = registerForActivityResult(
    ActivityResultContracts.PickVisualMedia()
) { uri: Uri? ->
    if (uri == null) {
        Toast.makeText(this, "已取消选择", Toast.LENGTH_SHORT).show()
        return@registerForActivityResult
    }
    currentUri = uri
    binding.imagePreview.setImageURI(uri)          // 用 URI 直接预览
    binding.imagePreview.visibility = View.VISIBLE
    binding.textPlaceholder.visibility = View.GONE
    binding.textStatus.setText(R.string.photo_selected)
    binding.textUri.text = "图片 URI：$uri"
    binding.btnPick.setText(R.string.btn_repick_image)  // 切换为「重新选择」
}
```

启动选择器（限定只选图片）：

```kotlin
binding.btnPick.setOnClickListener {
    pickMedia.launch(PickVisualMediaRequest(
        ActivityResultContracts.PickVisualMedia.ImageOnly
    ))
}
```

### 3.5 界面与交互说明

| 元素 | 初始状态 | 选择图片后 |
| --- | --- | --- |
| 预览卡片 | 显示「暂无图片」占位文字 | 显示所选图片 |
| 状态标签 | 「暂无图片」 | 「已选图片」 |
| URI 文本 | 「尚未选择图片」 | 显示 `content://...` 实际 URI |
| 按钮文字 | 「选择图片」 | 「重新选择」 |

再次点击按钮会重新打开选择器，并把预览更新为新选图片，符合「再次选择时更新预览」的要求。用户取消选择时保留原预览并给出 Toast 提示。

---

## 四、实验二：使用隐式 Intent 调用系统应用

### 4.1 实验目的

1. 理解隐式 Intent 的匹配机制；
2. 理解 Action、Data、Category 和 MIME Type 的作用；
3. 掌握应用间交互的基本方式；
4. 理解目标应用缺失时的异常处理。

### 4.2 实验任务

开发「Intent 工具箱」，通过按钮调用浏览器、拨号、短信、地图、邮件、分享和系统设置。

### 4.3 七个功能的 Intent 构造

| 按钮 | Action | Data / MIME | 说明 |
| --- | --- | --- | --- |
| 打开网页 | `ACTION_VIEW` | `https://...` + `CATEGORY_BROWSABLE` | 打开指定网址 |
| 打开拨号界面 | `ACTION_DIAL` | `tel:10086` | 预填号码，不直接拨打 |
| 编辑短信 | `ACTION_SENDTO` | `smsto:10086` + `sms_body` | 预填收件人与内容，不发送 |
| 打开地图 | `ACTION_VIEW` | `geo:39.9042,116.4074?q=天安门` | 按经纬度+关键词搜索地点 |
| 编辑邮件 | `ACTION_SENDTO` | `mailto:`（含 `subject`/`body` 参数）+ `EXTRA_EMAIL`/`SUBJECT`/`TEXT` | 收件人/主题/正文双重预填，Chooser 选应用 |
| 分享文本 | `ACTION_SEND` | `type="text/plain"` + `EXTRA_TEXT` | `createChooser` 弹出分享面板 |
| 打开系统设置 | `Settings.ACTION_SETTINGS` | — | 进入设置主页 |

示例（拨号 / 短信 / 分享）：

```kotlin
// 拨号：只填号码，不直接拨打
startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:10086")))

// 短信：SENDTO + smsto URI，预填不发送
val sms = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:10086")).apply {
    putExtra("sms_body", "你好，这是通过隐式 Intent 预填的短信内容。")
}

// 分享：SEND + text/plain + Chooser
val share = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_TEXT, "我在学习 Android Intent……")
}
startActivity(Intent.createChooser(share, "分享文本到"))
```

### 4.4 异常处理：目标应用缺失

统一封装 `safeStart()`，做两层防护：

```kotlin
private fun safeStart(intent: Intent) {
    try {
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "设备上没有可处理该请求的应用", Toast.LENGTH_SHORT).show()
        }
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, "设备上没有可处理该请求的应用", Toast.LENGTH_SHORT).show()
    }
}
```

- **第一层** `resolveActivity()`：启动前判断是否存在可处理该 Intent 的应用，避免直接崩溃；
- **第二层** `try/catch`：兜底检查通过后仍可能发生的 `ActivityNotFoundException`。

> ⚠️ **Android 11（API 30）软件包可见性**：从 Android 11 起，`resolveActivity()` / `queryIntentActivities()` 只能看到部分应用。必须在 `AndroidManifest.xml` 中用 `<queries>` 声明目标 Intent 的 Action 和 Data/MIME，否则会**误判为「没有应用」**。本工程已对七个功能逐一声明，例如：

```xml
<queries>
    <intent>
        <action android:name="android.intent.action.VIEW" />
        <category android:name="android.intent.category.BROWSABLE" />
        <data android:scheme="https" />
    </intent>
    <intent>
        <action android:name="android.intent.action.DIAL" />
        <data android:scheme="tel" />
    </intent>
    <!-- smsto / mailto / geo / text/plain / SETTINGS 同理 -->
</queries>
```

### 4.5 运行结果对照

| 操作 | 预期效果 |
| --- | --- |
| 打开网页 | 浏览器打开指定网址 |
| 打开拨号界面 | 显示拨号盘并填入号码，不自动拨打 |
| 编辑短信 | 短信应用打开并预填收件人+内容，不自动发送 |
| 打开地图 | 地图应用定位/搜索到指定地点 |
| 编辑邮件 | 邮件应用预填收件人/主题/正文 |
| 分享文本 | 弹出系统分享面板 |
| 打开系统设置 | 进入设备设置页面 |

无对应应用时（如未装地图/邮件应用），显示「设备上没有可处理该请求的应用」Toast，不崩溃。

**邮件的双重预填实现**（兼顾不同邮件客户端的解析差异）：

```kotlin
val to = "student@example.com"
val subject = "Intent 实验作业"
val body = "老师您好，这是通过隐式 Intent 预填的邮件正文。"

// 方式一：按 RFC 6068 把主题/正文编码进 mailto URI 查询参数
val mailto = Uri.parse("mailto:$to").buildUpon()
    .appendQueryParameter("subject", subject)
    .appendQueryParameter("body", body)
    .build()

// 方式二：同时放入 Intent extra（Gmail 等主流客户端读取）
val intent = Intent(Intent.ACTION_SENDTO, mailto).apply {
    putExtra(Intent.EXTRA_EMAIL, arrayOf(to))
    putExtra(Intent.EXTRA_SUBJECT, subject)
    putExtra(Intent.EXTRA_TEXT, body)
}
if (intent.resolveActivity(packageManager) != null) {
    startActivity(Intent.createChooser(intent, "选择邮件应用"))
}
```

> 说明：`createChooser()` 本身总能被系统解析，因此先用原始 intent 做 `resolveActivity()` 检查，避免出现「没有应用」却仍弹出空选择器的情况。

---

## 五、运行效果验证

> 本节记录在本机 Android Studio 模拟器（Medium Phone，API 37）上实际运行验证的结果，作为实验效果的实证。
> 所有截图均为真机模拟器实拍，存放于 `docs/screenshots/`。

应用主页（两个实验入口）：

<p align="center">
  <img src="docs/screenshots/01_home.png" width="260" alt="应用主页">
</p>

### 5.1 实验一：Photo Picker

- **测试图片准备**：用脚本生成 9 张带编号的彩色图片（照片1~照片9），推送到模拟器 `/sdcard/Pictures/IntentLab/` 并触发媒体扫描；`MediaStore` 查询确认 9 条记录全部登记成功。源文件保留在工程同级的 `test-photos/` 目录。
- **实测结果**：点「选择图片」打开系统 Photo Picker（`com.google.android.photopicker`），9 张测试图全部正常显示；选中后返回原页面，预览区显示所选图片、URI 文本显示 `content://...`、状态标签变为「已选图片」、按钮切换为「重新选择」。整个流程**未申请任何存储权限**，验证了 Photo Picker 的隐私保护机制。

<table align="center">
  <tr>
    <td align="center"><img src="docs/screenshots/02_photo_picker_initial.png" width="200" alt="初始状态"><br><b>初始状态</b></td>
    <td align="center"><img src="docs/screenshots/03_photo_picker_grid.png" width="200" alt="系统照片选择器"><br><b>系统照片选择器（9 张测试图）</b></td>
    <td align="center"><img src="docs/screenshots/04_photo_preview.png" width="200" alt="选中后预览"><br><b>选中照片1后预览</b></td>
  </tr>
</table>

### 5.2 实验二：隐式 Intent 工具箱

为在**无邮箱账号的模拟器**上验证邮件预填，工程内附一个临时验证 Activity（`MailPreviewActivity`，声明接收 `mailto:` 的 `SENDTO` Intent）。点「编辑邮件」时它会作为「Intent 验证器」出现在应用选择器中，选中后原样显示收到的收件人、主题、正文、Data URI 与 Action。实测结果：

| 字段 | 实测收到的值 | 结论 |
| --- | --- | --- |
| 主题 | `Intent 实验作业` | ✅ 正确 |
| 正文 | `老师您好，这是通过隐式 Intent 预填的邮件正文。` | ✅ 正确 |
| Action | `android.intent.action.SENDTO` | ✅ 正确 |
| Data URI | `mailto:student@example.com?subject=...&body=...` | ✅ 携带查询参数 |

#### 5.2.1 七个功能逐一验证

工具箱主页：

<p align="center">
  <img src="docs/screenshots/05_intent_toolbox.png" width="260" alt="Intent工具箱主页">
</p>

**（1）打开网页** —— Chrome 启动，地址栏显示 `developer.android.com/guide/components/intents-filters`：

<p align="center">
  <img src="docs/screenshots/06_web.png" width="260" alt="打开网页效果">
</p>

**（2）打开拨号界面** —— 拨号盘显示预填号码 `10086`，未自动拨打：

<p align="center">
  <img src="docs/screenshots/07_dial.png" width="260" alt="打开拨号界面效果">
</p>

**（3）编辑短信** —— 短信应用收件人为 `10086`，正文预填「你好，这是通过隐式 Intent 预填的短信内容。」

<p align="center">
  <img src="docs/screenshots/08_sms.png" width="260" alt="编辑短信效果">
</p>

**（4）打开地图** —— Google Maps 启动，搜索框显示关键词「天安门」：

<p align="center">
  <img src="docs/screenshots/09_map.png" width="260" alt="打开地图效果">
</p>

**（5）编辑邮件** —— 点击「编辑邮件」弹出邮件应用选择器，其中「Intent 验证器」是工程附带的临时验证 Activity：

<p align="center">
  <img src="docs/screenshots/10_mail_chooser.png" width="260" alt="邮件应用选择器">
</p>

选中「Intent 验证器」后，原样显示收到的收件人、主题、正文、Data URI 与 Action：

<p align="center">
  <img src="docs/screenshots/11_mail_preview.png" width="260" alt="邮件预填验证结果">
</p>

> 这证明邮件 Intent 的构造与预填机制正确。受测试环境限制，模拟器 `accounts.google.com` 网络 100% 丢包、无法登录 Google 账号，因此 Gmail 撰写界面的实际预填效果改由上述验证 Activity 确认；在已登录邮箱的真机上可直接看到同样效果。

**（6）分享文本** —— 系统分享面板显示标题「Sharing text」及待分享文本：

<p align="center">
  <img src="docs/screenshots/12_share.png" width="260" alt="分享文本效果">
</p>

**（7）打开系统设置** —— 进入 Android Settings 主页：

<p align="center">
  <img src="docs/screenshots/13_settings.png" width="260" alt="打开系统设置效果">
</p>

七个功能均正确匹配并启动对应应用，`resolveActivity()` 与 `try/catch` 两层防护工作正常，未出现崩溃。其中网页与地图的页面内容因模拟器网络无法访问 Google 服务而未加载，但地址栏网址、地图搜索关键词均正确传入，足以证明 Intent 构造正确。

> **提交前清理**：`MailPreviewActivity` 仅为验证辅助，正式提交前可删除 3 处——`MailPreviewActivity.kt`、`activity_mail_preview.xml`、`AndroidManifest.xml` 中带「临时验证 Activity」注释的 `<activity>` 节点。删除后不影响两个实验的正常功能。

---

## 六、运行方法

1. 用 Android Studio 2025.3 或更新版本 `File → Open` 打开本工程根目录（AGP 9.x 需较新版本 IDE）；
2. 首次打开 Gradle Wrapper 会使用本机已缓存的 Gradle 9.4.1；若换机器则自动下载，请保持联网；
3. 连接真机或启动模拟器（建议 API 33+ 以体验系统 Photo Picker）；
4. 点击 ▶ 运行，进入主页后分别点击进入「实验一」「实验二」。

**实验一测试图片**：工程同级 `test-photos/` 目录已备好 9 张带编号图片，可按需推送到设备：

```bash
adb shell mkdir -p /sdcard/Pictures/IntentLab
adb push test-photos/photo_*.jpg /sdcard/Pictures/IntentLab/
for i in 1 2 3 4 5 6 7 8 9; do
  adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE \
    -d file:///sdcard/Pictures/IntentLab/photo_$i.jpg
done
```

> 若用自己的真机，相册里通常已有照片，可跳过此步直接选择。

---

## 七、常见问题

| 问题 | 原因 / 解决 |
| --- | --- |
| 点击按钮提示「没有应用」 | 检查 `<queries>` 是否声明对应 Intent；或设备确实未安装相关应用 |
| Photo Picker 在旧设备行为不同 | minSdk 24 依赖 Play 服务提供兼容实现，首次使用需联网 |
| Gradle 同步失败 | 确认网络可访问 `google()` 与 `mavenCentral()` 仓库 |
| `setImageURI` 图片不显示 | 确认选择的图片来源正常；`content://` URI 权限随结果授予，退出应用后失效 |
| 「编辑邮件」打开后没有预填收件人/主题/正文 | **不是代码问题**：代码中已用 `ACTION_SENDTO` + `mailto:` URI（含 `subject`/`body` 参数）+ `EXTRA_*` 双重预填，并经验证 Activity 确认正确。若设备（尤其是模拟器）**未登录任何邮箱账号**，Gmail 会先强制进入「Add an email address」引导页，根本不会显示撰写界面，自然看不到预填内容。解决办法：在设备上登录一个邮箱账号，或安装其他无需登录的邮件应用后再试 |

---

## 八、实验总结

- **显式 Intent**（实验入口）明确指定目标组件，用于应用内部跳转；
- **隐式 Intent**（实验二）通过 Action/Data/Category/MIME 描述意图，由系统匹配目标应用，实现跨应用交互；
- **Activity Result API** 以契约化方式统一「启动—返回结果」流程，替代旧式回调；
- **Photo Picker + content:// URI** 让应用在不申请存储权限的前提下安全访问用户选中的图片，体现最小权限与隐私保护原则；
- **可见性与异常处理**（`<queries>` + `resolveActivity()` + `try/catch`）是隐式 Intent 健壮性的关键，尤其在新版本 Android 上不可或缺。

实测部分进一步印证了上述结论：Photo Picker 在**不申请存储权限**的前提下正常选取并预览图片；邮件 Intent 的双重预填经验证 Activity 确认收件人/主题/正文均正确传入。实验过程中也观察到环境因素（如模拟器无 Google 账号、无法连接 Google 服务器）会影响系统应用的实际表现，这类问题需通过真机或合适的测试手段区分「代码缺陷」与「环境限制」。
