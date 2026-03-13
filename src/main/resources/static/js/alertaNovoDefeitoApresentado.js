/*************************Novo Defeito Apresentado******************************* */

document.addEventListener('DOMContentLoaded', () => {
    // ✅ Alerta de sucesso após salvar
    const sucesso = document.body.dataset.sucesso === 'true';
    if (sucesso) {
        Swal.fire({
            text: 'Defeito Apresentado salvo com sucesso!',
            icon: 'success',
            background: '#4CAF50',
            color: '#ffffff',
            position: 'center',
            showConfirmButton: false,
            timer: 2000,
            width: '300px',
            padding: '20px'
        });
    }

    // ✅ Validação do campo obrigatório no submit
    const form = document.querySelector('form[action="/salvarDefeitoApresentado"]');
    if (form) {
        form.addEventListener('submit', (e) => {
            // mesmo id do input no HTML
            const defNome = document.getElementById('defNome');
            if (!defNome.value.trim()) {
                e.preventDefault(); // bloqueia envio do formulário
                Swal.fire({
                    title: 'Atenção!',
                    text: 'O campo Nome do Defeito Apresentado é obrigatório!',
                    background: '#ff0000b3',
                    color: '#ffffff',
                    position: 'center',
                    showConfirmButton: true,
                    confirmButtonText: 'OK',
                    width: '300px',
                    padding: '20px'
                });
                defNome.focus();
            }
        });
    }
});
