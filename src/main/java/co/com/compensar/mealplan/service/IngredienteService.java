package co.com.compensar.mealplan.service;

import co.com.compensar.mealplan.dto.IngredienteRequest;
import co.com.compensar.mealplan.exception.ResourceNotFoundException;
import co.com.compensar.mealplan.model.Categoria;
import co.com.compensar.mealplan.model.Ingrediente;
import co.com.compensar.mealplan.repository.CategoriaRepository;
import co.com.compensar.mealplan.repository.IngredienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class IngredienteService {

    private final IngredienteRepository ingredienteRepository;
    private final CategoriaRepository categoriaRepository;

    public IngredienteService(IngredienteRepository ir, CategoriaRepository cr) {
        this.ingredienteRepository = ir;
        this.categoriaRepository = cr;
    }

    public List<Ingrediente> listar() {
        return ingredienteRepository.findAllByOrderByNombreAsc();
    }

    public Ingrediente obtener(Long id) {
        return ingredienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ingrediente", id));
    }

    @Transactional
    public Ingrediente crear(IngredienteRequest req) {
        Categoria cat = categoriaRepository.findById(req.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", req.getCategoriaId()));
        Ingrediente i = new Ingrediente(req.getNombre(), req.getUnidadBase(), cat);
        i.setPrecioReferencia(req.getPrecioReferencia());
        return ingredienteRepository.save(i);
    }

    @Transactional
    public Ingrediente actualizar(Long id, IngredienteRequest req) {
        Ingrediente i = obtener(id);
        Categoria cat = categoriaRepository.findById(req.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", req.getCategoriaId()));
        i.setNombre(req.getNombre());
        i.setUnidadBase(req.getUnidadBase());
        i.setPrecioReferencia(req.getPrecioReferencia());
        i.setCategoria(cat);
        return ingredienteRepository.save(i);
    }

    @Transactional
    public void eliminar(Long id) {
        Ingrediente i = obtener(id);
        ingredienteRepository.delete(i);
    }
}
