/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207‑6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/

document.getElementById('redefinirSenhaForm')
        .addEventListener('submit', async function (e) {
    e.preventDefault();                       // Evita o submit padrão

    // Coleta campos
    const email          = document.getElementById('email'         ).value.trim();
    const senhaAntiga    = document.getElementById('senha'         ).value;
    const novaSenha      = document.getElementById('novasenha'     ).value.trim();
    const confirmaSenha  = document.getElementById('confirmasenha' ).value.trim();

    // Validação frontend
    if (novaSenha !== confirmaSenha) {
        exibirAlerta('Senhas não coincidem!',
                     'A nova senha e a confirmação devem ser iguais.',
                     false);
        return;
    }

    const payload = {
        email,
        senhaAntiga,
        novaSenha,
        confirmaSenha          //  ➜ agora vai ao backend
    };

    try {
        const resp = await fetch('/alterarSenha', {
            method : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body   : JSON.stringify(payload)
        });

        const body = await resp.json();

        if (!resp.ok) {
            throw new Error(body.message || 'Erro ao alterar senha.');
        }

        exibirAlerta('Senha alterada!',
                     body.message || 'Sua senha foi atualizada.',
                     true);

        setTimeout(() => window.location.href = '/login', 2000);

    } catch (err) {
        exibirAlerta('Erro',
                     err.message || 'Falha inesperada.',
                     false);
    }
});

/* -------------------- helper SweetAlert2 -------------------- */
function exibirAlerta(titulo, mensagem, sucesso) {
    Swal.fire({
        title: titulo,
        text : mensagem,
        background: sucesso ? '#4CAF50' : '#710b0b',
        color: '#ffffff',
        position: 'center',
        showConfirmButton: false,
        timer: 2000,
        width: '300px',
        padding: '20px',
        customClass: {
            popup : 'custom-popup',
            title : 'custom-title',
            content: 'custom-content',
            confirmButton: 'custom-btn'
        }
    });
}
