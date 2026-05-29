package co.com.compensar.mealplan.config;

import co.com.compensar.mealplan.model.*;
import co.com.compensar.mealplan.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.HashMap;
import java.util.Map;

/**
 * Carga datos iniciales (categorías, ingredientes, usuario demo, recetas y plan)
 * cuando la base de datos está vacía.
 *
 * Credenciales del usuario demo:
 *   email:    demo@mealplan.co
 *   password: demo1234
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CategoriaRepository categoriaRepository;
    private final IngredienteRepository ingredienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final RecetaRepository recetaRepository;
    private final PlanSemanalRepository planRepository;
    private final ComidaProgramadaRepository comidaRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(CategoriaRepository cr, IngredienteRepository ir,
                      UsuarioRepository ur, RecetaRepository rr,
                      PlanSemanalRepository pr, ComidaProgramadaRepository cpr,
                      PasswordEncoder pe) {
        this.categoriaRepository = cr;
        this.ingredienteRepository = ir;
        this.usuarioRepository = ur;
        this.recetaRepository = rr;
        this.planRepository = pr;
        this.comidaRepository = cpr;
        this.passwordEncoder = pe;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categoriaRepository.count() > 0) {
            log.info("Base de datos ya tiene datos, se omite el seed.");
            return;
        }

        log.info("=== Cargando datos iniciales del sistema MealPlan ===");

        // 1. Categorías
        Map<String, Categoria> cats = new HashMap<>();
        for (String nombre : new String[]{"Proteínas", "Vegetales", "Frutas", "Lácteos",
                                          "Granos", "Despensa", "Bebidas", "Condimentos"}) {
            cats.put(nombre, categoriaRepository.save(new Categoria(nombre)));
        }

        // 2. Ingredientes (con precio de referencia por unidad base, en COP)
        Map<String, Ingrediente> ing = new HashMap<>();
        crearIngrediente(ing, "Pollo", "g", bd(12), cats.get("Proteínas"));
        crearIngrediente(ing, "Carne molida", "g", bd(22), cats.get("Proteínas"));
        crearIngrediente(ing, "Huevo", "unidad", bd(600), cats.get("Proteínas"));
        crearIngrediente(ing, "Atún en lata", "lata", bd(5000), cats.get("Proteínas"));

        crearIngrediente(ing, "Tomate", "unidad", bd(500), cats.get("Vegetales"));
        crearIngrediente(ing, "Cebolla", "unidad", bd(600), cats.get("Vegetales"));
        crearIngrediente(ing, "Lechuga", "unidad", bd(2500), cats.get("Vegetales"));
        crearIngrediente(ing, "Zanahoria", "unidad", bd(400), cats.get("Vegetales"));
        crearIngrediente(ing, "Papa", "g", bd(3), cats.get("Vegetales"));
        crearIngrediente(ing, "Pimentón", "unidad", bd(1200), cats.get("Vegetales"));

        crearIngrediente(ing, "Manzana", "unidad", bd(1200), cats.get("Frutas"));
        crearIngrediente(ing, "Banano", "unidad", bd(500), cats.get("Frutas"));
        crearIngrediente(ing, "Limón", "unidad", bd(300), cats.get("Frutas"));

        crearIngrediente(ing, "Leche", "ml", bd(4), cats.get("Lácteos"));
        crearIngrediente(ing, "Queso", "g", bd(30), cats.get("Lácteos"));
        crearIngrediente(ing, "Yogurt", "ml", bd(8), cats.get("Lácteos"));

        crearIngrediente(ing, "Arroz", "g", bd(4), cats.get("Granos"));
        crearIngrediente(ing, "Pasta", "g", bd(6), cats.get("Granos"));
        crearIngrediente(ing, "Pan", "unidad", bd(500), cats.get("Granos"));
        crearIngrediente(ing, "Avena", "g", bd(7), cats.get("Granos"));
        crearIngrediente(ing, "Frijoles", "g", bd(9), cats.get("Granos"));

        crearIngrediente(ing, "Aceite", "ml", bd(12), cats.get("Despensa"));
        crearIngrediente(ing, "Salsa de tomate", "ml", bd(10), cats.get("Despensa"));
        crearIngrediente(ing, "Mayonesa", "ml", bd(14), cats.get("Despensa"));

        crearIngrediente(ing, "Café", "g", bd(40), cats.get("Bebidas"));
        crearIngrediente(ing, "Jugo de naranja", "ml", bd(6), cats.get("Bebidas"));

        crearIngrediente(ing, "Sal", "g", bd(2), cats.get("Condimentos"));
        crearIngrediente(ing, "Pimienta", "g", bd(80), cats.get("Condimentos"));
        crearIngrediente(ing, "Ajo", "unidad", bd(300), cats.get("Condimentos"));

        // 3. Usuario demo
        Usuario demo = new Usuario("Usuario Demo", "demo@mealplan.co",
                passwordEncoder.encode("demo1234"));
        demo = usuarioRepository.save(demo);

        // 4. Recetas de ejemplo
        Receta r1 = new Receta();
        r1.setUsuario(demo);
        r1.setNombre("Arroz con pollo");
        r1.setDescripcion("Plato tradicional colombiano fácil y rendidor.");
        r1.setTipoComida(TipoComida.ALMUERZO);
        r1.setTiempoPreparacion(45);
        r1.setPorciones(4);
        r1.setFavorita(true);
        r1.addIngrediente(new IngredienteReceta(ing.get("Pollo"), bd(500), "g"));
        r1.addIngrediente(new IngredienteReceta(ing.get("Arroz"), bd(400), "g"));
        r1.addIngrediente(new IngredienteReceta(ing.get("Cebolla"), bd(1), "unidad"));
        r1.addIngrediente(new IngredienteReceta(ing.get("Pimentón"), bd(1), "unidad"));
        r1.addIngrediente(new IngredienteReceta(ing.get("Zanahoria"), bd(1), "unidad"));
        r1.addIngrediente(new IngredienteReceta(ing.get("Aceite"), bd(30), "ml"));
        r1.addIngrediente(new IngredienteReceta(ing.get("Sal"), bd(5), "g"));
        r1.addIngrediente(new IngredienteReceta(ing.get("Ajo"), bd(2), "unidad"));
        r1.addPaso(new PasoReceta(1, "Cocinar el pollo en agua con sal hasta que esté tierno."));
        r1.addPaso(new PasoReceta(2, "Sofreír cebolla, pimentón y ajo picados en aceite."));
        r1.addPaso(new PasoReceta(3, "Agregar el arroz al sofrito y revolver para que tome sabor."));
        r1.addPaso(new PasoReceta(4, "Añadir el caldo del pollo y la zanahoria rallada."));
        r1.addPaso(new PasoReceta(5, "Cuando el arroz esté listo, mezclar con el pollo desmenuzado."));
        Receta receta1 = recetaRepository.save(r1);

        Receta r2 = new Receta();
        r2.setUsuario(demo);
        r2.setNombre("Huevos revueltos con tostada");
        r2.setDescripcion("Desayuno rápido y nutritivo.");
        r2.setTipoComida(TipoComida.DESAYUNO);
        r2.setTiempoPreparacion(10);
        r2.setPorciones(1);
        r2.addIngrediente(new IngredienteReceta(ing.get("Huevo"), bd(2), "unidad"));
        r2.addIngrediente(new IngredienteReceta(ing.get("Pan"), bd(2), "unidad"));
        r2.addIngrediente(new IngredienteReceta(ing.get("Aceite"), bd(10), "ml"));
        r2.addIngrediente(new IngredienteReceta(ing.get("Sal"), bd(2), "g"));
        r2.addIngrediente(new IngredienteReceta(ing.get("Café"), bd(15), "g"));
        r2.addIngrediente(new IngredienteReceta(ing.get("Leche"), bd(150), "ml"));
        r2.addPaso(new PasoReceta(1, "Tostar el pan."));
        r2.addPaso(new PasoReceta(2, "Batir los huevos con sal."));
        r2.addPaso(new PasoReceta(3, "Cocinar los huevos en sartén caliente con aceite."));
        r2.addPaso(new PasoReceta(4, "Servir con el pan tostado y un café con leche."));
        Receta receta2 = recetaRepository.save(r2);

        Receta r3 = new Receta();
        r3.setUsuario(demo);
        r3.setNombre("Pasta con salsa de tomate");
        r3.setDescripcion("Cena fácil al estilo italiano.");
        r3.setTipoComida(TipoComida.CENA);
        r3.setTiempoPreparacion(20);
        r3.setPorciones(2);
        r3.addIngrediente(new IngredienteReceta(ing.get("Pasta"), bd(250), "g"));
        r3.addIngrediente(new IngredienteReceta(ing.get("Salsa de tomate"), bd(300), "ml"));
        r3.addIngrediente(new IngredienteReceta(ing.get("Carne molida"), bd(200), "g"));
        r3.addIngrediente(new IngredienteReceta(ing.get("Cebolla"), bd(1), "unidad"));
        r3.addIngrediente(new IngredienteReceta(ing.get("Ajo"), bd(2), "unidad"));
        r3.addIngrediente(new IngredienteReceta(ing.get("Queso"), bd(50), "g"));
        r3.addIngrediente(new IngredienteReceta(ing.get("Sal"), bd(5), "g"));
        r3.addPaso(new PasoReceta(1, "Cocinar la pasta en agua con sal según las instrucciones."));
        r3.addPaso(new PasoReceta(2, "Sofreír la cebolla y el ajo picados."));
        r3.addPaso(new PasoReceta(3, "Agregar la carne molida y cocinar."));
        r3.addPaso(new PasoReceta(4, "Añadir la salsa de tomate y dejar hervir 5 minutos."));
        r3.addPaso(new PasoReceta(5, "Servir la pasta con la salsa y queso rallado encima."));
        Receta receta3 = recetaRepository.save(r3);

        Receta r4 = new Receta();
        r4.setUsuario(demo);
        r4.setNombre("Ensalada de atún");
        r4.setDescripcion("Almuerzo ligero y rápido.");
        r4.setTipoComida(TipoComida.ALMUERZO);
        r4.setTiempoPreparacion(15);
        r4.setPorciones(2);
        r4.addIngrediente(new IngredienteReceta(ing.get("Atún en lata"), bd(2), "lata"));
        r4.addIngrediente(new IngredienteReceta(ing.get("Lechuga"), bd(1), "unidad"));
        r4.addIngrediente(new IngredienteReceta(ing.get("Tomate"), bd(2), "unidad"));
        r4.addIngrediente(new IngredienteReceta(ing.get("Cebolla"), bd(1), "unidad"));
        r4.addIngrediente(new IngredienteReceta(ing.get("Mayonesa"), bd(50), "ml"));
        r4.addIngrediente(new IngredienteReceta(ing.get("Limón"), bd(1), "unidad"));
        r4.addPaso(new PasoReceta(1, "Lavar y picar la lechuga, tomate y cebolla."));
        r4.addPaso(new PasoReceta(2, "Mezclar el atún escurrido con la mayonesa y el jugo de limón."));
        r4.addPaso(new PasoReceta(3, "Combinar todo en un bowl y servir."));
        Receta receta4 = recetaRepository.save(r4);

        Receta r5 = new Receta();
        r5.setUsuario(demo);
        r5.setNombre("Avena con frutas");
        r5.setDescripcion("Desayuno saludable lleno de fibra.");
        r5.setTipoComida(TipoComida.DESAYUNO);
        r5.setTiempoPreparacion(8);
        r5.setPorciones(1);
        r5.addIngrediente(new IngredienteReceta(ing.get("Avena"), bd(60), "g"));
        r5.addIngrediente(new IngredienteReceta(ing.get("Leche"), bd(250), "ml"));
        r5.addIngrediente(new IngredienteReceta(ing.get("Banano"), bd(1), "unidad"));
        r5.addIngrediente(new IngredienteReceta(ing.get("Manzana"), bd(1), "unidad"));
        r5.addPaso(new PasoReceta(1, "Cocinar la avena con leche durante 5 minutos."));
        r5.addPaso(new PasoReceta(2, "Picar las frutas en cubos."));
        r5.addPaso(new PasoReceta(3, "Servir la avena caliente con las frutas encima."));
        Receta receta5 = recetaRepository.save(r5);

        // 5. Plan semanal activo (semana actual)
        LocalDate hoy = LocalDate.now();
        LocalDate inicio = hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate fin = inicio.plusDays(6);
        PlanSemanal plan = planRepository.save(new PlanSemanal(demo, inicio, fin));

        // 6. Comidas programadas en el plan
        asignar(plan, receta2, DiaSemana.LUNES, TipoComida.DESAYUNO, LocalTime.of(7, 30));
        asignar(plan, receta1, DiaSemana.LUNES, TipoComida.ALMUERZO, LocalTime.of(13, 0));
        asignar(plan, receta3, DiaSemana.LUNES, TipoComida.CENA, LocalTime.of(19, 30));

        asignar(plan, receta5, DiaSemana.MARTES, TipoComida.DESAYUNO, LocalTime.of(7, 30));
        asignar(plan, receta4, DiaSemana.MARTES, TipoComida.ALMUERZO, LocalTime.of(13, 0));
        asignar(plan, receta3, DiaSemana.MARTES, TipoComida.CENA, LocalTime.of(19, 30));

        asignar(plan, receta2, DiaSemana.MIERCOLES, TipoComida.DESAYUNO, LocalTime.of(7, 30));
        asignar(plan, receta1, DiaSemana.MIERCOLES, TipoComida.ALMUERZO, LocalTime.of(13, 0));

        asignar(plan, receta5, DiaSemana.JUEVES, TipoComida.DESAYUNO, LocalTime.of(7, 30));
        asignar(plan, receta4, DiaSemana.JUEVES, TipoComida.ALMUERZO, LocalTime.of(13, 0));

        asignar(plan, receta2, DiaSemana.VIERNES, TipoComida.DESAYUNO, LocalTime.of(7, 30));
        asignar(plan, receta1, DiaSemana.VIERNES, TipoComida.ALMUERZO, LocalTime.of(13, 0));
        asignar(plan, receta3, DiaSemana.VIERNES, TipoComida.CENA, LocalTime.of(19, 30));

        log.info("");
        log.info("✓ Datos iniciales cargados:");
        log.info("  - {} categorías", cats.size());
        log.info("  - {} ingredientes", ing.size());
        log.info("  - 1 usuario demo:  email=demo@mealplan.co  password=demo1234");
        log.info("  - 5 recetas de ejemplo");
        log.info("  - 1 plan semanal activo con 13 comidas asignadas");
        log.info("");
        log.info("=== Aplicación lista en http://localhost:8080 ===");
        log.info("    Front-end:   http://localhost:8080/");
        log.info("    Swagger UI:  http://localhost:8080/swagger-ui.html");
        log.info("    H2 Console:  http://localhost:8080/h2-console (jdbc:h2:mem:mealplan)");
        log.info("");
    }

    private void crearIngrediente(Map<String, Ingrediente> map, String nombre, String unidad,
                                  BigDecimal precio, Categoria cat) {
        Ingrediente i = ingredienteRepository.save(new Ingrediente(nombre, unidad, precio, cat));
        map.put(nombre, i);
    }

    private void asignar(PlanSemanal plan, Receta receta, DiaSemana dia, TipoComida tipo, LocalTime hora) {
        ComidaProgramada c = new ComidaProgramada();
        c.setPlan(plan);
        c.setReceta(receta);
        c.setDiaSemana(dia);
        c.setTipoComida(tipo);
        c.setHora(hora);
        comidaRepository.save(c);
    }

    private static BigDecimal bd(double v) {
        return BigDecimal.valueOf(v);
    }
}
