package br.com.moggerbase.service;

import br.com.moggerbase.model.Nutricionista;
import br.com.moggerbase.repository.NutricionistaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NutricionistaService {

    private final NutricionistaRepository nutricionistaRepository;

    public NutricionistaService(NutricionistaRepository nutricionistaRepository) {
        this.nutricionistaRepository = nutricionistaRepository;
    }

    public List<Nutricionista> listarTodos() {
        return nutricionistaRepository.findAll();
    }

    public Nutricionista buscarPorId(Long id) {
        return nutricionistaRepository.findById(id).orElse(null);
    }

    public void salvar(Nutricionista nutricionista) {
        nutricionistaRepository.save(nutricionista);
    }

    public void excluir(Long id) {
        nutricionistaRepository.deleteById(id);
    }

    public boolean emailJaCadastrado(Nutricionista nutricionista) {
        for (Nutricionista cadastrado : nutricionistaRepository.findAll()) {
            boolean mesmoEmail = cadastrado.getEmail().equalsIgnoreCase(nutricionista.getEmail());
            boolean outroNutricionista = nutricionista.getId() == null
                    || !cadastrado.getId().equals(nutricionista.getId());

            if (mesmoEmail && outroNutricionista) {
                return true;
            }
        }

        return false;
    }

    public boolean crnJaCadastrado(Nutricionista nutricionista) {
        for (Nutricionista cadastrado : nutricionistaRepository.findAll()) {
            boolean mesmoCrn = cadastrado.getCrn().equalsIgnoreCase(nutricionista.getCrn());
            boolean outroNutricionista = nutricionista.getId() == null
                    || !cadastrado.getId().equals(nutricionista.getId());

            if (mesmoCrn && outroNutricionista) {
                return true;
            }
        }

        return false;
    }
}
