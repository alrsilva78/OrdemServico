async function carregarLocais() {
    try {
        const response = await fetch('/api/locais');
        if (!response.ok) throw new Error('Erro na resposta da API');

        const locais = await response.json();
        locais.sort((a, b) => a.locNome.localeCompare(b.locNome));

        const datalist = document.getElementById('locais');
        datalist.innerHTML = '';

        locais.forEach(local => {
            const option = document.createElement('option');
            option.value = local.locNome;   // mostra o nome ao usuário
            option.dataset.id = local.locId; // guarda o id escondido
            datalist.appendChild(option);
        });

        // quando o usuário escolher/digitar
        const inputNome = document.getElementById('locNome');
        const inputId = document.getElementById('locId');

        inputNome.addEventListener('input', () => {
            const option = Array.from(datalist.options)
                .find(opt => opt.value === inputNome.value);

            if (option) {
                inputId.value = option.dataset.id; // salva o id
            } else {
                inputId.value = ""; // limpa se não for válido
            }
        });

    } catch (error) {
        console.error('Erro ao carregar locais:', error);
    }
}

document.addEventListener('DOMContentLoaded', carregarLocais);
