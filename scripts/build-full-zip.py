import zipfile, os
from pathlib import Path

repo = Path(__file__).resolve().parent.parent
zip_path = repo / 'ENTREGA_EP3' / 'RetroGaming-Haven-EP3-completo.zip'
if zip_path.exists():
    zip_path.unlink()

skip_dirs = {'.git', 'node_modules', 'dist', 'coverage', '.vscode', '__pycache__',
             'backend', 'backend_respaldo_pre_refactor', 'ENTREGA_EP3'}
skip_internal = {
    'docs/IMAGENES_FALTANTES.md',
    'docs/INFORME_DEFENSA.md',
    'docs/MATRIZ_CUMPLIMIENTO.md',
}
root = 'RetroGaming-Haven-EP3'

def add_file(z, fp, arc):
    z.write(fp, arc)

def add_tree(z, base, prefix, extra_skip=()):
    for cur, dirs, files in os.walk(base):
        dirs[:] = [d for d in dirs if d not in skip_dirs and d not in extra_skip]
        for f in files:
            fp = Path(cur) / f
            rel = fp.relative_to(base).as_posix()
            if rel in skip_internal:
                continue
            add_file(z, fp, f'{prefix}/{rel}')

with zipfile.ZipFile(zip_path, 'w', zipfile.ZIP_DEFLATED) as z:
    # LEEME principal
    z.write(repo / 'ENTREGA_EP3' / 'LEEME.md', f'{root}/LEEME.md')

    # Frontend (sin docs, que va aparte para no duplicar)
    for d in ['src', 'public', 'tests', 'scripts']:
        add_tree(z, repo / d, f'{root}/frontend/{d}')
    for f in ['index.html', 'package.json', 'package-lock.json', 'vite.config.js',
              'karma.conf.cjs', 'README.md', '.gitignore']:
        fp = repo / f
        if fp.is_file():
            z.write(fp, f'{root}/frontend/{f}')

    # Backend
    add_tree(z, repo / 'backend', f'{root}/backend',
             extra_skip=('data', 'target'))

    # Documentacion
    add_tree(z, repo / 'docs', f'{root}/docs')

    # ZIPS de entrega individuales
    for f in ['frontend-ep3.zip', 'backend-ep3.zip']:
        fp = repo / 'ENTREGA_EP3' / f
        if fp.is_file():
            z.write(fp, f'{root}/zips-entrega/{f}')

print('Creado:', zip_path, zip_path.stat().st_size, 'bytes')
with zipfile.ZipFile(zip_path) as z:
    print('Entradas:', len(z.namelist()))
    tops = sorted({n.split('/')[1] for n in z.namelist() if n.count('/') >= 1})
    print('Carpetas:', tops)
