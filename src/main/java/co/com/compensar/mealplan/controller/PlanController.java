package co.com.compensar.mealplan.controller;

import co.com.compensar.mealplan.dto.PlanRequest;
import co.com.compensar.mealplan.model.PlanSemanal;
import co.com.compensar.mealplan.service.PlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/planes")
@Tag(name = "Planes Semanales", description = "Gestión de planes semanales del usuario")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService ps) {
        this.planService = ps;
    }

    @Operation(summary = "Lista todos los planes del usuario")
    @GetMapping
    public List<PlanSemanal> listar() {
        return planService.listar();
    }

    @Operation(summary = "Obtiene el plan semanal activo del usuario")
    @GetMapping("/activo")
    public PlanSemanal obtenerActivo() {
        return planService.obtenerActivo();
    }

    @Operation(summary = "Obtiene un plan por id")
    @GetMapping("/{id}")
    public PlanSemanal obtener(@PathVariable Long id) {
        return planService.obtener(id);
    }

    @Operation(summary = "Crea un nuevo plan semanal (desactiva el anterior)")
    @PostMapping
    public ResponseEntity<PlanSemanal> crear(@Valid @RequestBody PlanRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(planService.crear(req));
    }
}
