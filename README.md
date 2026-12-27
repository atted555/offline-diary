# 离线日记 (offline-diary)

一款纯本地的私密日记安卓应用。作者：岚。

## 为什么做它

很多日记应用功能很多，但要注册、要上云、要开一堆权限。
离线日记反过来：**不上云、不联网、没账号**。日记只在这台手机里，密码只有你知道。

## 卖点

- **零联网权限**：安装包清单里故意不申请 `INTERNET` 权限，系统层面就连不了网。可以在「应用信息 → 权限」里自己核对。
- **约 37KB**：小到离谱，不塞广告、不塞统计、不塞第三方 SDK。
- **加密保存**：AES-GCM 加密，密钥由密码经 PBKDF2 派生（新加密 60 万次迭代，每次保存随机盐与随机 IV；旧备份按文件头记录的参数兼容读取）。忘密码 = 日记永久找不回，开发者也解不开，没有后门、没有找回。
- **开源可审计**：代码公开，谁都能查它到底有没有偷偷联网。

## 功能（v1.7.3）

- 写日记：日期、标题、心情、正文；首屏就能快速写
- 列表、搜索（关键词高亮）、编辑、删除、锁定、改密码
- 加密备份：用系统文件选择器导出带时间戳的 .enc 文件，显示上次备份时间；导入兼容旧版备份
- 防截屏、隐藏最近任务预览（默认开，可关）
- 深色 / 浅色模式可切换并记住（v1.7.3 新增浅色，默认仍深色）
- 边缘滑动返回（v1.7.1）
- 简体 / 繁體（台灣用語）/ English 三语
- 设密码强度校验：至少 8 位、大小写数字符号至少三类、弱口令黑名单，全程离线
- 安全加固（v1.7.2）：导入文件大小/格式/KDF 参数统一校验、渲染转义、危险链接拦截

## 安装说明

- 仅支持安卓（Android 8.0 及以上）。
- 这是个人开发者自己打包的 APK，没有上应用商店。安装时系统可能提示「未知开发者 / 未知来源」，这是侧载安装的正常提示，确认来源可信后允许安装即可。
- 下载请到本仓库的 Releases 页面，在 Assets 里下载最新版 APK。

## 重要警告

- **请记住密码**：忘密码日记无法找回，开发者也解不开。
- 清应用数据或卸载会删除本机日记，卸载前先导出加密备份。
- 备份文件本身是加密的，但仍请妥善保管，不要随手发给别人。

## 协议

本项目采用 MITNC-1.1 协议，署名岚，详见 `LICENSE` 文件。

---

# Offline Diary (English)

A purely local, private diary app for Android. Author: 岚 (Lan).

- **No internet permission**: the APK deliberately does not request the `INTERNET` permission, so it cannot go online at the system level. Verify it yourself in App info → Permissions.
- **About 37KB**: no ads, no analytics, no third-party SDKs.
- **Encrypted**: entries are encrypted with AES-GCM; the key is derived from your password via PBKDF2 (600,000 iterations for new encryptions; old backups are read using the parameters stored in their header). Forgotten password = data permanently lost. No backdoor, no recovery.
- **Features (v1.7.3)**: write (date, title, mood, body) with quick-write on the home screen, list, search with keyword highlighting, edit, delete, lock, change password; encrypted .enc backup via the system file picker with last-backup time; screenshot protection (on by default, can be turned off); dark/light mode; edge-swipe back; Simplified Chinese / Traditional Chinese (Taiwan) / English.
- **Install**: Android 8.0+. Personal-developer APK, not on app stores; "unknown developer" prompts are normal for sideloading. Download the latest APK from Releases → Assets.

Licensed under MITNC-1.1, see `LICENSE`.
