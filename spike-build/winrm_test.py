"""Test WinRM connectivity to the fresh OVHcloud Windows VM.
Reads the Administrator password from stdin (never logged, never stored).
Usage: winrm-venv/bin/python winrm_test.py < password_on_stdin
"""
import sys
import winrm

HOST = "57.128.164.215"


def main():
    pw = sys.stdin.read().strip()
    if not pw:
        print("no password on stdin")
        return 1
    try:
        s = winrm.Session(
            f"http://{HOST}:5985/wsman",
            auth=("Administrator", pw),
            transport="ntlm",
            operation_timeout_sec=30,
            read_timeout_sec=35,
        )
        r = s.run_cmd("hostname")
        print("status:", r.status_code)
        print("stdout:", r.std_out.decode(errors="replace").strip())
        print("stderr:", r.std_err.decode(errors="replace").strip())
        return 0 if r.status_code == 0 else 2
    except Exception as e:  # noqa: BLE001 - report the failure plainly
        print("winrm FAILED:", type(e).__name__, str(e)[:500])
        return 3


if __name__ == "__main__":
    raise SystemExit(main())
