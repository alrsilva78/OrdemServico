/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.security.controller;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.pmbr.ordemservico.entity.Usuario;
import com.pmbr.ordemservico.security.entity.PasswordResetToken;
import com.pmbr.ordemservico.security.repository.PasswordResetTokenRepository;
import com.pmbr.ordemservico.security.repository.UsuarioRepository;
import com.pmbr.ordemservico.security.service.CookieService;
import com.pmbr.ordemservico.security.service.EmailService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@Controller
public class LoginController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String homeRedirect() {
        return "redirect:/home";
    }


    @PostMapping("/logar")
    public String loginUsuario(Usuario usuario, Model model, HttpServletResponse response) throws UnsupportedEncodingException {
        Usuario usuarioBanco = this.usuarioRepository.findByUsuEmail(usuario.getUsuEmail());

        if (usuarioBanco != null && passwordEncoder.matches(usuario.getUsuSenha(), usuarioBanco.getUsuSenha())) {
            CookieService.setCookie(response, "usuarioId", String.valueOf(usuarioBanco.getUsuId()), 32400);
            CookieService.setCookie(response, "nomeUsuario", usuarioBanco.getUsuNome(), 32400);
            CookieService.setCookie(response, "nomeEmail", usuarioBanco.getUsuEmail(), 32400);
            return "redirect:/";
        }

        model.addAttribute("erro", "Usuário ou Senha Inválido!");
        return "login";
    }

    /******************************************************************************* */

   @GetMapping("/sair")
    public String sair(HttpServletRequest request, HttpServletResponse response) throws UnsupportedEncodingException {
    // Remove o cookie do usuário
    CookieService.setCookie(response, "usuarioId", "", 0);
    
    // Invalida a sessão atual
    request.getSession().invalidate();

    // Redireciona para o login
    return "redirect:/login";
}

/************************************************************************************ */


    @GetMapping("/registroUsuario")
    public String registro() {
        return "registro";
    }

    @PostMapping("/registroUsuario")
public ResponseEntity<?> registroUsuario(@Valid @RequestBody Usuario usuario,
                                         BindingResult result) {

    /* --- validações --- */
    if (result.hasErrors()) {
        return ResponseEntity.badRequest()
                .body("Erro de validação: "
                      + result.getAllErrors().get(0).getDefaultMessage());
    }
    if (usuarioRepository.findOptionalByUsuEmail(usuario.getUsuEmail()).isPresent()) {
        return ResponseEntity.badRequest()
                .body("O email informado já está cadastrado.");
    }

    /* --- valores obrigatórios --- */
    // 1. senha criptografada
    usuario.setUsuSenha(passwordEncoder.encode(usuario.getUsuSenha()));

    // 2. níveis / status padrão
    usuario.setUsuAtivo(0);           // 1 = ativo
    usuario.setUsuNivel(3);           // 2 = usuário comum

    // 3. locId – se for FK obrigatória, atribua um “local padrão”
    if (usuario.getLocId() == null) {
        usuario.setLocId(1L);         // <- id que exista na tabela LOCAL
    }

    try {
        usuarioRepository.save(usuario);
        return ResponseEntity.ok("Usuário registrado com sucesso!");
    } catch (Exception ex) {
        ex.printStackTrace();         // log completo no console
        return ResponseEntity.internalServerError()
                .body("Erro interno ao registrar usuário.");
    }
}

