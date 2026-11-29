# Mac setup & reversal notes — Pico War-Room emulator (29 Nov 2026)

Olly's MacBook Pro (M1 Pro, 16GB, macOS 26.6.2), user `olly`, Tailscale `ollys-macbook-pro` (100.118.110.2).
Access: SSH key `muse-pico-mac` (ed25519, fingerprint SHA256:wSBra5JvG2oISa85pPt72tnkZjs5yJOYu+1/LGvuBbQ), Remote Login on.
All work done remotely by Muse over Tailscale; Olly only approved the Tailscale device, enabled Remote Login, and added the SSH key line.

## What was installed / created on the Mac

| Path | What it is |
|---|---|
| `~/pico-war-room/` | Isolated work folder: pico-cli npm install (`npm/`), War-Room APK (`app-debug.apk`), screenshots (`triage-screen.png`, `after-grab*.png`), recording (`warroom-demo.mp4`), emulator logs (`emulator-start*.log`, `emulator-headless.log`) |
| `~/Library/PICO/` | PICO SDK + emulator bundle 6.2.1 (`sdk/6.2/emulator`), installed by `pico-cli emulator install` |
| `~/.pico/` | pico-cli data: `config.json`, `cli/`, AVDs in `avd/` (SpaceProgram_Smoke), logs in `logs/` |
| `~/.ssh/authorized_keys` | One line added: the `muse-pico-mac` public key (comment `muse-pico-mac`) |
| `~/Library/Android/sdk` | Pre-existing (Olly's own Android SDK) — used, not installed by Muse. Do NOT delete. |
| `~/.android/avd/Pixel_8.*` | Pre-existing (Olly's own AVD) — untouched. Do NOT delete. |

No Homebrew packages installed, no system-wide files, no LaunchAgents/daemons, no shell-profile changes.

## Results (29 Nov 2026)

- pico-cli 0.7.0 + emulator 6.2.1 installed; AVD `SpaceProgram_Smoke` created.
- Emulator BOOTED on the Mac (emulator-5554, ADB online) — first time the emulator has run anywhere.
- War-Room APK (md5 f1ac339fb812d42feffa3249d2c702d0) installed + launched; triage screen CONFIRMED live (200→3 causes, C1 82.9%, C2 10.9%, collapse 64/119/9/8, time axis 03:21:30).
- 60s screen recording captured (`warroom-demo.mp4`, 2160x2158 h264).
- Grab via `adb input tap` does NOT register on the spatial UI (even at precise coords 423,1290) — spatial panel needs a controller-style input, not raw touchscreen taps.

## Operational notes

- The emulator's GUI window dies when the SSH session that started it ends (macOS WindowServer). Keep the starting SSH session alive (e.g. a `sleep`) while working, or re-launch per session.
- `pico-cli emulator start` has no headless flag; direct `emulator -no-window` fails ("can't find the emulator executable") — use pico-cli.
- `launchctl asuser` does NOT work from SSH (Operation not permitted).

## Reversal (undo everything)

Run on the Mac (as `olly`):

```sh
# 1. Stop the emulator if running
pico-cli emulator stop 2>/dev/null; pkill -f "SpaceProgram_Smoke" 2>/dev/null; true

# 2. Delete everything Muse created (keeps Olly's own Android SDK + Pixel_8 AVD)
rm -rf ~/pico-war-room ~/Library/PICO ~/.pico

# 3. Remove Muse's SSH key (only the muse-pico-mac line)
grep -v "muse-pico-mac" ~/.ssh/authorized_keys > ~/.ssh/authorized_keys.tmp && mv ~/.ssh/authorized_keys.tmp ~/.ssh/authorized_keys
chmod 600 ~/.ssh/authorized_keys
```

Then, in the Tailscale admin console, remove the device named `muse`. Finally, turn off Remote Login in System Settings → General → Sharing. After these steps the Mac is back to exactly how it was.
