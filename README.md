# 离线日记 (offline-diary)

一款纯本地的私密日记安卓应用。作者：岚。

## 卖点：纯本地，不上云

- **没有网络权限**：安装包的清单里故意不申请 `INTERNET` 权限，系统层面就连不了网，不存在偷偷上传。可以在手机的「应用信息 → 权限」里自己核对。
- **数据只存本机**：日记只保存在这台手机的应用本地存储里，没有服务器、没有账号、不用注册。
- **加密保存**：第一次打开自己设置密码（输两次确认）。日记用 AES-GCM 加密，密钥由密码经 PBKDF2（v1.6 起新加密 60 万次迭代，旧备份按文件头记录的次数兼容读取；每次保存随机盐与随机 IV）派生。密码错误无法解密，没有后门、没有找回。
- **功能**：写日记（日期、标题、心情、正文）、列表、搜索、编辑、删除、锁定、修改密码。
- **备份**：可导出加密备份文件（保存到下载文件夹），也可复制备份文本；导入时选文件或粘贴文本，并输入备份的原密码。换手机前请先导出备份。备份文件头含版本与算法参数，兼容旧版备份导入。
- **v1.1**：存储迁移到 IndexedDB（自动搬运 v1.0 数据）；导出按钮置顶，有未导出修改时锁定会提醒。
- **v1.5**：设置/修改密码加强度校验（至少8位、含大写/小写/数字/符号中三类、内置常见弱口令黑名单、离线熵估算强度条，全程不联网）。Password setup/change now checks strength offline (8+ chars, 3 character types, built-in weak-password blacklist, entropy meter, no network).
- **v1.4**：全部弹窗改为应用内自定义深色中性样式（中英双语），不再使用安卓原生提示框。All dialogs are custom in-app dark neutral styled (bilingual), no native Android prompts.
- **v1.3**：界面中英双语，右上角中/EN 切换并记住选择。Bilingual UI (Chinese/English), toggle at top right, choice is remembered.
- **v1.2**：设置密码、修改密码时新增大号加粗红色警告「请记住密码：忘密码日记无法找回，开发者也解不开」，必须勾选「我已记住密码」才能确认；导出备份处同步显示该提醒。

## 安装说明

- 仅支持安卓（Android 8.0 及以上）。
- 这是个人开发者自己打包的 APK，没有上应用商店。安装时系统可能提示「未知开发者 / 未知来源」，这是侧载安装的正常提示，确认来源可信后允许安装即可。

## 重要警告

- **忘记密码 = 数据永久丢失**，作者也帮不了你。请把密码记牢，并定期导出加密备份。
- 清应用数据或卸载会删除本机日记数据，卸载前请先导出备份。
- 备份文件本身是加密的，但仍请妥善保管，不要随手发给别人。

## 协议

本项目采用 MITNC-1.1（MIT + No Capture License）协议，署名岚，详见 `LICENSE` 文件。

---

# Offline Diary (English)

A purely local, private diary app for Android. Author: 岚 (Lan).

- **No internet permission**: the APK deliberately does not request the `INTERNET` permission, so it cannot go online at the system level. Verify it yourself in App info → Permissions.
- **Local only**: entries live only in this phone's app storage. No server, no account, no sign-up.
- **Encrypted**: set your own password on first launch. Entries are encrypted with AES-GCM; the key is derived from your password via PBKDF2 (600,000 iterations for new encryptions from v1.6; old backups are read using the iteration count stored in their header; random salt and IV per save). Wrong password cannot decrypt. No backdoor, no recovery.
- **Features**: write (date, title, mood, body), list, search, edit, delete, lock, change password.
- **Backup**: export an encrypted backup file (to Downloads) or copy backup text; import by file or paste with the original password. Export before switching phones.
- **Install**: Android 8.0+. Personal-developer APK, not on app stores; "unknown developer" prompts are normal for sideloading.
- **Warning**: forgotten password = data permanently lost. Clearing app data or uninstalling deletes local entries; export a backup first.

Licensed under MITNC-1.1, see `LICENSE`.
