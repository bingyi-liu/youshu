package com.feiyu.youshu.data.update

/**
 * 更新配置：托管到 Gitee / GitHub 后，把仓库地址填在这里即可。
 *
 * 版本清单建议放在仓库根目录的 `update.json`，通过 raw 链接读取：
 *   Gitee   https://gitee.com/{owner}/{repo}/raw/master/update.json
 *   GitHub  https://raw.githubusercontent.com/{owner}/{repo}/master/update.json
 *
 * update.json 格式：
 * ```json
 * {
 *   "versionCode": 5,
 *   "versionName": "1.4.0",
 *   "downloadUrl": "https://gitee.com/xxx/youshu/releases/download/v1.4.0/youshu.apk",
 *   "sha256": "可选，填了会校验下载完整性",
 *   "size": 12069380,
 *   "changelog": "1. 新增 xxx\n2. 修复 yyy",
 *   "forceUpdate": false
 * }
 * ```
 */
object UpdateConfig {

    /** Gitee 账号名 */
    const val GITEE_OWNER = "liubingyi_frank"

    /** Gitee 仓库名 */
    const val GITEE_REPO = "youshu"

    /** GitHub 账号名（兜底） */
    const val GITHUB_OWNER = "bingyi-liu"

    /** GitHub 仓库名（兜底） */
    const val GITHUB_REPO = "youshu"

    /** 分支名 */
    const val BRANCH = "master"

    /** 版本清单地址，按顺序尝试 */
    val manifestUrls: List<String>
        get() = listOf(
            "https://gitee.com/$GITEE_OWNER/$GITEE_REPO/raw/$BRANCH/update.json",
            "https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPO/$BRANCH/update.json",
        )

    /** 仓库主页（关于页展示） */
    val repoHomepage: String get() = "https://gitee.com/$GITEE_OWNER/$GITEE_REPO"

    val githubHomepage: String get() = "https://github.com/$GITHUB_OWNER/$GITHUB_REPO"
}
