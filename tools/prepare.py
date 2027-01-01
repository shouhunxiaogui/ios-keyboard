from pathlib import Path, PurePosixPath
from tempfile import TemporaryDirectory
import argparse
import hashlib
import json
import shutil
import zipfile

ROOT = Path(__file__).resolve().parents[1]
LOCK = json.loads((ROOT / 'tools/inputs.json').read_text(encoding='utf-8'))

def destination(name):
    parts = PurePosixPath(name).parts
    if not name.startswith(('app/libs/', 'app/src/main/', 'dictionary-source/')) or '..' in parts or any(c in name for c in ('\\', ':')):
        raise ValueError(name)
    path = ROOT.joinpath(*parts)
    if path.resolve() != path:
        raise ValueError(name)
    return path

def valid(path, spec):
    if not path.is_file() or path.stat().st_size != spec['bytes']:
        return False
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest() == spec['sha256']

def main():
    parser = argparse.ArgumentParser(description='Verify local inputs or restore missing inputs from an authorized 12.16 source archive')
    parser.add_argument('archive', type=Path, nargs='?')
    args = parser.parse_args()
    missing = []
    for name, spec in LOCK.items():
        target = destination(name)
        if target.exists() and not valid(target, spec):
            raise SystemExit('Local file differs; will not overwrite: ' + name)
        if not target.exists():
            missing.append(name)
    if missing and not args.archive:
        raise SystemExit(f'{len(missing)} inputs missing. See docs/BUILD.md. First: {missing[0]}')
    if missing:
        with zipfile.ZipFile(args.archive) as archive, TemporaryDirectory(dir=ROOT) as tmp:
            for name in missing:
                spec = LOCK[name]
                if archive.namelist().count(name) != 1 or archive.getinfo(name).file_size != spec['bytes']:
                    raise SystemExit('Missing or unexpected archive entry: ' + name)
                stage = Path(tmp) / name
                stage.parent.mkdir(parents=True, exist_ok=True)
                with archive.open(name) as source, stage.open('xb') as output:
                    shutil.copyfileobj(source, output)
                if not valid(stage, spec):
                    raise SystemExit('Digest mismatch: ' + name)
            for name in missing:
                target = destination(name)
                target.parent.mkdir(parents=True, exist_ok=True)
                with (Path(tmp) / name).open('rb') as source, target.open('xb') as output:
                    shutil.copyfileobj(source, output)
    print(f'{len(LOCK)} inputs verified; {len(missing)} restored')

if __name__ == '__main__':
    main()
