# 隐私政策 — CruxLedger

**生效日期：** 2026年12月27日  
**开发者：** Northfield Software LTD (Maani Singh)  
**联系邮箱：** maanindersinghsidhu@gmail.com  
**注册地址：** 89 Queens Head Road, Birmingham, UK  
**标准网址：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crux-ledger

## 1. 离线优先的本地存储
CruxLedger 使用 Android Room 和 DataStore 将您的攀岩打卡、挂板方案、设置及线路图解照片批注本地存储在您的设备上。无需注册账号，且不包含任何第三方广告 SDK 或行为追踪器。

## 2. 免权限照片选择器
为线路图解画布选择的岩壁照片使用 Android 系统照片选择器 (`PickVisualMedia`)，无需请求广泛的设备存储权限。除非您主动触发 Pro AI 点位与序列分析，否则照片不会离开本地。

## 3. 可选的 Pro 云端同步与 AI 教练
- **Google 登录与 Cloud Firestore 同步（可选）：** 如果您选择通过 Google Credential Manager 登录，您的攀岩打卡与图解标记元数据将存储在 Cloud Firestore (`fleet-03-maani` / `crux-ledger`) 中您专属的租户隔离用户记录 (`/users/{uid}/...`) 下。您可以随时退出登录。
- **AI 点位与核心序列教练（Pro）：** 当您点击**分析攀爬序列**时，当前的活跃照片与点位坐标将被发送至 Firebase AI Logic (`gemini-2.5-flash`)，仅用于返回点位类型解析与序列教练建议。

## 4. 订阅与支付
应用内订阅与永久买断均通过 Google Play 计费 (`com.android.billingclient:billing-ktx:8.0.0`) 独家处理。Northfield Software LTD 不会收集或存储支付卡明细。