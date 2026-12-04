import zipfile, os
from pathlib import Path

zip_path = Path('ENTREGA_EP3/backend-ep3.zip')
zip_path.parent.mkdir(parents=True, exist_ok=True)
if zip_path.exists():
    zip_path.unlink()

backend = Path(__file__).resolve().parent.parent / 'backend'
excluded_names = {'.git', 'target', 'data', '__pycache__'}
excluded_suffixes = {'.log', '.mv.db', '.trace.db', '.bak-pre-invitado'}

with zipfile.ZipFile(zip_path, 'w', zipfile.ZIP_DEFLATED) as z:
    for root, dirs, files in os.walk(backend):
        dirs[:] = [d for d in dirs if d not in excluded_names]
        for f in files:
            fp = Path(root) / f
            if any(f.endswith(s) for s in excluded_suffixes):
                continue
            rel = fp.relative_to(backend)
            z.write(fp, rel.as_posix())

print('Created', zip_path, zip_path.stat().st_size, 'bytes')
with zipfile.ZipFile(zip_path) as z:
    print('Entries:', len(z.namelist()))
    for n in z.namelist()[:25]:
        print(' ', n)
