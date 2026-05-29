package co.com.compensar.mealplan.controller;

import co.com.compensar.mealplan.dto.LoginRequest;
import co.com.compensar.mealplan.dto.RegistroRequest;
import co.com.compensar.mealplan.dto.UsuarioResponse;
import co.com.compensar.mealplan.model.Usuario;
import co.com.compensar.mealplan.service.AuthService;
import co.com.compensar.mealplan.service.UsuarioActualService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro, login y consulta del usuario actual")
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final UsuarioActualService usuarioActualService;

    public AuthController(AuthService authService,
                          AuthenticationManager authenticationManager,
                          UsuarioActualService usuarioActualService) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.usuarioActualService = usuarioActualService;
    }

    @Operation(summary = "Registrar un nuevo usuario")
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest req) {
        Usuario u = authService.registrar(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(new UsuarioResponse(u));
    }

    @Operation(summary = "Iniciar sesión y crear una sesión HTTP")
    @PostMapping("/login")
    public ResponseEntity<UsuarioResponse> login(@Valid @RequestBody LoginRequest req,
                                                 HttpServletRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        // Persistir contexto en sesión
        HttpSession session = request.getSession(true);
        session.setAttribute("SPRING_SECURITY_CONTEXT", context);

        Usuario u = usuarioActualService.obtener();
        return ResponseEntity.ok(new UsuarioResponse(u));
    }

    @Operation(summary = "Cerrar sesión")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Obtener el usuario autenticado actual")
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> me() {
        return ResponseEntity.ok(new UsuarioResponse(usuarioActualService.obtener()));
    }
}
