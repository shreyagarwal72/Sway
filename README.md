# Sway (`dev.vanshu.sway`)

**Offline-first tasks, habits, notes & calendar** built from scratch in Kotlin + Jetpack Compose with Material 3 Expressive (`m3e-ui-kit`).

## License

Sway is free software under the **GNU General Public License v3.0** (see [LICENSE](LICENSE)).

- Parts of Sway's motion code were ported from [Zenith](https://github.com/1372Slash/Zenith) (GPL-3.0). Credits and third-party licenses are in [NOTICE.md](NOTICE.md).
- **Sway Pro (future):** the files listed in [zenith-derived.txt](zenith-derived.txt) must never be part of a Pro build. Run `scripts/check-pro-boundary.sh <pro-dir>` to check.

## Features (v0.1.0)

- **Tasks** — priorities, real due dates (date picker), segmented filter bar (`All` / `Open` / `Done`), animated completion, delete with Undo
- **Habits** — boolean toggles & numeric progress sliders with streak badges
- **Notes** — quick capture, pin to top, delete
- **Calendar** — week strip and month grid with real dates, dots on days with open tasks, agenda and overdue list
- **Profile** — avatar (photo, shape, animated level border), banner, bio, XP & levels, titles, 22 tiered achievements with unlock banners, XP history, activity heatmap, top streaks, shareable profile card
- **Storage** — everything (tasks, habits, notes, settings, profile, XP) now persists on-device
- **Settings** — live **Google Sans Flex** variable font presets (`Expressive`, `Neo`, `Impact`, `Airy`), solid M3E icons toggle, expressive header toggle, bloom surfaces, and dynamic Material You colors

## Downloads

Release APKs are built automatically by GitHub Actions on every push to `main` and published to Releases on `v*` tags.

## UI

Sway uses the Spectra M3E component set, ported into `ui/m3e`:

- `SwayFloatingNavBar` — floating toolbar with liquid pill, per-tab icon effects, quick-action FAB, and a fold into back button + title on detail pages.
- `ExpressiveHeader` — expressive header with back slot, animated title and shared header transition.
- `SwayNavHost` flow (`ui/navigation`) — tab slide transitions, shared-axis forward/back, container transforms from cards into detail pages.
- `SwayPredictiveBackContainer` — predictive back with blurred underlay snapshot, release velocity and navbar fold.
- `PetalSwitch`, `PetalSlider`, `ExpressiveButtonGroup`, `PetalButton` — Spectra toggles, sliders and buttons.
- `PetalSpring` / `PetalMotion` — motion tokens backed by `MotionScheme.expressive()`, with an animation speed setting and reduce-motion support.

