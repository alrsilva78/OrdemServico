document.addEventListener('DOMContentLoaded', () => {
    const form = document.querySelector('form');
    if (!form) return;

    // --- ALERTA DE SUCESSO NA PÁGINA LISTA ---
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

    // --- BLOQUEAR SUBMIT SE CAMPO VAZIO ---
    form.addEventListener('submit', (e) => {
        e.preventDefault(); // SEMPRE bloqueia no início

        const campo = document.getElementById('tppNome');

        // Validação do campo
        if (!campo || campo.value.trim() === '') {
            Swal.fire({
                title: 'Atenção!',
                text: 'O campo "Nome do Tipo de Patrimônio" é obrigatório.',
                background: '#ff0000b3',
                color: '#ffffff',
                confirmButtonText: 'Ok'
            }).then(() => campo.focus());
            return; 
        }
        form.submit();
    });
});

