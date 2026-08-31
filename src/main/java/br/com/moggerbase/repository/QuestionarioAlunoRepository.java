package br.com.moggerbase.repository;

import br.com.moggerbase.model.QuestionarioAluno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QuestionarioAlunoRepository extends JpaRepository<QuestionarioAluno, Long> {

    Optional<QuestionarioAluno> findByAlunoId(Long alunoId);

    boolean existsByAlunoId(Long alunoId);
}
