# OVHcloud route — findings and best route (27 Nov 2026, ~07:38 GMT)

Agent research + live tests from this VM. Parent task: get access to the Windows VM
b3-16-2026_11_26-23-47 (ID e88b5ce4-6dbb-4ab8-a289-0b904d8dd50a, London UK1,
public IP 51.77.110.67) so Stage 3/4 (PICO CLI, emulator boot, War-Room APK) can run.

## Test results from this VM (27 Nov 07:35–07:38)

### Gmail — password email STILL has not arrived (~8h after VM creation)
- `in:anywhere ovh after:2026/11/26`: only the same 4 mails — welcome 23:25,
  project available 23:31, two login notifications 23:37. Spam: empty.
- Conclusion: do not wait for it. The password email is not coming for this instance.

### Network reachability from this VM (direct TCP, no proxy needed)
- `compute.uk1.cloud.ovh.net:6080` (VNC/noVNC host, resolves to 198.18.235.63) — **OPEN**.
  Via the egress proxy CONNECT it also answers (HTTP 404 — nothing serves HTTPS on
  6080, but the connection succeeds). The cloud browser's ERR_CONNECTION_REFUSED is
  specific to the cloud browser's network, NOT the host.
- `51.77.110.67:3389` (RDP) — **OPEN**.
- `51.77.110.67:22` (SSH) — **OPEN**.
- `51.77.110.67:5985` (WinRM) — **OPEN**.
- `compute.uk1.cloud.ovh.net:8774` (Nova), `:5000` (Keystone), `:9292` (Glance),
  `:9696` (Neutron) — **all OPEN**.
- `https://auth.cloud.ovh.net/v3/` — HTTP 200, Keystone v3.14 stable.
- `https://eu.api.ovh.com/1.0/` — HTTP 200 (reachable; `/cloud/project` is 401
  without auth, as expected).
- No VNC/RDP/WinRM clients installed on this VM (no vncviewer, xfreerdp, remmina,
  websockify). python3 + requests 2.31.0 and OpenSSH 9.6 client are available.

### What this means
- Once ANY admin credential exists, WinRM (5985) gives full CLI control of the VM
  from this VM (pywinrm) — no VNC/RDP GUI needed for Stage 3/4. RDP and SSH are
  also open as fallbacks.
- The OpenStack API is reachable from this VM. Nova `rescue` returns the rescue
  instance's admin password in the API response (standard OpenStack behaviour),
  which bypasses the VNC-console-only display of the rescue password.

## Research (sources actually read)

- OVHcloud, "How to activate rescue mode on a Public Cloud instance"
  (help.ovhcloud.com, KB0051027, read in full 27 Nov 07:37):
  Instances → `...` → "Reboot in rescue mode" → pick the OVHcloud rescue
  distribution → Confirm. "Your temporary rescue mode password will only be shown
  in the VNC console" (instance → `VNC console` tab). In rescue, the instance disk
  attaches as an additional disk (sdb); mount the system partition
  (e.g. `mount /dev/sdb1 /mnt/`). Exit via `...` → "Exit rescue mode". Rescue can
  also be activated via the OpenStack API (`nova rescue INSTANCE_ID`;
  `nova unrescue` to exit).
- OVHcloud, "Changing the admin password on a Windows server"
  (help.ovhcloud.com, KB0047669): rescue mode → mount the Windows filesystem
  (`ntfsfix`, `mount -t ntfs-3g`) → `chntpw -u Administrator <path>/Windows/
  System32/config/SAM`, option 1 clears the password → reboot → set a new password
  from the console (`net user Administrator *`).
- OVHcloud Developers, Public Cloud Console API
  (developers.eu.ovhcloud.com/reference/public-cloud/compute/instances/console/):
  `POST /v2/publicCloud/project/{projectId}/compute/instance/{instanceId}/console`
  with `{protocol: "VNC", type: "NOVNC"}` returns a short-lived URL + token;
  `GET .../consoleOutput` returns the serial console output.
