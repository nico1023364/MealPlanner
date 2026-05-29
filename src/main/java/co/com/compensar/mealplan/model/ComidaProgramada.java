package co.com.compensar.mealplan.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "comida_programada", uniqueConstraints = {
        @UniqueConstraint(name = "uk_slot",
                columnNames = {"plan_id", "dia_semana", "tipo_comida"})
})
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ComidaProgramada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false, foreignKey = @ForeignKey(name = "fk_comida_plan"))
    @JsonIgnore
    private PlanSemanal plan;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "receta_id", nullable = false, foreignKey = @ForeignKey(name = "fk_comida_receta"))
    private Receta receta;

    @Enumerated(EnumType.STRING)
    @Column(name = "dia_semana", nullable = false, length = 15)
    private DiaSemana diaSemana;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_comida", nullable = false, length = 20)
    private TipoComida tipoComida;

    private LocalTime hora;

    @Column(columnDefinition = "TEXT")
    private String notas;

    public ComidaProgramada() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PlanSemanal getPlan() { return plan; }
    public void setPlan(PlanSemanal plan) { this.plan = plan; }

    public Receta getReceta() { return receta; }
    public void setReceta(Receta receta) { this.receta = receta; }

    public DiaSemana getDiaSemana() { return diaSemana; }
    public void setDiaSemana(DiaSemana diaSemana) { this.diaSemana = diaSemana; }

    public TipoComida getTipoComida() { return tipoComida; }
    public void setTipoComida(TipoComida tipoComida) { this.tipoComida = tipoComida; }

    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
}
