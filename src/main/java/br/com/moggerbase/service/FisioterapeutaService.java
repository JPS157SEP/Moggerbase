package br.com.moggerbase.service;

import br.com.moggerbase.model.Fisioterapeuta;
import br.com.moggerbase.repository.FisioterapeutaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FisioterapeutaService {

    private final FisioterapeutaRepository fisioterapeutaRepository;

    public FisioterapeutaService(FisioterapeutaRepository fisioterapeutaRepository) {
        this.fisioterapeutaRepository = fisioterapeutaRepository;
    }

    public List<Fisioterapeuta> listarTodos() {
        return fisioterapeutaRepository.findAll();
    }

    public Fisioterapeuta buscarPorId(Long id) {
        return fisioterapeutaRepository.findById(id).orElse(null);
    }

    public void salvar(Fisioterapeuta fisioterapeuta) {
        fisioterapeutaRepository.save(fisioterapeuta);
    }

    public void excluir(Long id) {
        fisioterapeutaRepository.deleteById(id);
    }

    public boolean emailJaCadastrado(Fisioterapeuta fisioterapeuta) {
        for (Fisioterapeuta cadastrado : fisioterapeutaRepository.findAll()) {
            boolean mesmoEmail = cadastrado.getEmail().equalsIgnoreCase(fisioterapeuta.getEmail());
            boolean outroFisioterapeuta = fisioterapeuta.getId() == null
                    || !cadastrado.getId().equals(fisioterapeuta.getId());

            if (mesmoEmail && outroFisioterapeuta) {
                return true;
            }
        }
        return false;
    }

    public boolean crefitoJaCadastrado(Fisioterapeuta fisioterapeuta) {
        for (Fisioterapeuta cadastrado : fisioterapeutaRepository.findAll()) {
            boolean mesmoCrefito = cadastrado.getCrefito().equalsIgnoreCase(fisioterapeuta.getCrefito());
            boolean outroFisioterapeuta = fisioterapeuta.getId() == null
                    || !cadastrado.getId().equals(fisioterapeuta.getId());

            if (mesmoCrefito && outroFisioterapeuta) {
                return true;
            }
        }
        return false;
    }
}
