package co.com.compensar.mealplan.service;

import co.com.compensar.mealplan.dto.ComidaRequest;
import co.com.compensar.mealplan.exception.BusinessException;
import co.com.compensar.mealplan.exception.ResourceNotFoundException;
import co.com.compensar.mealplan.exception.SlotOcupadoException;
import co.com.compensar.mealplan.model.ComidaProgramada;
import co.com.compensar.mealplan.model.PlanSemanal;
import co.com.compensar.mealplan.model.Receta;
import co.com.compensar.mealplan.model.Usuario;
import co.com.compensar.mealplan.repository.ComidaProgramadaRepository;
import co.com.compensar.mealplan.repository.RecetaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ComidaService {

    private final ComidaProgramadaRepository comidaRepository;
    private final RecetaRepository recetaRepository;
    private final PlanService planService;
    private final UsuarioActualService usuarioActualService;

    public ComidaService(ComidaProgramadaRepository cr, RecetaRepository rr,
                         PlanService ps, UsuarioActualService uas) {
        this.comidaRepository = cr;
        this.recetaRepository = rr;
        this.planService = ps;
        this.usuarioActualService = uas;
    }

    public List<ComidaProgramada> listarPorPlan(Long planId) {
        PlanSemanal plan = planService.obtener(planId);
        return comidaRepository.findByPlanOrderByDiaSemanaAscTipoComidaAsc(plan);
    }

    public ComidaProgramada obtener(Long id) {
        Usuario u = usuarioActualService.obtener();
        ComidaProgramada c = comidaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ComidaProgramada", id));
        if (!c.getPlan().getUsuario().getId().equals(u.getId())) {
            throw new BusinessException("Esta comida no pertenece al usuario actual");
        }
        return c;
    }

    @Transactional
    public ComidaProgramada asignar(ComidaRequest req) {
        PlanSemanal plan = planService.obtener(req.getPlanId());
        Receta receta = recetaRepository.findById(req.getRecetaId())
                .orElseThrow(() -> new ResourceNotFoundException("Receta", req.getRecetaId()));

        if (comidaRepository.existsByPlanAndDiaSemanaAndTipoComida(plan, req.getDiaSemana(), req.getTipoComida())) {
            throw new SlotOcupadoException(
                    "Ya hay una comida asignada para " + req.getDiaSemana() + " " + req.getTipoComida());
        }

        ComidaProgramada c = new ComidaProgramada();
        c.setPlan(plan);
        c.setReceta(receta);
        c.setDiaSemana(req.getDiaSemana());
        c.setTipoComida(req.getTipoComida());
        c.setHora(req.getHora());
        c.setNotas(req.getNotas());
        return comidaRepository.save(c);
    }

    @Transactional
    public ComidaProgramada modificar(Long id, ComidaRequest req) {
        ComidaProgramada c = obtener(id);
        Receta receta = recetaRepository.findById(req.getRecetaId())
                .orElseThrow(() -> new ResourceNotFoundException("Receta", req.getRecetaId()));

        // Si cambia día/tipo, validar slot
        boolean cambiaSlot = !c.getDiaSemana().equals(req.getDiaSemana())
                || !c.getTipoComida().equals(req.getTipoComida());
        if (cambiaSlot && comidaRepository.existsByPlanAndDiaSemanaAndTipoComida(
                c.getPlan(), req.getDiaSemana(), req.getTipoComida())) {
            throw new SlotOcupadoException(
                    "Ya hay una comida asignada para " + req.getDiaSemana() + " " + req.getTipoComida());
        }

        c.setReceta(receta);
        c.setDiaSemana(req.getDiaSemana());
        c.setTipoComida(req.getTipoComida());
        c.setHora(req.getHora());
        c.setNotas(req.getNotas());
        return comidaRepository.save(c);
    }

    @Transactional
    public void eliminar(Long id) {
        ComidaProgramada c = obtener(id);
        comidaRepository.delete(c);
    }
}
