# Sefa Görev Atölyesi 0.2 — bağlantı adayı
Evrensel proje kumandası; plan ve iş yürütme bulutta. Android'de onaylı proje seçimi, 1–600 dakika, 1–200 başarı hedefi, Başlat/Duraklat/Devam/Durdur. Telefon gerçek GitHub API'sini kullanır; işin kendisini yapmaz. Sinyal yazılması işin bittiği anlamına gelmez. Yeni iş yürütme yalnız özel ve hazır denetleyici kaydı ile mümkündür.

## Önkoşullar
- Gerçek özel kontrol deposu, açık kontrol PR, sürümlü proje listesi ve `sefa-control/state.json`. Denetleyici Sefa tarafında ayrıca kurulmalıdır; bu aday APK onu dağıtmaz.
- Kişisel, kısıtlı GitHub App kurulumu (yalnız ilgili kontrol deposu, Pull requests yazma, Contents okuma, Metadata okuma). Resmî device authorization açık, süreli kullanıcı token'ı zorunlu. Client ID gizli değildir. Parola, PAT, client secret uygulamaya girilmez. Telefon GitHub'ın resmî sayfasındaki tek kullanımlık kodla yetki verir. Doğrudan ChatGPT API, UI tıklama otomasyonu veya sınırlama aşma yok.
- Test modu doğrulanmış özel kontrol PR’ına veya önceden belirlenmiş genel test PR #1’e zararsız `SEFA_TEST_V1|UUID` gönderir. Gerçek komut olmadığı için üretim başlamaz. Sunucu test yanıtı ayrıca doğrulanmalıdır.
- Özel kontrol kanalının erişim doğrulaması yapılır; aktif proje kapsamı değiştirilemez. Durum doğrulanmadığında Play kapalıdır.
- Bildirimler Android izinli 15 dk asgari periyodik eşitlemeyle gelir; kesin veya gerçek zamanlı push değildir. Telefon kapandığında bulut işinin sürmesi, denetleyicinin desteklenen çalışma imkânına bağlıdır.

## Kurallı komutlar
`SEFA_CONTROL_V1|ACTION|PROJECT_ID|REVISION|RUN_UUID|MINUTES|TASKS|COMMAND_UUID`
START/RESUME için 1–600 dk/1–200; PAUSE/STOP için 0/0. Denetleyici her komutun gerçek sahibini, güvenli kapsamı ve UUID tekilliğini bağımsız kontrol etmelidir. Her işlem öncesi uzak durumu tekrar okur. HTTP sonucu belirsizse komut otomatik yinelenmez.
