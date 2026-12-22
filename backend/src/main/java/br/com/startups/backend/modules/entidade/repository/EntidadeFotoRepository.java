package br.com.startups.backend.modules.entidade.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.startups.backend.modules.entidade.entity.EntidadeFoto;

public interface EntidadeFotoRepository extends JpaRepository<EntidadeFoto, Integer> {
}
