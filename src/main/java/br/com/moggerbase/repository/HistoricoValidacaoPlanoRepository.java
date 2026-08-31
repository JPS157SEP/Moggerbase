package br.com.moggerbase.repository;

import br.com.moggerbase.model.HistoricoValidacaoPlano;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoricoValidacaoPlanoRepository extends JpaRepository<HistoricoValidacaoPlano, Long> {

    List<HistoricoValidacaoPlano> findByPlanoIdOrderByDataHoraDesc(Long planoId);
}
