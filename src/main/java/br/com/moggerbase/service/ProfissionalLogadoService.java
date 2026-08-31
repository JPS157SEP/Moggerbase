package br.com.moggerbase.service;

import br.com.moggerbase.model.AreaProfissional;
import br.com.moggerbase.repository.FisioterapeutaRepository;
import br.com.moggerbase.repository.NutricionistaRepository;
import br.com.moggerbase.repository.PersonalRepository;
import br.com.moggerbase.repository.PsicologoRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ProfissionalLogadoService {

    private final PersonalRepository personalRepository;
    private final NutricionistaRepository nutricionistaRepository;
    private final PsicologoRepository psicologoRepository;
    private final FisioterapeutaRepository fisioterapeutaRepository;

    public ProfissionalLogadoService(PersonalRepository personalRepository,
                                     NutricionistaRepository nutricionistaRepository,
                                     PsicologoRepository psicologoRepository,
                                     FisioterapeutaRepository fisioterapeutaRepository) {
        this.personalRepository = personalRepository;
        this.nutricionistaRepository = nutricionistaRepository;
        this.psicologoRepository = psicologoRepository;
        this.fisioterapeutaRepository = fisioterapeutaRepository;
    }

    public Optional<ProfissionalAutenticado> buscarPorEmail(String email) {
        var educador = personalRepository.findByEmailIgnoreCase(email);
        if (educador.isPresent()) {
            var profissional = educador.get();
            return Optional.of(new ProfissionalAutenticado(profissional.getNome(), profissional.getEmail(),
                    profissional.getCref(), AreaProfissional.EDUCACAO_FISICA, profissional.isAtivo()));
        }

        var nutricionista = nutricionistaRepository.findByEmailIgnoreCase(email);
        if (nutricionista.isPresent()) {
            var profissional = nutricionista.get();
            return Optional.of(new ProfissionalAutenticado(profissional.getNome(), profissional.getEmail(),
                    profissional.getCrn(), AreaProfissional.NUTRICAO, profissional.isAtivo()));
        }

        var psicologo = psicologoRepository.findByEmailIgnoreCase(email);
        if (psicologo.isPresent()) {
            var profissional = psicologo.get();
            return Optional.of(new ProfissionalAutenticado(profissional.getNome(), profissional.getEmail(),
                    profissional.getCrp(), AreaProfissional.PSICOLOGIA, profissional.isAtivo()));
        }

        var fisioterapeuta = fisioterapeutaRepository.findByEmailIgnoreCase(email);
        if (fisioterapeuta.isPresent()) {
            var profissional = fisioterapeuta.get();
            return Optional.of(new ProfissionalAutenticado(profissional.getNome(), profissional.getEmail(),
                    profissional.getCrefito(), AreaProfissional.FISIOTERAPIA, profissional.isAtivo()));
        }

        return Optional.empty();
    }
}
