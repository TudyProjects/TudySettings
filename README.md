# TudySettings

Paper yerel Dialog API ile ESC menüsüne özel TudySMP butonu ekleyen, 7 kategorili merkezi oyuncu ayarları ve menü eklentisi.

## Öne Çıkan Özellikler

- ESC menüsünde özel TudySMP ana menü butonu + `/menu` ve `/ayarlar` komutları
- 7 ayar kategorisi: Sohbet, Bildirimler, Işınlanma, Ekonomi, Oynanış, Görseller, Skor Tablosu
- 3 durumlu erişim ayarları (`Herkes` / `Arkadaşlar` / `Kapalı`): TPA ve Ödeme İzni (`/pay` koruması)
- İhale Hızlı Alış/Satış, duyuru bildirimleri, isim altı para etiketi (`%tudysettings_money_nametags%`), RTP onay penceresi
- Asenkron SQLite depolama ve tüm Tudy eklentileriyle merkezi entegrasyon

## Komutlar

| Komut | Türkçe Alias | Açıklama |
| :--- | :--- | :--- |
| `/tudysettings` | `/ayarlar, /menu` | TudySMP ana menüsünü açar |
| `/tudysettings reload` | `—` | Yapılandırmayı yeniler |

## Yetkiler (Permissions)

| Yetki | Varsayılan | Açıklama |
| :--- | :---: | :--- |
| `tudysettings.admin` | `op` | TudySettings yapılandırmasını yenileme yetkisi |

## Kurulum

### Gereksinimler
- Paper 26.4.1+ & Java 25
- Vault (opsiyonel)
- PlaceholderAPI (opsiyonel)

### Adımlar
1. En güncel `TudySettings-1.0.jar` dosyasını [Releases](https://github.com/TudyProjects/TudySettings/releases/latest) sayfasından indirin.
2. İndirdiğiniz `.jar` dosyasını sunucunuzun `plugins/` klasörüne atın.
3. Sunucuyu başlatın; `plugins/TudySettings/` altında yapılandırma ve veri dosyaları otomatik oluşturulur.
4. `config.yml` üzerinden ayarları ve isteğe bağlı `auto-update: true` otomatik güncelleme seçeneğini düzenleyin.

---
**Geliştirici:** `tudy314` · **Seri:** [TudyProjects](https://github.com/TudyProjects)
