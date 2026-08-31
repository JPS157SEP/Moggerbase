package br.com.moggerbase.service;

import br.com.moggerbase.model.Psicologo;
import br.com.moggerbase.repository.PsicologoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PsicologoService {

    private final PsicologoRepository psicologoRepository;

    public PsicologoService(PsicologoRepository psicologoRepository) {
        this.psicologoRepository = psicologoRepository;
    }

    public List<Psicologo> listarTodos() {
        return psicologoRepository.findAll();
    }

    public Psicologo buscarPorId(Long id) {
        return psicologoRepository.findById(id).orElse(null);
    }

    public void salvar(Psicologo psicologo) {
        psicologoRepository.save(psicologo);
    }

    public void excluir(Long id) {
        psicologoRepository.deleteById(id);
    }

    public boolean emailJaCadastrado(Psicologo psicologo) {
        for (Psicologo cadastrado : psicologoRepository.findAll()) {
            boolean mesmoEmail = cadastrado.getEmail().equalsIgnoreCase(psicologo.getEmail());
            boolean outroPsicologo = psicologo.getId() == null || !cadastrado.getId().equals(psicologo.getId());

            if (mesmoEmail && outroPsicologo) {
                return true;
            }
        }

        return false;
    }

    public boolean crpJaCadastrado(Psicologo psicologo) {
        for (Psicologo cadastrado : psicologoRepository.findAll()) {
            boolean mesmoCrp = cadastrado.getCrp().equalsIgnoreCase(psicologo.getCrp());
            boolean outroPsicologo = psicologo.getId() == null || !cadastrado.getId().equals(psicologo.getId());

            if (mesmoCrp && outroPsicologo) {
                return true;
            }
        }

        return false;
    }
}
