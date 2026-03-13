/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/

package com.pmbr.ordemservico.security.service.authenticator;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration

public class LoginInterceptorAppConfig implements WebMvcConfigurer {

    @Autowired

    private LoginInterceptor loginInterceptor;

    @Override

    public void addInterceptors(InterceptorRegistry registry){
        registry.addInterceptor(loginInterceptor).excludePathPatterns(
        "/login",
        "/logar",
        "/erro",
        "/recuperarSenha",
        "/resetarSenha",
        "/registroUsuario",
        "/css/**",       
        "/js/**",        
        "/img/**",
         "/videos/**",
        "/registro",
        "/api/locais/**"
        );
    }
}

