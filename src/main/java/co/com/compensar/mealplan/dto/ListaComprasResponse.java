package co.com.compensar.mealplan.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Respuesta de la generación de la lista de compras.
 *
 * Incluye los ingredientes consolidados y agrupados por categoría, así como
 * el presupuesto estimado: subtotal por ingrediente, subtotal por categoría
 * y costo total estimado del plan semanal.
 */
public class ListaComprasResponse {

    private Long planId;
    private int totalComidas;
    private int totalIngredientes;
    /** Presupuesto estimado total del plan semanal. */
    private BigDecimal costoTotalEstimado = BigDecimal.ZERO;
    private List<GrupoCategoria> categorias = new ArrayList<>();

    public static class GrupoCategoria {
        private String categoria;
        /** Suma de los subtotales de los ingredientes de esta categoría. */
        private BigDecimal subtotalCategoria = BigDecimal.ZERO;
        private List<ItemCompra> items = new ArrayList<>();

        public GrupoCategoria() {}
        public GrupoCategoria(String categoria) { this.categoria = categoria; }

        public String getCategoria() { return categoria; }
        public void setCategoria(String categoria) { this.categoria = categoria; }

        public BigDecimal getSubtotalCategoria() { return subtotalCategoria; }
        public void setSubtotalCategoria(BigDecimal subtotalCategoria) { this.subtotalCategoria = subtotalCategoria; }

        public List<ItemCompra> getItems() { return items; }
        public void setItems(List<ItemCompra> items) { this.items = items; }
    }

    public static class ItemCompra {
        private Long ingredienteId;
        private String ingrediente;
        private BigDecimal cantidad;
        private String unidad;
        /** Precio de referencia por unidad base del ingrediente. */
        private BigDecimal precioReferencia;
        /** Subtotal del ítem = cantidad x precioReferencia. */
        private BigDecimal subtotal;

        public ItemCompra() {}
        public ItemCompra(Long id, String n, BigDecimal c, String u) {
            this.ingredienteId = id; this.ingrediente = n; this.cantidad = c; this.unidad = u;
        }

        public Long getIngredienteId() { return ingredienteId; }
        public void setIngredienteId(Long ingredienteId) { this.ingredienteId = ingredienteId; }

        public String getIngrediente() { return ingrediente; }
        public void setIngrediente(String ingrediente) { this.ingrediente = ingrediente; }

        public BigDecimal getCantidad() { return cantidad; }
        public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

        public String getUnidad() { return unidad; }
        public void setUnidad(String unidad) { this.unidad = unidad; }

        public BigDecimal getPrecioReferencia() { return precioReferencia; }
        public void setPrecioReferencia(BigDecimal precioReferencia) { this.precioReferencia = precioReferencia; }

        public BigDecimal getSubtotal() { return subtotal; }
        public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    }

    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }

    public int getTotalComidas() { return totalComidas; }
    public void setTotalComidas(int totalComidas) { this.totalComidas = totalComidas; }

    public int getTotalIngredientes() { return totalIngredientes; }
    public void setTotalIngredientes(int totalIngredientes) { this.totalIngredientes = totalIngredientes; }

    public BigDecimal getCostoTotalEstimado() { return costoTotalEstimado; }
    public void setCostoTotalEstimado(BigDecimal costoTotalEstimado) { this.costoTotalEstimado = costoTotalEstimado; }

    public List<GrupoCategoria> getCategorias() { return categorias; }
    public void setCategorias(List<GrupoCategoria> categorias) { this.categorias = categorias; }
}
