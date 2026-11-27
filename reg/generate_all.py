import sys

from argparse import ArgumentParser, Namespace
from io import TextIOWrapper
from os import path
from typing import Any, Callable, List, Optional, Tuple

from . import derived_langs, reg_utils


class StderrCounter:
    """Wrap stderr to detect whether any file changes were reported."""

    target: Any
    has_output: bool

    __slots__ = ["target", "has_output"]

    def __init__(self, target: Any) -> None:
        self.target = target
        self.has_output = False

    def write(self, s: str) -> int:
        if s.strip(" \t\r\n\u00a0"):
            self.has_output = True
        return self.target.write(s)

    def flush(self) -> None:
        self.target.flush()


def main(argv: Optional[List[str]] = None) -> None:
    # Protect against Windows cp936 / ANSI encoding crashes on stderr
    if isinstance(sys.stderr, TextIOWrapper) and \
       sys.stderr.encoding.lower() not in ("utf-8", "utf8"):
        try:
            sys.stderr.reconfigure(encoding="utf-8")
        except AttributeError:
            pass

    parser: ArgumentParser = \
    ArgumentParser(description="Generate all mod resources in process")
    parser.add_argument(
        "--src-dir", type=str, default="src/main/resources",
        help="Root path to source resources directory "
             "(default: src/main/resources)"
    )
    parser.add_argument(
        "--out-dir", type=str, default="src/generated/resources",
        help="Root path to output resources directory "
             "(default: src/generated/resources)"
    )
    parser.add_argument(
        "--dry-run", action="store_true",
        help="Don't write files. Fail with code 1 if any file is outdated."
    )
    args: Namespace = parser.parse_args(argv)

    src_res: str = path.abspath(args.src_dir)
    src_lang_dir: str = \
    path.join(src_res, "assets", "cntrafficsymbols_core", "lang")
    out_res: str = path.abspath(args.out_dir)
    out_lang_dir: str = \
    path.join(out_res, "assets", "cntrafficsymbols_core", "lang")

    dry_arg: List[str] = ["--dry-run"] if args.dry_run else []

    tasks: Tuple[Tuple[Callable[[Optional[List[str]]], None], List[str]], ...]\
    = (
        # Languages (1)
        (derived_langs.main,
         [out_lang_dir, "--src-dir", src_lang_dir] + dry_arg),
    )

    counter: StderrCounter = StderrCounter(sys.stderr)
    old_stderr: Any = sys.stderr
    sys.stderr = counter
    reg_utils.stderr = counter

    try:
        for run_fn, run_args in tasks:
            run_fn(run_args)
    finally:
        sys.stderr = old_stderr
        reg_utils.stderr = old_stderr

    if args.dry_run and counter.has_output:
        sys.stderr.write(
            "\n[ERROR] Generated resources are OUTDATED!\nPlease run: "
            "python -m reg.generate_all --src-dir src/main/resources "
            "--out-dir src/generated/resources\n"
        )
        sys.exit(1)


if __name__ == "__main__":
    main()
