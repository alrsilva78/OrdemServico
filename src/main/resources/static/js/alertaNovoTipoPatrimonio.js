/*************************Novo Tipo Patrimônio******************************* */

document.addEventListener('DOMContentLoaded', () => {
    // ✅ Alerta de sucesso após salvar
    const sucesso = document.body.dataset.sucesso === 'true';
    if (sucesso) {
        Swal.fire({
            text: 'Tipo de Patrimônio salvo com sucesso!',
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
    const form = document.querySelector('form[th\\:action="@{/salvarTipoPatrimonio}"]') || 
                 document.querySelector('form[action="/salvarTipoPatrimonio"]');
    if (form) {
        form.addEventListener('submit', (e) => {
            const tppNome = document.getElementById('tppNome');
            if (!tppNome.value.trim()) {
                e.preventDefault(); // bloqueia envio
                Swal.fire({
                    text: 'O campo Nome do Tipo de Patrimônio é obrigatório!',
                    title: 'Atenção!',
                     background: '#ff0000b3',
                    color: '#ffffff',
                    position: 'center',
                    showConfirmButton: true,
                    confirmButtonText: 'OK',
                    width: '300px',
                    padding: '20px'
                });
                tppNome.focus();
            }
        });
    }
});