package br.com.moggerbase.repository;

import br.com.moggerbase.model.Personal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonalRepository extends JpaRepository<Personal, Long> {

    Optional<Personal> findByEmailIgnoreCase(String email);
}
