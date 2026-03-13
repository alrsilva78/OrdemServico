/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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

import com.pmbr.ordemservico.dto.OrdemServicoDTO;
import com.pmbr.ordemservico.entity.DefeitoApresentado;
import com.pmbr.ordemservico.entity.Local;
import com.pmbr.ordemservico.entity.OrdemServico;
import com.pmbr.ordemservico.entity.Patrimonio;
import com.pmbr.ordemservico.entity.Secretaria;
import com.pmbr.ordemservico.entity.Usuario;
import com.pmbr.ordemservico.repository.DefeitoApresentadoRepository;
import com.pmbr.ordemservico.repository.LocalRepository;
import com.pmbr.ordemservico.repository.OrdemEmLaboratorioRepository;
import com.pmbr.ordemservico.repository.OrdemEmServicoRepository;
import com.pmbr.ordemservico.repository.OrdemServicoAbertaRepository;
import com.pmbr.ordemservico.repository.OrdemServicoAvaliacaoRepository;
import com.pmbr.ordemservico.repository.OrdemServicoFinalizadaRepository;
import com.pmbr.ordemservico.repository.OrdemServicoRepository;
import com.pmbr.ordemservico.repository.PatrimonioRepository;
import com.pmbr.ordemservico.repository.SecretariaRepository;
import com.pmbr.ordemservico.security.repository.UsuarioRepository;
import com.pmbr.ordemservico.security.service.CookieService;
import com.pmbr.ordemservico.service.OrdemServicoService;

import jakarta.servlet.http.HttpServletRequest;

import com.pmbr.ordemservico.service.OrdemServicoAbertaService;
import com.pmbr.ordemservico.service.OrdemServicoAvaliacaoService;
import com.pmbr.ordemservico.service.OrdemEmLaboratorioService;
import com.pmbr.ordemservico.service.OrdemEmServicoService;
import com.pmbr.ordemservico.service.OrdemServicoFinalizadaService;




import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;


@Controller
public class OrdemServicoController {

    @Autowired private OrdemServicoService            geralService;
    @Autowired private OrdemServicoAbertaService      abertaService;
    @Autowired private OrdemEmServicoService          emServicoService;
    @Autowired private OrdemServicoFinalizadaService  finalizadaService;
    @Autowired private OrdemServicoAvaliacaoService  avaliacaoService;
    @Autowired private OrdemEmLaboratorioService  ordemEmLaboratorioService;

    @Autowired private OrdemServicoRepository         repo;
    @Autowired private LocalRepository localRepository;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private PatrimonioRepository patrimonioRepository;
    @Autowired private DefeitoApresentadoRepository defeitoRepository;
    @Autowired private SecretariaRepository secretariaRepository;
    @Autowired private OrdemServicoAbertaRepository ordemServicoAbertaRepository;
    @Autowired private OrdemEmServicoRepository ordemEmServicoRepository;
    @Autowired private OrdemEmLaboratorioRepository ordemEmLaboratorioRepository;
    @Autowired private OrdemServicoAvaliacaoRepository ordemServicoAvaliacaoRepository;
    @Autowired private OrdemServicoFinalizadaRepository ordemServicoFinalizadaRepository;



    private static final int PAGE_SIZE = 10;

    /* ------------ util --------------- */
    private void preparar(Model m, List<OrdemServicoDTO> ordens,
                          int page, int total, String local) {
        m.addAttribute("locais", repo.findAllLocais());
        m.addAttribute("ordens", ordens);
        m.addAttribute("currentPage", page);
        m.addAttribute("totalPages", total);
        m.addAttribute("localPesquisa", local);
    }

    /* ------------ geral -------------- */
@GetMapping("/home")
public String home(Model model,
                   @RequestParam(defaultValue = "0") int page,
                   @RequestParam(name = "local", required = false) String local,
                   HttpServletRequest request) throws UnsupportedEncodingException {

    if (page < 0) page = 0;

    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    String idStr = CookieService.getCookie(request, "usuarioId");

    model.addAttribute("nome", nomeUsuario);

    if (idStr != null) {
        try {
            Long usuarioId = Long.parseLong(idStr);
            Usuario usuario = usuarioRepository.findByUsuId(usuarioId); // AQUI está a correção
            if (usuario != null) {
                model.addAttribute("nivel", usuario.getUsuNivel());
                model.addAttribute("ativo", usuario.getUsuAtivo());
            }
        } catch (NumberFormatException e) {
            // logar erro se necessário
        }
    }

    var ordens = geralService.listarPaginado(page, PAGE_SIZE, local);
    int total = geralService.totalPaginas(PAGE_SIZE, local);

    if (page >= total && total > 0)
        return "redirect:/home?page=" + (total - 1) +
                (local != null ? "&local=" + local : "");

    preparar(model, ordens, page, total, local);
    return "home";
}

    /* ------------ abertas ------------ */
@GetMapping("/osAberta")
public String abertas(Model model,
                      @RequestParam(defaultValue = "0") int page,
                      @RequestParam(name = "local", required = false) String local,
                      HttpServletRequest request) throws UnsupportedEncodingException {

    if (page < 0) page = 0;

    // Obter nome do usuário do cookie
    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    String idStr = CookieService.getCookie(request, "usuarioId");

    model.addAttribute("nome", nomeUsuario);

    Usuario usuario = null;

    // Adicionar nível e status do usuário ao model 
    if (idStr != null) {
        try {
            Long usuarioId = Long.parseLong(idStr);
            usuario = usuarioRepository.findByUsuId(usuarioId);
            if (usuario != null) {
                model.addAttribute("nivel", usuario.getUsuNivel());
                model.addAttribute("ativo", usuario.getUsuAtivo());
            }
        } catch (NumberFormatException e) {
            // logar erro se necessário
        }
    }

    List<OrdemServicoDTO> ordens;
    int total;

    if (usuario != null && usuario.getUsuNivel() == 3) {
        // 🔒 Usuário nível 3 só vê OS do seu loc_id
        Long locId = usuario.getLocId();
        ordens = abertaService.listarPaginadoPorLocId(page, PAGE_SIZE, locId);
        total  = abertaService.totalPaginasPorLocId(PAGE_SIZE, locId);

        preparar(model, ordens, page, total, null);

        // -------- CONTADORES RESTRITOS AO LOCAL --------
        long totalAbertas     = ordemServicoAbertaRepository.countByStatusAndLocId(1, locId);
        long totalEmServico   = ordemEmServicoRepository.countByStatusAndLocId(2, locId);
        long totalLaboratorio = ordemEmLaboratorioRepository.countByStatusAndLocId(5, locId);
        long totalEmAvaliacao = ordemServicoAvaliacaoRepository.countByStatusAndLocId(4, locId);
        long totalFinalizadas = ordemServicoFinalizadaRepository.countByStatusAndLocId(3, locId);
        long totalTodas       = repo.countByLocId(locId);

        model.addAttribute("totalAbertas", totalAbertas);
        model.addAttribute("totalEmServico", totalEmServico);
        model.addAttribute("totalLaboratorio", totalLaboratorio);
        model.addAttribute("totalEmAvaliacao", totalEmAvaliacao);
        model.addAttribute("totalFinalizadas", totalFinalizadas);
        model.addAttribute("totalTodas", totalTodas);

    } else {
        // ✅ Demais usuários usam filtro normal (local nome, opcional)
        ordens = abertaService.listarPaginado(page, PAGE_SIZE, local);
        total  = abertaService.totalPaginas(PAGE_SIZE, local);

        if (page >= total && total > 0)
            return "redirect:/osAberta?page=" + (total - 1) +
                   (local != null ? "&local=" + local : "");

        preparar(model, ordens, page, total, local);

        // -------- CONTADORES GERAIS --------
        long totalAbertas     = ordemServicoAbertaRepository.countByStatus(1);
        long totalEmServico   = ordemEmServicoRepository.countByStatus(2);
        long totalLaboratorio = ordemEmLaboratorioRepository.countByStatus(5);
        long totalEmAvaliacao = ordemServicoAvaliacaoRepository.countByStatus(4);
        long totalFinalizadas = ordemServicoFinalizadaRepository.countByStatus(3);
        long totalTodas       = repo.countAll();

        model.addAttribute("totalAbertas", totalAbertas);
        model.addAttribute("totalEmServico", totalEmServico);
        model.addAttribute("totalLaboratorio", totalLaboratorio);
        model.addAttribute("totalEmAvaliacao", totalEmAvaliacao);
        model.addAttribute("totalFinalizadas", totalFinalizadas);
        model.addAttribute("totalTodas", totalTodas);
    }

    // Adiciona a lista de páginas truncadas para o template
    List<Integer> paginas = gerarPaginacao(page, total);
    model.addAttribute("paginas", paginas);

    return "osAberta";
}

