/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.controller;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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

import com.pmbr.ordemservico.dto.DefeitoApresentadoDto;
import com.pmbr.ordemservico.dto.PatrimonioDTO;
import com.pmbr.ordemservico.dto.TipoPatrimonioDTO;
import com.pmbr.ordemservico.entity.DefeitoApresentado;
import com.pmbr.ordemservico.entity.Local;
import com.pmbr.ordemservico.entity.Patrimonio;
import com.pmbr.ordemservico.entity.Secretaria;
import com.pmbr.ordemservico.entity.TipoPatrimonio;
import com.pmbr.ordemservico.entity.Usuario;
import com.pmbr.ordemservico.repository.DefeitoApresentadoRepository;
import com.pmbr.ordemservico.repository.LocalRepository;
import com.pmbr.ordemservico.repository.PatrimonioRepository;
import com.pmbr.ordemservico.repository.SecretariaRepository;
import com.pmbr.ordemservico.repository.TipoPatrimonioRepository;
import com.pmbr.ordemservico.security.repository.UsuarioRepository;
import com.pmbr.ordemservico.security.service.CookieService;
import com.pmbr.ordemservico.service.DefeitoApresentadoService;
import com.pmbr.ordemservico.service.PatrimonioService;
import com.pmbr.ordemservico.service.TipoPatrimonioService;

import jakarta.servlet.http.HttpServletRequest;

@Controller

public class PatrimonioController {


    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private PatrimonioService patrimonioService;
    @Autowired private TipoPatrimonioService tipoPatrimonioService;
    @Autowired private DefeitoApresentadoService defeitoApresentadoService;
    @Autowired private PatrimonioRepository patrimonioRepository;
    @Autowired private TipoPatrimonioRepository tipoPatrimonioRepository;
    @Autowired private LocalRepository localRepository;
    @Autowired private SecretariaRepository secretariaRepository;
    @Autowired private DefeitoApresentadoRepository defeitoApresentadoRepository;

     private static final int PAGE_SIZE = 10;



@GetMapping("/patrimonios")
public String patrimonios(Model model,
                          @RequestParam(defaultValue = "0") int page,
                          @RequestParam(name = "local", required = false) String local,
                          HttpServletRequest request) throws UnsupportedEncodingException {

    if (page < 0) page = 0;

    // Informações do usuário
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

    // Listagem paginada por local
    var patrimonios = patrimonioService.listarPaginadoPorLocal(page, PAGE_SIZE, local);
    int total = patrimonioService.totalPaginasPorLocal(PAGE_SIZE, local);

    // Ajusta página se estiver fora do limite
    if (page >= total && total > 0) {
        return "redirect:/patrimonios?page=" + (total - 1) +
                (local != null ? "&local=" + local : "");
    }

    List<String> locaisList = patrimonioService.buscarTodosLocais();

    model.addAttribute("patrimonios", patrimonios);
    model.addAttribute("locaisList", locaisList);
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", total);
    model.addAttribute("localPesquisa", local); // atributo usado no th:value do input

    // Gera lista de páginas para navegação
    List<Integer> paginas = gerarPaginacao(page, total);
    model.addAttribute("paginas", paginas);

    return "patrimonios";
}

/*******************************Novo Patrimônio********************************************** */
@GetMapping("/novoPatrimonio")
public String abrirFormularioNovoPatrimonio(Model model, HttpServletRequest request) throws UnsupportedEncodingException {
    // Captura o nome do usuário logado via cookie
    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    model.addAttribute("nome", nomeUsuario);

    // Tipos de Patrimônio (não precisa ordenar se quiser manter a ordem do banco)
    model.addAttribute("tiposPatrimonio", tipoPatrimonioRepository.findAllByOrderByTppNomeAsc());


    // Locais ordenados pelo nome
    List<Local> locaisOrdenados = localRepository.findAll()
                                   .stream()
                                   .sorted((l1, l2) -> l1.getLocNome().compareToIgnoreCase(l2.getLocNome()))
                                   .collect(Collectors.toList());
    model.addAttribute("locais", locaisOrdenados);

    // Secretarias ordenadas pelo nome
    List<Secretaria> secretariasOrdenadas = secretariaRepository.findAll()
                                   .stream()
                                   .sorted((s1, s2) -> s1.getSecNome().compareToIgnoreCase(s2.getSecNome()))
                                   .collect(Collectors.toList());
    model.addAttribute("secretarias", secretariasOrdenadas);

    // Retorna o HTML
    return "novoPatrimonio";
}


