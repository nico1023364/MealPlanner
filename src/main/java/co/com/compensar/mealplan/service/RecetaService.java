package co.com.compensar.mealplan.service;

import co.com.compensar.mealplan.dto.RecetaRequest;
import co.com.compensar.mealplan.exception.BusinessException;
import co.com.compensar.mealplan.exception.ResourceNotFoundException;
import co.com.compensar.mealplan.model.*;
import co.com.compensar.mealplan.repository.IngredienteRepository;
import co.com.compensar.mealplan.repository.RecetaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecetaService {

    private final RecetaRepository recetaRepository;
    private final IngredienteRepository ingredienteRepository;
    private final UsuarioActualService usuarioActualService;

    public RecetaService(RecetaRepository rr, IngredienteRepository ir, UsuarioActualService uas) {
        this.recetaRepository = rr;
        this.ingredienteRepository = ir;
        this.usuarioActualService = uas;
    }

    public List<Receta> listarDelUsuario() {
        Usuario u = usuarioActualService.obtener();
        return recetaRepository.findByUsuarioOrderByNombreAsc(u);
    }

    public Receta obtener(Long id) {
        Usuario u = usuarioActualService.obtener();
        Receta r = recetaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Receta", id));
        if (!r.getUsuario().getId().equals(u.getId())) {
            throw new BusinessException("Esta receta no pertenece al usuario actual");
        }
        return r;
    }

    @Transactional
    public Receta crear(RecetaRequest req) {
        Usuario u = usuarioActualService.obtener();
        Receta r = new Receta();
        r.setUsuario(u);
        aplicarDatos(r, req);
        return recetaRepository.save(r);
    }

    @Transactional
    public Receta actualizar(Long id, RecetaRequest req) {
        Receta r = obtener(id);
        // Limpia colecciones para evitar duplicados al re-aplicar
        r.getIngredientes().clear();
        r.getPasos().clear();
        aplicarDatos(r, req);
        return recetaRepository.save(r);
    }

    @Transactional
    public void eliminar(Long id) {
        Receta r = obtener(id);
        recetaRepository.delete(r);
    }

    @Transactional
    public Receta toggleFavorita(Long id) {
        Receta r = obtener(id);
        r.setFavorita(!Boolean.TRUE.equals(r.getFavorita()));
        return recetaRepository.save(r);
    }

    /**
     * Carga los datos del DTO sobre la entidad, validando ingredientes existentes.
     */
    private void aplicarDatos(Receta r, RecetaRequest req) {
        r.setNombre(req.getNombre());
        r.setDescripcion(req.getDescripcion());
        r.setTipoComida(req.getTipoComida());
        r.setTiempoPreparacion(req.getTiempoPreparacion());
        r.setPorciones(req.getPorciones());
        if (req.getDisponible() != null) r.setDisponible(req.getDisponible());
        if (req.getFavorita() != null) r.setFavorita(req.getFavorita());

        if (req.getIngredientes() != null) {
            for (RecetaRequest.IngredienteRecetaItem item : req.getIngredientes()) {
                Ingrediente ing = ingredienteRepository.findById(item.getIngredienteId())
                        .orElseThrow(() -> new ResourceNotFoundException("Ingrediente", item.getIngredienteId()));
                IngredienteReceta ir = new IngredienteReceta(ing, item.getCantidad(), item.getUnidad());
                r.addIngrediente(ir);
            }
        }

        if (req.getPasos() != null) {
            for (RecetaRequest.PasoItem p : req.getPasos()) {
                PasoReceta paso = new PasoReceta(p.getOrden(), p.getDescripcion());
                r.addPaso(paso);
            }
        }
    }
}
