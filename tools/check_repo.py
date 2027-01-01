from pathlib import Path
from urllib.parse import urlsplit, unquote
import ast
import hashlib
import json
import re
import subprocess
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]
paths = subprocess.check_output(['git', '-C', str(root), 'ls-files', '-z']).decode().split('\0')
tracked = {name for name in paths if name}
inputs = json.loads((root / 'tools/inputs.json').read_text(encoding='utf-8'))
wrapper = 'gradle/wrapper/gradle-wrapper.jar'
issues = []
for name in sorted(tracked):
    path = root / name
    if path.is_symlink() or not path.is_file():
        issues.append(name)
        continue
    if path.stat().st_size >= 100 * 1024 * 1024 or path.suffix.lower() in {'.apk','.aab','.jks','.keystore','.p12','.key','.pem'}:
        issues.append(name)
    if path.name.startswith('.env') or path.name in {'local.properties','keystore.properties','secrets.properties'}:
        issues.append(name)
    if name == wrapper:
        if hashlib.sha256(path.read_bytes()).hexdigest() != '76805e32c009c0cf0dd5d206bddc9fb22ea42e84db904b764f3047de095493f3':
            issues.append('Wrapper checksum')
    if path.suffix == '.xml':
        ET.parse(path)
    if path.suffix == '.py':
        ast.parse(path.read_text(encoding='utf-8'), filename=name)
    if path.suffix == '.md' and not name.startswith(('docs/baseline/', 'dictionary-source/')):
        for raw in re.findall(r'\]\(([^)]+)\)',path.read_text(encoding='utf-8')):
            url = urlsplit(raw)
            if url.scheme or not url.path:
                continue
            dest = (path.parent / unquote(url.path)).resolve()
            if not dest.is_relative_to(root) or not dest.exists():
                issues.append(name + ': ' + raw)
manifest = ET.parse(root / 'app/src/main/AndroidManifest.xml')
permissions = {tag.get('{http://schemas.android.com/apk/res/android}name') for tag in manifest.findall('uses-permission')}
if permissions != {'android.permission.RECORD_AUDIO'}:
    issues.append('Review manifest permissions and PRIVACY.md')
for name in ['README.md','PRIVACY.md','SECURITY.md','THIRD_PARTY.md','LICENSES/Glasmio-NOTICE.txt',wrapper]:
    if name not in tracked:
        issues.append('Missing: ' + name)
for name, item in inputs.items():
    path = root / name
    if name not in tracked or not path.is_file() or path.stat().st_size != item['bytes']:
        issues.append(name)
        continue
    with path.open('rb') as stream:
        if hashlib.file_digest(stream, 'sha256').hexdigest() != item['sha256']:
            issues.append(name)
if issues:
    raise SystemExit('\n'.join(issues))
print(f'OK: {len(tracked)} tracked files, {len(inputs)} bundled inputs verified')