/*******************************Alterar Senha************************************** */

    @GetMapping("/alterarSenha")
    public String alterarSenha() {
        return "alterarSenha";
    }

    @PostMapping("/alterarSenha")
    public ResponseEntity<?> alterarSenha(@RequestBody AlterarSenhaRequest alterarSenhaRequest) {
        Usuario usuario = usuarioRepository.findByUsuEmail(alterarSenhaRequest.getEmail());
        if (usuario == null) {
            return ResponseEntity.badRequest().body(new ResponseMessage("Usuário não encontrado"));
        }

        if (!passwordEncoder.matches(alterarSenhaRequest.getSenhaAntiga(), usuario.getUsuSenha())) {
            return ResponseEntity.badRequest().body(new ResponseMessage("Senha antiga incorreta."));
        }

        if (alterarSenhaRequest.getNovaSenha().length() < 6) {
            return ResponseEntity.badRequest().body(new ResponseMessage("A nova senha deve ter pelo menos 6 caracteres."));
        }

        if (!alterarSenhaRequest.getNovaSenha().equals(alterarSenhaRequest.getConfirmaSenha())) {
            return ResponseEntity.badRequest().body(new ResponseMessage("A nova senha e a confirmação devem ser iguais."));
        }

        usuario.setUsuSenha(passwordEncoder.encode(alterarSenhaRequest.getNovaSenha()));
        usuarioRepository.save(usuario);

        return ResponseEntity.ok().body(new ResponseMessage("Senha alterada com sucesso!"));
    }

    @GetMapping("/recuperarSenha")
    public String recuperarSenha() {
        return "recuperarSenha";
    }

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private EmailService emailService;

    @Value("${api.base.url}")
    private String apiBaseUrl;

    @PostMapping("/recuperarSenha")
    public ResponseEntity<?> enviarEmailRecuperacao(@RequestParam("email") String email) {
        Usuario usuario = usuarioRepository.findByUsuEmail(email);
        if (usuario == null) {
            return ResponseEntity.badRequest().body("Email não encontrado.");
        }

        String token = UUID.randomUUID().toString();
        PasswordResetToken tokenEntity = new PasswordResetToken();
        tokenEntity.setToken(token);
        tokenEntity.setEmail(email);
        tokenEntity.setDataExpiracao(LocalDateTime.now().plusMinutes(10));
        tokenRepository.save(tokenEntity);

        String link = apiBaseUrl + "/resetarSenha?token=" + token;
        emailService.enviarEmail(email, "Recuperação de Senha", 
            "Clique no link para redefinir sua senha: " + link + "\nLink expira em 10 min.");

        return ResponseEntity.ok("Link de recuperação enviado para o email.");
    }

    @Transactional
    @GetMapping("/resetarSenha")
    public String resetarSenhaForm(@RequestParam("token") String token, Model model) {
        Optional<PasswordResetToken> tokenOpt = tokenRepository.findByToken(token);

        if (tokenOpt.isEmpty() || tokenOpt.get().isExpirado()) {
            return "tokenInvalido";
        }

        model.addAttribute("token", token);
        return "resetarSenha";
    }

    @PostMapping("/resetarSenha")
    public String processarReset(
            @RequestParam("token") String token,
            @RequestParam("novaSenha") String novaSenha,
            Model model) {

        model.addAttribute("debugToken", token);
        model.addAttribute("debugNovaSenha", novaSenha);

        Optional<PasswordResetToken> tokenOpt = tokenRepository.findByToken(token);

        if (tokenOpt.isEmpty() || tokenOpt.get().isExpirado()) {
            model.addAttribute("erro", "Token inválido ou expirado");
            return "resetarSenha";
        }

        PasswordResetToken resetToken = tokenOpt.get();
        model.addAttribute("debugEmail", resetToken.getEmail());

        Usuario usuario = usuarioRepository.findByUsuEmail(resetToken.getEmail());

        model.addAttribute("debugSenhaAtual", usuario.getUsuSenha());

        String senhaCriptografada = passwordEncoder.encode(novaSenha);
        usuario.setUsuSenha(senhaCriptografada);
        usuarioRepository.save(usuario);

        model.addAttribute("debugSenhaCriptografada", senhaCriptografada);

        tokenRepository.delete(resetToken);

        model.addAttribute("debugMensagem", 
            "Senha alterada com sucesso para o email: " + resetToken.getEmail());

        return "resetarSenha";
    }

    /********************************************** */
    @GetMapping("/acessoNegado")
    public String acessoNegado(Model m) {
    m.addAttribute("titulo", "Acesso restrito");
    m.addAttribute("mensagem", "Apenas usuários nível 1 ativos podem acessar esta página.");
    return "acessoNegado";   // thymeleaf/acessoNegado.html
}

}
