# MC Mod Maker

App Android (Kotlin) che genera **add-on per Minecraft Bedrock** in modo completamente offline, senza API key e senza server: scegli tipo, nome, potenza e colore, premi un pulsante e ottieni un file `.mcaddon` pronto da importare in Minecraft.

## Cosa sa generare

| Tipo | Contenuto generato |
|---|---|
| ⚔ Arma leggendaria | Item custom con danno, durabilità, incantabilità + texture pixel-art + ricetta (2 diamanti + 1 bastone) |
| 🟫 Blocco personalizzato | Blocco custom con durezza, colore mappa, texture + ricetta (4 pietre) |
| 👾 Mob personalizzato | Entità con salute, velocità, comportamento aggressivo o passivo, uovo di spawn, aspetto vanilla (zombie/maiale) |
| 🍎 Cibo magico | Cibo con nutrimento ed effetto rigenerazione + ricetta (mela + oro + zucchero) |

Ogni generazione produce:
- **Behavior pack** (manifest con UUID freschi, item/blocco/entità/ricette in JSON moderno 1.20+)
- **Resource pack** (manifest, texture PNG generate proceduralmente, `item_texture.json` / `terrain_texture.json`, traduzioni `it_IT` + `en_US`)
- File **`.mcaddon`** compresso, condivisibile o apribile direttamente con Minecraft

## Come ottenere l'APK

L'APK viene compilato automaticamente da GitHub Actions:

1. Vai alla scheda **Actions** del repository
2. Apri l'ultima esecuzione del workflow **Build APK**
3. Scarica l'artefatto **McModMaker-debug-apk** (contiene `app-debug.apk`)
4. In alternativa: crea/pusha un tag `v1.0.0` e l'APK viene pubblicato in una **Release** scaricabile

Per compilare in locale: apri il progetto in **Android Studio** e premi *Run*.

## Come importare un add-on in Minecraft

1. Genera l'add-on nell'app e premi **"Apri in Minecraft"** (o condividi il file)
2. Minecraft Bedrock si apre e importa il pacchetto automaticamente
3. Attiva il pacchetto nel mondo: *Impostazioni mondo → Pacchetti di comportamento e risorse*
4. Nel mondo trovi l'oggetto nel menu creativo, la ricetta in Indiana/o crafting table, e l'uovo di spawn tra le uova

## Note tecniche

- `minSdk 24`, `targetSdk 34`, Kotlin 1.9, AGP 8.2, zero dipendenze UI pesanti
- Formato add-on: `format_version 1.20.30` (item/blocchi/ricette), entità `1.21.0`, compatibile con Minecraft Bedrock 1.20+
- I file JSON sono costruiti con `org.json` (nessun problema di escaping)
- Le texture sono disegnate proceduralmente con `Canvas` (nessuna risorsa esterna)

## Disclaimer

Non affiliato a Mojang/Microsoft. "Minecraft" è un marchio di Mojang Synergies AB.
