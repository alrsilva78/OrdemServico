/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.pmbr.ordemservico.entity.TipoLocal;

public interface TipoLocalRepository extends JpaRepository<TipoLocal, Long> {

    Page<TipoLocal> findByTplNomeContainingIgnoreCase(String nome, Pageable pageable);
    long countByTplNomeContainingIgnoreCase(String nome);

}
