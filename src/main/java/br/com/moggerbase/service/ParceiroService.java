package br.com.moggerbase.service;

import br.com.moggerbase.model.Parceiro;
import br.com.moggerbase.repository.ParceiroRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ParceiroService {

    private final ParceiroRepository parceiroRepository;

    public ParceiroService(ParceiroRepository parceiroRepository) {
        this.parceiroRepository = parceiroRepository;
    }

    public List<Parceiro> listarTodos() {
        return parceiroRepository.findAll();
    }

    public Parceiro buscarPorId(Long id) {
        return parceiroRepository.findById(id).orElse(null);
    }

    public void salvar(Parceiro parceiro) {
        parceiroRepository.save(parceiro);
    }

    public void excluir(Long id) {
        parceiroRepository.deleteById(id);
    }

    public boolean emailJaCadastrado(Parceiro parceiro) {
        for (Parceiro cadastrado : parceiroRepository.findAll()) {
            boolean mesmoEmail = cadastrado.getEmail().equalsIgnoreCase(parceiro.getEmail());
            boolean outroParceiro = parceiro.getId() == null || !cadastrado.getId().equals(parceiro.getId());

            if (mesmoEmail && outroParceiro) {
                return true;
            }
        }

        return false;
    }

    public boolean cnpjJaCadastrado(Parceiro parceiro) {
        for (Parceiro cadastrado : parceiroRepository.findAll()) {
            boolean mesmoCnpj = cadastrado.getCnpj().equals(parceiro.getCnpj());
            boolean outroParceiro = parceiro.getId() == null || !cadastrado.getId().equals(parceiro.getId());

            if (mesmoCnpj && outroParceiro) {
                return true;
            }
        }

        return false;
    }
}
