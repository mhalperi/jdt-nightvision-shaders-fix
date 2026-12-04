# JDT Night Vision Shaders Fix

A small, **client-only** NeoForge 26.1.2 addon that makes the **Just Dire Things** helmet
*Night Vision* upgrade work while a shader pack (Iris) is active.

- Requires: Just Dire Things 1.6+, NeoForge 26.1.2, Minecraft 26.1.x.
- Install: drop the jar in the client's `mods` folder. Not needed on the server.
- Remove it any time; nothing is changed in Just Dire Things itself.

## Why night vision fails with shaders

Just Dire Things does not apply a real Night Vision potion effect. It wraps two calls inside the
vanilla lightmap code (`LightmapRenderStateExtractor.extract`) so the lightmap behaves as if you had
night vision. Shader packs do not use the vanilla lightmap for world lighting. Iris feeds them a
`nightVision` uniform that comes from `GameRenderer.getNightVisionScale(entity, tick)`, called
directly and outside the lightmap code, so it reads 0. Potions, which apply the real effect, work.

See Just Dire Things issue
[#245](https://github.com/Direwolf20-MC/JustDireThings/issues/245).

## The fix

One mixin: inject at `HEAD` of `GameRenderer.getNightVisionScale` and return `1.0` when the worn
helmet passes Just Dire Things' own `canUseAbilityAndDurability(helmet, Ability.NIGHTVISION)` check.
Iris documents this hook ("gives a chance for mods injecting at HEAD to return a modified night
vision value"), so shader packs pick the value up. Power and durability behave as before.

## Build

Needs the Just Dire Things jar at `libs/justdirethings-1.6.11.jar` (compile-time only, not committed)
and a JDK 25 (Gradle downloads one). Then `./gradlew build`; the jar is in `build/libs/`.

Tested with Just Dire Things 1.6.11, Iris 1.11.4 and Complementary Unbound r5.10 + Euphoria Patches
on NeoForge 26.1.2.130.

MIT licensed.