    /* ------------ em serviço --------- */
   @GetMapping("/osEmServico")
public String emServico(Model model,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(name = "local", required = false) String local,
                        @RequestParam(name = "externo", required = false) Boolean externo,
                        HttpServletRequest request) throws UnsupportedEncodingException {

    if (page < 0) page = 0;

    // Obter nome do usuário do cookie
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

    /* ======================================================
       🔹 NOVO BLOCO — Filtro com “Externo”
       ====================================================== */
    List<OrdemServicoDTO> ordens;
    int total;

    if (externo != null && externo) {
        // Filtra somente OS externas
        ordens = emServicoService.listarPaginadoExterno(page, PAGE_SIZE, local, true);
        total = emServicoService.totalPaginasExterno(PAGE_SIZE, local, true);
    } else {
        // Lista normal (todas em serviço)
        ordens = emServicoService.listarPaginado(page, PAGE_SIZE, local);
        total = emServicoService.totalPaginas(PAGE_SIZE, local);
    }

    // Verifica se a página solicitada existe
    if (page >= total && total > 0)
        return "redirect:/osEmServico?page=" + (total - 1) +
               (local != null ? "&local=" + local : "") +
               ((externo != null && externo) ? "&externo=true" : "");

    // Prepara dados comuns do model
    preparar(model, ordens, page, total, local);

    // ✅ Adiciona a lista de páginas truncadas para o template
    List<Integer> paginas = gerarPaginacao(page, total);
    model.addAttribute("paginas", paginas);

    // ✅ Mantém o valor do filtro de pesquisa
    model.addAttribute("localPesquisa", local);
    model.addAttribute("externoFiltro", externo != null && externo);

    /*************************** Contadores ********************************/
    long totalAbertas = ordemServicoAbertaRepository.countByStatus(1); // status 1 = abertas
    model.addAttribute("totalAbertas", totalAbertas);

    long totalEmServico = ordemEmServicoRepository.countByStatus(2); // status 2 = Em Serviço
    model.addAttribute("totalEmServico", totalEmServico);

    long totalLaboratorio = ordemEmLaboratorioRepository.countByStatus(5); // status 5 = Em Laboratório
    model.addAttribute("totalLaboratorio", totalLaboratorio);

    long totalEmAvaliacao = ordemServicoAvaliacaoRepository.countByStatus(4); // status 4 = Em Avaliação
    model.addAttribute("totalEmAvaliacao", totalEmAvaliacao);

    long totalFinalizadas = ordemServicoFinalizadaRepository.countByStatus(3); // status 3 = Finalizadas
    model.addAttribute("totalFinalizadas", totalFinalizadas);

    long totalTodas = repo.countAll();
    model.addAttribute("totalTodas", totalTodas);

    return "osEmServico";
}

    /* ------------ em Laboratório --------- */

    @GetMapping("/osEmLaboratorio")
public String emLaboratorio(Model model,
                            @RequestParam(defaultValue = "0") int page,
                            @RequestParam(name = "local", required = false) String local,
                            HttpServletRequest request) throws UnsupportedEncodingException {

    if (page < 0) page = 0;

    // Obter nome do usuário do cookie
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

    // Buscar ordens com STATUS = 5 (Laboratório)
    var ordens = ordemEmLaboratorioService.listarPaginado(page, PAGE_SIZE, local);
    int total = ordemEmLaboratorioService.totalPaginas(PAGE_SIZE, local);

    // Evita página fora do limite
    if (page >= total && total > 0)
        return "redirect:/osEmLaboratorio?page=" + (total - 1) +
                (local != null ? "&local=" + local : "");

    // Preparar atributos comuns para o template
    preparar(model, ordens, page, total, local);

    // Paginação truncada
    List<Integer> paginas = gerarPaginacao(page, total);
    model.addAttribute("paginas", paginas);

         /***************************Contador//////////////////////////////// */

    long totalAbertas = ordemServicoAbertaRepository.countByStatus(1); // status 1 = abertas
    model.addAttribute("totalAbertas", totalAbertas);

    long totalEmServico = ordemEmServicoRepository.countByStatus(2); // status 2 = Em Serviço
    model.addAttribute("totalEmServico", totalEmServico);

    long totalLaboratorio = ordemEmLaboratorioRepository.countByStatus(5); // status 5 = Em Laboratório
    model.addAttribute("totalLaboratorio", totalLaboratorio);

    long totalEmAvaliacao = ordemServicoAvaliacaoRepository.countByStatus(4); // status 4 = Em Avaliação
    model.addAttribute("totalEmAvaliacao", totalEmAvaliacao);

    long totalFinalizadas = ordemServicoFinalizadaRepository.countByStatus(3); // status 3 Finalizadas
    model.addAttribute("totalFinalizadas", totalFinalizadas);

    long totalTodas = repo.countAll(); 
    model.addAttribute("totalTodas", totalTodas);

    return "osEmLaboratorio";
}

