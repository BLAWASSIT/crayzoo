# Crayzoo: Kids Coloring Games

A coloring and learning playground for children aged 2 to 7, hosted by Leo the lion. The home screen is a sideways-scrolling grid of 40 activities: coloring pages, color by number, pixel art, free/neon/mirror drawing, tracing letters, numbers and shapes, connect the dots, 11 quizzes (counting, sums, letters, shapes, colors, patterns…), balloon popping, memory, piano, xylophone, drums, jigsaw, maze, and sticker scenes (aquarium, cake, dress-up). 20 tiles are open at first; each finished activity opens the next one.

- `app/src/main/java/com/crayzoo/coloring/kids/engine/` is the game logic in pure Kotlin, with unit tests: the catalog and unlocks, ad pacing, quiz generators, maze, memory, tracing and dots, pixel art.
- `art/` holds every drawing, built from shapes in code (no image assets), so the same picture is a sticker, a quiz item and a coloring page.
- `games/` has one screen per kind of activity. Sounds are synthesized at first launch; words are spoken with the phone's text-to-speech in English or French.
- Ads use the AdMob Next-Gen SDK, set up for Google Play's Families policy: child-directed, rated G, no personalized ads, no advertising ID, interstitials only between activities and at most every 3 minutes. Remove ads is a one-time Play Billing purchase (product id `remove_ads`). Purchases, the rewarded "gift" video and settings sit behind a parent gate.

CI (`.github/workflows/build.yml`) runs the unit tests and builds a debug APK and a release bundle. `smoke.yml` opens every activity on an emulator and pushes screenshots and the test APK to the `smoke-results` branch.

Release signing and real ad IDs come from these GitHub secrets: `CZ_KEYSTORE_BASE64`, `CZ_KEYSTORE_PASSWORD`, `CZ_KEY_ALIAS`, `CZ_KEY_PASSWORD`, `ADMOB_APP_ID`, `ADMOB_INTERSTITIAL_ID`, `ADMOB_REWARDED_ID`.
