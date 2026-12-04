import zipfile, os
from pathlib import Path

# Use absolute paths
src = Path(r'C:\Users\Sebas\Desktop\RetroGaming-Haven\tienda-react-template')
parent = src.parent

print("Parent:", parent)
print("Src exists:", src.exists())
print("Src files in root:", [f for f in os.listdir(src) if os.path.isfile(src / f)])

# Test walking
count = 0
for root, dirs, files in os.walk(src):
    dirs[:] = [d for d in dirs if d != '.git']
    for f in files:
        count += 1
        fp = Path(root) / f
        try:
            rel = fp.relative_to(parent)
            print(f"  Would add: {fp} -> {rel}")
        except Exception as e:
            print(f"  ERROR rel: {fp} -> {e}")

print(f"Total files walked: {count}")