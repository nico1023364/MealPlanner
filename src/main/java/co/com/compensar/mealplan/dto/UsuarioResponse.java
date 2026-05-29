package co.com.compensar.mealplan.dto;

import co.com.compensar.mealplan.model.Usuario;

import java.time.LocalDateTime;

public class UsuarioResponse {
    private Long id;
    private String nombre;
    private String email;
    private LocalDateTime fechaRegistro;

    public UsuarioResponse() {}

    public UsuarioResponse(Usuario u) {
        this.id = u.getId();
        this.nombre = u.getNombre();
        this.email = u.getEmail();
        this.fechaRegistro = u.getFechaRegistro();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
