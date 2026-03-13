function aplicarMascaraTelefone(input) {
    input.addEventListener('input', function () {
        let numero = input.value.replace(/\D/g, '');

        if (numero.length > 11) numero = numero.slice(0, 11);

        if (numero.length >= 2 && numero.length <= 6) {
            input.value = `(${numero.slice(0, 2)})${numero.slice(2)}`;
        } else if (numero.length > 6) {
            input.value = `(${numero.slice(0, 2)})${numero.slice(2, 7)}-${numero.slice(7)}`;
        } else {
            input.value = numero;
        }
    });
}

document.addEventListener('DOMContentLoaded', function () {
    const ids = ['usutelefone', 'usucelular', 'loc_telefone', 'loc_celular', 'celular','telefone','telefoneContato'];

    ids.forEach(id => {
        const input = document.getElementById(id);
        if (input) aplicarMascaraTelefone(input);
    });
});
