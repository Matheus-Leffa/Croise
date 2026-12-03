package br.com.croise.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.croise.entity.Administradora;

public interface AdministradoraRepository extends JpaRepository<Administradora, Long> {

	Optional<Administradora> findByEmail(String email);
}
