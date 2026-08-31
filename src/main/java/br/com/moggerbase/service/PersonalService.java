package br.com.moggerbase.service;

import br.com.moggerbase.model.Personal;
import br.com.moggerbase.repository.PersonalRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PersonalService {

    private final PersonalRepository personalRepository;

    public PersonalService(PersonalRepository personalRepository) {
        this.personalRepository = personalRepository;
    }

    public List<Personal> listarTodos() {
        return personalRepository.findAll();
    }

    public Personal buscarPorId(Long id) {
        return personalRepository.findById(id).orElse(null);
    }

    public void salvar(Personal personal) {
        personalRepository.save(personal);
    }

    public void excluir(Long id) {
        personalRepository.deleteById(id);
    }

    public boolean emailJaCadastrado(Personal personal) {
        for (Personal cadastrado : personalRepository.findAll()) {
            boolean mesmoEmail = cadastrado.getEmail().equalsIgnoreCase(personal.getEmail());
            boolean outroPersonal = personal.getId() == null || !cadastrado.getId().equals(personal.getId());

            if (mesmoEmail && outroPersonal) {
                return true;
            }
        }

        return false;
    }

    public boolean crefJaCadastrado(Personal personal) {
        for (Personal cadastrado : personalRepository.findAll()) {
            boolean mesmoCref = cadastrado.getCref().equalsIgnoreCase(personal.getCref());
            boolean outroPersonal = personal.getId() == null || !cadastrado.getId().equals(personal.getId());

            if (mesmoCref && outroPersonal) {
                return true;
            }
        }

        return false;
    }
}
