"""Upload a local file to the Windows VM over SFTP, then run a command over SSH.
Reads the Administrator password from stdin (never logged, never stored).
Usage: winrm-venv/bin/python ssh_upload_run.py <local_path> <remote_path> "<command>" < password_on_stdin
"""
import sys
import paramiko

HOST = "54.37.7.217"


def main():
    if len(sys.argv) < 4:
        print("usage: ssh_upload_run.py <local_path> <remote_path> <command>")
        return 1
    local_path, remote_path, cmd = sys.argv[1], sys.argv[2], sys.argv[3]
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
        sftp = client.open_sftp()
        sftp.put(local_path, remote_path)
        sftp.close()
        print("uploaded:", local_path, "->", remote_path)
        _stdin, stdout, stderr = client.exec_command(cmd, timeout=300)
        out = stdout.read().decode(errors="replace")
        err = stderr.read().decode(errors="replace")
        code = stdout.channel.recv_exit_status()
        print("--- stdout ---")
        print(out.rstrip())
        print("--- stderr ---")
        print(err.rstrip())
        print("--- exit:", code, "---")
        return 0
    except Exception as e:  # noqa: BLE001
        print("ssh FAILED:", type(e).__name__, str(e)[:400])
        return 3
    finally:
        client.close()


if __name__ == "__main__":
    raise SystemExit(main())
