# Notice

Sway: Copyright (c) 2026 Vanshu Agarwal. Licensed under the GNU General Public License v3.0 (see `LICENSE`).

## Code taken from other projects

| Source | License | Where in Sway |
|---|---|---|
| [Zenith](https://github.com/1372Slash/Zenith) by etrisad / 1372Slash | GPL-3.0 | `ui/m3e/SwaySpring.kt` (animation duration scaling; the rest of the file is now thin wrappers over the official `MotionScheme`), `ui/m3e/SwaySharedTransition.kt` (arc bounds path, persistent header idea) |
| Essentials by sameerasw (sameerasw.com) | MIT | `ui/m3e/SwayFloatingNavBar.kt`, `ui/m3e/SwayNavIcon.kt`, `ui/m3e/SwayBottomBlur.kt` |
| Nunito, Google Sans Flex fonts | SIL OFL 1.1 | `app/src/main/res/font/`, license texts in `licenses/` |

TODO (owner): add the upstream MIT license text and copyright line for Essentials here. The MIT license requires that notice to be kept with the copied code. I did not add it because I do not have the exact upstream text.

Possibly derived, needs your review: the profile screens (`ui/profile/*`, `data/ProfileLogic.kt`) were modelled on Zenith's profile and level screens. They look independently written (different structure and XP curve), but if any part was copied, list it in `zenith-derived.txt`.

New code added in the December 2026 update (real calendar, undo, animated check, streak gauge, empty states, safe saving) was written for Sway and does not copy Zenith source. The streak gauge and grouped list ideas are inspired by Zenith's design.

## Rule for Sway Pro

`zenith-derived.txt` lists the files that contain Zenith code. They are GPL-3.0 only. A Pro build must not include them, and the core code Pro builds on must not depend on them. Both files are still GPL-3.0 code derived from Zenith. Most screens now take their animation specs from the official `MaterialTheme.motionScheme` (not Zenith code), but the navigation host, predictive back and the container/header transitions still call `PetalSpring`, `PetalMotion` and `swayContainer`/`swayHeaderShared`, so the core app still depends on them. Because they currently sit in the core app, you have two real options before any closed-source Pro exists:

1. Rewrite those files from scratch, without looking at Zenith's source, then delete them from `zenith-derived.txt`.
2. Release Pro under GPL-3.0 as well.

Mixing a closed-source Pro module with GPL code in one app is not allowed. This is not legal advice; check with a lawyer or the FSF licensing FAQ before selling a Pro build.
