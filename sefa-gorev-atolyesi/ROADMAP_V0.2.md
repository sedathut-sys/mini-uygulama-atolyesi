# Sefa Görev Atölyesi v0.2 — otomatik çalışma mimarisi

Durum: tasarım / bağlantı ön doğrulaması. v0.1 çevrimdışı prototip korunur. Bu belge gerçek iş yürütme yetkisi oluşturmaz.

## Ürün kararı
- Sefa hem proje planını hem sonraki işi belirler, kodu geliştirir, test eder, kayıt altına alır.
- Android uygulaması plan editörü değil kumanda panelidir: Proje seç, ▶ Başlat, ⏸ Duraklat, ■ Durdur; görev, ilerleme, son test ve kayıt görüntüle.
- Yol haritası APK içine sabit yazılmaz. Sefa onu ilgili özel proje deposunda sürümlü ve erişim kontrollü olarak saklar. Telefon, yalnız gerekli durum özetini okur. APK güncellemesi gerektirmeden plan değişebilir.
- Uygulamanın kaynak kodu bu küçük uygulama deposunda; gerçek proje kodu ve çalışma verileri başka depoda. Bu açık kaynak depoya özel yol haritası, kullanıcı verisi, erişim belirteci veya gizli bilgi konulmaz.

## Evrensel proje motoru (yönetmen kararı 24.12.2026)
- Proje tipi yalnız bir profil: yazılım/oyun, video/kurgu, araştırma, tasarım veya özel tür. Uygulama işin içeriğini üretmez; aynı kumanda paneli ve durum makinesi her tür için geçerlidir.
- Sefa başlangıçta hedefi, mevcut durumu, başarı ölçütlerini, aşamaları, bağımlılıkları, doğrulama adımlarını, zaman/bütçe limitlerini ve değişmez kuralları hazırlar. Sedat ve Sefa yol haritasını birlikte kesinleştirir. Onaylı plan sürümü sabitlenir; Başlat yalnız o sürümü çalıştırır.
- Geliştirme sırasında Sefa ayrıntılı görevleri yaratır, sırayı bağımlılıklara göre seçer, teknik engelleri çözer ve geri dönüşlü kararları kayıt altına alır. Her önemli kararın gerekçesi, etkisi, test/kanıt ve önceki güvenli noktası tutulur. İyileştirmek için alt adım ekleme/sıralama, kapsam ve başarı koşulları değişmiyorsa mümkündür.
- Ana hedef, sabit kalite koşulları, onaylı referans, bütçe, yayın/silme, kaynak erişimleri ve kapsam dışı geri dönüşü zor kararlar değiştirilemez. Zorunlu yönetmen onayı gereken işte durum BEKLIYOR; onay olmadan işleme geçilmez. Devam için yeni plan sürümü hazırlanır; önceki sürüm korunur.
- Kanıt her alan için uyarlanır: oyun/yazılım için gerçek test yürütme + commit; video için özgün dosya kimliği/hash, teknik ayarlar, kare/hareket denetimi, kabul/ret, kullanılabilir zaman aralığı ve kredi kayıtları; araştırma için doğrulanabilir kaynaklar ve rapor; tasarım için dosya sürümü ve kalite kontrol. Gizli ayrıntı veya doğrulanamayan sonuç başarılı sayılmaz.
- Tek seferde bir aktif iş, yalnız uygun önkoşul sonrası geçiş. Başarısızlıkta hatayı kaydet ve düzeltme yetkisi varsa sınırlı düzeltme; aksi halde dur. Var olan kullanıcı dosyaları ve onaylı sürümler üzerine yazılmaz.
- Kullanıcı panelden proje seçer, onaylanan planı görüntüler, Başlat/Duraklat/Durdur ile yönetir; ayrı ayrı komut yazmaz. Onay bekleyen karar, güncel aşama, doğrulanmış tamamlanma oranı ve son kanıt ekranda görünür. Bir proje çalışırken başka proje başlamaz; proje verileri ve yetkileri karışmaz.

