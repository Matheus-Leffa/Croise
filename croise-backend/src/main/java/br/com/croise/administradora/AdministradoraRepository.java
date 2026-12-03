package br.com.croise.administradora;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AdministradoraRepository extends JpaRepository<Administradora, Long> {

	Optional<Administradora> findByEmail(String email);
}
