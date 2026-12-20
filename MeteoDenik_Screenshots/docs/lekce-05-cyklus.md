# Lekce 05 – Tabulka životního cyklu

Zdroj: Logcat, filtr `Cyklus`, emulátor Android 16 (API 36), 3. 11. 2026.

## Tabulka

| # | Scénář | Skutečnost (Logcat) | Vysvětlení                                                                                                                                                                                                                                                                    |
|---|---|---|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| 1 | Spuštění aplikace | `Main onCreate (savedInstanceState = null) → onStart → onResume` | Nový proces, aktivita vzniká poprvé, nemá žádný uložený stav – proto `null`.                                                                                                                                                                                                  |
| 2 | Odchod tlačítkem Domů a návrat | `Main onPause → onStop` … `onRestart → onStart → onResume` | Aktivita přestane být vidět, ale **není ukončena** – zůstává v paměti. Při návratu se volá `onRestart`, ne `onCreate`.                                                                                                                                                        |
| 3 | Ukončení procesu na pozadí a návrat z přehledu aplikací | `Main onPause → onStop` … `Main onCreate (savedInstanceState = Bundle[…]) → onStart → onResume` | Systém ukončil (zabil) proces aplikace na pozadí bez volání `onDestroy`. Po návratu vznikne nová aktivita, ale dostane uložený stav (`savedInstanceState ≠ null`).                                                                                                            |
| 4 | Systémový dialog (žádost o oprávnění k poloze) | `Main onPause → onResume` | Dialog je samostatná průhledná aktivita – `MainActivity` je pod ním stále **vidět**, jen nemá fokus. Proto žádné `onStop`.                                                                                                                 |
| 5 | Klepnutí na město (otevření `DetailMestaActivity`) a návrat tlačítkem Zpět | Otevření: `Main onPause → Detail onCreate (null) → onStart → onResume → Main onStop`<br>Zpět: `Main onRestart → onStart → Detail onPause → Main onResume → Detail onStop → onDestroy (isFinishing = true)` | Stará aktivita se pozastaví, nová se celá spustí a **až potom** se stará zastaví. Zpět detail **ukončí** (`isFinishing = true`).                                                                                                                                              |
| 6 | Otočení obrazovky | `Main onPause → onStop → onDestroy (isFinishing = false) → onCreate (savedInstanceState = Bundle[…]) → onStart → onResume` | Otočení je **změna konfigurace**. Android aktivitu zničí a hned vytvoří znovu, aby načetla zdroje pro novou orientaci. `isFinishing = false` znamená, že nejde o konec, a nová instance dostane uložený stav. |

## Mechanismus rozdílů

- **Zastavení není zničení.** Domů nebo zakrytí jinou aktivitou končí `onStop`. Aktivita zůstává v paměti a vrací se přes `onRestart`. Zničí ji až Zpět (`isFinishing = true`), otočení (`isFinishing = false`, hned vznikne nová), nebo systém.
- **Otočení zničí i to, co je jen v paměti.** Co si obrazovka drží přes `remember`, se po otočení ztratí. Přežije jen to, co se uloží do `savedInstanceState` (v Compose `rememberSaveable`).
- **Viditelnost rozhoduje mezi `onPause` a `onStop`.** Průhledný dialog aktivitu jen pozastaví (`onPause → onResume`). Teprve úplné zakrytí vede k `onStop`.
- **Dvě aktivity se střídají „zipem“.** Nová aktivita se spustí až po `onPause` staré, ale `onStop` staré přijde až po `onResume` nové. Uživatel tak nikdy nevidí prázdnou obrazovku.
- **Smrt procesu nevolá `onDestroy`.** Když systém potřebuje paměť, proces prostě ukončí. Kód v `onDestroy` se tedy nemusí nikdy provést. Stav přežije jen díky `savedInstanceState`, který aktivita dostane při obnově.
