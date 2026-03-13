/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.security.interceptor;

import com.pmbr.ordemservico.entity.Usuario;
import com.pmbr.ordemservico.security.repository.UsuarioRepository;
import com.pmbr.ordemservico.security.service.CookieService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class RestricaoOsInterceptor implements HandlerInterceptor {

    private final UsuarioRepository usuarioRepo;

    public RestricaoOsInterceptor(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // 1️⃣ Obtém cookie do usuário
        String idStr = CookieService.getCookie(request, "usuarioId");
        if (idStr == null) {
            // Não logado → redireciona para login
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        // 2️⃣ Converte para Long com try/catch
        Long usuarioId;
        try {
            usuarioId = Long.parseLong(idStr);
        } catch (NumberFormatException e) {
            // Cookie adulterado ou inválido → redireciona para login
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        // 3️⃣ Busca usuário no banco
        Usuario u = usuarioRepo.findByUsuId(usuarioId);
        if (u == null) {
            // Usuário não existe → redireciona para login
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        // 4️⃣ Verifica permissões por rota
        String requestURI = request.getRequestURI();

        // Regra para /home, /abrirOs, /osAberta, /osAvaliacao / osFinalizada - nivel 1 , 2 e 3
        boolean isHomeOrAbrirOs = requestURI.startsWith("/home") ||
                                  requestURI.startsWith("/abrirOs") ||
                                  requestURI.startsWith("/osAberta") ||
                                  requestURI.startsWith("/osAvaliacao")||
                                  requestURI.startsWith("/osFinalizada");

        if (isHomeOrAbrirOs) {
            boolean bloqueado = (u.getUsuNivel() != 1 && u.getUsuNivel() != 2 && u.getUsuNivel() != 3)
                                || u.getUsuAtivo() != 1;
            if (bloqueado) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN); // logado sem permissão
                return false;
            }
            return true;
        }

        // Avaliar OS → apenas nível 1 e 3 ativos
        boolean isAvaliarOs = requestURI.startsWith("/avaliarOs");

        if (isAvaliarOs) {
            boolean bloqueado = (u.getUsuNivel() != 1 && u.getUsuNivel() != 3)
                                || u.getUsuAtivo() != 1;
            if (bloqueado) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                return false;
            }
            return true;
        }

        // Novo local / editar usuários → apenas nível 1 ativo
        boolean isNovoLocal = requestURI.startsWith("/usuarios") ||
                              requestURI.startsWith("/editarUsuarios")||
                                requestURI.startsWith("/osAnalitico")||
                                requestURI.startsWith("/osExtracao")||
                                requestURI.startsWith("/osGrafico")||
                               requestURI.startsWith("/historico");

        if (isNovoLocal) {
            boolean permitidoNovoLocal = u.getUsuNivel() == 1 && u.getUsuAtivo() == 1;
            if (!permitidoNovoLocal) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                return false;
            }
            return true;
        }

        // Regra padrão para demais rotas (nível 1 ou 2 ativos)
        boolean permitido = (u.getUsuNivel() == 1 || u.getUsuNivel() == 2)
                             && u.getUsuAtivo() == 1;

        if (!permitido) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }

        return true;
    }
}
