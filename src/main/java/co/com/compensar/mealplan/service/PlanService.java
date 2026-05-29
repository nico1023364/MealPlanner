package co.com.compensar.mealplan.service;

import co.com.compensar.mealplan.dto.PlanRequest;
import co.com.compensar.mealplan.exception.BusinessException;
import co.com.compensar.mealplan.exception.ResourceNotFoundException;
import co.com.compensar.mealplan.model.PlanSemanal;
import co.com.compensar.mealplan.model.Usuario;
import co.com.compensar.mealplan.repository.PlanSemanalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlanService {

    private final PlanSemanalRepository planRepository;
    private final UsuarioActualService usuarioActualService;

    public PlanService(PlanSemanalRepository pr, UsuarioActualService uas) {
        this.planRepository = pr;
        this.usuarioActualService = uas;
    }

    public PlanSemanal obtenerActivo() {
        Usuario u = usuarioActualService.obtener();
        return planRepository.findByUsuarioAndActivoTrue(u)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El usuario no tiene un plan semanal activo. Cree uno primero."));
    }

    public List<PlanSemanal> listar() {
        Usuario u = usuarioActualService.obtener();
        return planRepository.findByUsuarioOrderByFechaInicioDesc(u);
    }

    public PlanSemanal obtener(Long id) {
        Usuario u = usuarioActualService.obtener();
        PlanSemanal p = planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PlanSemanal", id));
        if (!p.getUsuario().getId().equals(u.getId())) {
            throw new BusinessException("Este plan no pertenece al usuario actual");
        }
        return p;
    }

    @Transactional
    public PlanSemanal crear(PlanRequest req) {
        Usuario u = usuarioActualService.obtener();
        if (req.getFechaFin().isBefore(req.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la de inicio");
        }
        // Desactivar plan anterior
        planRepository.findByUsuarioAndActivoTrue(u).ifPresent(prev -> {
            prev.setActivo(false);
            planRepository.save(prev);
        });
        PlanSemanal nuevo = new PlanSemanal(u, req.getFechaInicio(), req.getFechaFin());
        return planRepository.save(nuevo);
    }
}
