package br.com.moggerbase.repository;

import br.com.moggerbase.model.Nutricionista;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NutricionistaRepository extends JpaRepository<Nutricionista, Long> {

    Optional<Nutricionista> findByEmailIgnoreCase(String email);
}