 @PostMapping("/salvarPatrimonio")
@ResponseBody
public ResponseEntity<?> salvarPatrimonio(@RequestBody Patrimonio patrimonio,
                                          HttpServletRequest request) throws UnsupportedEncodingException {
    if (patrimonio.getLocId() == null || 
        patrimonio.getSecId() == null || 
        patrimonio.getTppId() == null) {
        return ResponseEntity.badRequest()
                .body("Local, Secretaria e Tipo de Patrimônio são obrigatórios");
    }

    // 🔹 Verifica duplicidade de número de patrimônio no mesmo local
    if (patrimonio.getPatTombo() != null && 
        patrimonioRepository.existsByLocIdAndPatTombo(patrimonio.getLocId(), patrimonio.getPatTombo())) {
        return ResponseEntity.badRequest()
                .body("Já existe um patrimônio com este número neste local.");
    }

    // Captura usuário logado via cookie
    String usuarioIdStr = CookieService.getCookie(request, "usuarioId");
    Long usuarioId = null;
    if (usuarioIdStr != null && !usuarioIdStr.isEmpty()) {
        usuarioId = Long.parseLong(usuarioIdStr);
    }

    // Buscar nome do Local
    Local local = localRepository.findById(patrimonio.getLocId()).orElse(null);
    if (local != null) {
        patrimonio.setPatLocNome(local.getLocNome());
    }

    // Campos de auditoria
    patrimonio.setPatUsuarioInsercao(usuarioId);
    patrimonio.setPatDataInsercao(LocalDateTime.now());
    patrimonio.setPatUsuarioAlteracao(usuarioId);
    patrimonio.setPatDataAlteracao(LocalDateTime.now());

    patrimonioRepository.save(patrimonio);

    return ResponseEntity.ok("Patrimônio salvo com sucesso");
}

/***********************Editar Patrimonio*********************************** */

@GetMapping("/editarPatrimonio/{id}")
public String editarPatrimonio(@PathVariable("id") Long id,
                               Model model,
                               HttpServletRequest request) throws UnsupportedEncodingException {

    // Dados do usuário logado
    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    model.addAttribute("nome", nomeUsuario);

    // Patrimônio que será editado
    Optional<Patrimonio> optionalPatrimonio = patrimonioRepository.findById(id);

    if (optionalPatrimonio.isPresent()) {
        Patrimonio patrimonio = optionalPatrimonio.get();

        // Constrói o DTO
        PatrimonioDTO patrimonioDTO = new PatrimonioDTO(
            patrimonio.getPatId(),
            patrimonio.getPatTombo(),
            patrimonio.getPatDescricao(),
            patrimonio.getPatSituacao(),
            patrimonio.getPatUsuarioInsercao(),
            null,
            patrimonio.getPatDataInsercao(),
            patrimonio.getPatUsuarioAlteracao(),
            null,
            patrimonio.getPatDataAlteracao(),
            patrimonio.getTppId(),
            patrimonio.getLocId(),
            null,
            patrimonio.getSecId(),
            null
        );

        model.addAttribute("patrimonioDTO", patrimonioDTO);
        model.addAttribute("locais", localRepository.findAllByOrderByLocNomeAsc());
        model.addAttribute("tiposPatrimonio", tipoPatrimonioRepository.findAll());
        model.addAttribute("secretarias", secretariaRepository.findAll());

        return "editarPatrimonio";
    } else {
        return "redirect:/patrimonios";
    }
}

@PostMapping("/editarPatrimonio")
public String salvarPatrimonioEditado(@ModelAttribute PatrimonioDTO patrimonioDTO,
                                      HttpServletRequest request,
                                      RedirectAttributes redirectAttributes) throws UnsupportedEncodingException {

    Patrimonio patrimonio = patrimonioRepository.findById(patrimonioDTO.pat_id())
        .orElseThrow(() -> new IllegalArgumentException("Patrimônio não encontrado"));

    // Recupera id do usuário logado pelo cookie
    String idStr = CookieService.getCookie(request, "usuarioId");
    Long usuarioId = null;
    if (idStr != null && !idStr.isBlank()) {
        try {
            usuarioId = Long.parseLong(idStr);
        } catch (NumberFormatException e) {
            usuarioId = null;
        }
    }

    patrimonio.setPatTombo(patrimonioDTO.pat_tombo());
    patrimonio.setPatDescricao(patrimonioDTO.pat_descricao().toUpperCase());
    patrimonio.setPatSituacao(patrimonioDTO.pat_situacao());
    patrimonio.setTppId(patrimonioDTO.tpp_id());
    patrimonio.setLocId(patrimonioDTO.loc_id());
    patrimonio.setSecId(patrimonioDTO.sec_id());
    patrimonio.setPatUsuarioAlteracao(usuarioId);
    patrimonio.setPatDataAlteracao(LocalDateTime.now());

    patrimonioRepository.save(patrimonio);

    // VOLTEI para flash attribute, mas com uma lógica diferente
    redirectAttributes.addFlashAttribute("sucesso", true);
    
    return "redirect:/patrimonios";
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

/******************************Tipo Patrimonio************************************ 
 * @throws UnsupportedEncodingException */

@GetMapping("/tipoPatrimonio")
public String listarTipoPatrimonio(Model model,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(name = "nome", required = false) String nome,
                                   HttpServletRequest request) throws UnsupportedEncodingException {

    if (page < 0) page = 0;

    // Informações do usuário (igual ao /patrimonios)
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
        } catch (NumberFormatException e) {}
    }