- OVHcloud API credentials (docs.ovhcloud.com, "First Steps with the OVHcloud
  APIs"): create an app at eu.api.ovh.com/createApp, then a consumer key at
  eu.api.ovh.com/createToken (or `POST /1.0/auth/credential` with accessRules and
  validate the returned validationUrl in a browser); or IAM service accounts
  (OAuth2). Official OVHcloud MCP server exists at labs.ovhcloud.com (remote MCP
  + OAuth2); community Rust server davidlandais/ovh-api-mcp.
- No third-party scripts were downloaded or run. The procedure above is OVHcloud's
  own documented rescue-mode password reset.

## BEST ROUTE — OpenStack API rescue (avoids VNC entirely)

1. **Browser task** (exact text below): create an OpenStack user for project
   7b52dce0cec34f27af9bf293d9879b9d in the OVHcloud console and save its credentials
   via the Secure Vault (never in a report or chat). Also create an OVH API
   app key + consumer key (createToken, rights `GET/POST/PUT/DELETE /cloud/project/*`
   and `GET /me`) for the console endpoint — supporting, not essential.
2. **From this VM**: authenticate to Keystone (`https://auth.cloud.ovh.net/v3`,
   project 7b52dce0cec34f27af9bf293d9879b9d, region UK1) → Nova
   `POST /v2.1/servers/e88b5ce4-6dbb-4ab8-a289-0b904d8dd50a/action {"rescue": {}}`
   → the response returns the rescue `adminPass`.
3. **SSH** `root@51.77.110.67` with that password (port 22 is open) → `lsblk` to
   identify the Windows partition on the attached disk (expect sdb, system
   partition the large NTFS one) → `ntfsfix` + `mount -t ntfs-3g /dev/sdb1 /mnt`
   (adjust the partition number to what lsblk shows) → `chntpw -u Administrator
   /mnt/Windows/System32/config/SAM`, option 1 (clear password), quit and save.
4. **Nova unrescue** via the API → instance reboots into Windows → log in via RDP
   (or WinRM) as Administrator with a **blank** password → immediately set a strong
   password (`net user Administrator *` in an elevated prompt, or Ctrl+Alt+Del →
   Change password) → store it in the Secure Vault.
5. **Stage 3/4** then run over WinRM from this VM (pywinrm) or RDP: PICO CLI
   install, `pico-cli setup --region row --yes --agent-tool cursor`, doctor,
   emulator install, AVD SpaceProgram_Smoke, boot check, then APK install/launch.

## Fallback — console rescue mode
If the OpenStack user cannot be created: browser task activates "Reboot in rescue
mode" in the console, then reads the rescue password from the instance's `VNC
console` tab (it is displayed as console UI text — try it even though the noVNC
iframe fails to connect from the cloud browser; also check the console's "Service
emails"/"My messages" for a copy). Then SSH + chntpw as in steps 3–5 above.

## Supporting route — OVH API console URL (VNC reachability only)
With an API token, `POST /v2/.../console` returns a fresh noVNC URL + token. That
URL can be opened from any network that reaches compute.uk1.cloud.ovh.net:6080
(this VM via a VNC client, or Olly's own device browser — NOT the cloud browser).
This solves VNC access but NOT the missing password; useful only once a password
exists, or to read the rescue password off the VNC console tab.

## Still missing / who provides it
- OpenStack user credentials (or the rescue password): obtainable only through the
  OVHcloud console, i.e. a browser task with the saved OVHcloud login (already in
  the Secure Vault). No new input needed from Olly unless a 2FA code is requested.
- The rescue password, once obtained, must be relayed via the Secure Vault, never
  in chat or a report.

## Notes
- VM spend: running since 26 Nov 23:47 at £0.2233/hr ex VAT → ~£1.75 by 07:38
  27 Nov (estimate from the rate, not a console reading).
- War-Room APK download link expires 28 Nov 2026 23:35 UTC. If access opens after
  that, re-host the APK from `spike-build/war-room/app/build/outputs/apk/debug/
  app-debug.apk` (md5 f1ac339fb812d42feffa3249d2c702d0) and update the URL.
- Do NOT delete the VM, do NOT create a second project/instance, no paid add-ons,
  do NOT contact support, do NOT change the account email/password.

## EXACT BROWSER-TASK TEXT (for the parent agent to send)

---
Sign in to the OVHcloud Control Panel at console.eu.ovhcloud.com as Olly's account
(qo8189-ovh, ollymcbride4@gmail.com) using the saved login. If a sign-in code is
needed, ask the user for it.

Goal: create credentials that let us drive the Public Cloud instance from the API,
so we can reset its lost Windows admin password via rescue mode. Instance:
b3-16-2026_11_26-23-47, ID e88b5ce4-6dbb-4ab8-a289-0b904d8dd50a, in project
"Project 2026-11-26", ID 7b52dce0cec34f27af9bf293d9879b9d, region London (UK1).

Step 1 — OpenStack user (the important one). In the console go to Public Cloud →
project "Project 2026-11-26" → find the Users section (Users & Roles / OpenStack
users). Create a new OpenStack user for this project with a password (any role
that can manage compute instances, e.g. Compute Operator or admin). If the console
offers to download an openrc.sh file, download it. Record the username, project
ID and region — but NEVER put the password value in your report. Save the
credentials via the Secure Vault (ask for the capture page if needed) and report
only that they were saved, plus the username and project ID.

Step 2 — OVH API token (supporting). Go to https://eu.api.ovh.com/createToken/
and create a token for the same account with these access rules:
GET/POST/PUT/DELETE on /cloud/project/* and GET on /me. Save the application key,
application secret and consumer key via the Secure Vault the same way, and report
only that they were saved.

Step 3 — Report back: the OpenStack username + project ID, confirmation both
credential sets are saved, and whether either step failed and how. Do NOT delete
the VM, do NOT create a second project or instance, do NOT buy or enable any
paid add-on, do NOT contact support, do NOT change the account email or password.
If the console has no OpenStack user creation for this project, say so exactly —
do not improvise another credential route.
---
