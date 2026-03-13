document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById('formNovoTipoLocal');

    form.addEventListener('submit', function(e) {
        e.preventDefault();

        const tipoNome = document.getElementById('tipoNome').value.trim();

        if (!tipoNome) {
            Swal.fire({
                text: 'O campo Nome do Tipo Local é obrigatório.',
                title: 'Atenção!',
            background: '#ff0000b3',
            color: '#ffffff',
            position: 'center',
            width: 300,
            padding: '20px',
            confirmButtonText: 'Ok'
            });
            return;
        }

        const data = { tpl_nome: tipoNome };

        fetch('/salvarNovoTipoLocal', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        })
        .then(response => {
            if (!response.ok) {
                return response.text().then(text => { throw new Error(text) });
            }
            return response.text();
        })
        .then(msg => {
            Swal.fire({
                icon: 'success',
                title: 'Sucesso',
                text: msg,
                background: '#4CAF50',
                color: '#ffffff',
                position: 'center',
                showConfirmButton: false,
                timer: 2000,
                width: '300px',
                padding: '20px'
            }).then(() => {
                window.location.href = '/tipoLocal';
            });
        })
        .catch(err => {
            Swal.fire({
                text: err.message,
                 title: 'Atenção!',
            background: '#ff0000b3',
            color: '#ffffff',
            position: 'center',
            width: 300,
            padding: '20px',
            confirmButtonText: 'Ok'
            });
        });
    });
});

// ******************************
// Title dinâmico no campo de entrada
// ******************************
const inputTipoNome = document.getElementById('tipoNome');
if (inputTipoNome) {
    inputTipoNome.addEventListener('input', function() {
        this.title = this.value;
    });
}