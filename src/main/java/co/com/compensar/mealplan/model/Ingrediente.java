package co.com.compensar.mealplan.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ingrediente")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Ingrediente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(name = "unidad_base", nullable = false, length = 20)
    private String unidadBase;

    /**
     * Precio de referencia del ingrediente expresado por su unidad base.
     * Se utiliza para estimar el presupuesto de la lista de compras.
     * Es opcional: si no se define, el ingrediente se cuenta con costo cero.
     */
    @Column(name = "precio_referencia", precision = 10, scale = 2)
    private BigDecimal precioReferencia;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id", nullable = false, foreignKey = @ForeignKey(name = "fk_ingrediente_categoria"))
    private Categoria categoria;

    public Ingrediente() {}

    public Ingrediente(String nombre, String unidadBase, Categoria categoria) {
        this.nombre = nombre;
        this.unidadBase = unidadBase;
        this.categoria = categoria;
    }

    public Ingrediente(String nombre, String unidadBase, BigDecimal precioReferencia, Categoria categoria) {
        this.nombre = nombre;
        this.unidadBase = unidadBase;
        this.precioReferencia = precioReferencia;
        this.categoria = categoria;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUnidadBase() { return unidadBase; }
    public void setUnidadBase(String unidadBase) { this.unidadBase = unidadBase; }

    public BigDecimal getPrecioReferencia() { return precioReferencia; }
    public void setPrecioReferencia(BigDecimal precioReferencia) { this.precioReferencia = precioReferencia; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
}
