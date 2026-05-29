package co.com.compensar.mealplan.repository;

import co.com.compensar.mealplan.model.PlanSemanal;
import co.com.compensar.mealplan.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlanSemanalRepository extends JpaRepository<PlanSemanal, Long> {
    Optional<PlanSemanal> findByUsuarioAndActivoTrue(Usuario usuario);
    List<PlanSemanal> findByUsuarioOrderByFechaInicioDesc(Usuario usuario);
}