    /* ---------------------------- finalizadas -------------------------------- */
    @GetMapping("/osFinalizada")
public String finalizadas(Model model,
                          @RequestParam(defaultValue="0") int page,
                          @RequestParam(name="local", required=false) String local,
                          HttpServletRequest request) throws UnsupportedEncodingException {

    if (page < 0) page = 0;

    // Obter nome do usuário do cookie
    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    String idStr = CookieService.getCookie(request, "usuarioId");
    model.addAttribute("nome", nomeUsuario);

    Usuario usuario = null;

    // Adicionar nível e status do usuário ao model 
    if (idStr != null) {
        try {
            Long usuarioId = Long.parseLong(idStr);
            usuario = usuarioRepository.findByUsuId(usuarioId);
            if (usuario != null) {
                model.addAttribute("nivel", usuario.getUsuNivel());
                model.addAttribute("ativo", usuario.getUsuAtivo());
            }
        } catch (NumberFormatException e) {
            // logar erro se necessário
        }
    }

    List<OrdemServicoDTO> ordens;
    int total;

    if (usuario != null && usuario.getUsuNivel() == 3) {
        // 🔒 Usuário nível 3 só vê OS do seu loc_id
        Long locId = usuario.getLocId();
        ordens = finalizadaService.listarPaginadoPorLocId(page, PAGE_SIZE, locId);
        total  = finalizadaService.totalPaginasPorLocId(PAGE_SIZE, locId);

        preparar(model, ordens, page, total, null);

        // -------- CONTADORES RESTRITOS AO LOCAL --------
        long totalAbertas     = ordemServicoAbertaRepository.countByStatusAndLocId(1, locId);
        long totalEmServico   = ordemEmServicoRepository.countByStatusAndLocId(2, locId);
        long totalLaboratorio = ordemEmLaboratorioRepository.countByStatusAndLocId(5, locId);
        long totalEmAvaliacao = ordemServicoAvaliacaoRepository.countByStatusAndLocId(4, locId);
        long totalFinalizadas = ordemServicoFinalizadaRepository.countByStatusAndLocId(3, locId);
        long totalTodas       = repo.countByLocId(locId);

        model.addAttribute("totalAbertas", totalAbertas);
        model.addAttribute("totalEmServico", totalEmServico);
        model.addAttribute("totalLaboratorio", totalLaboratorio);
        model.addAttribute("totalEmAvaliacao", totalEmAvaliacao);
        model.addAttribute("totalFinalizadas", totalFinalizadas);
        model.addAttribute("totalTodas", totalTodas);

    } else {
        // ✅ Demais usuários usam filtro normal (local nome, opcional)
        ordens = finalizadaService.listarPaginado(page, PAGE_SIZE, local);
        total  = finalizadaService.totalPaginas(PAGE_SIZE, local);

        if (page >= total && total > 0)
            return "redirect:/osFinalizada?page=" + (total - 1) +
                   (local != null ? "&local=" + local : "");

        preparar(model, ordens, page, total, local);

        // -------- CONTADORES GERAIS --------
        long totalAbertas     = ordemServicoAbertaRepository.countByStatus(1);
        long totalEmServico   = ordemEmServicoRepository.countByStatus(2);
        long totalLaboratorio = ordemEmLaboratorioRepository.countByStatus(5);
        long totalEmAvaliacao = ordemServicoAvaliacaoRepository.countByStatus(4);
        long totalFinalizadas = ordemServicoFinalizadaRepository.countByStatus(3);
        long totalTodas       = repo.countAll();

        model.addAttribute("totalAbertas", totalAbertas);
        model.addAttribute("totalEmServico", totalEmServico);
        model.addAttribute("totalLaboratorio", totalLaboratorio);
        model.addAttribute("totalEmAvaliacao", totalEmAvaliacao);
        model.addAttribute("totalFinalizadas", totalFinalizadas);
        model.addAttribute("totalTodas", totalTodas);
    }

    // ✅ Adiciona a lista de páginas truncadas para o template
    List<Integer> paginas = gerarPaginacao(page, total);
    model.addAttribute("paginas", paginas);

    return "osFinalizada";
}


    /* ------------ todas (alias) ------ */
    @GetMapping("/osTodas")
    public String geralAlternativo(Model m,
                                   @RequestParam(defaultValue="0") int page,
                                   @RequestParam(name="local", required=false) String local,
                                   HttpServletRequest request) throws UnsupportedEncodingException {

        if (page < 0) page = 0;

         // Obter nome do usuário do cookie
        String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
        String idStr = CookieService.getCookie(request, "usuarioId");
        m.addAttribute("nome", nomeUsuario);

        // Adicionar nível e status do usuário ao model 
        if (idStr != null) {
        try {
            Long usuarioId = Long.parseLong(idStr);
            Usuario usuario = usuarioRepository.findByUsuId(usuarioId);
            if (usuario != null) {
                m.addAttribute("nivel", usuario.getUsuNivel());
                m.addAttribute("ativo", usuario.getUsuAtivo());
            }
        } catch (NumberFormatException e) {
            // logar erro se necessário
        }
    }


        var ordens = geralService.listarPaginado(page, PAGE_SIZE, local);
        int total  = geralService.totalPaginas(PAGE_SIZE, local);

        if (page >= total && total > 0)
            return "redirect:/osTodas?page=" + (total-1) +
                   (local!=null ? "&local="+local : "");

       preparar(m, ordens, page, total, local);

            // ✅ Adiciona a lista de páginas truncadas para o template
            List<Integer> paginas = gerarPaginacao(page, total);
            m.addAttribute("paginas", paginas);

             /***************************Contador//////////////////////////////// */

    long totalAbertas = ordemServicoAbertaRepository.countByStatus(1); // status 1 = abertas
    m.addAttribute("totalAbertas", totalAbertas);

    long totalEmServico = ordemEmServicoRepository.countByStatus(2); // status 2 = Em Serviço
    m.addAttribute("totalEmServico", totalEmServico);

    long totalLaboratorio = ordemEmLaboratorioRepository.countByStatus(5); // status 5 = Em Laboratório
    m.addAttribute("totalLaboratorio", totalLaboratorio);

    long totalEmAvaliacao = ordemServicoAvaliacaoRepository.countByStatus(4); // status 4 = Em Avaliação
    m.addAttribute("totalEmAvaliacao", totalEmAvaliacao);

    long totalFinalizadas = ordemServicoFinalizadaRepository.countByStatus(3); // status 3 Finalizadas
    m.addAttribute("totalFinalizadas", totalFinalizadas);

    long totalTodas = repo.countAll(); 
    m.addAttribute("totalTodas", totalTodas);

            return "osTodas";

    }

