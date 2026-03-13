/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207‑6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/

document.addEventListener('DOMContentLoaded', () => {

    const form = document.getElementById('registroForm');

    form.addEventListener('submit', async (event) => {
        event.preventDefault();            // Evita o submit tradicional

        // Coleta e adapta os dados para o modelo Usuario
        const senha        = document.getElementById('senha').value;
        const confirma     = document.getElementById('novasenha').value;

        if (senha !== confirma) {
            exibirMensagemErro('As senhas não coincidem. Por favor, tente novamente.');
            return;
        }

        const data = {
            usuNome : document.getElementById('user').value,
            usuEmail: document.getElementById('email').value,
            usuTelefone : document.getElementById('usutelefone').value,
            usuCelular : document.getElementById('usucelular').value,
            locId : document.getElementById('locId').value,
            usuSenha: senha
        };

        try {
            const response = await fetch('/registroUsuario', {
                method : 'POST',
                headers: { 'Content-Type': 'application/json' },
                body   : JSON.stringify(data)
            });

            if (response.ok) {
                exibirMensagemSucesso('Usuário registrado com sucesso', () => {
                    window.history.length > 1 ? window.history.back() : window.location.href = '/home';
                });
            } else {
                const errorMessage = await response.text();
                exibirMensagemErro(errorMessage || 'Erro inesperado ao registrar usuário.');
            }

        } catch (error) {
            console.error('Erro ao registrar usuário:', error);
            exibirMensagemErro('Ocorreu um erro ao tentar registrar o usuário. Verifique sua conexão.');
        }
    });
});

/* ----------------------- Alert helpers ---------------------- */

function exibirMensagemErro(mensagem) {
    Swal.fire({
        title: 'Atenção!',
        text: mensagem,
        background: '#ff0000b3',
        color: '#ffffff',
        position: 'center',
        showConfirmButton: false,
        timer: 2000,
        width: '300px',
        padding: '20px',
        customClass: {
            popup: 'custom-popup',
            title: 'custom-title',
            content: 'custom-content',
            confirmButton: 'custom-btn'
        }
    });
}

function exibirMensagemSucesso(mensagem, callback) {
    Swal.fire({
        title: 'Sucesso!',
        text : mensagem,
        background: '#4CAF50',
        color: '#ffffff',
        position: 'center',
        showConfirmButton: false,
        timer: 2000,
        width: '300px',
        padding: '20px',
        customClass: {
            popup: 'custom-popup',
            title: 'custom-title',
            content: 'custom-content',
            confirmButton: 'custom-btn'
        }
    }).then(callback);
}
