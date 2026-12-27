# MediTally — 医療費・EOB監査アプリ (`com.northfield.meditally`)

**MediTally**は、**Northfield Software LTD**によって開発された、病院やクリニックの明細書とEOB（医療給付説明書）を照合するための特製オフラインファーストAndroidアプリケーションです。

## 主な機能
- **オフラインEOB算術・照合エンジン:** 正確な整数セント計算 (`請求額 - プラン割引 - 保険支払額 == 自己負担額`) により、インターネット接続なしで過剰請求を瞬時に検出します。
- **重複CPT/CDT・NCCI未分離検出:** 同日の同一処置コードの正確な重複、単一受診の数量超過、NCCI形式のバンドルペア（`80053`/`80048`、`93000`/`93005`、`D0210`/`D0274`など）、およびネットワーク外の驚きの請求防止法（No Surprises Act）差額請求の異常にフラグを立てます。
- **インタラクティブComposeキャンバスEOBウォーターフォール:** 列をタップし、スワイプして明細行にフラグを設定すると、異議申し立てによる節約額がライブでアニメーション表示されます。
- **オフラインCPT/HCPCS/CDTコード表 & NCCIペアチェッカー:** 30件以上の一般的な病院、ER、検査、画像診断、歯科コードを平易な言葉で検索できます。
- **ネイティブAndroidスーパーパワー:** 共有シート/開く対応のPDF・画像リーダー（`PdfRenderer` + オンデバイスML Kit OCR）、`異議ありとする` および `7日間スヌーズ` アクション付きリッチ通知、Jetpack Glanceホーム画面ウィジェット。
- **MediTally Pro (Google Play Billing v8):** Firebase AI LogicによるマルチモーダルGemini 2.5 Flash請求書・EOB抽出、ブランド付きプロバイダー異議申し立てPDFパケット、オプションのGoogleサインインおよびテナントスコープのクラウドFirestore家族金庫同期のロックを解除します。

## アーキテクチャとビルド
- **パッケージID:** `com.northfield.meditally`
- **SDK:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17
- **テックスタック:** Kotlin, Jetpack Compose Material 3, Room, DataStore, WorkManager, Glance, CameraX, ML Kit, Play Billing `8.0.0`, Firebase AI Logic (`gemini-2.5-flash`).
