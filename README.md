# Jurassic Park: The Ride – The Online Adventure (1996)

An archive of **Jurassic Park: The Ride – The Online Adventure**, a promotional website built in 1996 by **ZMI (ZM Interactive)** for the Jurassic Park ride at Universal Studios Hollywood.

The site was one of the early Java-powered web games. This copy comes from a fan-made offline "CD" edition (circa 1999) that bundled the original site with a few extras.

**▶ [Visit the site in your browser](https://degraciamathieu.github.io/jurassic-park-ride-online-1996/)** · [jump straight to the game](https://degraciamathieu.github.io/jurassic-park-ride-online-1996/jpmaze/play.html)

> This repository is an unofficial preservation archive. It is not affiliated with or endorsed by Universal Studios, Amblin Entertainment or ZMI. All trademarks, images and sounds belong to their respective owners.

## Contents

| Path | Description |
|---|---|
| `index.html` | Entry page, with links to the game, the intranet and the ride facts |
| `opening.html` | The pre-show screen shown before the game starts |
| `jpmaze/` | **The game**: a Java applet with its graphics and sounds |
| `intranet/` | A fictional InGen company intranet (genetics, security, HR, marketing, operations, dinosaur files) built with HTML frames |
| `facts/` | Information pages about the real ride |
| `audio/` | A sound gallery of the game's `.au` clips |
| `graphics/` | Images shared across the site |
| `cd_extras/` | Extras added by the fan edition: icons, cursors, fonts, a Windows 95 Plus! theme, a partial copy of `lost-world.com` and *Chaos Island* cheats |

## The game

The player walks through a multi-floor InGen building, seen in first person and moving one square at a time. They solve small puzzles and try to escape while a velociraptor hunts them down.

The game was written in **Java 1.0** (AWT `Applet`, class file version 45.3, compiled in August 1996). Only the compiled classes survive:

| Class | Role |
|---|---|
| `JPmaze` | Main applet: game loop, double buffering, mouse and keyboard input, animations, death sequences |
| `posdect` | Player position and facing, level maps, doors, elevators and wall panels |
| `Objrooms` | Room objects and puzzles: inventory, locker, trash fire, halon system, robotic arm, pantry, secret door |
| `raptor` | Raptor AI, which tracks the player and raises yellow and red alerts |
| `audio`, `AudioLoop` | Sound effects and background music |

The `jpmaze/*.txt` files are copies of the `.class` files, not source code. The `*.class_old` files are an earlier build from the same day.

## Running it today

Browsers dropped Java applet support years ago. The whole site runs in the browser again with [CheerpJ](https://cheerpj.com), a Java 8 runtime that executes the original 1996 bytecode, without rewriting it: the animated logo on the home page, the pre-show video message and the game.

- **Online**: open the [home page](https://degraciamathieu.github.io/jurassic-park-ride-online-1996/) and follow *Start the game*, or go straight to the [game](https://degraciamathieu.github.io/jurassic-park-ride-online-1996/jpmaze/play.html). Each applet takes a few seconds to load, the game about thirty.
- **Locally**: serve the repository with a server that supports HTTP Range requests, for example `npx http-server`, then open `index.html`. CheerpJ does not work from `file://`.

Every page with an applet loads CheerpJ and points its applet to a JAR. The first commit of this repository keeps the archive exactly as it was found. The restoration adds these files:

| Path | Description |
|---|---|
| `JPlogo.jar` | The animated logo of the home page |
| `jpopen.jar` | The pre-show video message, plus `jpopenFix` |
| `jpmaze/JPmaze.jar` | The six game classes, plus `JPmazeFix` |
| `jpmaze/play.html` | A page that only shows the game |
| `restore/JPmazeFix.java`, `restore/jpopenFix.java` | The fixes described below |
| `restore/build.sh` | Rebuilds the JARs (needs a JDK, any version from 9 on) |
| `restore/test.sh` | Runs the tests of the fixes |

### The fix

At the end of loading, the game waits with a busy loop, `while (cycles > 0) repaint();`, while the drawing code counts `cycles` down. A 1996 JVM ran both threads in parallel. CheerpJ runs every Java thread on the single browser thread and only switches between them when the code pauses, so the loop never let the drawing run and the game froze at "CYCLES REMAINING 47". `JPmazeFix` subclasses `JPmaze` and sleeps 10 ms in `repaint()` on the game thread during that countdown. The pre-show has the same loop, and `jpopenFix` fixes it the same way.

One entry of the game menu opened `http://jurassic.unicity.com/blank2.html`, on a server that is long gone. `JPmazeFix` sends that link to the `blank2.html` kept in this archive.

The HTML pages (intranet, facts, credits) still open in any browser, but some pages link to sites that no longer exist.

Built with CheerpJ, under its free Community licence for personal and non-commercial use.

## Known issues

- The game requests two images that are missing from the archive: `graphics/elev_nums.jpg` and `graphics/elev_nums_gen.jpg`.
- About 90 local links are broken. Most of them are in the partial `cd_extras/lost-world.com` copy.
- Tracking pixels (stattrax.com), server-side includes and links to the original sponsors no longer work.
- `icons.exe` and `cd_extras/Jurassic Park The Ride.exe` are ZIP archives holding icons and Windows shortcuts, not programs.

## Credits

The original site was made by ZMI for Universal Studios Hollywood:

- Producer: Stephen Jackson
- Creative Director: Kevin L. J. Davis
- Art Director: Jake Carvey
- Technical Director and Java programming: James Saunders
- Writer: Jonathan Grotenstein
- Universal Studios Hollywood Producer: Christopher D'Angelo

The complete list is in `credits.html`.
