"""Run a LONG command on the Windows VM over SSH (up to 30 min).
Reads the Administrator password from stdin (never logged, never stored).
Usage: winrm-venv/bin/python ssh_run_long.py "<command>" < password_on_stdin
"""
import sys
import paramiko

HOST = "54.37.7.217"


def main():
    if len(sys.argv) < 2:
        print("usage: ssh_run_long.py <command>")
        return 1
    cmd = sys.argv[1]
    pw = sys.stdin.read().strip()
    if not pw:
        print("no password on stdin")
        return 1
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    try:
        client.connect(
            HOST,
            username="Administrator",
            password=pw,
            timeout=20,
            banner_timeout=20,
            auth_timeout=20,
            look_for_keys=False,
            allow_agent=False,
        )
    except Exception as e:  # noqa: BLE001
        print("ssh CONNECT FAILED:", type(e).__name__, str(e)[:400])
        return 2
    try:
        _stdin, stdout, stderr = client.exec_command(cmd, timeout=1800)
        out = stdout.read().decode(errors="replace")
        err = stderr.read().decode(errors="replace")
        code = stdout.channel.recv_exit_status()
        print("--- stdout (last 6000 chars) ---")
        print(out[-6000:].rstrip())
        print("--- stderr (last 2000 chars) ---")
        print(err[-2000:].rstrip())
        print("--- exit:", code, "---")
        return 0
    except Exception as e:  # noqa: BLE001
        print("ssh COMMAND FAILED:", type(e).__name__, str(e)[:400])
        return 3
    finally:
        client.close()


if __name__ == "__main__":
    raise SystemExit(main())
