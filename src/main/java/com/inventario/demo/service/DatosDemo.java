package com.inventario.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.inventario.demo.interfaces.LocalRepository;
import com.inventario.demo.interfaces.RolRepository;
import com.inventario.demo.interfaces.UsuarioRepository;
import com.inventario.demo.modelo.Local;
import com.inventario.demo.modelo.Rol;
import com.inventario.demo.modelo.Usuario;

/**
 * Perfil demo: siembra un solo usuario administrador con credenciales
 * públicas (van en el cartel del login) y los dos locales.
 *
 * No usa los nombres reales de la tienda: la demo se publica en el portafolio.
 */
@Component
@Profile("demo")
public class DatosDemo implements CommandLineRunner {

	private final RolRepository rolRepository;
	private final UsuarioRepository usuarioRepository;
	private final LocalRepository localRepository;
	private final PasswordEncoder passwordEncoder;

	@Value("${DEMO_ADMIN_USER:admin}")
	private String adminUser;

	@Value("${DEMO_ADMIN_PASSWORD:admin123}")
	private String adminPassword;

	public DatosDemo(RolRepository rolRepository, UsuarioRepository usuarioRepository,
			LocalRepository localRepository, PasswordEncoder passwordEncoder) {
		this.rolRepository = rolRepository;
		this.usuarioRepository = usuarioRepository;
		this.localRepository = localRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(String... args) {
		Rol admin = rolRepository.findByNombreRol("ADMIN").orElseGet(() -> {
			Rol rol = new Rol();
			rol.setNombreRol("ADMIN");
			return rolRepository.save(rol);
		});
		if (usuarioRepository.findByUsuario(adminUser).isEmpty()) {
			Usuario usuario = new Usuario();
			usuario.setUsuario(adminUser);
			usuario.setClave(passwordEncoder.encode(adminPassword));
			usuario.setEstado(true);
			usuario.setRol(admin);
			usuarioRepository.save(usuario);
		}
		if (localRepository.count() > 0) {
			return;
		}
		crearLocal("UNIFORMES", "Uniformes", true);
		crearLocal("RELIGIOSOS", "Palacio de la Medalla Milagrosa", false);
	}

	private void crearLocal(String codigo, String nombre, boolean exigeTalla) {
		Local local = new Local();
		local.setCodigo(codigo);
		local.setNombre(nombre);
		local.setExigeTalla(exigeTalla);
		localRepository.save(local);
	}
}
