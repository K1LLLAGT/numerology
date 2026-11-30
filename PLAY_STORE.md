# Play Store readiness — Numeris

---

## Privacy policy

Host this text at a public URL before submitting (a GitHub Pages static page or a Notion public page works). Play Console requires a live link.

---

**Privacy Policy — Numeris**

*Last updated: 2026-11-29*

Numeris ("the app") is a free, offline numerology tool. This policy explains what data the app handles and what it does not.

**What we collect**

Nothing. Numeris does not collect, transmit, store remotely, or share any personal information. The app has no internet permission and cannot communicate with any server.

**What stays on your device**

Any names, birth dates, and settings you enter are stored exclusively in your device's local storage using Android Room and DataStore. This data is never backed up to any cloud service unless you explicitly enable Android's backup system in your device settings. You can delete all stored data at any time from Settings → Data → Delete all data.

**Third-party services**

None. Numeris contains no analytics, no advertising SDKs, no crash-reporting services, and no third-party integrations of any kind.

**Children**

Numeris does not knowingly collect information from children or from anyone.

**Changes**

If this policy changes, the updated version will be posted at the same URL with a new "last updated" date.

**Contact**

Questions? Open an issue at https://github.com/K1LLLAGT/numerology.

---

## Data safety (Play Console answers)

Fill in the **Data safety** form in Play Console exactly as follows:

| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **No** |
| Is all of the user data collected by your app encrypted in transit? | N/A (no data transmitted) |
| Do you provide a way for users to request that their data is deleted? | **Yes** — Settings → Delete all data |

No data types need to be declared. Leave all data type checkboxes unchecked.

---

## Content rating (IARC questionnaire)

Answer the IARC questionnaire in Play Console as follows:

| Category | Answer |
|---|---|
| Violence | None |
| Sexual content | None |
| Language | None |
| Controlled substances | None |
| Gambling | None |
| Interactive elements | Users interact with their own locally-stored data only |

Expected rating: **Everyone (E)** / **PEGI 3** / **USK 0** across all territories.

---

## Store listing

### App name (30 chars max)
```
Numeris — Numerology Reading
```

### Short description (80 chars max)
```
Personal numerology readings, offline and private. No ads, no account.
```

### Full description (4 000 chars max)

```
Numeris gives you a complete numerology reading based on your name and birth date — entirely offline, with no ads, no account, and no data leaving your device.

WHAT'S INCLUDED

• Life Path, Expression, Soul Urge, Personality, Birthday, Attitude, Maturity, and Balance numbers
• Pinnacle and Challenge timeline with your current cycle highlighted
• Personal Year, Month, and Day — updated daily
• Compatibility reading for two people
• Name analyzer for a baby name, a business name, or any name you're curious about
• Shareable reading card — save or send as an image
• Home-screen widget showing today's universal day number
• Optional daily reminder notification (off by default)

BOTH PYTHAGOREAN AND CHALDEAN

Switch between systems at any time. Numeris applies each system accurately: Pythagorean uses A=1 through I=9 repeating; Chaldean uses the traditional letter-value table. The Y-as-vowel rule is adjustable: auto (Y counts as a vowel when neither neighbor is a vowel), always, or never.

SAVED PROFILES

Save readings for yourself, family, and friends. Each profile stores its own system and Y-rule setting.

PRIVATE BY DESIGN

Numeris has no internet permission. It cannot phone home, serve ads, or share anything. Everything you enter stays on your device. Delete it all with one tap.

PREMIUM FEEL, FREE FOREVER

No paywall, no subscription, no in-app purchases. The full app is free for everyone.

DISCLAIMER

Numeris is for personal reflection and entertainment only. Readings are not predictions, advice, or statements of fact — medical, legal, financial, or otherwise.
```

---

## Screenshot plan

Produce screenshots at the following sizes. Use the debug build on a real device or an emulator.

### Phone — 9:16 portrait (e.g. 1080 × 1920 px)

| # | Screen | What to show |
|---|---|---|
| 1 | Reading screen | Hero life path number card, expanded Life Path section with essence text |
| 2 | Pinnacle timeline | Full timeline with "YOU ARE HERE" marker visible |
| 3 | Compatibility screen | Two names entered, score and breakdown visible |
| 4 | Profiles screen | 2–3 saved profiles in the list |
| 5 | Daily view | Personal Year / Month / Day cards, today's date |
| 6 | Name analyzer | A name entered, expression result and planes visible |
| 7 | Settings screen | Theme chips, Y-rule chips, notification toggle |
| 8 | About screen | Disclaimer text |

