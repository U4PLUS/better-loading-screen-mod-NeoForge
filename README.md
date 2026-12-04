# Better Loading Screen — NeoForge

A NeoForge port of [Better Loading Screen](https://github.com/isHuaMouRen/better-loading-screen-mod)
(original Fabric mod by **HuaMouRen**).

Enjoy a more beautiful loading screen when you load into a world — a custom
animated loading screen with a progress bar and percentage, replacing the vanilla
chunk-grid screen.

## Details

| | |
|---|---|
| Mod ID | `betterloadingscreen` |
| Version | 1.4.3 (feature backport) |
| Loader | **NeoForge** |
| Minecraft | **1.21.x** (`[1.21,1.22)`, built against 1.21.1) |
| License | GPL-3.0 (inherited from the original) |

This port keeps the Minecraft 1.21.1 target and backports the visual and
functional changes from upstream **1.4.x**:

- smoothed progress used by both the bar and the percentage
- percentage shown with two decimals
- gradient background covering the lower 2/3 of the screen (instead of 200 px)
- optional Minecraft logo at the top of the screen
- optional vanilla chunk-loading animation above the `LOADING` text
- selectable animation type (`ANIMATION` pickaxe→axe→shovel, or `SPIN` spinner)
- configurable animation playback interval
- animated loading screen on the "Saving world" screen as well

Unlike upstream 1.4.x there is **no Cloth Config dependency**. Instead, the port
registers a built-in config screen with vanilla widgets, available from the
mod list's **Config** button. Options can also be edited by hand in
`config/betterloadingscreen.json`:

```json
{
  "draw_minecraft_logo": false,
  "draw_vanilla_chunks": false,
  "i18n_loading_text": false,
  "animation_frame_interval": 40,
  "animation_type": "ANIMATION"
}
```

## Building

```bash
./gradlew build
```

Output: `build/libs/betterloadingscreen-1.4.3.jar`

## Credits

- Original mod & art: [HuaMouRen](https://github.com/isHuaMouRen)
- NeoForge port: U4PLUS

Licensed under the GNU GPL v3. See [LICENSE](LICENSE).
