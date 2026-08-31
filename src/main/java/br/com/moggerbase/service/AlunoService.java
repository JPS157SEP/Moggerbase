package br.com.moggerbase.service;

import br.com.moggerbase.model.Aluno;
import br.com.moggerbase.repository.AlunoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;

    public AlunoService(AlunoRepository alunoRepository) {
        this.alunoRepository = alunoRepository;
    }

    public List<Aluno> listarTodos() {
        return alunoRepository.findAll();
    }

    public Aluno buscarPorId(Long id) {
        return alunoRepository.findById(id).orElse(null);
    }

    public void salvar(Aluno aluno) {
        alunoRepository.save(aluno);
    }

    public void excluir(Long id) {
        alunoRepository.deleteById(id);
    }

    public boolean existeAlunoVinculadoAoResponsavel(Long responsavelLegalId) {
        return alunoRepository.existsByResponsavelLegalId(responsavelLegalId);
    }

    public boolean emailJaCadastrado(Aluno aluno) {
        for (Aluno alunoCadastrado : alunoRepository.findAll()) {
            boolean mesmoEmail = alunoCadastrado.getEmail().equalsIgnoreCase(aluno.getEmail());
            boolean outroAluno = aluno.getId() == null || !alunoCadastrado.getId().equals(aluno.getId());

            if (mesmoEmail && outroAluno) {
                return true;
            }
        }

        return false;
    }
}
