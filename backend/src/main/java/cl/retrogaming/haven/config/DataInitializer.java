package cl.retrogaming.haven.config;

import cl.retrogaming.haven.model.Categoria;
import cl.retrogaming.haven.model.Producto;
import cl.retrogaming.haven.model.Rol;
import cl.retrogaming.haven.model.Usuario;
import cl.retrogaming.haven.repository.CategoriaRepository;
import cl.retrogaming.haven.repository.ProductoRepository;
import cl.retrogaming.haven.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga inicial: el primer administrador (con ADMIN_PASSWORD, nunca una clave fija en el código),
 * 10 categorías y 20 videojuegos. Solo inserta lo que falta, así no pisa cambios hechos desde el panel.
 */
@Component
public class DataInitializer implements CommandLineRunner {
    private static final String[][] CATEGORIAS = {
        {"aventura", "Aventura"}, {"plataforma", "Plataforma"}, {"sandbox", "Sandbox"}, {"battle-royale", "Battle Royale"},
        {"shooter", "Shooter"}, {"misterio", "Misterio"}, {"rpg", "RPG"}, {"simulacion", "Simulación"},
        {"deportes", "Deportes"}, {"lucha", "Lucha"}};
    // id | nombre | categoría | precio | stock | imagen | plataformas | año | rating | precio normal
    private static final String[] PRODUCTOS = {
        "1|The Legend of Zelda|aventura|5999|19|zelda.jpg|Switch|2017|4.9|6999",
        "2|Super Mario Odyssey|plataforma|4999|17|mario-odyssey.jpg|Switch|2017|4.8|5999",
        "3|Minecraft|sandbox|2695|13|minecraft.png|PC,PlayStation,Xbox,Switch,Móvil|2011|4.7|2999",
        "4|Fortnite|battle-royale|0|10|fortnite.png|PC,PlayStation,Xbox,Switch,Móvil|2017|4.2|999",
        "5|Overwatch|shooter|1999|18|overwatch.jpg|PC,PlayStation,Xbox,Switch|2016|4.4|2999",
        "6|Red Dead Redemption 2|aventura|5999|20|rdr2.jpg|PC,PlayStation,Xbox|2018|4.9|6999",
        "7|Among Us|misterio|499|30|among-us.jpg|PC,Switch,Móvil|2018|4.3|699",
        "8|The Witcher 3|rpg|3999|12|witcher-3.jpg|PC,PlayStation,Xbox,Switch|2015|4.9|4999",
        "9|Animal Crossing|simulacion|5999|7|animal-crossing.jpg|Switch|2020|4.6|6999",
        "10|Call of Duty: Warzone|shooter|0|5|warzone.jpg|PC,PlayStation,Xbox|2020|4.0|1999",
        "11|Hollow Knight|plataforma|1499|24|hollow-knight.jpg|PC,PlayStation,Xbox,Switch|2017|4.8|1999",
        "12|Dark Souls III|rpg|5999|14|dark-souls-3.jpg|PC,PlayStation,Xbox|2016|4.6|6999",
        "13|FIFA 21|deportes|4999|2|fifa-21.jpg|PC,PlayStation,Xbox,Switch|2020|3.9|5999",
        "14|Mortal Kombat 11|lucha|5999|10|mortal-kombat-11.jpg|PC,PlayStation,Xbox,Switch|2019|4.5|6999",
        "15|The Sims 4|simulacion|3999|12|sims-4.jpg|PC,PlayStation,Xbox|2014|4.1|4999",
        "16|Assassin's Creed Valhalla|aventura|5999|100|ac-valhalla.jpg|PC,PlayStation,Xbox|2020|4.3|6999",
        "17|Cuphead|plataforma|1999|3|cuphead.jpg|PC,Xbox,Switch,PlayStation|2017|4.6|2999",
        "18|Star Wars Jedi: Fallen Order|aventura|3999|12|jedi-fallen-order.jpg|PC,PlayStation,Xbox|2019|4.5|4999",
        "19|Ghost of Tsushima|aventura|5999|10|ghost-of-tsushima.jpg|PlayStation,PC|2020|4.8|6999",
        "20|Cyberpunk 2077|rpg|5999|5|cyberpunk-2077.jpg|PC,PlayStation,Xbox|2020|4.0|6999"};

    private final UsuarioRepository usuarios;
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final PasswordEncoder passwords;
    private final String adminPassword;

    public DataInitializer(UsuarioRepository usuarios, CategoriaRepository categorias, ProductoRepository productos,
                           PasswordEncoder passwords, @Value("${ADMIN_PASSWORD:}") String adminPassword) {
        this.usuarios = usuarios;
        this.categorias = categorias;
        this.productos = productos;
        this.passwords = passwords;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarios.count() == 0) {
            if (adminPassword.length() < 8)
                throw new IllegalStateException("Define ADMIN_PASSWORD (mínimo 8 caracteres) para crear el primer administrador.");
            Usuario admin = new Usuario("u-admin");
            admin.setUsername("admin");
            admin.setEmail("admin@tienda.cl");
            admin.setRol(Rol.ADMIN);
            admin.setPasswordHash(passwords.encode(adminPassword));
            admin.setNombre("Administrador");
            admin.setApellido("Haven");
            usuarios.save(admin);
        }
        for (String[] c : CATEGORIAS) {
            String id = "cat-" + c[0];
            if (categorias.existsById(id)) continue;
            Categoria categoria = new Categoria(id);
            categoria.setNombre(c[1]);
            categoria.setSlug(c[0]);
            categoria.setDescripcion("Videojuegos de " + c[1]);
            categorias.save(categoria);
        }
        for (String linea : PRODUCTOS) {
            String[] p = linea.split("\\|");
            if (productos.existsById(p[0])) continue;
            Producto producto = new Producto(p[0]);
            producto.setNombre(p[1]);
            producto.setDescripcion("Videojuego " + p[1]);
            producto.setCategoria(categorias.getReferenceById("cat-" + p[2]));
            producto.setPrecioNuevo(Integer.parseInt(p[3]));
            producto.setStock(Integer.parseInt(p[4]));
            producto.setImagen(p[5]);
            producto.setPlataformas(Arrays.asList(p[6].split(",")));
            producto.setAnio(Integer.parseInt(p[7]));
            producto.setRating(Double.parseDouble(p[8]));
            producto.setPrecioDescuento(Integer.parseInt(p[9]));
            producto.setStockCritico(5);
            producto.setDisponibilidad("Disponible");
            producto.setVistas(20 + Integer.parseInt(p[0]) * 3);
            producto.setFechaCreacion(LocalDate.of(2026, 1, 15));
            productos.save(producto);
        }
    }
}
