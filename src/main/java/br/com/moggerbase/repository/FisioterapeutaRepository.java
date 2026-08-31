package br.com.moggerbase.repository;

import br.com.moggerbase.model.Fisioterapeuta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FisioterapeutaRepository extends JpaRepository<Fisioterapeuta, Long> {

    Optional<Fisioterapeuta> findByEmailIgnoreCase(String email);
}
