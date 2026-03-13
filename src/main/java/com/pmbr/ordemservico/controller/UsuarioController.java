/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.controller;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pmbr.ordemservico.dto.UsuarioDTO;
import com.pmbr.ordemservico.entity.Local;
import com.pmbr.ordemservico.entity.Usuario;
import com.pmbr.ordemservico.repository.LocalRepository;
import com.pmbr.ordemservico.security.repository.UsuarioRepository;
import com.pmbr.ordemservico.security.service.CookieService;
import com.pmbr.ordemservico.service.ContatoService;
import com.pmbr.ordemservico.service.UsuarioService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import jakarta.servlet.http.HttpServletRequest;


@Controller

public class UsuarioController {

    @Autowired UsuarioService usuarioService;
    @Autowired ContatoService contatoService;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private LocalRepository localRepository;


@GetMapping("/usuarios")
public String listarUsuarios(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(required = false) String nome,
        Model model,
        HttpServletRequest request) throws UnsupportedEncodingException {

    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    String idStr = CookieService.getCookie(request, "usuarioId");
    model.addAttribute("nome", nomeUsuario);

    // Adicionar nível e status do usuário ao model 
        if (idStr != null) {
        try {
            Long usuarioId = Long.parseLong(idStr);
            Usuario usuario = usuarioRepository.findByUsuId(usuarioId);
            if (usuario != null) {
                model.addAttribute("nivel", usuario.getUsuNivel());
                model.addAttribute("ativo", usuario.getUsuAtivo());
            }
        } catch (NumberFormatException e) {
            // logar erro se necessário
        }
    }

    List<UsuarioDTO> usuarios = usuarioService.listarPaginado(page, size, nome);
    int totalPages = usuarioService.totalPaginas(size, nome);
    List<Integer> paginas = gerarPaginacao(page, totalPages);

    model.addAttribute("usuarios", usuarios);
    model.addAttribute("nomesUsuariosList", usuarioService.buscarNomesUsuarios());
    model.addAttribute("nomePesquisa", nome);
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", totalPages);
    model.addAttribute("paginas", paginas);

    return "usuarios";
}
/**
 * 
 *@throws UnsupportedEncodingException *************************************************************************** */

@GetMapping("/editarUsuarios/{id}")
public String editarUsuario(@PathVariable("id") Long id,
                            Model model,
                            HttpServletRequest request) throws UnsupportedEncodingException {

    // Dados do usuário logado (via cookie)
    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    String idStr = CookieService.getCookie(request, "usuarioId");
    model.addAttribute("nome", nomeUsuario);

    if (idStr != null) {
        try {
            Long usuarioId = Long.parseLong(idStr);
            Usuario usuarioLogado = usuarioRepository.findByUsuId(usuarioId);
            if (usuarioLogado != null) {
                model.addAttribute("nivel", usuarioLogado.getUsuNivel());
                model.addAttribute("ativo", usuarioLogado.getUsuAtivo());
            }
        } catch (NumberFormatException e) {
           
        }
    }

    // Dados do usuário que será editado
    Optional<Usuario> optionalUsuario = usuarioRepository.findById(id);

    if (optionalUsuario.isPresent()) {
        Usuario usuario = optionalUsuario.get();

        String locNome = localRepository.findById(usuario.getLocId())
                                        .map(Local::getLocNome)
                                        .orElse("");

        UsuarioDTO usuarioDTO = new UsuarioDTO(usuario, locNome);

        model.addAttribute("usuarioDTO", usuarioDTO);
        model.addAttribute("locais", localRepository.findAll()); // lista de locais

        return "editarUsuarios";
    } else {
        return "redirect:/usuarios";
    }
}


@PostMapping("/editarUsuarios")
public String salvarUsuarioEditado(@ModelAttribute UsuarioDTO usuarioDTO, RedirectAttributes redirectAttributes) {

    // Busca o usuário atual no banco
    Usuario usuarioExistente = usuarioRepository.findById(usuarioDTO.usu_id())
        .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

    // Atualiza os dados
    usuarioExistente.setUsuNome(usuarioDTO.usu_nome());
    usuarioExistente.setUsuEmail(usuarioDTO.usu_email());
    usuarioExistente.setUsuNivel(usuarioDTO.usu_nivel());
    usuarioExistente.setUsuAtivo(usuarioDTO.usu_ativo());
    usuarioExistente.setLocId(usuarioDTO.loc_id());

    // Salva no banco
    usuarioRepository.save(usuarioExistente);

    // Adiciona mensagem de sucesso como flash attribute
    redirectAttributes.addFlashAttribute("sucesso", "editadoUsuarios");

    return "redirect:/usuarios";
}



 /*************************Paginação*********************************************/

    private List<Integer> gerarPaginacao(int paginaAtual, int totalPaginas) {
        List<Integer> paginas = new ArrayList<>();

        if (totalPaginas <= 10) {
            for (int i = 0; i < totalPaginas; i++) {
                paginas.add(i);
            }
        } else {
            paginas.add(0); // Primeira página sempre

            if (paginaAtual > 3) {
                paginas.add(-1); // "..."
            }

            int start = Math.max(1, paginaAtual - 1);
            int end = Math.min(totalPaginas - 2, paginaAtual + 1);

            for (int i = start; i <= end; i++) {
                paginas.add(i);
            }

            if (paginaAtual < totalPaginas - 4) {
                paginas.add(-1); // "..."
            }

            paginas.add(totalPaginas - 1); // Última página sempre
        }

        return paginas;
    }
/*****************************Contatos********************************* */

 @GetMapping("/contatos")
    public String listarContatos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String nome,
            Model model) {

        Page<UsuarioDTO> contatosPage = contatoService.listarContatos(page, size, nome);

        model.addAttribute("contatos", contatosPage.getContent());
        model.addAttribute("nomesContatosList", contatoService.buscarNomesContatos());
        model.addAttribute("nomePesquisa", nome);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", contatosPage.getTotalPages());
        model.addAttribute("paginas", gerarPaginacao(contatosPage.getTotalPages()));

        return "contatos";
    }

    private java.util.List<Integer> gerarPaginacao(int totalPages) {
        java.util.List<Integer> paginas = new java.util.ArrayList<>();
        for (int i = 0; i < totalPages; i++) {
            paginas.add(i);
        }
        return paginas;
    }

}
