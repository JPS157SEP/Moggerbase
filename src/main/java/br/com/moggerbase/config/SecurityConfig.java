package br.com.moggerbase.config;

import br.com.moggerbase.model.Usuario;
import br.com.moggerbase.repository.UsuarioRepository;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(autorizacao -> autorizacao
                        .requestMatchers("/", "/login", "/css/**", "/js/**", "/images/**", "/error")
                        .permitAll()
                        .requestMatchers(PathRequest.toH2Console()).hasRole("ADMINISTRADOR")
                        .requestMatchers("/minha-jornada/**").hasRole("USUARIO")
                        .requestMatchers("/questionario/listar").hasRole("ADMINISTRADOR")
                        .requestMatchers("/questionario/**").hasAnyRole("ADMINISTRADOR", "USUARIO")
                        .requestMatchers("/profissional/**")
                        .hasAnyRole("ADMINISTRADOR", "PROFISSIONAL_SAUDE")
                        .requestMatchers(
                                "/cadastros",
                                "/usuario/**",
                                "/aluno/**",
                                "/personal/**",
                                "/nutricionista/**",
                                "/psicologo/**",
                                "/fisioterapeuta/**",
                                "/responsavel/**",
                                "/parceiro/**")
                        .hasRole("ADMINISTRADOR")
                        .anyRequest().authenticated())
                .formLogin(login -> login
                        .loginPage("/login")
                        .usernameParameter("email")
                        .passwordParameter("senha")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?erro")
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?saiu")
                        .permitAll())
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers(PathRequest.toH2Console()))
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository usuarioRepository) {
        return email -> {
            Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Credenciais inválidas."));

            if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
                throw new UsernameNotFoundException("Credenciais inválidas.");
            }

            return User.withUsername(usuario.getEmail())
                    .password(usuario.getSenha())
                    .roles(usuario.getTipoUsuario().name())
                    .disabled(!usuario.isAtivo())
                    .build();
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
