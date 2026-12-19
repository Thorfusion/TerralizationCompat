# TerralizationCompat

TerralizationCompat fixes issues in the Terralization modpack that can’t be resolved through mod forks. It uses Mixins to apply targeted fixes at startup while keeping the original mod JARs intact.

On Java 21, Uncomplication can crash while loading IndustrialCraft 2 machine recipes on both lwjgl3ify clients and Crucible servers. TerralizationCompat prevents this startup crash and preserves the original recipe outputs.

Players can lower the 3D render resolution while keeping text and menus at native resolution. Pack authors can customize the window title and icon and add multiplayer servers without overwriting players’ saved entries.

## Installation

[GitHub releases](https://github.com/Thorfusion/TerralizationCompat/releases) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/terralizationmodcore) · [Maven versions](https://mavenfiles.thorfusion.com/thorfusion/com/thorfusion/terralizationcompat/TerralizationCompat/maven-metadata.xml)

1. Use Minecraft 1.7.10 with Forge 10.13.4.1614. Install [UniMixins 0.3.1](https://modrinth.com/mod/ghjoiQAl) with GTNHMixins and MixinExtras.
2. Place the runtime JAR, such as `TerralizationCompat-1.7.10-2.1.6.jar`, in `mods/`. Remove older copies of TerralizationCompat. The `-dev` and `-sources` JARs are for developers.
3. On the client, remove ITLT to avoid a second icon update after the window opens. Keep Default Keyconfig for key bindings and options.

### Dedicated servers

Install the same runtime JAR and UniMixins in the server's `mods/` directory. The server applies the Uncomplication fix independently of the client. Installing the fix only on players' computers leaves the server's recipe code unchanged.

Crucible and Forge skip window branding, saved servers, the render-scale command and Angelica video settings on dedicated servers. There is no need to copy the client config, Angelica or a client-side lwjgl3ify installation to the server.

## Compatibility switches

Both the client and dedicated server read `config/terralizationcompat-fixes.json` once at startup, before the mixins are selected. The first launch creates the file. Restart after editing. Missing keys use their defaults. A malformed file is left intact and logs a warning. Keep gameplay and recipe switches the same on both sides.

| Setting | Default | Feature |
| --- | --- | --- |
| `aquaticSpawnRange` | true | Prevent distant natural squid and water elemental spawns and enable the limits below. |
| `aquaticMaxGroups` | 5 | Maximum nearby groups shared by both species. Set to 0 to keep only the distance check. |
| `aquaticGroupSize` | 4 | Maximum successful spawns per group, from 1 to 4. |
| `strawberryDrop` | false | Override new ExtrabiomesXL strawberry and seed drops for Unchanged World 2.7. Leave off with 2.7.1. |
| `cropMetadata` | true | Protect crop and seed lookups, including previously saved items with out-of-range damage. |
| `uncomplicationMachineRecipes` | true | Preserve IC2 outputs on modern Java. Disabling this can bring back the startup crash. |
| `reliquaryDrainPreview` | true | Repair the Alkahestry drain preview. |
| `enderZooEnchanter` | true | Delay Ender IO's Enchanter setup until Ender Zoo enchantments are ready. |
| `electricalAgeClimates` | true | Supply missing Electrical Age biome profiles. |
| `forestrySlabs` | true | Preserve BiblioWoods Forestry furniture species. |
| `woolSlabs` | true | Preserve wool color when combining slabs. |
| `keepWrappedRecipes` | true | Keep the original mod recipe inside its Uncomplication wrapper and remove its hidden copy. |
| `woodenSticks` | true | Accept the stickWood tag for ordinary wooden sticks. |
| `worldPreviews` | true | Capture and display a thumbnail beside each singleplayer save. |
| `worldRenderScale` | true | Enable client render scaling, its command and optional settings integration. |
| `angelicaSlider` | true | Show the slider when Angelica and render scaling are enabled. |

These switches control TerralizationCompat. MineTweaker scripts are managed separately. Window title, icon and multiplayer entries retain their own switches in `config/terralizationcompat.json`.

## Ocean spawning

Flying high over deep water can leave every squid spawn outside the 128-block despawn radius. Minecraft keeps trying to refill the population, and Ars Magica 2 can prepare an expensive update for each mob before it despawns. The integrated or dedicated server now skips those attempts before creating the mobs. With ArchaicFix's `fixMobSpawnsAtLowRenderDist` enabled and a server view distance below 10 chunks, the check uses 96 blocks.

By default, vanilla squid and Ars Magica 2 water elementals share **five groups of up to four** within range of each player. A second player at sea level keeps nearby spawning possible. Overlapping areas count a mob toward both players' limits. A distant player has an independent allowance. Lower Forge and Crucible limits still apply.

Each group starts when its first member successfully spawns. New natural spawns store that member's UUID in their Forge data so the group survives chunk reloads. A group with one member left still occupies a slot. Mobs without a group ID count toward the population limit, and every four of them use a group slot at the default settings. Lowering the limits never removes existing mobs.

The fix applies to natural spawning wherever these two species occur. It leaves other species, spawn eggs, mob spawners and terrain generation alone. Install it on the server for multiplayer. No separate Squidless installation is needed.

## Recipes and biome climates

Install the same version on both sides. Each fix runs only when the relevant mods are present.

- BiblioWoods Forestry furniture uses the full Forestry slab species, including Mahogany and Palm. Tinkers' Construct wool slabs return wool of the same color when all 16 original color recipes are available.
- Ordinary wooden stick ingredients accept the Forge `stickWood` tag. Recipes that call for a specific wood keep that requirement. Mekanism recipes keep their custom crafting handlers.
- Uncomplication can add a hidden copy of a machine recipe alongside its wrapper. When the two share the same input array and output, the wrapper keeps the original mod recipe and Uncomplication's ingot substitutions. This applies to NuclearCraft, Electrical Age, Advanced Repulsion Systems and GraviSuite.
- Ender IO waits for Ender Zoo to register its enchantments before reading the Enchanter XML. Withering Dust and both wither potion variants then work with the original recipe costs. Enchantment IDs, user overrides and disabled enchantments stay under the mods' control.
- Reliquary's Alkahestry Tome shows redstone when the drain recipe has an invalid preview. The tome's charge still determines the actual yield.
- Electrical Age tries its own climate profiles first. [BiomeClimates](src/main/java/com/thorfusion/terralizationcompat/BiomeClimates.java) supplies a final candidate for known gaps, including Mesa and Alpine. Most space biomes use the dry Sky profile. Hot worlds and Nether biomes use Hell. These are gameplay approximations. Unrecognized names retain Electrical Age's fallback.

In packs with Et Futurum Requiem, Ender Zoo's default Decay potions can share their metadata with Leaping. Terralization's beta2.14 configs enable `useAltWitherPotionEffectMask` and set the two Decay inputs in `EnchanterRecipes_User.xml` to 8207 and 8239. Update the mod and both config files together on the client and server. Existing bottles at 8203 and 8235 will give Leaping.

## ExtrabiomesXL strawberry drops

With ExtrabiomesXL 3.16.10 and Unchanged World 2.7, a plant broken during terrain generation can drop a strawberry or seed with its growth stage stored as the item variant. A ripe plant has stage 7, but the only strawberry variant is 0. Asking for the dropped item's name can then crash the server with a `Ticking entity` error in `ItemCustomCrop.getCropType` or `ItemCustomSeed.getSeedType`.

On clients and servers, TerralizationCompat bounds crop and seed lookups to valid variants, including items already in a save. Unchanged World 2.7.1 uses Forge drops for modded plants. On 2.7, set `strawberryDrop` to `true` on both sides to correct new drops. This switch works independently of `cropMetadata`. No world edits or changes to Et Futurum's fire protection are needed.

## Singleplayer world previews

The world list shows a square preview beside each save. New and existing worlds get a 64×64 `icon.png` in their save folder after about ten seconds of play with the menus closed. If the frame is blank, the client retries up to twice at five-second intervals. The client takes the center of the rendered scene before drawing the hand and HUD. Saves you haven't played yet show a placeholder.

The first image stays in place. To change it, close the world and replace `saves/<world folder>/icon.png` with a 64×64 PNG. To capture a new view automatically, move that file out of the save folder and play the world again. Missing or unreadable icons show a placeholder. Turning off `worldPreviews` restores the original list and leaves the files in place.

## World render scale

To play at **1080p on a 4K screen**, open **Options → Video Settings → General** in Angelica, set **World Render Scale** to **50%** and click **Apply**. The slider runs from 25% to 100% in one-point steps. It works in a window and in fullscreen. Resizing the window or pressing F11 recalculates the world resolution automatically.

The scale applies to each dimension of the 3D world. The HUD, inventory, menus and mouse coordinates keep the window's full resolution.

| Client command | 3840 × 2160 display | 1920 × 1080 window |
| --- | --- | --- |
| `/renderscale 100%` | 3840 × 2160 | 1920 × 1080 |
| `/renderscale 75%` | 2880 × 1620 | 1440 × 810 |
| `/renderscale 1/2` | 1920 × 1080 | 960 × 540 |
| `/renderscale 1/4` | 960 × 540 | 480 × 270 |

Type `/renderscale` to check the setting and target size. The client command also works without Angelica and accepts fractions such as `1/3`. Both the command and slider apply immediately and save to `config/terralizationcompat.json`.

Scaling requires OpenGL 3.0 and enabled framebuffers. It uses Angelica's OpenGL backend. The game keeps native resolution when an Iris shader pack is active, Angelica uses the experimental SDL GPU backend, or PureScale is installed.

## Client configuration

The first client launch creates `config/terralizationcompat.json` from the [bundled defaults](src/main/resources/assets/terralizationcompat/defaults.json). Edit the file in the Minecraft instance and restart the game.

| Setting | Behavior |
| --- | --- |
| `renderScale` | Defaults to `"100%"`. Use a percentage or a fraction between `"1/4"` and `"1/1"`. |
| `title.enabled` | Set to false to leave the window title alone. |
| `title.useTechnicDisplayName` | Prefer the Technic pack name from `assets/packs/<pack>/cache.json`. |
| `title.text` | Fallback title. Set `useTechnicDisplayName` to false to always use this text. |
| `icon.enabled` | Off by default, so Minecraft keeps its own icon. Set to true to allow a custom or Technic icon. |
| `icon.file` | Optional image relative to the instance's `config` directory, such as `terralizationcompat/icon.png`. This has first priority. |
| `icon.useTechnicIcon` | Off by default. Enable this and icon overrides to use the Technic pack icon when a custom file is unavailable. |
| `servers.enabled` | Add missing multiplayer entries during client initialization. |
| `servers.entries` | Ordered list of names and addresses. Set to `[]` to add none. |

To restore the Minecraft icon in an existing instance, set `icon.enabled` to `false` and restart. When a replacement is enabled and available, the early client mixin supplies 16, 32 and 128 pixel RGBA icons before Forge creates the window. This works with LWJGL 2 and lwjgl3ify. macOS keeps the launcher-managed icon.

To add multiple servers, replace the value of `servers` with the following object and change the example address.

```json
{
  "enabled": true,
  "entries": [
    { "name": "Official Terralization Server", "address": "modpack.terralization.xyz" },
    { "name": "Test server", "address": "test.example.org:25566" }
  ]
}
```

Matching ignores case and treats an omitted port and port 25565 as equivalent. Existing entries retain their names, metadata and order. Removing a server from the config stops adding it on startup. Remove its saved entry separately in Multiplayer if desired. An unreadable list is left untouched. Dedicated servers skip the client settings.

## Uncomplication startup crash on lwjgl3ify and Crucible

The fix works on Minecraft 1.7.10 clients and dedicated servers. By default it loads whenever Forge detects both Uncomplication and IndustrialCraft 2 (IC2), even without lwjgl3ify. Keep their original JARs installed if your pack uses them.

With `addMachineRecipes=true`, Uncomplication 0.1.2.1.b77 expects an `ItemStack[]` when it reads IC2 machine outputs. On Java 9 and later, calling `toArray()` on the array-backed list returns an `Object[]`, so the cast fails. A late Mixin redirects that call to the typed overload. Recipes keep their metadata, output counts, order and energy behavior.

## Build from source

Run the Gradle 9.3.1 wrapper with JDK 25. RetroFuturaGradle 2.0.4 compiles the mod with a Java 8 toolchain. The first build needs internet access for dependencies.

```sh
bash ./gradlew clean fullBuild
```

On Windows, run `.\gradlew.bat clean fullBuild`. Find the reobfuscated runtime JAR in `build/libs/`. The build checks the version, Forge manifest, Mixin files, client resources and license notices. For local dependencies, pass `-PuniMixinsJar=<absolute-path>` or `-PangelicaJar=<absolute-path>`. The build uses Angelica 2.2.54 for the optional video settings integration.

Set `BUILD_VER` to append a development suffix. Leave it unset for release builds. By default, `bash ./gradlew publish` writes to `build/maven-repository/` under `com.thorfusion.terralizationcompat:TerralizationCompat`.

## Releases

1. Set `mod_version` in [gradle.properties](gradle.properties).
2. Review the project IDs and required dependencies in [release.properties](release.properties). A blank ID skips that platform. Choose `stable`, `beta` or `alpha` for `release_type` independently of GitHub's prerelease checkbox.
3. Publish a GitHub release with a tag that exactly matches `mod_version`, for example `2.1.0`. The [release workflow](.github/workflows/maven.yml) attaches all three JARs to GitHub. Enabled mod platforms receive the runtime JAR and the GitHub release notes.

The release job uses the `release` environment. Configure `CURSEFORGE_TOKEN` and `MODRINTH_TOKEN` for enabled platforms. GitHub uploads use the workflow token unless `RELEASE_GITHUB_TOKEN` is set.

For Reposilite, configure the `MAVEN_URL`, `MAVEN_USERNAME` and `MAVEN_TOKEN` secrets. Set `MAVEN_REPO` for releases and `MAVEN_DEVREPO` for development builds. Leaving either repository unset skips its upload.

The [development workflow](.github/workflows/gradle.yml) runs on branch pushes, pull requests, monthly schedules and manual requests. Pull requests build on GitHub-hosted runners without publishing. Other builds in the main repository prefer the self-hosted runner and fall back to `ubuntu-latest`. Actions keeps unpublished artifacts for one day.

## Credits and license

TerralizationCompat is maintained by Maggi373 for Terralization. See the [Thorfusion license](LICENSE.md) for the [EUPL 1.2](licenses/EUPL-1.2.txt) with the Commons Clause. Artwork and other non-software assets use [CC BY-NC-SA 4.0](licenses/CC-BY-NC-SA-4.0.txt).
