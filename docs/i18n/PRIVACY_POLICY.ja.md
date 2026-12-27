# MediTally プライバシーポリシー

**開発者:** Northfield Software LTD (Maani Singh)  
**住所:** 89 Queens Head Road, Birmingham, UK  
**連絡先メールアドレス:** maanindersinghsidhu@gmail.com  
**オンラインポリシー:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#meditally

## 1. ローカルファーストの医療・歯科請求プライバシー
MediTallyは、明細請求書の算術検証、重複CPT/CDT検出、NCCIスタイルの未分離チェック、およびオンデバイスOCR抽出を、Androidデバイス上で完全にオフラインで実行します。請求データ、明細行、スキャンされたポータルPDFは、デフォルトでローカルのRoomストレージに保持されます。

## 2. オプションのクラウド同期、請求 & Firebase AI Logic (Pro)
- **強制ログインなし:** 病院の請求書やEOBを監査するためにアカウントは一切必要ありません。
- **Google Play Billing:** サブスクリプションおよびライフタイム購入はGoogle Play Billingライブラリによって直接処理され、MediTallyは支払いカードの詳細を収集することなくローカルの権利状態のみを保存します。
- **オプションのGoogleサインイン:** ファミリークラウドVault同期にオプトインした場合、認証はプライベートテナント（`meditally-dfpmb`）にスコープされたGoogle Credential Managerを使用し、ユーザー所有のFirestoreパス（`/users/{uid}/...`）に請求記録のみを同期します。
- **オプションのGemini 2.5 Flash分析:** Proモードで「請求書を分析」を明示的にタップすると、選択された請求テキストまたは請求書の画像データがFirebase AI Logic（`gemini-2.5-flash`）経由で送信され、構造化されたCPTサマリーと異議申し立て書のドラフトが返されます。

## 3. サードパーティ製広告トラッカーゼロ
MediTallyには、広告SDKやサードパーティの行動分析ツールは一切含まれておらず、個人の健康や請求に関する情報を販売または共有することはありません。

## 4. データのエクスポートと削除
いつでもデータをCSV、JSON、PDFとしてエクスポートしたり、異議金庫から請求を永久に削除したり、「クラウドデータを削除」（異議金庫内）からクラウド金庫アカウントとFirestoreレコードを削除できます。また、`maanindersinghsidhu@gmail.com` にメールを送信してクラウドレコードの削除をリクエストすることもできます。
