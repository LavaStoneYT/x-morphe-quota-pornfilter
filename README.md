# X/Twitter Morphe extension — Daily post quota + Porn-trigger filter

Extends the Piko NewX Morphe patch bundle (base `crimera/piko-newx` v3.75.0, Piko commit
`86fb221`, X **12.41.0-prod.01**) with two opt-in patches. Logic lives in the extension;
patches are thin hooks over the existing single-pass timeline filter
(`NewXTimelineFilter.filterTimelineItems`).

## Patches
- **NewX: Daily post quota** — Home (For You + Following share one counter) and Search (own
  counter). Counts each unique post once when displayed; persists count + local date and resets
  by date compare on every read (no timers). At quota, truncates rendering/pagination and shows an
  end card *after* the last in-quota post. Home: animated checkmark + "You've reached the end"
  (once/day) then native Who-to-follow; Search: text only. Settings: `newx.quota.home`,
  `newx.quota.search` (0 = off).
- **NewX: Porn-trigger filter** — offline local list first (P(yes)=1.0 on hit, skips models),
  then `gemini-decision-1` (Google AI Studio) for text/images with fallback to
  `@cf/cloudflare/clef` (Workers AI) on error/timeout/429/5xx; GIFs/videos use
  `@cf/cloudflare/clef-omni`. Hide when P(yes) >= threshold (default 0.10). Video sections:
  <=60s one clip; >60-<=120s two sections; exactly 120s also the start-of-video question; >120s
  unchanged. Raw P(yes) cached per post/media/section/question (threshold changes need no rescans).
  Fail closed until scanned; "View anyway" reveals. Settings: enable, threshold, Gemini key,
  Cloudflare token + account ID. **Posts are sent to Google/Cloudflare for scanning.**

## Models (verified live)
- `POST https://generativelanguage.googleapis.com/v1beta/decisions`, `x-goog-api-key`,
  `questions:{porn:{type:"noul",...}}` -> `answers.porn.noul` = P(yes).
- `POST https://api.cloudflare.com/client/v4/accounts/{acct}/ai/run/@cf/cloudflare/clef[-omni]`,
  `Bearer` -> `result.answers.porn.noul`. clef-omni videos: max 2, <=16MiB & <=60s each.

## Local list
`tools/gen_list.py` (+ gen_list2/3/4) builds `list.tsv` and the embedded `LocalListData.java`
(**2605 entries**, 14 languages: en, es, pt, fr, de, it, ru, tr, id, ar, hi, ja, zh, ko).
Explicit (E) hides on a single word-boundary match; suggestive (S) needs >=2 distinct matches.
Normalization: case, diacritics, repeated letters, leetspeak, Unicode confusables, emoji shorthand,
separator tricks; benign allowlist (Essex, cockpit, breast cancer screening, ...).
**Sources/licenses:** author knowledge + permissively licensed public sex/profanity lexicons
(LDNOOBW-style word lists, MIT/CC0). Text only; no explicit media was fetched or viewed.

## Build (GitHub Actions)
`.github/workflows/build.yml` clones Piko at the pinned commit, applies `overlay/` + the dispatch
edit (`tools/apply_dispatch.py`), runs `./gradlew buildAndroid` + the new unit tests, then patches
`clean.apkm` with the produced `.mpp`. Requires repo secret `GH_PACKAGES_TOKEN` (a PAT with
`read:packages` + `repo`) for GitHub Packages (Morphe/crimera) and the private clean-APK asset.
Artifacts: `out/patches-3.75.0-qpf.1.mpp`, `patched.apk`, test reports.

## Install / test
`adb install -g patched.apk` (E2B `android-16` sandbox). Configure quotas/keys in Piko settings.

## Security
No keys are hardcoded, logged, committed, or baked into the APK/.mpp; they come from app settings.

<!-- build trigger -->
