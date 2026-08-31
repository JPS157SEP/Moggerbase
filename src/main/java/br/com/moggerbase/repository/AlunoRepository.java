package br.com.moggerbase.repository;

import br.com.moggerbase.model.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    boolean existsByResponsavelLegalId(Long responsavelLegalId);

    Optional<Aluno> findByEmailIgnoreCase(String email);
}
