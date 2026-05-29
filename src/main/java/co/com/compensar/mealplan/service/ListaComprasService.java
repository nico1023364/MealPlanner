package co.com.compensar.mealplan.service;

import co.com.compensar.mealplan.dto.ListaComprasResponse;
import co.com.compensar.mealplan.model.ComidaProgramada;
import co.com.compensar.mealplan.model.IngredienteReceta;
import co.com.compensar.mealplan.model.PlanSemanal;
import co.com.compensar.mealplan.repository.ComidaProgramadaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ListaComprasService {

    private final PlanService planService;
    private final ComidaProgramadaRepository comidaRepository;

    public ListaComprasService(PlanService ps, ComidaProgramadaRepository cr) {
        this.planService = ps;
        this.comidaRepository = cr;
    }

    /**
     * Genera la lista de compras consolidando los ingredientes de las recetas
     * asignadas al plan, agrupados por categoría, y calcula el presupuesto
     * estimado (subtotal por ingrediente, por categoría y total del plan).
     */
    @Transactional(readOnly = true)
    public ListaComprasResponse generar(Long planId) {
        PlanSemanal plan = planService.obtener(planId);
        List<ComidaProgramada> comidas = comidaRepository.findByPlanOrderByDiaSemanaAscTipoComidaAsc(plan);

        // 1. Consolidar por (ingredienteId + unidad): suma cantidades equivalentes
        // Clave: ingredienteId + "|" + unidad (en minúsculas)
        Map<String, ItemAcumulado> acumulado = new LinkedHashMap<>();

        for (ComidaProgramada c : comidas) {
            for (IngredienteReceta ir : c.getReceta().getIngredientes()) {
                String key = ir.getIngrediente().getId() + "|" + ir.getUnidad().toLowerCase();
                ItemAcumulado prev = acumulado.get(key);
                if (prev == null) {
                    ItemAcumulado nuevo = new ItemAcumulado();
                    nuevo.ingredienteId = ir.getIngrediente().getId();
                    nuevo.ingrediente = ir.getIngrediente().getNombre();
                    nuevo.categoria = ir.getIngrediente().getCategoria().getNombre();
                    nuevo.cantidad = ir.getCantidad();
                    nuevo.unidad = ir.getUnidad();
                    nuevo.precioReferencia = ir.getIngrediente().getPrecioReferencia() != null
                            ? ir.getIngrediente().getPrecioReferencia()
                            : BigDecimal.ZERO;
                    acumulado.put(key, nuevo);
                } else {
                    prev.cantidad = prev.cantidad.add(ir.getCantidad());
                }
            }
        }

        // 2. Agrupar por categoría preservando orden de inserción y calcular costos
        Map<String, ListaComprasResponse.GrupoCategoria> grupos = new LinkedHashMap<>();
        BigDecimal costoTotal = BigDecimal.ZERO;

        for (ItemAcumulado item : acumulado.values()) {
            // Subtotal del ítem = cantidad x precio de referencia
            BigDecimal subtotal = item.cantidad.multiply(item.precioReferencia);

            ListaComprasResponse.ItemCompra itemDto = new ListaComprasResponse.ItemCompra(
                    item.ingredienteId, item.ingrediente, item.cantidad, item.unidad);
            itemDto.setPrecioReferencia(item.precioReferencia);
            itemDto.setSubtotal(subtotal);

            ListaComprasResponse.GrupoCategoria grupo = grupos.computeIfAbsent(
                    item.categoria, ListaComprasResponse.GrupoCategoria::new);
            grupo.getItems().add(itemDto);
            grupo.setSubtotalCategoria(grupo.getSubtotalCategoria().add(subtotal));

            costoTotal = costoTotal.add(subtotal);
        }

        ListaComprasResponse resp = new ListaComprasResponse();
        resp.setPlanId(planId);
        resp.setTotalComidas(comidas.size());
        resp.setTotalIngredientes(acumulado.size());
        resp.setCostoTotalEstimado(costoTotal);
        resp.setCategorias(new ArrayList<>(grupos.values()));
        return resp;
    }

    private static class ItemAcumulado {
        Long ingredienteId;
        String ingrediente;
        String categoria;
        BigDecimal cantidad;
        String unidad;
        BigDecimal precioReferencia;
    }
}
