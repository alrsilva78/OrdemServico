/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.config;

import com.pmbr.ordemservico.security.interceptor.RestricaoOsInterceptor;
import com.pmbr.ordemservico.security.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new RestricaoOsInterceptor(usuarioRepo))
                .addPathPatterns(
                    // Regra padrão para outras rotas (nível 1 ou 2 ativos)
                    "/osEmServico/**",
                    "/osTodas/**",
                    "/locais/**",
                     "/tipoLocal/**",
                     "/editarOsAberta/**",
                     "/porEmServico/**",
                     "/atenderOs/**",
                     "/editarOsServico/**",
                    "/novoLocal",
                    "/novoLocal/**",
                     "/editarLocal",
                    "/editarLocal/**",
                    "/novoTipoLocal",
                    "/novoTipoLocal/**",
                    "/secretarias",
                    "/secretarias/**",
                     "/editarSecretarias",
                    "/editarSecretarias/**",
                     "/novaSecretaria",
                    "/novaSecretaria/**",
                    "/patrimonios",
                    "/patrimonios/**",
                    "/novoPatrimonio",
                    "/novoPatrimonio/**",
                     "/osEmLaboratorio",
                    "/osEmLaboratorio/**",
                     "/enviarParaLaboratorio",
                    "/enviarParaLaboratorio/**",
                    "/porEmServico",
                    "/porEmServico/**",
                    "/atenderOsLab",
                    "/atenderOsLab/**",
                    "/porEmServicoLab/**",
                    "/editarPatrimonio",
                    "/editarPatrimonio/**",
                    "/tipoPatrimonio",
                    "/tipoPatrimonio/**",
                    "/editarTipoPatrimonio",
                    "/editarTipoPatrimonio/**",
                    "/novoTipoPatrimonio",
                    "/novoTipoPatrimonio/**",
                     "/defeitoApresentado",
                    "/defeitoApresentado/**",
                    "/editarDefeitoApresentado",
                    "/editarDefeitoApresentado/**",
                    "/novoDefeitoApresentado",
                    "/novoDefeitoApresentado/**",
                    "/contatos",
                    "/contatos/**",
                    // Regra ESPECÍFICA para (apenas nível 1 ativo)
                    "/usuarios",
                    "/usuarios/**",
                    "/editarUsuarios",
                    "/editarUsuarios/**",
                    "/historico",
                    "/historico/**",
                    "/osAnalitico",
                    "/osAnalitico/**",
                    "/osExtracao",
                    "/osExtracao/**",
                     "/osGrafico",
                    "/osGrafico/**",
                     // Regra ESPECÍFICA para (apenas nível 1 2 e 3  ativo)
                    "/home",
                    "/home/**",
                    "/abrirOs",
                    "/abrirOs/**",
                     "/osAberta",
                    "/osAberta/**",
                     "/osAvaliacao",
                    "/osAvaliacao/**",
                    "/osFinalizada/**",
                    "/osFinalizada",
                    // Regra ESPECÍFICA para (apenas nível 1 e 3  ativo)
                     "/avaliarOs",
                      "/avaliarOs/**"
                );
    }
}