# プライバシーポリシー — CruxLedger

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (Maani Singh)  
**連絡先:** maanindersinghsidhu@gmail.com  
**住所:** 89 Queens Head Road, Birmingham, UK  
**標準URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crux-ledger

## 1. オフラインファーストのローカルストレージ
CruxLedgerは、Android RoomおよびDataStoreを使用して、完登記録、ハングボードプロトコル、設定、およびムーブ写真のアノテーションをデバイス上にローカル保存します。アカウントは不要であり、サードパーティの広告SDKや行動トラッカーは含まれていません。

## 2. 権限不要のフォトピッカー
ムーブ写真キャンバスに選択された壁の写真は、広範なデバイスストレージ権限を要求することなく、Androidのシステムフォトピッカー (`PickVisualMedia`) を使用します。ProのAIホールド＆ムーブ分析を明示的に実行しない限り、写真が外部に送信されることはありません。

## 3. オプションのProクラウド同期 &amp; AIコーチ
- **Googleサインイン &amp; Cloud Firestore同期 (任意):** Google Credential Managerを使用してサインインすることを選択した場合、完登データとムーブマーアップのメタデータは、Cloud Firestore (`fleet-03-maani` / `crux-ledger`) 内のテナント分離されたユーザーレコード (`/users/{uid}/...`) の下に保存されます。いつでもサインアウトできます。
- **AIホールド &amp; 核心ムーブコーチ (Pro):** **ムーブを分析**をタップすると、ホールドタイプの内訳とムーブコーチングを返すためだけに、アクティブな写真とホールドの座標がFirebase AI Logic (`gemini-2.5-flash`) に送信されます。

## 4. サブスクリプションと決済
アプリ内サブスクリプションおよび買い切りプランは、Google Play Billing (`com.android.billingclient:billing-ktx:8.0.0`) を通じて独占的に処理されます。Northfield Software LTDは、決済カードの詳細を収集または保存しません。