   /* ------------ Os Avaliação ------------------------------------ */
@GetMapping("/osAvaliacao")
public String osAvaliacao(Model m,
                          @RequestParam(defaultValue="0") int page,
                          @RequestParam(name="local", required=false) String local,
                          HttpServletRequest request) throws UnsupportedEncodingException {

    if (page < 0) page = 0;

    // Obter nome do usuário do cookie
    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    String idStr = CookieService.getCookie(request, "usuarioId");
    m.addAttribute("nome", nomeUsuario);

    Usuario usuario = null;

    // Adicionar nível e status do usuário ao model 
    if (idStr != null) {
        try {
            Long usuarioId = Long.parseLong(idStr);
            usuario = usuarioRepository.findByUsuId(usuarioId);
            if (usuario != null) {
                m.addAttribute("nivel", usuario.getUsuNivel());
                m.addAttribute("ativo", usuario.getUsuAtivo());
            }
        } catch (NumberFormatException e) {
            // logar erro se necessário
        }
    }

    List<OrdemServicoDTO> ordens;
    int total;

    if (usuario != null && usuario.getUsuNivel() == 3) {
        // 🔒 Usuário nível 3 só vê OS do seu loc_id
        Long locId = usuario.getLocId();
        ordens = avaliacaoService.listarPaginadoPorLocId(page, PAGE_SIZE, locId);
        total  = avaliacaoService.totalPaginasPorLocId(PAGE_SIZE, locId);

        preparar(m, ordens, page, total, null);

        // -------- CONTADORES RESTRITOS AO LOCAL --------
        long totalAbertas     = ordemServicoAbertaRepository.countByStatusAndLocId(1, locId);
        long totalEmServico   = ordemEmServicoRepository.countByStatusAndLocId(2, locId);
        long totalLaboratorio = ordemEmLaboratorioRepository.countByStatusAndLocId(5, locId);
        long totalEmAvaliacao = ordemServicoAvaliacaoRepository.countByStatusAndLocId(4, locId);
        long totalFinalizadas = ordemServicoFinalizadaRepository.countByStatusAndLocId(3, locId);
        long totalTodas       = repo.countByLocId(locId);

        m.addAttribute("totalAbertas", totalAbertas);
        m.addAttribute("totalEmServico", totalEmServico);
        m.addAttribute("totalLaboratorio", totalLaboratorio);
        m.addAttribute("totalEmAvaliacao", totalEmAvaliacao);
        m.addAttribute("totalFinalizadas", totalFinalizadas);
        m.addAttribute("totalTodas", totalTodas);

    } else {
        // ✅ Demais usuários usam filtro normal (local nome, opcional)
        ordens = avaliacaoService.listarPaginado(page, PAGE_SIZE, local);
        total  = avaliacaoService.totalPaginas(PAGE_SIZE, local);

        if (page >= total && total > 0)
            return "redirect:/osAvaliacao?page=" + (total - 1) +
                   (local != null ? "&local=" + local : "");

        preparar(m, ordens, page, total, local);

        // -------- CONTADORES GERAIS --------
        long totalAbertas     = ordemServicoAbertaRepository.countByStatus(1);
        long totalEmServico   = ordemEmServicoRepository.countByStatus(2);
        long totalLaboratorio = ordemEmLaboratorioRepository.countByStatus(5);
        long totalEmAvaliacao = ordemServicoAvaliacaoRepository.countByStatus(4);
        long totalFinalizadas = ordemServicoFinalizadaRepository.countByStatus(3);
        long totalTodas       = repo.countAll();

        m.addAttribute("totalAbertas", totalAbertas);
        m.addAttribute("totalEmServico", totalEmServico);
        m.addAttribute("totalLaboratorio", totalLaboratorio);
        m.addAttribute("totalEmAvaliacao", totalEmAvaliacao);
        m.addAttribute("totalFinalizadas", totalFinalizadas);
        m.addAttribute("totalTodas", totalTodas);
    }

    // ✅ Adiciona a lista de páginas truncadas para o template
    List<Integer> paginas = gerarPaginacao(page, total);
    m.addAttribute("paginas", paginas);

    return "osAvaliacao";
}


/**************************Abertura de OS*****************************/

@GetMapping("/abrirOs")
public String abrirOrdemServico(@RequestParam(name = "local", required = false) String local,
                                Model model,
                                HttpServletRequest request)
                                throws UnsupportedEncodingException {

    // Obter nome do usuário do cookie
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

    // Buscar todos os locais diretamente da tabela 'local', ordenados por nome
    List<String> locais = localRepository.findAllByOrderByLocNomeAsc()
                                         .stream()
                                         .map(Local::getLocNome)
                                         .toList();

    model.addAttribute("locais", locais);              // nomes para preencher o datalist
    model.addAttribute("localPesquisa", local);        // valor digitado na busca (se houver)

    return "abrirOs";
}

/********************************Abertura e OS****************************** */

@PostMapping("/ordem-servico")
@ResponseBody
public ResponseEntity<?> salvarOrdemServico(@RequestBody OrdemServicoDTO osDTO,
                                            HttpServletRequest request) {
    try {
        // Validar campos obrigatórios
        if (osDTO.getOdsDescricaoDefeito() == null || osDTO.getOdsDescricaoDefeito().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Descrição do defeito é obrigatória");
        }

        OrdemServico ordemServico = new OrdemServico();

        // Campos do frontend
        ordemServico.setPatId(osDTO.getPatId());
        ordemServico.setDefId(osDTO.getDefId());
        ordemServico.setOdsDescricaoDefeito(osDTO.getOdsDescricaoDefeito().toUpperCase());

        // Campos de contato (capitalização aprimorada)
        ordemServico.setOdsNomeContato(capitalizeNome(osDTO.getOds_nome_contato()));
        ordemServico.setOdsContato(osDTO.getOds_contato());

        // Obter ID do usuário logado do cookie
        String usuarioIdStr = CookieService.getCookie(request, "usuarioId");
        if (usuarioIdStr != null && !usuarioIdStr.isEmpty()) {
            ordemServico.setUsuIdAbertura(Long.parseLong(usuarioIdStr));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                 .body(Map.of("message", "Usuário não autenticado."));
        }

        // Campos padrão
        ordemServico.setOdsDataAbertura(LocalDateTime.now());
        ordemServico.setOdsStatus(1);
        ordemServico.setOdsSolucionada(0);
        ordemServico.setExterno(osDTO.isExterno());
        ordemServico.setPrioridade(osDTO.isPrioridade());

        // Campos opcionais
        ordemServico.setUsuIdFechamento(null);
        ordemServico.setUsuIdTecResp(null);
        ordemServico.setOdsDataFechamento(null);
        ordemServico.setOdsDescricaoServico(null);
        ordemServico.setOdsAvaliacaoServico(null);

        repo.save(ordemServico);

        return ResponseEntity.ok(Map.of("message", "Ordem de serviço cadastrada com sucesso"));

    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                             .body(Map.of("message", "Erro ao salvar OS: " + e.getMessage()));
    }
}

/**
 * Capitaliza nomes compostos com suporte a acentos e preposições minúsculas.
 * Exemplo: "josé da silva e sousa" -> "José da Silva e Sousa"
 */
private String capitalizeNome(String nome) {
    if (nome == null || nome.isBlank()) return nome;

    String[] excecoes = {"da", "de", "do", "das", "dos", "e"};
    String[] palavras = nome.trim().toLowerCase(new Locale("pt", "BR")).split("\\s+");
    StringBuilder sb = new StringBuilder();

    for (int i = 0; i < palavras.length; i++) {
        String palavra = palavras[i];
        boolean isExcecao = Arrays.asList(excecoes).contains(palavra);

        if (i == 0 || !isExcecao) {
            // Usa Locale para suportar acentos e caracteres especiais
            palavra = palavra.substring(0, 1).toUpperCase(new Locale("pt", "BR")) + palavra.substring(1);
        }

        sb.append(palavra);
        if (i < palavras.length - 1) sb.append(" ");
    }

    return sb.toString();
}



/*******************************Editar Os Aberta************************************************** */

@GetMapping("/editarOsAberta/{id}")
public String editarOsAberta(@PathVariable("id") Long id, Model model, HttpServletRequest request) throws UnsupportedEncodingException {
    // Recupera nome do usuário logado via cookie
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

    // Busca a OS no banco
    Optional<OrdemServico> optionalOs = repo.findById(id);
    if (optionalOs.isEmpty()) {
        return "redirect:/osAberta";
    }

    OrdemServico os = optionalOs.get();

    // Monta DTO
    OrdemServicoDTO dto = new OrdemServicoDTO();
    dto.setOdsId(os.getOdsId());
    dto.setOdsDataAbertura(os.getOdsDataAbertura());
    dto.setDefId(os.getDefId());
    dto.setOdsDescricaoDefeito(os.getOdsDescricaoDefeito().toUpperCase());
    dto.setExterno(os.isExterno());
    dto.setPrioridade(os.isPrioridade());
    dto.setPatId(os.getPatId());
    dto.setUsuIdAbertura(os.getUsuIdAbertura());
    dto.setOds_nome_contato(os.getOdsNomeContato());
    dto.setOds_contato(os.getOdsContato());

    // Dados extras (nomes para exibir)
    dto.setPatDescricao(patrimonioRepository.findById(os.getPatId())
        .map(Patrimonio::getPatDescricao).orElse(""));

    dto.setDefNome(defeitoRepository.findById(os.getDefId())
        .map(DefeitoApresentado::getDefNome).orElse(""));

    // Obter locNome a partir do patrimônio
    Patrimonio patrimonio = patrimonioRepository.findById(os.getPatId()).orElse(null);
    if (patrimonio != null && patrimonio.getLocId() != null) {
        Local local = localRepository.findById(patrimonio.getLocId()).orElse(null);
        if (local != null) {
            dto.setLocNome(local.getLocNome());

            // Obter secNome a partir do local
            if (local.getSecId() != null) {
                String secNome = secretariaRepository.findById(local.getSecId())
                    .map(Secretaria::getSecNome)
                    .orElse("");
                dto.setSecNome(secNome);
            }
        }
    }

    model.addAttribute("ordemDTO", dto);
    model.addAttribute("locais", localRepository.findAll());
    model.addAttribute("defeitos", defeitoRepository.findAll());

    return "editarOsAberta";
}



@PostMapping("/editarOsAberta")
public String salvarOsEditada(@ModelAttribute OrdemServicoDTO dto, RedirectAttributes redirectAttributes) {
    OrdemServico os = repo.findById(dto.getOdsId())
        .orElseThrow(() -> new IllegalArgumentException("Ordem de Serviço não encontrada"));

    os.setDefId(dto.getDefId());
    os.setOdsDescricaoDefeito(dto.getOdsDescricaoDefeito().toUpperCase());
    os.setExterno(dto.isExterno());
    os.setPrioridade(dto.isPrioridade());
    os.setPatId(dto.getPatId());
    os.setOdsNomeContato(dto.getOds_nome_contato());
    os.setOdsContato(dto.ods_contato);

    repo.save(os);

    redirectAttributes.addFlashAttribute("sucesso", "editadoOsAberta");

    return "redirect:/osAberta";
}

/****************************porEmServiço******************************************* */
@GetMapping("/porEmServico/{id}")
public String porEmServico(@PathVariable("id") Long id, Model model, HttpServletRequest request) throws UnsupportedEncodingException {
    // Recupera nome do usuário logado via cookie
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

    // Busca a OS no banco
    Optional<OrdemServico> optionalOs = repo.findById(id);
    if (optionalOs.isEmpty()) {
        return "redirect:/osAberta";
    }

    OrdemServico os = optionalOs.get();

    // Monta DTO
    OrdemServicoDTO dto = new OrdemServicoDTO();
    dto.setOdsId(os.getOdsId());
    dto.setDefId(os.getDefId());
    dto.setOdsDescricaoDefeito(os.getOdsDescricaoDefeito().toUpperCase());
    dto.setUsuIdTecResp(os.getUsuIdTecResp() != null ? os.getUsuIdTecResp() : null);


    // Dados extras (nomes para exibir)
    dto.setPatDescricao(patrimonioRepository.findById(os.getPatId())
        .map(Patrimonio::getPatDescricao).orElse(""));

    dto.setDefNome(defeitoRepository.findById(os.getDefId())
        .map(DefeitoApresentado::getDefNome).orElse(""));

    // Obter locNome e secNome a partir do patrimônio
    Patrimonio patrimonio = patrimonioRepository.findById(os.getPatId()).orElse(null);
    if (patrimonio != null && patrimonio.getLocId() != null) {
        Local local = localRepository.findById(patrimonio.getLocId()).orElse(null);
        if (local != null) {
            dto.setLocNome(local.getLocNome());
            if (local.getSecId() != null) {
                String secNome = secretariaRepository.findById(local.getSecId())
                    .map(Secretaria::getSecNome)
                    .orElse("");
                dto.setSecNome(secNome);
            }
        }
    }

    // Adiciona dados ao model
    model.addAttribute("ordemDTO", dto);
    model.addAttribute("locais", localRepository.findAll());
    model.addAttribute("defeitos", defeitoRepository.findAll());

    // Técnicos e Admins em ordem alfabética e nomes em maiúsculo
   
    List<Usuario> tecnicos = usuarioRepository.findByUsuNivelOrUsuNivelOrderByUsuNomeAsc(1, 2);

    tecnicos.forEach(t -> t.setUsuNome(t.getUsuNome().toUpperCase()));
    model.addAttribute("tecnicos", tecnicos);

    return "porEmServico";
}



@PostMapping("/porEmServico")
public String salvarEmServico(@ModelAttribute OrdemServicoDTO dto, RedirectAttributes redirectAttributes) {

      // 🔹 Validação no backend
    if (dto.getUsuIdTecResp() == null) {
        redirectAttributes.addFlashAttribute("erro", "Técnico Responsável é obrigatório.");
        return "redirect:/porEmServico/" + dto.getOdsId();
    }


    OrdemServico os = repo.findById(dto.getOdsId())
        .orElseThrow(() -> new IllegalArgumentException("Ordem de Serviço não encontrada"));

    os.setUsuIdTecResp(dto.getUsuIdTecResp());
    os.setOdsStatus(2); //Em Serviço


    repo.save(os);

    redirectAttributes.addFlashAttribute("sucesso", "editadoOsAberta");

    return "redirect:/osEmServico";
}

/**************************Atender OS*******************************************/

@GetMapping("/atenderOs/{id}")
public String atender(@PathVariable("id") Long id, Model model, HttpServletRequest request) throws UnsupportedEncodingException {
    // Recupera nome do usuário logado via cookie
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

    // Busca a OS no banco
    Optional<OrdemServico> optionalOs = repo.findById(id);
    if (optionalOs.isEmpty()) {
        return "redirect:/osEmServico";
    }

    OrdemServico os = optionalOs.get();

    // Monta DTO
    OrdemServicoDTO dto = new OrdemServicoDTO();
    dto.setOdsId(os.getOdsId());
    dto.setDefId(os.getDefId());
    dto.setOdsDescricaoDefeito(os.getOdsDescricaoDefeito().toUpperCase());
    dto.setPatId(os.getPatId());
    dto.setUsuIdTecResp(os.getUsuIdTecResp());
    dto.setOdsDescricaoServico(os.getOdsDescricaoServico());
    dto.setOds_descricao_lab(os.getOdsDescricaoLab());
    dto.setUsu_id_laboratorio(os.getUsuIdLaboratorio());

    // Dados extras (nomes para exibir)
    dto.setPatDescricao(patrimonioRepository.findById(os.getPatId())
        .map(Patrimonio::getPatDescricao).orElse(""));

    dto.setDefNome(defeitoRepository.findById(os.getDefId())
        .map(DefeitoApresentado::getDefNome).orElse(""));

    // Obter locNome a partir do patrimônio
    Patrimonio patrimonio = patrimonioRepository.findById(os.getPatId()).orElse(null);
    if (patrimonio != null && patrimonio.getLocId() != null) {
        Local local = localRepository.findById(patrimonio.getLocId()).orElse(null);
        if (local != null) {
            dto.setLocNome(local.getLocNome());

            // Obter secNome a partir do local
            if (local.getSecId() != null) {
                String secNome = secretariaRepository.findById(local.getSecId())
                    .map(Secretaria::getSecNome)
                    .orElse("");
                dto.setSecNome(secNome);
            }
        }
    }

    model.addAttribute("ordemDTO", dto);
    model.addAttribute("locais", localRepository.findAll());
    model.addAttribute("defeitos", defeitoRepository.findAll());
    model.addAttribute("tecnicos", usuarioRepository.findByUsuNivel(2)); 


    return "atenderOs";
}


@PostMapping("/atenderOs")
public String salvarAtender(@ModelAttribute OrdemServicoDTO dto, RedirectAttributes redirectAttributes) {
    OrdemServico os = repo.findById(dto.getOdsId())
        .orElseThrow(() -> new IllegalArgumentException("Ordem de Serviço não encontrada"));

    os.setOdsStatus(4); //Em Avaliação
    os.setOdsDataAval(LocalDateTime.now());

    repo.save(os);

    redirectAttributes.addFlashAttribute("sucesso", "editadoOsAberta");

    return "redirect:/osAvaliacao";
}

/**********Somente para salvar a data de retirada o laboratorio - AtenderOsLab************************ 
 * @throws UnsupportedEncodingException */

