"""Completa el Anexo 3 de la evaluación con las rutas reales de RetroGaming Haven."""
from copy import copy
from pathlib import Path
from openpyxl import load_workbook
from openpyxl.styles import Font, PatternFill, Alignment

root = Path(__file__).resolve().parents[1]
template = Path.home() / "Downloads" / "evaluacion final" / "DSY1104 Evaluación Parcial 3 - Anexo 3 Documentación APIs.xlsx"
workbook = load_workbook(template)
sheet = workbook.active
sheet["D2"] = "Documentación API — RetroGaming Haven"
sheet["D5"] = "Versión 1.0"
sheet["D6"] = "Fecha: 03/12/2026"
sheet["E8"] = "http://localhost:8080/api"
sheet["E9"] = "http://localhost:8080/swagger-ui/index.html"

rows = [
    ("GET", "/products", "Listar videojuegos", "N/A", "200, 500", "Pública", "No", "Todos", "Catálogo desde H2"),
    ("GET", "/products/{id}", "Ver videojuego", "id", "200, 404", "Pública", "No", "Todos", "Incluye stock y precio"),
    ("POST", "/products", "Crear videojuego", "nombre, categoryId, precio_nuevo, stock", "201, 400, 401, 403", "Privada", "Sí", "Admin", "ID asignado por servidor"),
    ("PUT", "/products/{id}", "Editar videojuego", "JSON producto", "200, 400, 403, 404", "Privada", "Sí", "Admin", "Stock no negativo"),
    ("DELETE", "/products/{id}", "Eliminar videojuego", "id", "204, 403, 404", "Privada", "Sí", "Admin", "Borrado de catálogo"),
    ("GET", "/categories", "Listar categorías", "N/A", "200", "Pública", "No", "Todos", "Géneros de juegos"),
    ("GET", "/categories/{id}", "Ver categoría", "id", "200, 404", "Pública", "No", "Todos", "Detalle"),
    ("POST", "/categories", "Crear categoría", "nombre, descripción", "201, 400, 403", "Privada", "Sí", "Admin", "Nombre obligatorio"),
    ("PUT", "/categories/{id}", "Editar categoría", "JSON categoría", "200, 400, 403, 404", "Privada", "Sí", "Admin", "Modificar género"),
    ("DELETE", "/categories/{id}", "Eliminar categoría", "id", "204, 403, 404, 409", "Privada", "Sí", "Admin", "409 si tiene juegos"),
    ("POST", "/auth/register", "Registrar cliente", "username, email, password", "200, 400, 409", "Pública", "No", "Todos", "Siempre rol cliente"),
    ("POST", "/auth/login", "Iniciar sesión", "username, password", "200, 401", "Pública", "No", "Todos", "Devuelve JWT y cookie HttpOnly"),
    ("POST", "/auth/refresh", "Renovar JWT", "cookie haven_refresh", "200, 401", "Privada", "Cookie", "Usuario", "Rotación del refresh"),
    ("POST", "/auth/logout", "Cerrar sesión", "Bearer JWT", "204, 401", "Privada", "Sí", "Usuario", "Revoca tokens"),
    ("GET/PUT", "/auth/me", "Ver/editar perfil propio", "Bearer JWT / perfil", "200, 400, 401", "Privada", "Sí", "Usuario", "Rol fijo"),
    ("GET", "/users", "Listar usuarios", "Bearer JWT", "200, 401, 403", "Privada", "Sí", "Admin", "No expone hashes"),
    ("GET/PUT/DELETE", "/users/{id}", "Ver/editar/eliminar usuario", "id, JSON usuario", "200, 204, 403, 404, 409", "Privada", "Sí", "Admin", "No borrar último admin"),
    ("POST", "/users", "Crear usuario", "JSON usuario", "201, 400, 403, 409", "Privada", "Sí", "Admin", "Contraseña BCrypt"),
    ("GET", "/orders", "Listar pedidos propios/todos", "Bearer JWT", "200, 401", "Privada", "Sí", "Usuario/Admin", "Filtrado por propietario"),
    ("GET", "/orders/{id}", "Consultar pedido", "id", "200, 401, 403, 404", "Privada", "Sí", "Dueño/Admin", "Consulta restringida"),
    ("POST", "/orders", "Registrar pedido", "id, lines, delivery", "201, 200, 401, 409", "Privada", "Sí", "Usuario", "Recalcula precios; idempotente"),
]

for row in sheet.iter_rows(min_row=13, max_row=max(sheet.max_row, 40), min_col=4, max_col=12):
    for cell in row:
        if cell.value is not None:
            cell.value = None

for number, values in enumerate(rows, start=13):
    for column, value in enumerate(values, start=4):
        cell = sheet.cell(number, column, value)
        cell.font = Font(name="Arial", size=10, color="172030")
        cell.alignment = Alignment(wrap_text=True, vertical="center")
        cell.fill = PatternFill("solid", fgColor="EAF2FF" if number % 2 else "FFFFFF")
    sheet.row_dimensions[number].height = 38

sheet["D36"] = "Fuente: backend/src/main/java/cl/retrogaming/haven (controladores y SecurityConfig)."
sheet["D36"].font = Font(name="Arial", size=10, italic=True)
sheet.freeze_panes = "F13"
sheet.auto_filter.ref = f"D12:L{12 + len(rows)}"
out = root / "docs" / "ENDPOINTS_API_EP3.xlsx"
workbook.save(out)
print(out)
