# Anchor Optimizer

Minecraft **1.21.8** (Java, Fabric) için client-side mod. Baktığın respawn anchor'u glowstone ile şarj eder ve en düşük gecikmeyle patlatır.

## Kurulum
1. Java 21 + [Fabric Loader](https://fabricmc.net/use/) (1.21.8) + [Fabric API](https://modrinth.com/mod/fabric-api) kur.
2. [Releases](../../releases) sayfasından `anchor-optimizer-*.jar` dosyasını `mods/` klasörüne at.

## Kullanım
- Hotbar'a **glowstone** ve en az bir glowstone olmayan slot (boş el de olur) bırak.
- **R** tuşu ile aç/kapat (Controls menüsünden değiştirilebilir).
- Anchor'a bak: mod şarj eder ve patlatır. Anchor yalnızca Overworld/End'de patlar.

## Ayarlar
`config/anchoroptimizer.properties`:

| Anahtar | Varsayılan | Açıklama |
|---|---|---|
| `delayTicks` | `0` | Şarj ile patlatma arası bekleme (0 = aynı tick) |
| `cooldownTicks` | `2` | Bir işlem sonrası bekleme |

## Derleme
```
gradle build
```
(Gradle 8.14+, JDK 21.) Jar: `build/libs/`. GitHub'a pushlayınca Actions otomatik derler; `v1.0.0` gibi bir tag pushlarsan jar Release'e eklenir.

## Uyarı
Bu bir oyun içi otomasyon modudur. Birçok sunucu bunu hile sayar; yalnızca izin verilen sunucularda / tek oyunculu dünyada kullan.
