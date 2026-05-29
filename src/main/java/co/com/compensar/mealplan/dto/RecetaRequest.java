package co.com.compensar.mealplan.dto;

import co.com.compensar.mealplan.model.TipoComida;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class RecetaRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120)
    private String nombre;

    private String descripcion;

    @NotNull(message = "El tipo de comida es obligatorio")
    private TipoComida tipoComida;

    @PositiveOrZero
    private Integer tiempoPreparacion;

    @Positive
    private Integer porciones;

    private Boolean disponible = true;
    private Boolean favorita = false;

    @Valid
    private List<IngredienteRecetaItem> ingredientes = new ArrayList<>();

    @Valid
    private List<PasoItem> pasos = new ArrayList<>();

    public static class IngredienteRecetaItem {
        @NotNull
        private Long ingredienteId;

        @NotNull
        @Positive
        private BigDecimal cantidad;

        @NotBlank
        @Size(max = 20)
        private String unidad;

        public Long getIngredienteId() { return ingredienteId; }
        public void setIngredienteId(Long ingredienteId) { this.ingredienteId = ingredienteId; }

        public BigDecimal getCantidad() { return cantidad; }
        public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

        public String getUnidad() { return unidad; }
        public void setUnidad(String unidad) { this.unidad = unidad; }
    }

    public static class PasoItem {
        @NotNull
        @Positive
        private Integer orden;

        @NotBlank
        private String descripcion;

        public Integer getOrden() { return orden; }
        public void setOrden(Integer orden) { this.orden = orden; }

        public String getDescripcion() { return descripcion; }
        public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public TipoComida getTipoComida() { return tipoComida; }
    public void setTipoComida(TipoComida tipoComida) { this.tipoComida = tipoComida; }

    public Integer getTiempoPreparacion() { return tiempoPreparacion; }
    public void setTiempoPreparacion(Integer tiempoPreparacion) { this.tiempoPreparacion = tiempoPreparacion; }

    public Integer getPorciones() { return porciones; }
    public void setPorciones(Integer porciones) { this.porciones = porciones; }

    public Boolean getDisponible() { return disponible; }
    public void setDisponible(Boolean disponible) { this.disponible = disponible; }

    public Boolean getFavorita() { return favorita; }
    public void setFavorita(Boolean favorita) { this.favorita = favorita; }

    public List<IngredienteRecetaItem> getIngredientes() { return ingredientes; }
    public void setIngredientes(List<IngredienteRecetaItem> ingredientes) { this.ingredientes = ingredientes; }

    public List<PasoItem> getPasos() { return pasos; }
    public void setPasos(List<PasoItem> pasos) { this.pasos = pasos; }
}