    // normaliza o filtro (remove espaços nas bordas)
    String nomeFiltro = (nome == null || nome.isBlank()) ? null : nome.trim();

    // Listagem paginada (passa nomeFiltro)
    var lista = tipoPatrimonioService.listarPaginado(page, PAGE_SIZE, nomeFiltro);
    int total = tipoPatrimonioService.totalPaginas(PAGE_SIZE, nomeFiltro);

    // Ajusta página se estiver fora do limite (encode do nome para URL)
    if (page >= total && total > 0) {
        String encoded = "";
        if (nomeFiltro != null && !nomeFiltro.isEmpty()) {
            encoded = "&nome=" + URLEncoder.encode(nomeFiltro, StandardCharsets.UTF_8.toString());
        }
        return "redirect:/tipoPatrimonio?page=" + (total - 1) + encoded;
    }

    // datalist (opcional, melhora autocomplete)
    List<String> tiposPatrimoniosList = tipoPatrimonioService.buscarTodosNomes();
    model.addAttribute("tiposPatrimoniosList", tiposPatrimoniosList);

    model.addAttribute("tipoPatrimonios", lista);
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", total);
    model.addAttribute("nomePesquisa", nomeFiltro);

    List<Integer> paginas = gerarPaginacao(page, total);
    model.addAttribute("paginas", paginas);

    return "tipoPatrimonio";
}

