import zipfile, os
from pathlib import Path

zip_path = Path('ENTREGA_EP3/frontend-ep3.zip')
zip_path.parent.mkdir(parents=True, exist_ok=True)
if zip_path.exists():
    zip_path.unlink()

src = Path(__file__).resolve().parent.parent

dirs = ['src', 'public', 'tests', 'docs', 'scripts']
root_files = [
    'index.html', 'package.json', 'package-lock.json', 'vite.config.js',
    'karma.conf.cjs', 'README.md', '.gitignore',
]
excluded_names = {'__pycache__', '.git', 'node_modules', 'dist', 'coverage'}
excluded_paths = {
    'docs/IMAGENES_FALTANTES.md',
    'docs/INFORME_DEFENSA.md',
    'docs/MATRIZ_CUMPLIMIENTO.md',
}

def is_excluded(rel_path):
    rel = rel_path.replace('\\', '/')
    if rel in excluded_paths:
        return True
    return any(part in excluded_names for part in Path(rel).parts)

with zipfile.ZipFile(zip_path, 'w', zipfile.ZIP_DEFLATED) as z:
    for dir_name in dirs:
        base = src / dir_name
        if not base.is_dir():
            continue
        for root, dirs_in, files in os.walk(base):
            dirs_in[:] = [d for d in dirs_in if d not in excluded_names]
            for f in files:
                fp = Path(root) / f
                rel = fp.relative_to(src)
                if not is_excluded(str(rel)):
                    z.write(fp, rel.as_posix())
    for fname in root_files:
        fp = src / fname
        if fp.is_file():
            z.write(fp, fname)

print('Created', zip_path, zip_path.stat().st_size, 'bytes')
with zipfile.ZipFile(zip_path) as z:
    print('Entries:', len(z.namelist()))
    for n in z.namelist()[:20]:
        print(' ', n)