## Hafif tetikleyici ve ekran kilidi (24.12.2026)
- APK geliştirme işi yürütmez, Sefa'nın çalışma emrini tekrar üretmez. Tek amacı kullanıcı adına onaylı plana bağlı bir BAŞLAT/DEVAM/DURAKLAT/DURDUR sinyali iletmektir.
- İlk BAŞLAT sonrası sıradaki uygun görevi Sefa bulur. Sunucu tarafındaki desteklenen olay/planlayıcı, görev tamamlanınca veya güvenli kontrol noktasında sırayı sürdürür. Telefon 10 dakikada bir ekran açıp mesaj basmaz. Çalışmayı sürdürmek için Android'de sürekli servis veya ekran kilidi istisnası gerekmemelidir.
- Bir kez sinyalin GitHub tarafından alındığı doğrulanmışsa telefon kapanabilir, kilitlenebilir veya başka uygulama kullanılabilir. Telefon tekrar açıldığında son doğrulanmış bulut durumunu okur. Ağ kesintisinde sinyalin ulaşması garanti edilmez; kimlikli komut kaydı kontrol edilmeden yeniden gönderilmez.
- Gerçek bağlantı ve izinler, güvenli arka plan çalışması ve süre sınırları uçtan uca test edilmedikçe hazır sayılmaz. Telefonun kapalı olması, sunucu/hesap sınırlarını kaldırmaz.

## Oturum sınırları ve kumanda (24.12.2026)
- Başlat ekranı: süre (ör. 1/3/5/10 saat veya özel seçim), başarılı görev sayısı (ör. 1/10/25/89 veya özel seçim), ikisi birlikte veya yol haritası bitene kadar. Her oturum güvenli ve açık bir üst süre sınırına sahiptir.
- Girilen değerler hedef/üst sınırdır, kapasite garantisi değildir. Altyapı/kota sınırı, onay, hata veya planın sonu önce gelirse durulur. İki sınır seçilmişse ilk dolanda yeni görev başlatılmaz. Saat sınırı bulutun oturum BAŞLAT kabulüyle başlar; duraklatma, yeniden başlatma ve zaman bilgisi kaydedilir. Duraklatırken geçirilen süre de oturumun toplam duvar saati sınırına dahildir.
- Görev sayısı gerçekten kabul edilen benzersiz görevlerden hesaplanır. Test tekrarı, başarısız deneme ve rapor kopyası tamamlanan görev sayısını yükseltmez. Sırf hedef sayıyı doldurmak için parçalama/tekrar yapılmaz.
- Durdur her yeni adımdan önce denetlenir; devam eden geri dönüşlü işlem güvenli noktada durdurulur. Bitirilen adımlar ve kanıtlar korunur. Ücret/kredi limitleri her adımda ayrıca kontrol edilir.

## Tamamlanma bildirimi (24.12.2026)
- Sefa her biten görevde doğrulanmış sonucu, görev ID'sini, test/kanıt bağlantısını, ilerlemeyi ve bir sonraki durumu özel kontrol kaydına yazar. Başlatma isteğinin alınması ile tamamlanması farklı olaylardır.
- Android paneli açılışta ve ön planda uzak durumu yeniler. Kullanıcı bildirim izni verirse desteklenen Android arka plan eşitlemesiyle, ekran kilitliyken de yeni doğrulanmış DONE/BLOCKED/PAUSED durumlarını bildirim olarak gösterebilir. Arka plan eşitlemesinin anlık veya kesin aralıklı olması garanti değildir.
- Her görev sonucunda benzersiz olay ID ve son görülen olay numarası; yeniden başlatmada aynı bildirimin yinelenmesini engelle. Başarı bildirimi yalnız gerçek kanıt sonrasında gösterilir; bağlantı yokken başarı tahmin edilmez.
- Gerçek zamanlı uzak push bildirimi ayrı altyapı ve fiziksel cihaz testi gerektirir. İlk sürümde bulut durum kaydı + desteklenen cihaz eşitlemesi; istenirse sonradan yetkilendirilmiş push. Dot sohbetine gelen sonuç mesajı APK bildiriminin alındığını kanıtlamaz.

