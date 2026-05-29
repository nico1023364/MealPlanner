package co.com.compensar.mealplan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación MealPlan.
 *
 * Para ejecutar:
 *   - Perfil dev (H2 en memoria, por defecto):  mvn spring-boot:run
 *   - Perfil mysql:                              mvn spring-boot:run -Dspring-boot.run.profiles=mysql
 */
@SpringBootApplication
public class MealPlanApplication {

    public static void main(String[] args) {
        SpringApplication.run(MealPlanApplication.class, args);
    }
}
