# 往来有数

<div align="center">

![License](https://img.shields.io/badge/license-MIT-green.svg)
![Release](https://img.shields.io/github/v/release/LouBii/youshu?label=latest&color=green)
![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4)

**人情往来与借贷记录，收送借还一目了然**

离线优先 · 零广告 · 零追踪 · 数据只存本机

<br/>

<a href="https://github.com/bingyi-liu/youshu/releases/latest">
  <img src="https://img.shields.io/badge/下载%20APK-4CAF50?style=for-the-badge&logo=android&logoColor=white" alt="Download APK" height="56"/>
</a>
<a href="https://bingyi-liu.github.io/youshu/">
  <img src="https://img.shields.io/badge/产品官网-查看-279E80?style=for-the-badge&logo=googlechrome&logoColor=white" alt="官网" height="56"/>
</a>

<br/>
<br/>

[📦 最新版本](../../releases/latest) · [🐛 问题反馈](../../issues) · [🌐 产品官网](https://bingyi-liu.github.io/youshu/)

</div>

---

## 💡 为什么做这个

婚礼随了多少、满月收了多少、借出去的钱还了没有——这些事散落在微信聊天记录、礼簿和记忆里，年底一对账全是糊涂账。

通用的记账 App 要么把人情和借贷混在消费分类里，要么把「借贷中心」放进付费墙，要么强制注册账号把数据传到云端。

**往来有数只做这两件事，并且做透。**

---

## ✨ 核心功能

### 人情往来

<details>
<summary><b>收礼 / 送礼的完整记录与统计</b></summary>

- **双向记录** — 收礼、送礼分开统计，净额一目了然
- **事由预设** — 结婚、满月、乔迁、寿宴、升学、白事、压岁、节日，支持自定义
- **按人汇总** — 点任意人名进入他的专属页面，看清这些年和 TA 的全部往来
- **多维度筛选** — 类型（收/送）+ 人 + 事由 + 时间范围，可任意组合
- **完整统计** — 收送笔数与金额、按事由分布环形图、按时间双向柱状图、按人排行

</details>

### 借贷记录

<details>
<summary><b>借出 / 借入 / 还款的全流程追踪</b></summary>

- **四种状态** — 借出、借入、还我、我还，部分还款天然支持（每笔还款单独记一条）
- **到期提醒** — 填了应还日期后，逾期的人会在首页横幅和列表红色标签里高亮
- **余额明细** — 按人计算余额，正数是别人欠我，负数是欠别人，一屏看清所有债务关系
- **凭证留档** — 借据、转账截图可随记录上传，最多 9 张

</details>

### 通用能力

<details>
<summary><b>让记录这件事本身足够省心</b></summary>

- **左右滑动** — 流水 ↔ 统计随时切换，也支持点顶部按钮
- **详情即编辑** — 点任意流水行直接改，编辑时还能增删凭证
- **二次确认** — 所有删除都要确认，不会手滑丢数据
- **深色模式** — 跟随系统，浅色深色两套完整配色
- **本地备份** — 一键导出 ZIP（含全部图片），换机前导一份就够
- **检查更新** — 从官方仓库读取版本，下载后校验完整性再安装

</details>

---

## 📸 界面预览

<div align="center">
  <img src="docs/screenshots/01-home.webp" alt="首页" width="200" />
  <img src="docs/screenshots/02-gift-ledger.webp" alt="人情流水" width="200" />
  <img src="docs/screenshots/03-gift-stats.webp" alt="人情统计" width="200" />
</div>

<div align="center">
  <img src="docs/screenshots/04-loan-ledger.webp" alt="借贷流水" width="200" />
  <img src="docs/screenshots/05-loan-stats.webp" alt="借贷统计" width="200" />
  <img src="docs/screenshots/08-about.webp" alt="关于" width="200" />
</div>

---

## 🔐 隐私

| 项目 | 说明 |
|---|---|
| **网络请求** | 只有「检查更新」会联网，且只访问配置的官方仓库 |
| **数据存储** | 全部存于应用私有目录，不经过任何服务器 |
| **账号** | 没有登录、没有注册、没有云同步 |
| **统计与追踪** | 无埋点、无第三方 SDK、无广告 |
| **权限** | 仅网络（检查更新）与安装包安装权限，不申请存储、通讯录、位置 |

---

## 🛠️ 技术栈

| 层面 | 选型 |
|---|---|
| 语言 | Kotlin 2.1 |
| UI | Jetpack Compose + Material 3 |
| 架构 | MVVM + 单向数据流（StateFlow） |
| 依赖注入 | Hilt |
| 数据库 | Room（SQLite，离线优先） |
| 序列化 | kotlinx.serialization |
| 图表 | Compose Canvas 自绘（环形图 / 双向柱状图） |
| 测试 | JUnit 63 项单测 + Roborazzi 截图回归 |
| 最低版本 | Android 8.0（API 26） |

---

## 🚀 从源码构建

```bash
# 环境要求：JDK 17+、Android SDK 35
git clone https://github.com/bingyi-liu/youshu.git
cd youshu

# 配置 SDK 路径
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 运行测试
./gradlew :app:testDebugUnitTest

# 构建 debug 包
./gradlew :app:assembleDebug

# 构建 release（需要自备签名）
./gradlew :app:assembleRelease
```

签名配置放在根目录 `keystore.properties`（已在 `.gitignore` 中排除）：

```properties
storePassword=your_store_password
keyPassword=your_key_password
keyAlias=youshu
storeFile=keystore/youshu-release.jks
```

---

## 🔄 版本与更新

版本号单一来源在 `version.properties`：

```properties
versionName=1.0.0
```

`versionCode` 由构建脚本自动派生（`major × 10000 + minor × 100 + patch`），改一处即可。

更新检查读取仓库根目录的 `update.json`，依次尝试 Gitee 与 GitHub：

```json
{
  "versionCode": 10000,
  "versionName": "1.0.0",
  "downloadUrl": "https://github.com/bingyi-liu/youshu/releases/download/v1.0.0/youshu.apk",
  "sha256": "",
  "size": 12000000,
  "changelog": "首个正式版本",
  "forceUpdate": false
}
```

---

## 🤝 参与贡献

欢迎 issue 与 pull request。提交前请确认：

- 一个 PR 聚焦一件事，说明动机与影响范围
- 涉及界面改动时附上截图
- 不要提交真实的人情与借贷数据、密钥或个人信息
- 提交信息使用中文

---

## 📄 开源协议

[MIT License](LICENSE) — 可自由使用、修改、分发，保留版权声明即可。

---

<div align="center">

**往来有数 · 让每一笔往来都有据可查**

</div>
