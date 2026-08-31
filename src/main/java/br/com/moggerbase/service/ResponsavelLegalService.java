package br.com.moggerbase.service;

import br.com.moggerbase.model.ResponsavelLegal;
import br.com.moggerbase.repository.ResponsavelLegalRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResponsavelLegalService {

    private final ResponsavelLegalRepository responsavelLegalRepository;

    public ResponsavelLegalService(ResponsavelLegalRepository responsavelLegalRepository) {
        this.responsavelLegalRepository = responsavelLegalRepository;
    }

    public List<ResponsavelLegal> listarTodos() {
        return responsavelLegalRepository.findAll();
    }

    public ResponsavelLegal buscarPorId(Long id) {
        return responsavelLegalRepository.findById(id).orElse(null);
    }

    public void salvar(ResponsavelLegal responsavelLegal) {
        responsavelLegalRepository.save(responsavelLegal);
    }

    public void excluir(Long id) {
        responsavelLegalRepository.deleteById(id);
    }

    public boolean emailJaCadastrado(ResponsavelLegal responsavelLegal) {
        for (ResponsavelLegal cadastrado : responsavelLegalRepository.findAll()) {
            boolean mesmoEmail = cadastrado.getEmail().equalsIgnoreCase(responsavelLegal.getEmail());
            boolean outroResponsavel = responsavelLegal.getId() == null
                    || !cadastrado.getId().equals(responsavelLegal.getId());

            if (mesmoEmail && outroResponsavel) {
                return true;
            }
        }
        return false;
    }

    public boolean cpfJaCadastrado(ResponsavelLegal responsavelLegal) {
        for (ResponsavelLegal cadastrado : responsavelLegalRepository.findAll()) {
            boolean mesmoCpf = cadastrado.getCpf().equals(responsavelLegal.getCpf());
            boolean outroResponsavel = responsavelLegal.getId() == null
                    || !cadastrado.getId().equals(responsavelLegal.getId());

            if (mesmoCpf && outroResponsavel) {
                return true;
            }
        }
        return false;
    }
}
