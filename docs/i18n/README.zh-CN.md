# MediTally — 医疗账单与 EOB 审核应用 (`com.northfield.meditally`)

**MediTally** 是由 **Northfield Software LTD** 开发的一款专为离线优先设计的 Android 应用，用于核对医院、诊所和牙科账单与就医结算说明 (EOB)。

## 核心功能
- **离线 EOB 算术与核对引擎：** 采用精确的整数分计算 (`账单金额 - 保险折扣 - 保险赔付 == 个人承担`)，无需联网即可瞬间发现超收费用。
- **重复 CPT/CDT 与 NCCI 捆绑检查：** 标记同一天的完全重复诊疗编码、单次就诊数量超标、NCCI 规范的互斥代码对（`80053`/`80048`、`93000`/`93005`、`D0210`/`D0274` 等）以及网络外《抗价格惊奇法》(No Surprises Act) 差额账单异常。
- **交互式 Compose 画布 EOB 流水：** 点击列并滑动标记明细行，即可实时动态查看争议节省金额。
- **离线 CPT/HCPCS/CDT 编码对照与 NCCI 检查器：** 用通俗语言搜索 30 多个常见医院、急诊、化验、影像和牙科编码。
- **原生 Android 超能力：** 共享工作表 / 打开支持的 PDF 与图像阅读器（`PdfRenderer` + 端侧 ML Kit OCR）、带 `标记为有争议` 及 `推迟 7 天` 操作的丰富通知、Jetpack Glance 桌面小组件。
- **MediTally Pro (Google Play Billing v8)：** 解锁由 Firebase AI Logic 驱动的多模态 Gemini 2.5 Flash 账单与 EOB 提取、品牌化医疗机构争议 PDF 数据包、可选的 Google 登录及租户级云端 Firestore 家庭保险箱同步。

## 架构与构建
- **软件包 ID：** `com.northfield.meditally`
- **SDK：** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17
- **技术栈：** Kotlin, Jetpack Compose Material 3, Room, DataStore, WorkManager, Glance, CameraX, ML Kit, Play Billing `8.0.0`, Firebase AI Logic (`gemini-2.5-flash`).
