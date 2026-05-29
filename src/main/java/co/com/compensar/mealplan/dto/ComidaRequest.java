package co.com.compensar.mealplan.dto;

import co.com.compensar.mealplan.model.DiaSemana;
import co.com.compensar.mealplan.model.TipoComida;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public class ComidaRequest {

    @NotNull(message = "El plan es obligatorio")
    private Long planId;

    @NotNull(message = "La receta es obligatoria")
    private Long recetaId;

    @NotNull(message = "El día es obligatorio")
    private DiaSemana diaSemana;

    @NotNull(message = "El tipo de comida es obligatorio")
    private TipoComida tipoComida;

    private LocalTime hora;

    private String notas;

    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }

    public Long getRecetaId() { return recetaId; }
    public void setRecetaId(Long recetaId) { this.recetaId = recetaId; }

    public DiaSemana getDiaSemana() { return diaSemana; }
    public void setDiaSemana(DiaSemana diaSemana) { this.diaSemana = diaSemana; }

    public TipoComida getTipoComida() { return tipoComida; }
    public void setTipoComida(TipoComida tipoComida) { this.tipoComida = tipoComida; }

    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
}
