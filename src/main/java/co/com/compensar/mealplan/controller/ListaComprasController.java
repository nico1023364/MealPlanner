package co.com.compensar.mealplan.controller;

import co.com.compensar.mealplan.dto.ListaComprasResponse;
import co.com.compensar.mealplan.service.ListaComprasService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lista-compras")
@Tag(name = "Lista de Compras", description = "Generación automática de la lista de compras a partir del plan semanal")
public class ListaComprasController {

    private final ListaComprasService listaComprasService;

    public ListaComprasController(ListaComprasService lcs) {
        this.listaComprasService = lcs;
    }

    @Operation(summary = "Genera la lista de compras consolidada y agrupada por categoría")
    @GetMapping
    public ListaComprasResponse generar(@RequestParam Long planId) {
        return listaComprasService.generar(planId);
    }
}