/********************************Editar Tipo Patrimonio************************************** */

 @GetMapping("/editarTipoPatrimonio/{id}")
    public String editarTipoPatrimonio(@PathVariable("id") Long id,
                                       Model model,
                                       HttpServletRequest request) throws UnsupportedEncodingException {

        // Dados do usuário logado (nome para exibir no header)
        String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
        model.addAttribute("nome", nomeUsuario);

        Optional<TipoPatrimonio> optionalTipo = tipoPatrimonioRepository.findById(id);

        if (optionalTipo.isPresent()) {
            TipoPatrimonio tipoPatrimonio = optionalTipo.get();

            // Constrói o DTO
            TipoPatrimonioDTO dto = new TipoPatrimonioDTO();
            dto.setTppId(tipoPatrimonio.getTppId());
            dto.setTppNome(tipoPatrimonio.getTppNome());

            model.addAttribute("tipoPatrimonioDTO", dto);

            return "editarTipoPatrimonio"; 
        } else {
            return "redirect:/tipoPatrimonio"; 
        }
    }

    // POST – salva edição
    @PostMapping("/editarTipoPatrimonio")
    public String salvarTipoPatrimonioEditado(@ModelAttribute TipoPatrimonioDTO tipoPatrimonioDTO,
                                              RedirectAttributes redirectAttributes) {

        TipoPatrimonio tipoPatrimonio = tipoPatrimonioRepository.findById(tipoPatrimonioDTO.getTppId())
            .orElseThrow(() -> new IllegalArgumentException("Tipo de Patrimônio não encontrado"));

        tipoPatrimonio.setTppNome(tipoPatrimonioDTO.getTppNome().toUpperCase());

        tipoPatrimonioRepository.save(tipoPatrimonio);

        redirectAttributes.addFlashAttribute("sucesso", true);

        return "redirect:/tipoPatrimonio";
    }


/******************************************Novo Tipo Patrimônio************************************ */

@GetMapping("/novoTipoPatrimonio")
public String abrirFormularioNovoTipoPatrimonio(Model model, HttpServletRequest request) throws UnsupportedEncodingException {
    // Captura o nome do usuário logado via cookie
    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    model.addAttribute("nome", nomeUsuario);

    // Retorna o HTML do formulário
    model.addAttribute("tipoPatrimonioDTO", new TipoPatrimonioDTO());
    return "novoTipoPatrimonio"; // arquivo HTML que você vai criar
}

@PostMapping("/salvarTipoPatrimonio")
public String salvarTipoPatrimonio(@ModelAttribute TipoPatrimonioDTO tipoPatrimonioDTO,
                                   RedirectAttributes redirectAttributes,
                                   HttpServletRequest request) throws UnsupportedEncodingException {
    if (tipoPatrimonioDTO.getTppNome() == null || tipoPatrimonioDTO.getTppNome().isBlank()) {
        redirectAttributes.addFlashAttribute("erro", "O nome do Tipo de Patrimônio é obrigatório!");
        return "redirect:/novoTipoPatrimonio";
    }

    // Cria entidade TipoPatrimonio
    TipoPatrimonio tipoPatrimonio = new TipoPatrimonio();
    tipoPatrimonio.setTppNome(tipoPatrimonioDTO.getTppNome().toUpperCase());

    tipoPatrimonioRepository.save(tipoPatrimonio);

    redirectAttributes.addFlashAttribute("sucesso", true);
    return "redirect:/tipoPatrimonio"; // ou página que exibe lista
}

/***************************Defeito Apresentado***************************************** */

