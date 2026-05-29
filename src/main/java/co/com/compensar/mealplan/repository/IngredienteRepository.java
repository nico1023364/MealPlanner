package co.com.compensar.mealplan.repository;

import co.com.compensar.mealplan.model.Ingrediente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IngredienteRepository extends JpaRepository<Ingrediente, Long> {
    List<Ingrediente> findAllByOrderByNombreAsc();
}
