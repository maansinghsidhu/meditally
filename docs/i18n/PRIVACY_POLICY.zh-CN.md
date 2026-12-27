# MediTally 隐私政策

**开发者：** Northfield Software LTD (Maani Singh)  
**地址：** 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** maanindersinghsidhu@gmail.com  
**在线政策：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#meditally

## 1. 本地优先的医疗与牙科账单隐私
MediTally 在您的 Android 设备上完全离线执行明细账单算术校验、重复 CPT/CDT 检测、NCCI 风格捆绑检查及端侧 OCR 提取。您的索赔、明细行和扫描的门户 PDF 默认保留在本地 Room 存储中。

## 2. 可选云端同步、计费与 Firebase AI Logic (Pro)
- **零强制登录：** 您无需任何账号即可审核医院账单或 EOB。
- **Google Play Billing：** 订阅和永久买断由 Google Play 计费库直接处理，MediTally 仅存储本地权益状态，绝不收集支付卡明细。
- **可选 Google Sign-In：** 如果您选择加入家庭云端保险箱同步，身份验证将使用限定于您的私有租户（`meditally-dfpmb`）的 Google Credential Manager，并将索赔记录仅同步至您的用户所有 Firestore 路径（`/users/{uid}/...`）。
- **可选 Gemini 2.5 Flash 分析：** 当您在 Pro 模式下明确点击“分析账单”时，选定的索赔文本或账单图像数据将通过 Firebase AI Logic（`gemini-2.5-flash`）传输，仅用于返回您的结构化 CPT 摘要与争议信草稿。

## 3. 零第三方广告追踪器
MediTally 不包含任何广告 SDK 或第三方行为分析工具，绝不出售或分享个人健康或账单信息。

## 4. 数据导出与删除
您可以随时将数据导出为 CSV、JSON 或 PDF，从争议保险箱中永久删除索赔，或直接在争议保险箱内（“删除云端数据”）删除您的云端保险箱账户及 Firestore 记录。您也可以通过发送邮件至 `maanindersinghsidhu@gmail.com` 请求删除云端记录。
