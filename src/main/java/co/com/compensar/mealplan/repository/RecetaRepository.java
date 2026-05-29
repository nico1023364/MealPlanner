package co.com.compensar.mealplan.repository;

import co.com.compensar.mealplan.model.Receta;
import co.com.compensar.mealplan.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecetaRepository extends JpaRepository<Receta, Long> {
    List<Receta> findByUsuarioOrderByNombreAsc(Usuario usuario);
    List<Receta> findByUsuarioAndFavoritaTrueOrderByNombreAsc(Usuario usuario);
}
