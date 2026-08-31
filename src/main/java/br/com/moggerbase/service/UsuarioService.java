package br.com.moggerbase.service;

import br.com.moggerbase.model.Usuario;
import br.com.moggerbase.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id).orElse(null);
        return usuario;
    }

    public Usuario salvar(Usuario usuario) {
        String novaSenha = usuario.getNovaSenha();

        if (novaSenha != null && !novaSenha.isBlank()) {
            usuario.setSenha(passwordEncoder.encode(novaSenha));
        } else if (usuario.getId() != null) {
            Usuario usuarioSalvo = buscarPorId(usuario.getId());

            if (usuarioSalvo != null) {
                usuario.setSenha(usuarioSalvo.getSenha());
            }
        }

        usuario.setNovaSenha(null);
        return usuarioRepository.save(usuario);
    }

    public void excluir(Long id) {
        usuarioRepository.deleteById(id);
    }

    public long contarUsuarios() {
        return usuarioRepository.count();
    }

    public boolean emailJaCadastrado(Usuario usuario) {
        List<Usuario> usuarios = usuarioRepository.findAll();

        for (Usuario usuarioCadastrado : usuarios) {
            boolean mesmoEmail = usuarioCadastrado.getEmail().equalsIgnoreCase(usuario.getEmail());
            boolean outroUsuario = usuario.getId() == null || !usuarioCadastrado.getId().equals(usuario.getId());

            if (mesmoEmail && outroUsuario) {
                return true;
            }
        }

        return false;
    }

    public boolean cpfJaCadastrado(Usuario usuario) {
        List<Usuario> usuarios = usuarioRepository.findAll();

        for (Usuario usuarioCadastrado : usuarios) {
            boolean mesmoCpf = usuarioCadastrado.getCpf().equals(usuario.getCpf());
            boolean outroUsuario = usuario.getId() == null || !usuarioCadastrado.getId().equals(usuario.getId());

            if (mesmoCpf && outroUsuario) {
                return true;
            }
        }

        return false;
    }
}