## Bağlantı
1. Bir ayrı özel kontrol deposunda tek kontrol çekme isteği (PR) ve sürümlü plan/durum dosyaları; üretim depolarına otomatik merge/yayın yok.
2. Resmî GitHub App: yalnız kontrol deposuna, Pull requests read/write ve gerekli en az okuma yetkisi. Telefon tarayıcısında yetkilendirme, PKCE ve kısa ömürlü belirteçler. Parola, kullanıcı PAT'si, gömülü secret veya ChatGPT oturum çerezi yok. Token Android Keystore korumasıyla tutulur; log/yedeklere girmez. Kayıt/kurulum ve callback gerçek cihazda doğrulanmadan etkinleştirilmez.
3. Başlat/duraklat/durdur düğmeleri sabit biçimli, kimliği doğrulanmış PR yorumları gönderir. Yalnız kontrol PR numarası, gerçek sahibi ve geçerli oturum kimliği ile eşleşen komutlar işlenir. Açık depo, yabancı yorum, metin içindeki talimatlar ve bot yorumları yetki değildir. Aynı UUID ikinci kez işlenmez.
4. GitHub PR yorum olaylarını destekleyen Dot otomasyonu bulundu (24 Aralık 2026 şema kontrolü). GitHub → Sefa test olayı 24 Aralık 2026'da PR #1 üzerindeki tek deneme yorumuyla gerçekten ulaştı; yazar ve yorum doğrulandı, test aboneliği kapatıldı. Telefon→GitHub ve Sefa→telefon bildirimi henüz denenmedi. Başlatma sonrası her çalışmanın test kapısında bir sonraki uygun görev seçilir; uzun süreli çalışma için yalnız desteklenen aralıkta, sonlu görev oturumu. On dakikalık kesin kesintisiz çalışma/limitsizlik garantisi yok; otomatik ChatGPT tuş basma ya da limit aşma yok.
5. GitHub durum kaydı: plan_revision, run_id, status (IDLE/RUNNING/PAUSED/STOPPED/BLOCKED/DONE), active_task, passed_count, total_count, last_test, commit_sha, updated_at. Telefon eski durumun zamanını belirtir; ağ hatasında çalışıyor/durdu varsaymaz. Son durdurma komutu her yeni görevden önce okunur. Çalışan tek adım güvenli kontrol noktasında durur; tekrar tıklama ikinci iş açmaz.
6. Proje başına açık çalışma kapsamı, süre sınırı, alanına uygun aday sürüm veya dal, doğrulama ölçütleri, yasak alanlar. Başarısız testte sonraki geliştirmeye geçilmez; geri alma veya düzeltme yalnız izinli dalda. Ana dal, sürüm yayını, satın alma ve üretim ayarları ayrı izin gerektirir. Kanıt ilgili doğrulanabilir kaynakla kontrol edilir.

## v0.2 geliştirme sırası (Sefa üretir)
| ID | İş | Kabul kapısı |
|---|---|---|
| AT-01 | Özel kontrol kanalını ve resmî GitHub App yetkisini hazırla | Yalnız hedef depo erişimi; ilgisiz depolara erişim yok |
| AT-02 | Sabit komut protokolü ve tek PR olayını doğrula | Test amaçlı başlatma/durdurma olayı ulaşır; sahte/yinelenen komut reddedilir |
| AT-03 | Plan/durum/kanıt yönetimi ve tek iş kilidi | PASS/FAIL/STOP, çökme, yeniden başlatma ve eşzamanlı istek testleri |
| AT-04 | Android kumanda ekranı ve güvenli oturum yönetimi | Telefonda yetkilendir, tek dokunuş komutu ve doğrulanmış durum |
| AT-05 | Gerçek uçtan uca deneme, üç küçük zararsız görev | Bir başlatma ile sıra ilerler, test/commit kanıtı, durdurma ve tekrar başlatma |
| AT-06 | Aday APK, imza, sürüm ve cihaz testi | Emülatör ve fiziksel cihaz, güvenli güncelleme ve geri dönüş |

## Gerçek proje oturumu
Kullanıcı hedef projeyi ve genel amacı belirler. Sefa mevcut güvenli sürümü inceleyerek görevleri ve testleri kendi çıkarır, özel depoda onaylı kapsamla saklar. Örnek Galaksi Savaşları: Son Filo için bu belge hiçbir kod değişikliği başlatmaz. Uygulamadan Başlat bir oturum emri olur; her görev için ayrı mesaj gönderilmez.

Kaynaklar: https://docs.github.com/en/apps/creating-github-apps/registering-a-github-app/registering-a-github-app ; https://docs.github.com/en/rest/issues/comments ; https://docs.github.com/en/apps/creating-github-apps/best-practices-for-creating-a-github-app
