/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207‑6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/

document.addEventListener('DOMContentLoaded', () => {
    const form   = document.getElementById('recuperarSenhaForm');
    const emailI = document.getElementById('email');

    if (!form) return;

    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        const email = emailI.value.trim();
        if (!email) return;               // segurança extra

        // Desabilita botão para evitar múltiplos envios
        const btn = form.querySelector('button[type="submit"]');
        btn.disabled = true;

        try {
            const resp = await fetch('/recuperarSenha', {
                method : 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body   : 'email=' + encodeURIComponent(email)
            });

            const text = await resp.text();

            if (!resp.ok) {
                throw new Error(text || 'Erro ao enviar link.');
            }

            await mostrarAlerta('Sucesso!', text, true);

            // Redireciona após 2 s (opcional)
            setTimeout(() => window.location.href = '/login', 2000);

        } catch (err) {
            await mostrarAlerta('Erro!', err.message, false);
        } finally {
            btn.disabled = false;
        }
    });
});

/* ---------- SweetAlert2 helper ---------- */
function mostrarAlerta(titulo, msg, sucesso) {
    return Swal.fire({
        title : titulo,
        text  : msg,
        background: sucesso ? '#4CAF50' : '#710b0b',
        color : '#ffffff',
        position: 'center',
        showConfirmButton: false,
        timer : 2000,
        width : '300px',
        padding: '20px',
        customClass: {
            popup : 'custom-popup',
            title : 'custom-title',
            content: 'custom-content',
            confirmButton: 'custom-btn'
        }
    });
}
