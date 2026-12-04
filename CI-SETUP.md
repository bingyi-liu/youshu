# CI 自动构建与发布

本项目使用 GitHub Actions 在打 tag 时自动完成：**单元测试 → 签名构建 → 校验 → 发布到 GitHub 与 Gitee**。

签名密钥**不进仓库**，全部通过 GitHub Secrets 注入。

---

## 一、需要配置的 Secrets

进入仓库 → **Settings → Secrets and variables → Actions → New repository secret**，添加以下 4 个：

| Secret 名称 | 值 | 说明 |
|---|---|---|
| `KEYSTORE_B64` | `keystore/youshu-release.jks` 的 base64 | 见下方生成方法 |
| `KEYSTORE_PASSWORD` | `keystore.properties` 里的 `storePassword` | |
| `KEY_ALIAS` | `keystore.properties` 里的 `keyAlias` | 当前是 `youshu` |
| `KEY_PASSWORD` | `keystore.properties` 里的 `keyPassword` | |

### 生成 KEYSTORE_B64

```bash
# Linux / macOS / Git Bash
base64 -w0 keystore/youshu-release.jks
```

```powershell
# Windows PowerShell（会带换行，建议用下面这行）
[Convert]::ToBase64String([IO.File]::ReadAllBytes("keystore\youshu-release.jks"))
```

复制输出的一整串（约 3600 字符），粘贴到 `KEYSTORE_B64`。

### 可选：Gitee 同步

| Secret 名称 | 值 |
|---|---|
| `GITEE_TOKEN` | Gitee 私人令牌（需 `projects` 权限） |

| Variable 名称 | 值 | 默认 |
|---|---|---|
| `GITEE_OWNER` | Gitee 用户名 | `liubingyi_frank` |
| `GITEE_REPO` | Gitee 仓库名 | `youshu` |

未配置 `GITEE_TOKEN` 时，Gitee 发布步骤会跳过（`continue-on-error`），不影响 GitHub 发布。

---

## 二、发布新版本

```bash
# 1. 改版本号（唯一来源）
sed -i 's/^versionName=.*/versionName=1.0.1/' version.properties

# 2. 更新 update.json（versionCode 与 sha256 会在构建后由你补上）
#    10201 = 100000 + 1*10000 + 0*100 + 1

# 3. 提交并打 tag
git add -A
git commit -m "release: v1.0.1"
git tag v1.0.1
git push && git push --tags
```

推送 tag 后自动触发：

```
Checkout → JDK 17 → Android SDK → 缓存
  → 校验 tag 与 version.properties 一致
  → 解码 keystore（从 Secrets）
  → 跑单测
  → 构建签名 APK
  → apksigner 验证 + aapt2 确认版本
  → 清理签名材料
  → 发布 GitHub Release
  → 同步 Gitee Release
```

**tag 与 `version.properties` 不一致会直接失败**，避免发出错版本的包。

---

## 三、手动触发（不发布）

仓库 → Actions → Release → **Run workflow**，会构建并上传 artifact（保留 30 天），不创建 Release。

适合验证 Secrets 配置是否正确。

---

## 四、安全设计

| 措施 | 作用 |
|---|---|
| 密钥存在 Secrets | 不进仓库、不出现在日志（Actions 自动打码） |
| 构建后 `rm -rf keystore` | 不会被打进 artifact |
| tag 与版本号交叉校验 | 防止发错版本 |
| `apksigner verify` | 构建产物必须签名有效 |
| `aapt2 dump badging` | 二次确认包名与 versionCode |
| `continue-on-error` 于 Gitee 步骤 | Gitee 故障不阻塞 GitHub 发布 |

---

## 五、secrets 配置自检

配置完成后，手动跑一次 workflow，检查这几步是否都绿：

- [ ] `Restore signing key` — 没报「缺少 secret」
- [ ] `Run unit tests` — 全部通过
- [ ] `Verify signature` — 输出了 `Signer #1 certificate DN`
- [ ] `Compute checksum & rename` — 打印出 SHA-256

任何一步红了，错误信息会直接指出缺哪个 secret。

---

## 六、本地构建（不走 CI）

```bash
# 需要根目录有 keystore.properties（已在 .gitignore 排除）
./gradlew :app:assembleRelease
```
