package br.com.moggerbase.repository;

import br.com.moggerbase.model.Psicologo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PsicologoRepository extends JpaRepository<Psicologo, Long> {

    Optional<Psicologo> findByEmailIgnoreCase(String email);
}
