package br.com.moggerbase.service;

import br.com.moggerbase.model.Aluno;
import br.com.moggerbase.model.QuestionarioAluno;
import br.com.moggerbase.repository.QuestionarioAlunoRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class QuestionarioAlunoService {

    private final QuestionarioAlunoRepository questionarioRepository;

    public QuestionarioAlunoService(QuestionarioAlunoRepository questionarioRepository) {
        this.questionarioRepository = questionarioRepository;
    }

    public QuestionarioAluno buscarPorId(Long id) {
        return questionarioRepository.findById(id).orElse(null);
    }

    public QuestionarioAluno buscarPorAluno(Long alunoId) {
        return questionarioRepository.findByAlunoId(alunoId).orElse(null);
    }

    public boolean existeParaAluno(Long alunoId) {
        return questionarioRepository.existsByAlunoId(alunoId);
    }

    public QuestionarioAluno prepararParaAluno(Aluno aluno) {
        return questionarioRepository.findByAlunoId(aluno.getId()).orElseGet(() -> {
            QuestionarioAluno questionario = new QuestionarioAluno();
            questionario.setAluno(aluno);
            return questionario;
        });
    }

    public QuestionarioAluno salvar(QuestionarioAluno questionario, Aluno aluno) {
        Optional<QuestionarioAluno> existente = questionarioRepository.findByAlunoId(aluno.getId());
        if (questionario.getId() == null && existente.isPresent()) {
            questionario.setId(existente.get().getId());
        }
        questionario.setAluno(aluno);
        return questionarioRepository.save(questionario);
    }
}