    @GetMapping("/atenderOsLab/{id}")
    public String atenderOsLab(@PathVariable("id") Long id, Model model, HttpServletRequest request) throws UnsupportedEncodingException {
        // Recupera nome do usuário logado via cookie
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

        // Busca a OS no banco
        Optional<OrdemServico> optionalOs = repo.findById(id);
        if (optionalOs.isEmpty()) {
            return "redirect:/osEmServico";
        }

        OrdemServico os = optionalOs.get();

        // Monta DTO
        OrdemServicoDTO dto = new OrdemServicoDTO();
        dto.setOdsId(os.getOdsId());
        dto.setDefId(os.getDefId());
        dto.setOdsDescricaoDefeito(os.getOdsDescricaoDefeito().toUpperCase());
        dto.setPatId(os.getPatId());
        dto.setUsuIdTecResp(os.getUsuIdTecResp());
        dto.setOdsDescricaoServico(os.getOdsDescricaoServico());
        dto.setUsu_id_laboratorio(os.getUsuIdLaboratorio());
        dto.setOds_descricao_lab(os.getOdsDescricaoLab());

        // Dados extras (nomes para exibir)
        dto.setPatDescricao(patrimonioRepository.findById(os.getPatId())
            .map(Patrimonio::getPatDescricao).orElse(""));

        dto.setDefNome(defeitoRepository.findById(os.getDefId())
            .map(DefeitoApresentado::getDefNome).orElse(""));

        // Obter locNome a partir do patrimônio
        Patrimonio patrimonio = patrimonioRepository.findById(os.getPatId()).orElse(null);
        if (patrimonio != null && patrimonio.getLocId() != null) {
            Local local = localRepository.findById(patrimonio.getLocId()).orElse(null);
            if (local != null) {
                dto.setLocNome(local.getLocNome());

                // Obter secNome a partir do local
                if (local.getSecId() != null) {
                    String secNome = secretariaRepository.findById(local.getSecId())
                        .map(Secretaria::getSecNome)
                        .orElse("");
                    dto.setSecNome(secNome);
                }
            }
        }

        model.addAttribute("ordemDTO", dto);
        model.addAttribute("locais", localRepository.findAll());
        model.addAttribute("defeitos", defeitoRepository.findAll());
        model.addAttribute("tecnicos", usuarioRepository.findByUsuNivel(2)); 

        return "atenderOsLab";
    }

