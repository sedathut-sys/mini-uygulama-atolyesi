# Sefa Görev Atölyesi v0.2 — otomatik çalışma mimarisi

Durum: tasarım / bağlantı ön doğrulaması. v0.1 çevrimdışı prototip korunur. Bu belge gerçek iş yürütme yetkisi oluşturmaz.

## Ürün kararı
- Sefa hem proje planını hem sonraki işi belirler, kodu geliştirir, test eder, kayıt altına alır.
- Android uygulaması plan editörü değil kumanda panelidir: Proje seç, ▶ Başlat, ⏸ Duraklat, ■ Durdur; görev, ilerleme, son test ve kayıt görüntüle.
- Yol haritası APK içine sabit yazılmaz. Sefa onu ilgili özel proje deposunda sürümlü ve erişim kontrollü olarak saklar. Telefon, yalnız gerekli durum özetini okur. APK güncellemesi gerektirmeden plan değişebilir.
- Uygulamanın kaynak kodu bu küçük uygulama deposunda; gerçek proje kodu ve çalışma verileri başka depoda. Bu açık kaynak depoya özel yol haritası, kullanıcı verisi, erişim belirteci veya gizli bilgi konulmaz.

## Bağlantı
1. Bir ayrı özel kontrol deposunda tek kontrol çekme isteği (PR) ve sürümlü plan/durum dosyaları; üretim depolarına otomatik merge/yayın yok.
2. Resmî GitHub App: yalnız kontrol deposuna, Pull requests read/write ve gerekli en az okuma yetkisi. Telefon tarayıcısında yetkilendirme, PKCE ve kısa ömürlü belirteçler. Parola, kullanıcı PAT'si, gömülü secret veya ChatGPT oturum çerezi yok. Token Android Keystore korumasıyla tutulur; log/yedeklere girmez. Kayıt/kurulum ve callback gerçek cihazda doğrulanmadan etkinleştirilmez.
3. Başlat/duraklat/durdur düğmeleri sabit biçimli, kimliği doğrulanmış PR yorumları gönderir. Yalnız kontrol PR numarası, gerçek sahibi ve geçerli oturum kimliği ile eşleşen komutlar işlenir. Açık depo, yabancı yorum, metin içindeki talimatlar ve bot yorumları yetki değildir. Aynı UUID ikinci kez işlenmez.
4. GitHub PR yorum olaylarını destekleyen Dot otomasyonu bulundu (24 Aralık 2026 şema kontrolü). Uçtan uca tetikleme henüz denenmedi. Başlatma sonrası her çalışmanın test kapısında bir sonraki uygun görev seçilir; uzun süreli çalışma için yalnız desteklenen aralıkta, sonlu görev oturumu. On dakikalık kesin kesintisiz çalışma/limitsizlik garantisi yok; otomatik ChatGPT tuş basma ya da limit aşma yok.
5. GitHub durum kaydı: plan_revision, run_id, status (IDLE/RUNNING/PAUSED/STOPPED/BLOCKED/DONE), active_task, passed_count, total_count, last_test, commit_sha, updated_at. Telefon eski durumun zamanını belirtir; ağ hatasında çalışıyor/durdu varsaymaz. Son durdurma komutu her yeni görevden önce okunur. Çalışan tek adım güvenli kontrol noktasında durur; tekrar tıklama ikinci iş açmaz.
6. Proje başına açık çalışma kapsamı, süre sınırı, ayrı aday dal, test komutları, yasak alanlar. Başarısız testte sonraki geliştirmeye geçilmez; geri alma veya düzeltme yalnız izinli dalda. Ana dal, sürüm yayını, satın alma ve üretim ayarları ayrı izin gerektirir. Test/commit kanıtı gerçek GitHub kaydıyla doğrulanır.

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