### Tablet — 16:9 or 3:4 landscape/portrait (e.g. 1600 × 2560 px, SM-T870)

| # | Screen | What to show |
|---|---|---|
| 1 | Reading screen | Same as phone #1, wider layout |
| 2 | Profiles screen (expanded) | 2-column grid of profile cards |
| 3 | Compatibility screen | Side-by-side inputs if layout permits |

### Feature graphic — 1024 × 500 px
Dark background (#0E0E16), gold accent (#C9A86C). App name "Numeris" in Cormorant Garamond. Tagline: "Know your numbers." Geometric mandala from the app icon, centered.

---

## In-app disclaimer wording

This text appears on the About screen (Settings → About Numeris & disclaimer):

> Numeris is for entertainment and personal reflection only. The readings it produces are not predictions, guarantees, or advice of any kind — medical, legal, financial, psychological, or otherwise.
>
> Numbers and interpretations are drawn from established numerological traditions and are presented as one possible way of thinking about patterns in a name or date. They say nothing definitive about your future, your personality, or your relationships.
>
> If you are experiencing difficulties, please speak with a qualified professional.

---

## Pre-launch checklist

### Code and config
- [ ] `applicationId` = `net.k1lllagt.numerology` (permanent — cannot change after first upload)
- [ ] `versionCode` ≥ 1 (CI sets this from run number)
- [ ] `versionName` matches the git tag (e.g. `1.0.0`)
- [ ] `minSdk 26`, `targetSdk 35`
- [ ] Release build passes: `./gradlew bundleRelease assembleRelease`
- [ ] No secrets in the repo (`git log --all -- '*.jks' '*.p12'` returns nothing)
- [ ] `.gitignore` includes `*.jks`, `*.p12`, `keystore.properties`
- [ ] All unit tests pass: `./gradlew test`
- [ ] Lint clean: `./gradlew lint` (zero errors)
- [ ] R8 release APK installs and launches on S24 Ultra
- [ ] R8 release APK installs and launches on SM-T870
- [ ] Golden test passes: Gregory Allen Turner, 1989-03-23 → Life Path 8, Expression 1

### Store listing
- [ ] Privacy policy URL is live and accessible
- [ ] Data safety form completed (all No)
- [ ] IARC content rating questionnaire completed
- [ ] App name, short description, full description entered
- [ ] At least 2 phone screenshots uploaded (Play requires minimum 2)
- [ ] Feature graphic uploaded (1024 × 500)
- [ ] High-res icon uploaded (512 × 512 PNG, no alpha rounding from Play)

### Release
- [ ] Signing keystore backed up offline in ≥2 locations
- [ ] Four GitHub Secrets set: `NUMERIS_KEYSTORE_BASE64`, `NUMERIS_KEYSTORE_PASSWORD`, `NUMERIS_KEY_ALIAS`, `NUMERIS_KEY_PASSWORD`
- [ ] CI release workflow runs green on a `v*` tag
- [ ] AAB produced by CI (not APK) is used for the Play upload

---

## Uploading the first AAB to internal testing

1. **Go to** [play.google.com/console](https://play.google.com/console) → your app → **Testing → Internal testing**.

2. **Create a release**: click **Create new release**.

3. **Upload the AAB**: drag the `.aab` file from the CI release artefacts (GitHub → Releases → `app-release.aab`). Do not upload the `.apk` here — Play prefers AAB.

4. **Release name**: Play fills this from the AAB manifest. Confirm it matches your tag.

5. **What's new**: add a short internal note (e.g. "First internal build").

6. **Review and roll out**: Play will process the AAB (2–10 minutes). Once processing finishes, click **Roll out to internal testing**.

7. **Add testers**: in the **Testers** tab, add your Gmail addresses. Each tester accepts the opt-in link Play generates.

8. **Install via Play**: on your S24 Ultra and SM-T870, open the opt-in link, then install from the Play Store. Confirm the app launches correctly.

9. **Before promoting to production**: run through the pre-launch checklist above and confirm the content rating and data safety form are submitted.

> **Note on the upload key:** The first AAB you upload to Play locks in your upload key fingerprint. After that, losing the key requires a Play Console support request and is not guaranteed to be recoverable. Keep the keystore backed up.
