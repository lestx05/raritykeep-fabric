#!/usr/bin/env python3
"""Start an isolated Fabric development server and verify Rarity Keep loads."""

from __future__ import annotations

import os
from pathlib import Path
import shutil
import signal
import socket
import subprocess
import sys
import time


REPOSITORY_ROOT = Path(__file__).resolve().parents[1]
RUN_DIRECTORY = REPOSITORY_ROOT / "run-smoke"
LATEST_LOG = RUN_DIRECTORY / "logs" / "latest.log"
PROCESS_LOG = RUN_DIRECTORY / "server-smoke-output.log"
STARTUP_TIMEOUT_SECONDS = 150
SHUTDOWN_TIMEOUT_SECONDS = 20
IS_WINDOWS = os.name == "nt"
GRADLE_WRAPPER = REPOSITORY_ROOT / ("gradlew.bat" if IS_WINDOWS else "gradlew")
REQUIRED_LOG_MESSAGES = (
	"Initialized raritykeep",
	"Enabled external slot compatibility for trinkets",
)
FAILURE_MARKERS = (
	"Mixin apply for mod raritykeep failed",
	"InvalidMixinException",
	"ClassNotFoundException: com.lestx.rarity.keep",
	"NoClassDefFoundError: com/lestx/rarity/keep",
	"com.lestx.rarity.keep.client",
)


def validate_run_directory() -> None:
	resolved_root = REPOSITORY_ROOT.resolve()
	resolved_run = RUN_DIRECTORY.resolve()
	if resolved_run.parent != resolved_root or resolved_run.name != "run-smoke":
		raise RuntimeError(f"Refusing to clear unexpected run directory: {resolved_run}")


def choose_server_port() -> int:
	with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as temporary_socket:
		temporary_socket.bind(("127.0.0.1", 0))
		return int(temporary_socket.getsockname()[1])


def force_stop_process_group(process: subprocess.Popen[str]) -> None:
	if process.poll() is not None:
		return

	if IS_WINDOWS:
		subprocess.run(
			["taskkill", "/PID", str(process.pid), "/T", "/F"],
			check=False,
			stdout=subprocess.DEVNULL,
			stderr=subprocess.DEVNULL,
		)
	else:
		try:
			os.killpg(process.pid, signal.SIGTERM)
		except ProcessLookupError:
			return

	try:
		process.wait(timeout=10)
	except subprocess.TimeoutExpired:
		if IS_WINDOWS:
			process.kill()
		else:
			try:
				os.killpg(process.pid, signal.SIGKILL)
			except ProcessLookupError:
				return
		process.wait(timeout=10)


def stop_server(process: subprocess.Popen[str]) -> bool:
	if process.poll() is not None:
		return process.returncode == 0

	try:
		if process.stdin is not None:
			process.stdin.write("stop\n")
			process.stdin.flush()
		process.wait(timeout=SHUTDOWN_TIMEOUT_SECONDS)
		return process.returncode == 0
	except (BrokenPipeError, OSError, subprocess.TimeoutExpired):
		pass

	force_stop_process_group(process)
	return False


def print_process_log() -> None:
	if not PROCESS_LOG.exists():
		return

	lines = PROCESS_LOG.read_text(encoding="utf-8", errors="replace").splitlines()
	print("\n".join(lines[-200:]), file=sys.stderr)


def find_failure(log_text: str) -> str | None:
	for marker in FAILURE_MARKERS:
		if marker in log_text:
			return marker

	for line in log_text.splitlines():
		lower_line = line.lower()
		if "error" in lower_line and "raritykeep" in lower_line:
			return line.strip()

	return None


def main() -> int:
	validate_run_directory()
	if RUN_DIRECTORY.exists():
		shutil.rmtree(RUN_DIRECTORY)
	RUN_DIRECTORY.mkdir(parents=True)
	(RUN_DIRECTORY / "eula.txt").write_text("eula=true\n", encoding="utf-8")
	server_port = choose_server_port()
	(RUN_DIRECTORY / "server.properties").write_text(
		"\n".join(
			(
				"motd=Rarity Keep dedicated-server smoke test",
				"online-mode=false",
				"server-ip=127.0.0.1",
				f"server-port={server_port}",
				"",
			)
		),
		encoding="utf-8",
	)

	process_options: dict[str, object] = {}
	if IS_WINDOWS:
		process_options["creationflags"] = subprocess.CREATE_NEW_PROCESS_GROUP
	else:
		process_options["start_new_session"] = True

	with PROCESS_LOG.open("w", encoding="utf-8") as output:
		process = subprocess.Popen(
			[
				str(GRADLE_WRAPPER),
				"-Praritykeep.runDir=run-smoke",
				"runServer",
				"--args=nogui",
				"--no-daemon",
				"--console=plain",
			],
			stdin=subprocess.PIPE,
			stdout=output,
			stderr=subprocess.STDOUT,
			text=True,
			cwd=REPOSITORY_ROOT,
			**process_options,
		)

		try:
			deadline = time.monotonic() + STARTUP_TIMEOUT_SECONDS
			while time.monotonic() < deadline:
				return_code = process.poll()
				if return_code is not None:
					output.flush()
					print(
						f"Server exited before bootstrap completed (code {return_code}).",
						file=sys.stderr,
					)
					print_process_log()
					return 1

				if LATEST_LOG.exists():
					log_text = LATEST_LOG.read_text(encoding="utf-8", errors="replace")
					failure = find_failure(log_text)
					if failure is not None:
						force_stop_process_group(process)
						output.flush()
						print(f"Detected server-load failure: {failure}", file=sys.stderr)
						print_process_log()
						return 1

					if "Done (" in log_text:
						missing_messages = [
							message
							for message in REQUIRED_LOG_MESSAGES
							if message not in log_text
						]
						if missing_messages:
							force_stop_process_group(process)
							output.flush()
							print(
								"Server started but required Rarity Keep messages were missing: "
								+ ", ".join(missing_messages),
								file=sys.stderr,
							)
							print_process_log()
							return 1

						if not stop_server(process):
							output.flush()
							print(
								"Server bootstrap completed, but clean shutdown failed.",
								file=sys.stderr,
							)
							print_process_log()
							return 1

						print("Dedicated server bootstrap and clean shutdown completed successfully.")
						return 0

				time.sleep(1)

			output.flush()
			print(
				f"Server did not finish bootstrap within {STARTUP_TIMEOUT_SECONDS} seconds.",
				file=sys.stderr,
			)
			print_process_log()
			return 1
		finally:
			if process.poll() is None:
				force_stop_process_group(process)


if __name__ == "__main__":
	raise SystemExit(main())
