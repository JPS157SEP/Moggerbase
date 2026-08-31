package br.com.moggerbase.repository;

import br.com.moggerbase.model.AreaProfissional;
import br.com.moggerbase.model.PlanoIa;
import br.com.moggerbase.model.StatusPlano;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface PlanoIaRepository extends JpaRepository<PlanoIa, Long> {

    List<PlanoIa> findByAlunoIdOrderByDataGeracaoDesc(Long alunoId);

    List<PlanoIa> findByQuestionarioIdOrderByVersaoDescDataGeracaoDesc(Long questionarioId);

    List<PlanoIa> findByStatusIn(Collection<StatusPlano> status);

    List<PlanoIa> findByAreaProfissionalAndStatusIn(AreaProfissional area, Collection<StatusPlano> status);
}
