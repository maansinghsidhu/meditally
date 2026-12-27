# MediTally Gizlilik Politikası

**Geliştirici:** Northfield Software LTD (Maani Singh)  
**Adres:** 89 Queens Head Road, Birmingham, UK  
**Destek E-postası:** maanindersinghsidhu@gmail.com  
**Çevrimiçi Politika:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#meditally

## 1. Yerel Öncelikli Tıbbi ve Dişçilik Faturalandırma Gizliliği
MediTally, ayrıntılı fatura aritmetik doğrulamasını, yinelenen CPT/CDT tespiti, NCCI tarzı ayrıştırma kontrollerini ve cihaz içi OCR çıkarımını Android cihazınızda tamamen çevrimdışı olarak gerçekleştirir. Talepleriniz, kalemleriniz ve taranan portal PDF\'leriniz varsayılan olarak yerel Room depolama alanında kalır.

## 2. İsteğe Bağlı Bulut Senkronizasyonu, Faturalandırma ve Firebase AI Logic (Pro)
- **Zorunlu Oturum Açma Yok:** Hastane faturalarını veya EOB\'leri denetlemek için asla bir hesaba ihtiyacınız yoktur.
- **Google Play Billing:** Abonelikler ve ömür boyu satın alımlar doğrudan Google Play Faturalandırma Kitaplığı tarafından işlenir; MediTally, ödeme kartı ayrıntılarını toplamadan yalnızca yerel yetkilendirme durumunu depolar.
- **İsteğe Bağlı Google ile Oturum Açma:** Aile Bulut Kasası Senkronizasyonunu etkinleştirmeyi seçerseniz, kimlik doğrulama özel kiracınıza (`meditally-dfpmb`) bağlı Google Credential Manager\'ı kullanır ve yalnızca talep kayıtlarınızı kullanıcıya ait Firestore yolunuza (`/users/{uid}/...`) senkronize eder.
- **İsteğe Bağlı Gemini 2.5 Flash Analizi:** Pro modunda Faturayı Analiz Et\'e açıkça dokunduğunuzda, seçilen talep metni veya fatura resmi verileri, yalnızca bu açıklamayı ve taslağı döndürmek amacıyla Firebase AI Logic (`gemini-2.5-flash`) aracılığıyla iletilir.

## 3. Üçüncü Taraf Reklam İzleyicisi Yok
MediTally hiçbir reklam SDK\'sı, üçüncü taraf davranışsal analitiği içermez ve kişisel sağlık veya faturalandırma bilgilerini asla satmaz veya paylaşmaz.

## 4. Veri Dışa Aktarma ve Silme
Verilerinizi istediğiniz zaman CSV, JSON veya PDF olarak dışa aktarabilir, talepleri İtiraz Kasası\'ndan kalıcı olarak silebilir veya Cloud Vault hesabınızı ve Firestore kayıtlarınızı doğrudan İtiraz Kasası içinden ("Bulut Verilerini Sil") silebilirsiniz. Ayrıca `maanindersinghsidhu@gmail.com` adresine e-posta göndererek bulut kayıtlarının silinmesini talep edebilirsiniz.