@GetMapping("/defeitoApresentado")
public String listarDefeitosApresentados(Model model,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(name = "nome", required = false) String nome,
                                        HttpServletRequest request) throws UnsupportedEncodingException {

    if (page < 0) page = 0;

    // informações do usuário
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
        } catch (NumberFormatException e) {}
    }

    String nomeFiltro = (nome == null || nome.isBlank()) ? null : nome.trim();

    Page<DefeitoApresentadoDto> pageDefeitos = defeitoApresentadoService.listarPaginado(page, PAGE_SIZE, nomeFiltro);
    int total = defeitoApresentadoService.totalPaginas(PAGE_SIZE, nomeFiltro);

    if (page >= total && total > 0) {
        String encoded = "";
        if (nomeFiltro != null && !nomeFiltro.isEmpty()) {
            encoded = "&nome=" + URLEncoder.encode(nomeFiltro, StandardCharsets.UTF_8.toString());
        }
        return "redirect:/defeitoApresentado?page=" + (total - 1) + encoded;
    }

    List<String> defeitosList = defeitoApresentadoService.buscarTodosNomes();
    model.addAttribute("defeitosApresentadosList", defeitosList);

    model.addAttribute("defeitosApresentados", pageDefeitos.getContent());
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", total);
    model.addAttribute("nomePesquisa", nomeFiltro);

    List<Integer> paginas = gerarPaginacao(page, total);
    model.addAttribute("paginas", paginas);

    return "defeitoApresentado"; 
}
/*******************************Editar Defeito Apresentado***************************** 
 * @throws UnsupportedEncodingException */

@GetMapping("/editarDefeitoApresentado/{id}")
public String editarDefeitoApresentado(@PathVariable("id") Long id,
                                       Model model,
                                       HttpServletRequest request) throws UnsupportedEncodingException {

    // Dados do usuário logado
    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    model.addAttribute("nome", nomeUsuario);

    Optional<DefeitoApresentado> optionalDefeito = defeitoApresentadoRepository.findById(id);

    if (optionalDefeito.isPresent()) {
        DefeitoApresentado defeito = optionalDefeito.get();

        // Constrói o DTO
        DefeitoApresentadoDto dto = new DefeitoApresentadoDto(defeito);

        model.addAttribute("defeitoApresentadoDTO", dto);

        return "editarDefeitoApresentado"; 
    } else {
        return "redirect:/defeitoApresentado"; 
    }
}

@PostMapping("/editarDefeitoApresentado")
public String salvarDefeitoApresentadoEditado(@ModelAttribute DefeitoApresentadoDto defeitoApresentadoDTO,
                                              RedirectAttributes redirectAttributes) {

    DefeitoApresentado defeito = defeitoApresentadoRepository.findById(defeitoApresentadoDTO.def_id())
        .orElseThrow(() -> new IllegalArgumentException("Defeito Apresentado não encontrado"));

    defeito.setDefNome(defeitoApresentadoDTO.def_nome().toUpperCase());

    defeitoApresentadoRepository.save(defeito);

    redirectAttributes.addFlashAttribute("sucesso", true);

    return "redirect:/defeitoApresentado";
}

/********************************Novo Defeito Apresentado***************** */
@Controller
public class DefeitoApresentadoController {

    @Autowired
    private DefeitoApresentadoRepository defeitoRepo;

    @GetMapping("/novoDefeitoApresentado")
    public String abrirFormularioNovoDefeito(Model model, HttpServletRequest request) throws UnsupportedEncodingException {
        String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
        model.addAttribute("nome", nomeUsuario);

        model.addAttribute("defeitoApresentadoDTO", new DefeitoApresentadoDto(null, ""));
        return "novoDefeitoApresentado"; 
    }

    @PostMapping("/salvarDefeitoApresentado")
    public String salvarDefeitoApresentado(@ModelAttribute DefeitoApresentadoDto defeitoApresentadoDTO,
                                           RedirectAttributes redirectAttributes,
                                           HttpServletRequest request) throws UnsupportedEncodingException {
        if (defeitoApresentadoDTO.def_nome() == null || defeitoApresentadoDTO.def_nome().isBlank()) {
            redirectAttributes.addFlashAttribute("erro", "O nome do Defeito Apresentado é obrigatório!");
            return "redirect:/novoDefeitoApresentado";
        }

        DefeitoApresentado defeito = new DefeitoApresentado();
        defeito.setDefNome(defeitoApresentadoDTO.def_nome().toUpperCase());

        defeitoRepo.save(defeito);

        redirectAttributes.addFlashAttribute("sucesso", true);
        return "redirect:/defeitoApresentado"; // página de listagem
    }
}

}





