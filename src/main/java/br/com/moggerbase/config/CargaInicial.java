package br.com.moggerbase.config;

import br.com.moggerbase.model.Aluno;
import br.com.moggerbase.model.Personal;
import br.com.moggerbase.model.TipoUsuario;
import br.com.moggerbase.model.Usuario;
import br.com.moggerbase.repository.AlunoRepository;
import br.com.moggerbase.repository.PersonalRepository;
import br.com.moggerbase.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class CargaInicial implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final AlunoRepository alunoRepository;
    private final PersonalRepository personalRepository;
    private final PasswordEncoder passwordEncoder;
    private final String emailAdministrador;
    private final String senhaAdministrador;
    private final String emailAluno;
    private final String senhaAluno;
    private final String emailProfissional;
    private final String senhaProfissional;

    public CargaInicial(UsuarioRepository usuarioRepository,
                        AlunoRepository alunoRepository,
                        PersonalRepository personalRepository,
                        PasswordEncoder passwordEncoder,
                        @Value("${mogger.admin.email}") String emailAdministrador,
                        @Value("${mogger.admin.senha}") String senhaAdministrador,
                        @Value("${mogger.aluno.email}") String emailAluno,
                        @Value("${mogger.aluno.senha}") String senhaAluno,
                        @Value("${mogger.profissional.email}") String emailProfissional,
                        @Value("${mogger.profissional.senha}") String senhaProfissional) {
        this.usuarioRepository = usuarioRepository;
        this.alunoRepository = alunoRepository;
        this.personalRepository = personalRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailAdministrador = emailAdministrador;
        this.senhaAdministrador = senhaAdministrador;
        this.emailAluno = emailAluno;
        this.senhaAluno = senhaAluno;
        this.emailProfissional = emailProfissional;
        this.senhaProfissional = senhaProfissional;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            Usuario usuario = new Usuario();
            usuario.setNome("Ana Souza");
            usuario.setCpf("111.111.111-11");
            usuario.setEmail("ana@exemplo.com");
            usuario.setTelefone("(15) 99999-1111");
            usuario.setDataNascimento(LocalDate.of(2002, 5, 10));
            usuario.setCidade("Sorocaba");
            usuario.setEstado("SP");
            usuario.setTipoUsuario(TipoUsuario.USUARIO);
            usuario.setAtivo(true);

            usuarioRepository.save(usuario);
        }

        criarAdministradorSeNecessario();
        criarAlunoDemonstracaoSeNecessario();
        criarProfissionalDemonstracaoSeNecessario();
    }

    private void criarAdministradorSeNecessario() {
        Usuario administrador = usuarioRepository.findByEmailIgnoreCase(emailAdministrador).orElse(null);

        if (administrador == null) {
            administrador = new Usuario();
            administrador.setNome("Administrador MOGGER BASE");
            administrador.setCpf("000.000.000-00");
            administrador.setEmail(emailAdministrador);
            administrador.setTelefone("(15) 90000-0000");
            administrador.setDataNascimento(LocalDate.of(1990, 1, 1));
            administrador.setCidade("Sorocaba");
            administrador.setEstado("SP");
            administrador.setTipoUsuario(TipoUsuario.ADMINISTRADOR);
            administrador.setAtivo(true);
        }

        if (administrador.getSenha() == null || administrador.getSenha().isBlank()) {
            administrador.setSenha(passwordEncoder.encode(senhaAdministrador));
            usuarioRepository.save(administrador);
        }
    }

    private void criarAlunoDemonstracaoSeNecessario() {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailAluno).orElse(null);
        if (usuario == null) {
            usuario = new Usuario();
            usuario.setNome("Aluno Demonstração");
            usuario.setCpf("888.888.888-88");
            usuario.setEmail(emailAluno);
            usuario.setTelefone("(15) 98888-8888");
            usuario.setDataNascimento(LocalDate.of(2000, 8, 8));
            usuario.setCidade("Sorocaba");
            usuario.setEstado("SP");
            usuario.setTipoUsuario(TipoUsuario.USUARIO);
            usuario.setAtivo(true);
        }
        if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(senhaAluno));
            usuarioRepository.save(usuario);
        }

        if (alunoRepository.findByEmailIgnoreCase(emailAluno).isEmpty()) {
            Aluno aluno = new Aluno();
            aluno.setNome("Aluno Demonstração");
            aluno.setEmail(emailAluno);
            aluno.setTelefone("(15) 98888-8888");
            aluno.setDataNascimento(LocalDate.of(2000, 8, 8));
            aluno.setObjetivo("Condicionamento físico e saúde geral");
            aluno.setAtivo(true);
            alunoRepository.save(aluno);
        }
    }

    private void criarProfissionalDemonstracaoSeNecessario() {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailProfissional).orElse(null);
        if (usuario == null) {
            usuario = new Usuario();
            usuario.setNome("Educador Físico Demonstração");
            usuario.setCpf("999.999.999-99");
            usuario.setEmail(emailProfissional);
            usuario.setTelefone("(15) 99999-9999");
            usuario.setDataNascimento(LocalDate.of(1992, 9, 9));
            usuario.setCidade("Sorocaba");
            usuario.setEstado("SP");
            usuario.setTipoUsuario(TipoUsuario.PROFISSIONAL_SAUDE);
            usuario.setAtivo(true);
        }
        if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(senhaProfissional));
            usuarioRepository.save(usuario);
        }

        if (personalRepository.findByEmailIgnoreCase(emailProfissional).isEmpty()) {
            Personal profissional = new Personal();
            profissional.setNome("Educador Físico Demonstração");
            profissional.setEmail(emailProfissional);
            profissional.setCref("000000-G/SP");
            profissional.setEspecialidade("Condicionamento físico e treinamento funcional");
            profissional.setCidade("Sorocaba");
            profissional.setAtivo(true);
            personalRepository.save(profissional);
        }
    }
}
