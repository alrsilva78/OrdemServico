/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.controller;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pmbr.ordemservico.dto.OrdemServicoDTO;
import com.pmbr.ordemservico.entity.OrdemServico;
import com.pmbr.ordemservico.entity.Usuario;
import com.pmbr.ordemservico.repository.DefeitoApresentadoRepository;
import com.pmbr.ordemservico.repository.OrdemServicoRepository;
import com.pmbr.ordemservico.security.repository.UsuarioRepository;
import com.pmbr.ordemservico.security.service.CookieService;
import com.pmbr.ordemservico.service.OrdemServicoAnaliticoService;


import jakarta.servlet.http.HttpServletRequest;

@Controller
public class OrdemServicoAnaliticoController {

    @Autowired private OrdemServicoAnaliticoService analiticoService;
    @Autowired private OrdemServicoAnaliticoService ordemServicoAnaliticoService;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private OrdemServicoRepository repository;
    @Autowired private DefeitoApresentadoRepository defeitoRepo;

    private static final int PAGE_SIZE = 10;

   private void preparar(Model m,
                      List<OrdemServicoDTO> ordens,
                      int page,
                      int total,
                      Long numero) {

    m.addAttribute("ordens", ordens);
    m.addAttribute("currentPage", page);
    m.addAttribute("totalPages", total);
    m.addAttribute("numeroPesquisa", numero);

    // 👇 PAGINAÇÃO RESUMIDA
    m.addAttribute("paginas", gerarPaginacao(page, total));
}


   private List<Integer> gerarPaginacao(int currentPage, int totalPages) {

    List<Integer> paginas = new ArrayList<>();

    if (totalPages <= 1) {
        return paginas;
    }

    int inicio = Math.max(0, currentPage - 1);
    int fim = Math.min(totalPages - 1, currentPage + 1);

    // Primeira página
    paginas.add(0);

    // Reticências antes
    if (inicio > 1) {
        paginas.add(-1);
    }

    // Páginas centrais
    for (int i = inicio; i <= fim; i++) {
        if (i != 0 && i != totalPages - 1) {
            paginas.add(i);
        }
    }

    // Reticências depois
    if (fim < totalPages - 2) {
        paginas.add(-1);
    }

    // Última página
    paginas.add(totalPages - 1);

    return paginas;
}


