package co.com.compensar.mealplan.repository;

import co.com.compensar.mealplan.model.ComidaProgramada;
import co.com.compensar.mealplan.model.DiaSemana;
import co.com.compensar.mealplan.model.PlanSemanal;
import co.com.compensar.mealplan.model.TipoComida;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ComidaProgramadaRepository extends JpaRepository<ComidaProgramada, Long> {

    List<ComidaProgramada> findByPlanOrderByDiaSemanaAscTipoComidaAsc(PlanSemanal plan);

    Optional<ComidaProgramada> findByPlanAndDiaSemanaAndTipoComida(PlanSemanal plan, DiaSemana dia, TipoComida tipo);

    boolean existsByPlanAndDiaSemanaAndTipoComida(PlanSemanal plan, DiaSemana dia, TipoComida tipo);
}
