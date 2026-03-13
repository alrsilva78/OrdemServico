/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.controller;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.pmbr.ordemservico.repository.LocalRepository;
import com.pmbr.ordemservico.repository.SecretariaRepository;
import com.pmbr.ordemservico.repository.TipoLocalRepository;
import com.pmbr.ordemservico.security.repository.UsuarioRepository;
import com.pmbr.ordemservico.security.service.CookieService;
import com.pmbr.ordemservico.service.LocalService;
import com.pmbr.ordemservico.service.SecretariaService;
import com.pmbr.ordemservico.service.TipoLocalService;
import com.pmbr.ordemservico.dto.LocalDTO;
import com.pmbr.ordemservico.dto.SecretariaDTO;
import com.pmbr.ordemservico.dto.TipoLocalDTO;
import com.pmbr.ordemservico.entity.Local;
import com.pmbr.ordemservico.entity.Secretaria;
import com.pmbr.ordemservico.entity.TipoLocal;
import com.pmbr.ordemservico.entity.Usuario;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class LocaisController {

    private static final int PAGE_SIZE = 9;

    @Autowired private LocalService localService;
    @Autowired private TipoLocalRepository tipoLocalRepository;
    @Autowired private SecretariaRepository secretariaRepository;
    @Autowired private LocalRepository localRepository;
    @Autowired private TipoLocalService tipoLocalService;
     @Autowired private UsuarioRepository usuarioRepository;
     @Autowired private SecretariaService secretariaService;


    @GetMapping("/locais")
    public String locais(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(name = "local", required = false) String local,
                         HttpServletRequest request) throws UnsupportedEncodingException {

        if (page < 0) page = 0;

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

        var locais = localService.listarPaginado(page, PAGE_SIZE, local);
        int total = localService.totalPaginas(PAGE_SIZE, local);

        if (page >= total && total > 0)
            return "redirect:/locais?page=" + (total - 1) +
                   (local != null ? "&local=" + local : "");

        List<String> locaisList = localService.buscarNomesLocais();

        model.addAttribute("locais", locais);
        model.addAttribute("locaisList", locaisList);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", total);
        model.addAttribute("localPesquisa", local);

        // ✅ Adiciona a lista de páginas truncadas para o template
        List<Integer> paginas = gerarPaginacao(page, total);
        model.addAttribute("paginas", paginas);

        return "locais";
    }
    /*******************************Editar Local********************************************* */
    @GetMapping("/editarLocal/{id}")
    public String editarLocal(@PathVariable("id") Long id,
                          Model model,
                          HttpServletRequest request) throws UnsupportedEncodingException {

    // Dados do usuário logado (via cookie)
    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    model.addAttribute("nome", nomeUsuario);

    // Local que será editado
    Optional<Local> optionalLocal = localRepository.findById(id);

    if (optionalLocal.isPresent()) {
        Local local = optionalLocal.get();

        LocalDTO localDTO = new LocalDTO();
        localDTO.setLoc_id(local.getLocId());
        localDTO.setLoc_nome(local.getLocNome());
        localDTO.setLoc_diretoria(local.getLocDiretoria());
        localDTO.setLoc_endereco(local.getLocEndereco());
        localDTO.setLoc_telefone(local.getLocTelefone());
        localDTO.setLoc_celular(local.getLocCelular());
        localDTO.setTpl_id(local.getTplId());
        localDTO.setSec_id(local.getSecId());

        model.addAttribute("localDTO", localDTO);
        model.addAttribute("tiposLocais", tipoLocalRepository.findAll());
        model.addAttribute("secretarias", secretariaRepository.findAll());

        return "editarLocal";
    } else {
        return "redirect:/locais";
    }
}

@PostMapping("/editarLocal")
public String salvarLocalEditado(@ModelAttribute LocalDTO localDTO, RedirectAttributes redirectAttributes) {
    Local local = localRepository.findById(localDTO.getLoc_id())
        .orElseThrow(() -> new IllegalArgumentException("Local não encontrado"));

    local.setLocNome(localDTO.getLoc_nome().toUpperCase());
    local.setLocDiretoria(localDTO.getLoc_diretoria().toUpperCase());
    local.setLocEndereco(localDTO.getLoc_endereco().toUpperCase());
    local.setLocTelefone(localDTO.getLoc_telefone());
    local.setLocCelular(localDTO.getLoc_celular());
    local.setTplId(localDTO.getTpl_id());
    local.setSecId(localDTO.getSec_id());

    localRepository.save(local);

    // Adiciona flash attribute
    redirectAttributes.addFlashAttribute("sucesso", "editadoLocais");

    return "redirect:/locais";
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

    /**************************Novo Local*********************************** */

@GetMapping("/novoLocal")
public String abrirFormularioNovoLocal(Model model, HttpServletRequest request) throws UnsupportedEncodingException {
    // Captura o nome do usuário logado via cookie
    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    model.addAttribute("nome", nomeUsuario);

    model.addAttribute("tiposLocal", tipoLocalRepository.findAll());
    model.addAttribute("secretarias", secretariaRepository.findAll());
    return "novoLocal";
}

@PostMapping("/salvarLocal")
public ResponseEntity<?> salvarLocal(@RequestBody Local local) {
    if (local.getSecId() == null || local.getTplId() == null) {
        return ResponseEntity.badRequest().body("SecId e TplId são obrigatórios");
    }

    localRepository.save(local);
    return ResponseEntity.ok("Local salvo com sucesso");
}

/*********************************Tipo Local************************************************** */
 
@GetMapping("/tipoLocal")
public String listarTipoLocais(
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

    List<TipoLocalDTO> tiposLocais = tipoLocalService.listarPaginado(page, size, nome);
    int totalPages = tipoLocalService.totalPaginas(size, nome);
    List<Integer> paginas = gerarPaginacao(page, totalPages);

    model.addAttribute("tiposLocais", tiposLocais);
    model.addAttribute("tiposNomesList", tipoLocalService.buscarNomesTipos());
    model.addAttribute("nomePesquisa", nome);
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", totalPages);
    model.addAttribute("paginas", paginas);

    return "tipoLocal";
}

/**************************************Editar Tipo Local************************************************* */

@GetMapping("/editarTipoLocal/{id}")
public String editarTipoLocal(@PathVariable("id") Long id, Model model, HttpServletRequest request) throws UnsupportedEncodingException {

    // Nome do usuário logado
    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    model.addAttribute("nome", nomeUsuario);

    // Busca TipoLocal pelo ID
    Optional<TipoLocal> optionalTipoLocal = tipoLocalRepository.findById(id);
    if (optionalTipoLocal.isPresent()) {
        TipoLocal tipoLocal = optionalTipoLocal.get();

        TipoLocalDTO tipoLocalDTO = new TipoLocalDTO();
        tipoLocalDTO.setTpl_id(tipoLocal.getTplId());
        tipoLocalDTO.setTpl_nome(tipoLocal.getTplNome());

        model.addAttribute("tipoLocalDTO", tipoLocalDTO);
        return "editarTipoLocal";
    } else {
        return "redirect:/tipoLocal";
    }
}


@PostMapping("/editarTipoLocal")
@ResponseBody
public ResponseEntity<String> salvarTipoLocalEditado(@ModelAttribute TipoLocalDTO tipoLocalDTO) {
    TipoLocal tipoLocal = tipoLocalRepository.findById(tipoLocalDTO.getTpl_id())
            .orElseThrow(() -> new IllegalArgumentException("TipoLocal não encontrado"));

    tipoLocal.setTplNome(tipoLocalDTO.getTpl_nome().toUpperCase());
    tipoLocalRepository.save(tipoLocal);

    return ResponseEntity.ok("TipoLocal editado com sucesso!");
}


/***************************************Novo Tipo Local*********************************************************** */

@Controller
public class TipoLocalController {

    @GetMapping("/novoTipoLocal")
    public String abrirFormularioNovoTipoLocal(Model model, HttpServletRequest request) throws UnsupportedEncodingException {
        // Nome do usuário logado
        String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
        model.addAttribute("nome", nomeUsuario);

        // Apenas prepara o objeto DTO para o formulário
        model.addAttribute("tipoLocal", new TipoLocalDTO());

        return "novoTipoLocal";
    }

@PostMapping("/salvarNovoTipoLocal")
public ResponseEntity<?> salvarNovoTipoLocal(@RequestBody TipoLocalDTO dto) {
    if (dto.getTpl_nome() == null || dto.getTpl_nome().isBlank()) {
        return ResponseEntity.badRequest().body("O campo Nome do Tipo Local é obrigatório.");
    }

    TipoLocal tipoLocal = new TipoLocal();
    tipoLocal.setTplNome(dto.getTpl_nome().toUpperCase());
    tipoLocalRepository.save(tipoLocal);

    return ResponseEntity.ok("Tipo Local salvo com sucesso");
}
}

/***************************************Secretarias********************************************************** */

 @GetMapping("/secretarias")
    public String listarSecretarias(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String nome,
            Model model,
            HttpServletRequest request) throws UnsupportedEncodingException {

        String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
        String idStr = CookieService.getCookie(request, "usuarioId");
        model.addAttribute("nome", nomeUsuario);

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

        List<SecretariaDTO> secretarias = secretariaService.listarPaginado(page, size, nome);
        int totalPages = secretariaService.totalPaginas(size, nome);
        List<Integer> paginas = gerarPaginacao(page, totalPages);

        model.addAttribute("secretarias", secretarias);
        model.addAttribute("secretariasNomesList", secretariaService.buscarNomesSecretarias());
        model.addAttribute("nomePesquisa", nome);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("paginas", paginas);

        return "secretarias"; // novo HTML
    }

/***************************Editar Secretarias******************************************************************** */

@GetMapping("/editarSecretarias/{id}")
public String editarSecretaria(@PathVariable("id") Long id, Model model, HttpServletRequest request) throws UnsupportedEncodingException {

    // Nome do usuário logado
    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    model.addAttribute("nome", nomeUsuario);

    // Busca Secretaria pelo ID
    Optional<Secretaria> optionalSecretaria = secretariaRepository.findById(id);
    if (optionalSecretaria.isPresent()) {
        Secretaria secretaria = optionalSecretaria.get();

        SecretariaDTO secretariaDTO = new SecretariaDTO(secretaria);
        model.addAttribute("secretariaDTO", secretariaDTO);

        return "editarSecretarias";
    } else {
        return "redirect:/secretarias"; // volta para listagem de secretarias
    }
}

@PostMapping("/editarSecretarias")
@ResponseBody
public ResponseEntity<String> salvarSecretariaEditada(@ModelAttribute SecretariaDTO secretariaDTO) {
    try {
        Secretaria secretaria = secretariaRepository.findById(secretariaDTO.sec_id())
                .orElseThrow(() -> new IllegalArgumentException("Secretaria não encontrada"));

        secretaria.setSecNome(secretariaDTO.sec_nome().toUpperCase());
        secretariaRepository.save(secretaria);

        return ResponseEntity.ok("Secretaria editada com sucesso!");
    } catch (Exception e) {
        return ResponseEntity.badRequest().body("Erro ao salvar Secretaria: " + e.getMessage());
    }
}


/***************************************Nova Secretaria************************************************************** */

@Controller
public class SecretariaController {

    @GetMapping("/novaSecretaria")
    public String abrirFormularioNovaSecretaria(Model model, HttpServletRequest request) throws UnsupportedEncodingException {
        // Nome do usuário logado
        String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
        model.addAttribute("nome", nomeUsuario);

        // Apenas prepara o objeto DTO para o formulário
        model.addAttribute("secretaria", new SecretariaDTO(null, ""));

        return "novaSecretaria";
    }

    @PostMapping("/salvarNovaSecretaria")
    public ResponseEntity<?> salvarNovaSecretaria(@RequestBody SecretariaDTO dto) {
        if (dto.sec_nome() == null || dto.sec_nome().isBlank()) {
            return ResponseEntity.badRequest().body("O campo Nome da Secretaria é obrigatório.");
        }

        Secretaria secretaria = new Secretaria();
        secretaria.setSecNome(dto.sec_nome().toUpperCase());
        secretariaRepository.save(secretaria);

        return ResponseEntity.ok("Secretaria salva com sucesso");
    }


}


}