    @PostMapping("/atenderOsLab")
public String salvarAtenderOsLab(@ModelAttribute OrdemServicoDTO dto, 
                                RedirectAttributes redirectAttributes) {
    
    OrdemServico os = repo.findById(dto.getOdsId())
        .orElseThrow(() -> new IllegalArgumentException("Ordem de Serviço não encontrada"));

    os.setOdsStatus(4); // Em Avaliação
    os.setOdsDataSaidaLab(LocalDateTime.now());
    os.setOdsDataAval(LocalDateTime.now());
    
    if (dto.getOdsDescricaoServico() != null) {
        os.setOdsDescricaoServico(dto.getOdsDescricaoServico());
    }

    repo.save(os);
    redirectAttributes.addFlashAttribute("sucesso", "OS enviada para avaliação no laboratório");
    return "redirect:/osAvaliacao";
}

/*****Somente para salvar a data de retirada o laboratorio - Por Em Serviço */

@GetMapping("/porEmServicoLab/{id}")
public String porEmServicoLab(@PathVariable("id") Long id, Model model, HttpServletRequest request) throws UnsupportedEncodingException {
    // Recupera nome do usuário logado via cookie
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

    // Busca a OS no banco
    Optional<OrdemServico> optionalOs = repo.findById(id);
    if (optionalOs.isEmpty()) {
        return "redirect:/osAberta";
    }

    OrdemServico os = optionalOs.get();

    // Monta DTO
    OrdemServicoDTO dto = new OrdemServicoDTO();
    dto.setOdsId(os.getOdsId());
    dto.setDefId(os.getDefId());
    dto.setOdsDescricaoDefeito(os.getOdsDescricaoDefeito().toUpperCase());
    dto.setUsuIdTecResp(os.getUsuIdTecResp() != null ? os.getUsuIdTecResp() : null);
    dto.setUsu_id_laboratorio(os.getUsuIdLaboratorio());
    dto.setOdsDescricaoServico(os.getOdsDescricaoServico());
    dto.setOds_descricao_lab(os.getOdsDescricaoLab());

    // Dados extras (nomes para exibir)
    dto.setPatDescricao(patrimonioRepository.findById(os.getPatId())
        .map(Patrimonio::getPatDescricao).orElse(""));

    dto.setDefNome(defeitoRepository.findById(os.getDefId())
        .map(DefeitoApresentado::getDefNome).orElse(""));

    // Obter locNome e secNome a partir do patrimônio
    Patrimonio patrimonio = patrimonioRepository.findById(os.getPatId()).orElse(null);
    if (patrimonio != null && patrimonio.getLocId() != null) {
        Local local = localRepository.findById(patrimonio.getLocId()).orElse(null);
        if (local != null) {
            dto.setLocNome(local.getLocNome());
            if (local.getSecId() != null) {
                String secNome = secretariaRepository.findById(local.getSecId())
                    .map(Secretaria::getSecNome)
                    .orElse("");
                dto.setSecNome(secNome);
            }
        }
    }

    // Adiciona dados ao model
    model.addAttribute("ordemDTO", dto);
    model.addAttribute("locais", localRepository.findAll());
    model.addAttribute("defeitos", defeitoRepository.findAll());

    // Técnicos em ordem alfabética e nomes em maiúsculo
    List<Usuario> tecnicos = usuarioRepository.findByUsuNivelOrderByUsuNomeAsc(2);
    tecnicos.forEach(t -> t.setUsuNome(t.getUsuNome().toUpperCase()));
    model.addAttribute("tecnicos", tecnicos);

    return "porEmServicoLab"; // Alterar para retornar o template correto
}

@PostMapping("/porEmServicoLab/{id}")
public String salvarPorEmServicoLab(@PathVariable("id") Long id, 
                                   @ModelAttribute OrdemServicoDTO dto, 
                                   RedirectAttributes redirectAttributes,
                                   HttpServletRequest request) {
    
    try {
        OrdemServico os = repo.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Ordem de Serviço não encontrada"));
        
        // Atualizar os campos
        os.setOdsStatus(2); // Em Serviço
        os.setOdsDataSaidaLab(LocalDateTime.now());
        
        repo.save(os);
        
        redirectAttributes.addFlashAttribute("sucesso", "Equipamento colocado em serviço com sucesso");
        return "redirect:/osEmServico";
        
    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("erro", "Erro ao colocar em serviço: " + e.getMessage());
        return "redirect:/porEmServicoLab/" + id;
    }
}

/******************************Enviar para o Laboratório******************************************************** */

@GetMapping("/enviarParaLaboratorio/{id}")
public String enviar(@PathVariable("id") Long id, Model model, HttpServletRequest request) throws UnsupportedEncodingException {
    // Recupera nome do usuário logado via cookie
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

    // Busca a OS no banco
    Optional<OrdemServico> optionalOs = repo.findById(id);
    if (optionalOs.isEmpty()) {
        return "redirect:/osEmServico";
    }

    OrdemServico os = optionalOs.get();

    // Monta DTO
    OrdemServicoDTO dto = new OrdemServicoDTO();
    dto.setOdsId(os.getOdsId());
    dto.setDefId(os.getDefId());
    dto.setOdsDescricaoDefeito(os.getOdsDescricaoDefeito().toUpperCase());
    dto.setPatId(os.getPatId());
    dto.setUsuIdTecResp(os.getUsuIdTecResp());
    dto.setOdsDescricaoServico(os.getOdsDescricaoServico());

    // Dados extras (nomes para exibir)
    dto.setPatDescricao(patrimonioRepository.findById(os.getPatId())
        .map(Patrimonio::getPatDescricao).orElse(""));

    dto.setDefNome(defeitoRepository.findById(os.getDefId())
        .map(DefeitoApresentado::getDefNome).orElse(""));

    // Obter locNome a partir do patrimônio
    Patrimonio patrimonio = patrimonioRepository.findById(os.getPatId()).orElse(null);
    if (patrimonio != null && patrimonio.getLocId() != null) {
        Local local = localRepository.findById(patrimonio.getLocId()).orElse(null);
        if (local != null) {
            dto.setLocNome(local.getLocNome());

            // Obter secNome a partir do local
            if (local.getSecId() != null) {
                String secNome = secretariaRepository.findById(local.getSecId())
                    .map(Secretaria::getSecNome)
                    .orElse("");
                dto.setSecNome(secNome);
            }
        }
    }

    model.addAttribute("ordemDTO", dto);
    model.addAttribute("locais", localRepository.findAll());
    model.addAttribute("defeitos", defeitoRepository.findAll());
    model.addAttribute("tecnicos", usuarioRepository.findByUsuNivel(2)); 


    return "enviarParaLaboratorio";
}


@PostMapping("/enviarParaLaboratorio")
public String salvarEnviar(@ModelAttribute OrdemServicoDTO dto, RedirectAttributes redirectAttributes) {
    OrdemServico os = repo.findById(dto.getOdsId())
        .orElseThrow(() -> new IllegalArgumentException("Ordem de Serviço não encontrada"));

    os.setOdsStatus(5); 
    os.setOdsDataEntLab(LocalDateTime.now());

    repo.save(os);

    redirectAttributes.addFlashAttribute("sucesso", "enviarParaLaboratorio");

    return "redirect:/osEmLaboratorio";
}

/**************************Editar OS em Serviço*******************************************/

@GetMapping("/editarOsServico/{id}")
public String editar(@PathVariable("id") Long id, Model model, HttpServletRequest request) throws UnsupportedEncodingException {
    // Recupera nome do usuário logado via cookie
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

    // Busca a OS no banco
    Optional<OrdemServico> optionalOs = repo.findById(id);
    if (optionalOs.isEmpty()) {
        return "redirect:/osEmServico";
    }

    OrdemServico os = optionalOs.get();

    // Monta DTO
    OrdemServicoDTO dto = new OrdemServicoDTO();
    dto.setOdsId(os.getOdsId());
    dto.setDefId(os.getDefId());
    dto.setOdsDescricaoDefeito(os.getOdsDescricaoDefeito().toUpperCase());
    dto.setPatId(os.getPatId());
    dto.setUsuIdTecResp(os.getUsuIdTecResp());
    dto.setOdsDescricaoServico(os.getOdsDescricaoServico());

    // Dados extras (nomes para exibir)
    dto.setPatDescricao(patrimonioRepository.findById(os.getPatId())
        .map(Patrimonio::getPatDescricao).orElse(""));

    dto.setDefNome(defeitoRepository.findById(os.getDefId())
        .map(DefeitoApresentado::getDefNome).orElse(""));

    // Obter locNome a partir do patrimônio
    Patrimonio patrimonio = patrimonioRepository.findById(os.getPatId()).orElse(null);
    if (patrimonio != null && patrimonio.getLocId() != null) {
        Local local = localRepository.findById(patrimonio.getLocId()).orElse(null);
        if (local != null) {
            dto.setLocNome(local.getLocNome());

            // Obter secNome a partir do local
            if (local.getSecId() != null) {
                String secNome = secretariaRepository.findById(local.getSecId())
                    .map(Secretaria::getSecNome)
                    .orElse("");
                dto.setSecNome(secNome);
            }
        }
    }

    model.addAttribute("ordemDTO", dto);
    model.addAttribute("locais", localRepository.findAll());
    model.addAttribute("defeitos", defeitoRepository.findAll());
    model.addAttribute("tecnicos", usuarioRepository.findByUsuNivel(2)); 


    return "editarOsServico";
}


@PostMapping("/editarOsServico")
public String salvarEditar(@ModelAttribute OrdemServicoDTO dto, RedirectAttributes redirectAttributes) {
    OrdemServico os = repo.findById(dto.getOdsId())
        .orElseThrow(() -> new IllegalArgumentException("Ordem de Serviço não encontrada"));

    os.setOdsDescricaoServico(dto.getOdsDescricaoServico().toUpperCase());
    os.setUsuIdTecResp(dto.getUsuIdTecResp());

    repo.save(os);

    redirectAttributes.addFlashAttribute("sucesso", "editadoOsAberta");

    return "redirect:/osEmServico";
}

/*******************************Editar OS Lboratório*************************** */


@GetMapping("/editarOsLaboratorio/{id}")
public String editarLab(@PathVariable("id") Long id, Model model, HttpServletRequest request) throws UnsupportedEncodingException {
    // Recupera nome do usuário logado via cookie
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

    // Busca a OS no banco
    Optional<OrdemServico> optionalOs = repo.findById(id);
    if (optionalOs.isEmpty()) {
        return "redirect:/osEmLaboratorio";
    }

    OrdemServico os = optionalOs.get();

    // Monta DTO
    OrdemServicoDTO dto = new OrdemServicoDTO();
    dto.setOdsId(os.getOdsId());
    dto.setDefId(os.getDefId());
    dto.setOdsDescricaoDefeito(os.getOdsDescricaoDefeito().toUpperCase());
    dto.setPatId(os.getPatId());
    dto.setUsuIdTecResp(os.getUsuIdTecResp());
    dto.setUsu_id_laboratorio(os.getUsuIdLaboratorio());
    dto.setOds_descricao_lab(os.getOdsDescricaoLab());
    dto.setOdsDescricaoServico(os.getOdsDescricaoServico());

    // Dados extras (nomes para exibir)
    dto.setPatDescricao(patrimonioRepository.findById(os.getPatId())
        .map(Patrimonio::getPatDescricao).orElse(""));

    dto.setDefNome(defeitoRepository.findById(os.getDefId())
        .map(DefeitoApresentado::getDefNome).orElse(""));

    // Obter locNome a partir do patrimônio
    Patrimonio patrimonio = patrimonioRepository.findById(os.getPatId()).orElse(null);
    if (patrimonio != null && patrimonio.getLocId() != null) {
        Local local = localRepository.findById(patrimonio.getLocId()).orElse(null);
        if (local != null) {
            dto.setLocNome(local.getLocNome());

            // Obter secNome a partir do local
            if (local.getSecId() != null) {
                String secNome = secretariaRepository.findById(local.getSecId())
                    .map(Secretaria::getSecNome)
                    .orElse("");
                dto.setSecNome(secNome);
            }
        }
    }

    model.addAttribute("ordemDTO", dto);
    model.addAttribute("locais", localRepository.findAll());
    model.addAttribute("defeitos", defeitoRepository.findAll());
    model.addAttribute("tecnicos", usuarioRepository.findByUsuNivel(2)); 


    return "editarOsLaboratorio";
}


@PostMapping("/editarOsLaboratorio")
public String salvarEditarLab(@ModelAttribute OrdemServicoDTO dto, RedirectAttributes redirectAttributes) {
    OrdemServico os = repo.findById(dto.getOdsId())
        .orElseThrow(() -> new IllegalArgumentException("Ordem de Serviço não encontrada"));

    os.setUsuIdLaboratorio(dto.getUsu_id_laboratorio());
    os.setOdsDescricaoLab(dto.getOds_descricao_lab().toUpperCase());

    repo.save(os);

    redirectAttributes.addFlashAttribute("sucesso", "editadoOsLaboratorio");

    return "redirect:/osEmLaboratorio";
}


/**************************Avaliar OS*******************************************/

@GetMapping("/avaliarOs/{id}")
public String avaliar(@PathVariable("id") Long id, Model model, HttpServletRequest request) throws UnsupportedEncodingException {
    // Recupera nome do usuário logado via cookie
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

    // Busca a OS no banco
    Optional<OrdemServico> optionalOs = repo.findById(id);
    if (optionalOs.isEmpty()) {
        return "redirect:/avaliarOs";
    }

    OrdemServico os = optionalOs.get();

    // Monta DTO
    OrdemServicoDTO dto = new OrdemServicoDTO();
    dto.setOdsId(os.getOdsId());
    dto.setDefId(os.getDefId());
    dto.setOdsDescricaoDefeito(os.getOdsDescricaoDefeito().toUpperCase());
    dto.setPatId(os.getPatId());
    dto.setUsuIdTecResp(os.getUsuIdTecResp());
    dto.setOdsDescricaoServico(os.getOdsDescricaoServico());
    dto.setOdsSolucionada(os.getOdsSolucionada());
    dto.setOdsAvaliacaoServico(os.getOdsAvaliacaoServico());
    dto.setUsuIdFechamento(os.getUsuIdFechamento());
    dto.setUsu_id_laboratorio(os.getUsuIdLaboratorio());
    dto.setOds_descricao_lab(os.getOdsDescricaoLab());

    // Dados extras (nomes para exibir)
    dto.setPatDescricao(patrimonioRepository.findById(os.getPatId())
        .map(Patrimonio::getPatDescricao).orElse(""));

    dto.setDefNome(defeitoRepository.findById(os.getDefId())
        .map(DefeitoApresentado::getDefNome).orElse(""));

    // Obter locNome a partir do patrimônio
    Patrimonio patrimonio = patrimonioRepository.findById(os.getPatId()).orElse(null);
    if (patrimonio != null && patrimonio.getLocId() != null) {
        Local local = localRepository.findById(patrimonio.getLocId()).orElse(null);
        if (local != null) {
            dto.setLocNome(local.getLocNome());

            // Obter secNome a partir do local
            if (local.getSecId() != null) {
                String secNome = secretariaRepository.findById(local.getSecId())
                    .map(Secretaria::getSecNome)
                    .orElse("");
                dto.setSecNome(secNome);
            }
        }
    }

    model.addAttribute("ordemDTO", dto);
    model.addAttribute("locais", localRepository.findAll());
    model.addAttribute("defeitos", defeitoRepository.findAll());
    model.addAttribute("tecnicos", usuarioRepository.findByUsuNivel(2)); 


    return "avaliarOs";
}


@PostMapping("/avaliarOs")
public String salvarAvaliar(@ModelAttribute OrdemServicoDTO dto, 
                            RedirectAttributes redirectAttributes,
                            HttpServletRequest request) throws UnsupportedEncodingException {

    OrdemServico os = repo.findById(dto.getOdsId())
        .orElseThrow(() -> new IllegalArgumentException("Ordem de Serviço não encontrada"));

    os.setOdsStatus(3); // Finalizada
    os.setOdsSolucionada(dto.getOdsSolucionada());
    os.setOdsAvaliacaoServico(dto.getOdsAvaliacaoServico());
    os.setOdsDataFechamento(LocalDateTime.now());

    // Obter ID do usuário logado do cookie
    String usuarioIdStr = CookieService.getCookie(request, "usuarioId");
    if (usuarioIdStr != null && !usuarioIdStr.isEmpty()) {
        os.setUsuIdFechamento(Long.parseLong(usuarioIdStr));
    } else {
        redirectAttributes.addFlashAttribute("erro", "Usuário não autenticado.");
        return "redirect:/login"; // ou qualquer página de login
    }

    repo.save(os);

    redirectAttributes.addFlashAttribute("sucesso", "editadoOsAberta");
    return "redirect:/osFinalizada";
}



/**************************Paginação***************************** */

private List<Integer> gerarPaginacao(int paginaAtual, int totalPaginas) {
    List<Integer> paginas = new ArrayList<>();

    if (totalPaginas <= 10) {
        for (int i = 0; i < totalPaginas; i++) {
            paginas.add(i);
        }
    } else {
        paginas.add(0); // Primeira página sempre

        if (paginaAtual > 3) {
            paginas.add(-1); // Indica "..."
        }

        int start = Math.max(1, paginaAtual - 1);
        int end = Math.min(totalPaginas - 2, paginaAtual + 1);

        for (int i = start; i <= end; i++) {
            paginas.add(i);
        }

        if (paginaAtual < totalPaginas - 4) {
            paginas.add(-1); // Indica "..."
        }

        paginas.add(totalPaginas - 1); // Última página sempre
    }

    return paginas;
}

}

/******************************************************************************* */