    @GetMapping("/osAnalitico")
    public String geralAnalitico(Model m,
                                 @RequestParam(defaultValue="0") int page,
                                 @RequestParam(name="numero", required=false) Long numero,
                                 HttpServletRequest request) throws UnsupportedEncodingException {

        if (page < 0) page = 0;

        String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
        String idStr = CookieService.getCookie(request, "usuarioId");
        m.addAttribute("nome", nomeUsuario);

        if (idStr != null) {
            try {
                Long usuarioId = Long.parseLong(idStr);
                Usuario usuario = usuarioRepository.findByUsuId(usuarioId);
                if (usuario != null) {
                    m.addAttribute("nivel", usuario.getUsuNivel());
                    m.addAttribute("ativo", usuario.getUsuAtivo());
                }
            } catch (NumberFormatException e) {}
        }

        var ordens = analiticoService.listarPaginado(page, PAGE_SIZE, numero);
        int total  = analiticoService.totalPaginas(PAGE_SIZE, numero);

        if (page >= total && total > 0)
            return "redirect:/osAnalitico?page=" + (total-1) +
                   (numero!=null ? "&numero="+numero : "");

        preparar(m, ordens, page, total, numero);

        List<Integer> paginas = gerarPaginacao(page, total);
        m.addAttribute("paginas", paginas);
        m.addAttribute("numeroPesquisa", numero);

        return "osAnalitico"; 
    }
    /*****************************Histórico********************************** */
    @GetMapping("/historico")
    public String historico(@RequestParam("id") Long id, Model model) {
        // Buscar a OS pelo ID usando o service
        OrdemServicoDTO ordem = ordemServicoAnaliticoService.buscarPorId(id);

        // Adiciona o DTO ao modelo para o Thymeleaf usar
        model.addAttribute("ordem", ordem);

        // Retorna a página HTML historico.html
        return "historico";
    }



/********************************Extração**************************************** 
 * @throws UnsupportedEncodingException */

@GetMapping("/osExtracao")
public String extracaoPage(HttpServletRequest request, Model m) throws UnsupportedEncodingException {

    // ========================
    // Recupera informações do usuário via cookie
    // ========================
    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    String idStr = CookieService.getCookie(request, "usuarioId");
    m.addAttribute("nome", nomeUsuario);

    if (idStr != null) {
        try {
            Long usuarioId = Long.parseLong(idStr);
            Usuario usuario = usuarioRepository.findByUsuId(usuarioId);
            if (usuario != null) {
                m.addAttribute("nivel", usuario.getUsuNivel());
                m.addAttribute("ativo", usuario.getUsuAtivo());
            }
        } catch (NumberFormatException e) {
            // opcional: logar erro
        }
    }

    // ========================
    // Retorna a view normalmente
    // ========================
    return "osExtracao";
}


@GetMapping("/osExtracao/exportar")
public ResponseEntity<byte[]> exportarCsv(
        @RequestParam("dataInicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
        @RequestParam("dataFim") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {

    LocalDateTime inicio = dataInicio.atStartOfDay();
    LocalDateTime fim = dataFim.atTime(LocalTime.MAX);

    // Formato de data dd/MM/yyyy
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Busca os registros
    List<Object[]> resultados = repository.findByDataAberturaBetween(inicio, fim);

    ByteArrayOutputStream out = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(out, true, StandardCharsets.UTF_8);

    // Cabeçalho CSV
    // writer.println("OS;Data Abertura;Usuário Abertura;Técnico Responsável;Técnico Laboratório;Patrimônio;Descrição Patrimônio;Defeito;Descrição Defeito;Data Fechamento;Status;Descrição Serviço;Solucionada;Avaliação;Externo;Prioridade;Data Entrada Lab;Data Saída Lab;Descrição Lab;Data Avaliação");

writer.println(
    "OS;Data Abertura;Usuário Abertura;Técnico Responsável;Técnico Laboratório;" +
    "Patrimônio;Descrição Patrimônio;" +
    "Defeito;Descrição Defeito;Data Fechamento;Status;Descrição Serviço;" +
    "Solucionada;Avaliação;Externo;Prioridade;" +
    "Data Entrada Lab;Data Saída Lab;Descrição Lab;Data Avaliação;" +
    "Nome Contato;Contato"
);

    for (Object[] linha : resultados) {
        OrdemServico os = (OrdemServico) linha[0];
        String usuarioAbertura = (String) linha[1];
        String tecnicoResp = (String) linha[2];
        String tecnicoLab = (String) linha[3];
        String patTombo = (String) linha[4];
        String patDescricao = (String) linha[5];

        // Datas formatadas
        String dataAbertura = os.getOdsDataAbertura() != null ? os.getOdsDataAbertura().format(dateFormatter) : "";
        String dataFechamento = os.getOdsDataFechamento() != null ? os.getOdsDataFechamento().format(dateFormatter) : "";
        String dataEntradaLab = os.getOdsDataEntLab() != null ? os.getOdsDataEntLab().format(dateFormatter) : "";
        String dataSaidaLab = os.getOdsDataSaidaLab() != null ? os.getOdsDataSaidaLab().format(dateFormatter) : "";
        String dataAvaliacao = os.getOdsDataAval() != null ? os.getOdsDataAval().format(dateFormatter) : "";

        // Mapeamento do status
        String statusTexto;
        switch (os.getOdsStatus()) {
            case 1 -> statusTexto = "Aberta";
            case 2 -> statusTexto = "Em Serviço";
            case 3 -> statusTexto = "Finalizada";
            case 4 -> statusTexto = "Em Avaliação";
            case 5 -> statusTexto = "Laboratório";
            default -> statusTexto = "Desconhecido";
        }

        // Mapeamento da solução
        String solucionadaTexto;
        if (os.getOdsSolucionada() == null) {
            solucionadaTexto = "";
        } else if (os.getOdsSolucionada() == 1) {
            solucionadaTexto = "Sim";
        } else if (os.getOdsSolucionada() == 2) {
            solucionadaTexto = "Não";
        } else {
            solucionadaTexto = "Desconhecido";
        }

  writer.printf(
    "%d;%s;%s;%s;%s;%s;%s;%d;%s;%s;%s;%s;%s;%s;%s;%s;%s;%s;%s;%s;%s;%s%n",
    os.getOdsId(),
    dataAbertura,
    usuarioAbertura != null ? usuarioAbertura : "",
    tecnicoResp != null ? tecnicoResp : "",
    tecnicoLab != null ? tecnicoLab : "",
    patTombo != null ? patTombo.replaceAll(";", ",") : "",
    patDescricao != null ? patDescricao.replaceAll(";", ",") : "",
    os.getDefId() != null ? os.getDefId() : 0,
    os.getOdsDescricaoDefeito() != null ? os.getOdsDescricaoDefeito().replaceAll(";", ",") : "",
    dataFechamento,
    statusTexto,
    os.getOdsDescricaoServico() != null ? os.getOdsDescricaoServico().replaceAll(";", ",") : "",
    solucionadaTexto,
    os.getOdsAvaliacaoServico() != null ? os.getOdsAvaliacaoServico() : "",
    os.isExterno() ? "Sim" : "Não",
    os.isPrioridade() ? "Sim" : "Não",
    dataEntradaLab,
    dataSaidaLab,
    os.getOdsDescricaoLab() != null ? os.getOdsDescricaoLab().replaceAll(";", ",") : "",
    dataAvaliacao,
    os.getOdsNomeContato() != null ? os.getOdsNomeContato().replaceAll(";", ",") : "",
    os.getOdsContato() != null ? os.getOdsContato().replaceAll(";", ",") : ""
);



    }

    writer.flush();

    byte[] csvBytes = out.toByteArray();
    String fileName = "ordens_servico_" + dataInicio.format(dateFormatter) + "_a_" + dataFim.format(dateFormatter) + ".csv";

    return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
            .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
            .body(csvBytes);
}

/***************************************Gráfico***************************************************** */
/***************************** Gráfico Principal (Mensal) 
 * @throws UnsupportedEncodingException *****************************/
@GetMapping("/osGrafico")
public String abrirGrafico(@RequestParam(name = "ano", required = false) Integer ano,
                           HttpServletRequest request,
                           Model m) throws UnsupportedEncodingException {

    // ========================
    // Recupera informações do usuário via cookie
    // ========================
    String nomeUsuario = CookieService.getCookie(request, "nomeUsuario");
    String idStr = CookieService.getCookie(request, "usuarioId");
    m.addAttribute("nome", nomeUsuario);

    if (idStr != null) {
        try {
            Long usuarioId = Long.parseLong(idStr);
            Usuario usuario = usuarioRepository.findByUsuId(usuarioId);
            if (usuario != null) {
                m.addAttribute("nivel", usuario.getUsuNivel());
                m.addAttribute("ativo", usuario.getUsuAtivo());
            }
        } catch (NumberFormatException e) {
            // opcional: logar erro se desejar
        }
    }

    // ========================
    // Lógica do gráfico
    // ========================
    int anoSelecionado = (ano != null) ? ano : LocalDate.now().getYear();

    List<Object[]> resultados = repository.countAllOsByMonth(anoSelecionado);

    List<Integer> meses = new ArrayList<>();
    List<Long> quantidades = new ArrayList<>();
    for (int mIndex = 1; mIndex <= 12; mIndex++) {
        meses.add(mIndex);
        quantidades.add(0L);
    }

    for (Object[] obj : resultados) {
        Integer mes = (Integer) obj[0];
        Long qtd = (Long) obj[1];
        quantidades.set(mes - 1, qtd);
    }

    m.addAttribute("meses", meses);
    m.addAttribute("quantidades", quantidades);
    m.addAttribute("anoSelecionado", anoSelecionado);

    return "osGrafico";
}


/***************************** Gráfico de Defeitos por Mês *****************************/
@GetMapping("/api/defeitos/porMes")
public ResponseEntity<List<Object[]>> totalDefeitosPorMes(
        @RequestParam("ano") int ano,
        @RequestParam("mes") int mes) {

    List<Object[]> resultados = defeitoRepo.totalPorMes(ano, mes);
    return ResponseEntity.ok(resultados);
}

/***************************** Gráfico de OS por Dia *****************************/
@GetMapping("/api/os/porDia")
public ResponseEntity<List<Object[]>> countOsPorDia(
        @RequestParam("ano") int ano,
        @RequestParam("mes") int mes) {

    List<Object[]> resultados = repository.countAllOsByDay(ano, mes);
    return ResponseEntity.ok(resultados);
}

/***************************** Gráfico Total por Tipo de Defeito *****************************/
@GetMapping("/api/defeitos/porTipo")
public ResponseEntity<List<Object[]>> totalDefeitosPorTipo(
        @RequestParam("ano") int ano,
        @RequestParam(value = "mes", required = false) Integer mes) {

    List<Object[]> resultados = defeitoRepo.countOsPorDefeito(ano, mes);
    return ResponseEntity.ok(resultados);
}



}

