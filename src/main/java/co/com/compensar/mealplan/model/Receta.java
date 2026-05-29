package co.com.compensar.mealplan.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "receta")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Receta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_comida", nullable = false, length = 20)
    private TipoComida tipoComida;

    @Column(name = "tiempo_preparacion")
    private Integer tiempoPreparacion;

    private Integer porciones;

    @Column(nullable = false)
    private Boolean disponible = true;

    @Column(nullable = false)
    private Boolean favorita = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false, foreignKey = @ForeignKey(name = "fk_receta_usuario"))
    @JsonIgnore
    private Usuario usuario;

    @OneToMany(mappedBy = "receta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<IngredienteReceta> ingredientes = new ArrayList<>();

    @OneToMany(mappedBy = "receta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("orden ASC")
    private List<PasoReceta> pasos = new ArrayList<>();

    public Receta() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public List<IngredienteReceta> getIngredientes() { return ingredientes; }
    public void setIngredientes(List<IngredienteReceta> ingredientes) { this.ingredientes = ingredientes; }

    public List<PasoReceta> getPasos() { return pasos; }
    public void setPasos(List<PasoReceta> pasos) { this.pasos = pasos; }

    // Helpers
    public void addIngrediente(IngredienteReceta ir) {
        ir.setReceta(this);
        this.ingredientes.add(ir);
    }

    public void addPaso(PasoReceta paso) {
        paso.setReceta(this);
        this.pasos.add(paso);
    }
}
