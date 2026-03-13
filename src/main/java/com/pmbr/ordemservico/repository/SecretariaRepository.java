/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.pmbr.ordemservico.entity.Secretaria;

public interface SecretariaRepository extends JpaRepository<Secretaria, Long> {

     Page<Secretaria> findBySecNomeContainingIgnoreCase(String nome, Pageable pageable);

    long countBySecNomeContainingIgnoreCase(String nome);

}
