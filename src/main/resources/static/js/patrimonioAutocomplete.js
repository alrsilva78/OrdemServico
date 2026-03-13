document.addEventListener('DOMContentLoaded', () => {
    const localInput = document.getElementById('localSearch');
    const patrimonioInput = document.getElementById('patrimonio');
    const nPatrimonioInput = document.getElementById('npatrimonio');
    const tPatrimonioInput = document.getElementById('tpatrimonio');
    const patrimonioList = document.getElementById('patrimonioList');
    const patIdHiddenInput = document.getElementById('patId');
    const msgDiv = document.getElementById('msgPatrimonio');

    let patrimonios = [];

    // 1️⃣ Carrega os patrimônios conforme o local selecionado
    localInput.addEventListener('change', async () => {
        const localSelecionado = localInput.value.trim();
        if (!localSelecionado) return;

        try {
            const response = await fetch(`/api/patrimonios/por-local?local=${encodeURIComponent(localSelecionado)}`);
            if (!response.ok) throw new Error('Erro ao buscar patrimônios');

            patrimonios = await response.json();
            patrimonioList.innerHTML = '';
            patIdHiddenInput.value = '';
            nPatrimonioInput.value = '';
            tPatrimonioInput.value = '';

            if (patrimonios.length === 0) {
                msgDiv.textContent = 'Nenhum patrimônio encontrado para este local.';
                return;
            }

            msgDiv.textContent = '';

            // 🔹 Monta o datalist com ID único
            patrimonios.forEach(p => {
                const opt = document.createElement('option');
                opt.value = `${p.patTombo} - ${p.patDescricao}`;
                opt.dataset.patId = p.patId; // ID único
                patrimonioList.appendChild(opt);
            });
        } catch (err) {
            console.error('Erro ao buscar patrimônios:', err);
            patrimonioList.innerHTML = '';
            msgDiv.textContent = 'Erro ao carregar patrimônios.';
        }
    });

    // 2️⃣ Ao selecionar um patrimônio, buscar os dados pelo patId (único)
    patrimonioInput.addEventListener('change', async () => {
        const valorSelecionado = patrimonioInput.value.trim();
        const opt = [...patrimonioList.options].find(o => o.value === valorSelecionado);

        // Se não encontrar o valor no datalist, limpa os campos
        if (!opt) {
            nPatrimonioInput.value = '';
            tPatrimonioInput.value = '';
            patIdHiddenInput.value = '';
            msgDiv.textContent = 'Patrimônio não encontrado nesta lista.';
            return;
        }

        const patId = opt.dataset.patId;
        patIdHiddenInput.value = patId;
        msgDiv.textContent = '';

        try {
            // 🔹 Busca pelo ID único
            const response = await fetch(`/api/patrimonios/dados/${patId}`);
            if (!response.ok) throw new Error('Patrimônio não encontrado');

            const dados = await response.json();
            nPatrimonioInput.value = dados.numeroPatrimonio || '';
            tPatrimonioInput.value = dados.tipoPatrimonio || '';
        } catch (err) {
            console.error('Erro ao buscar dados do patrimônio:', err);
            nPatrimonioInput.value = '';
            tPatrimonioInput.value = '';
            msgDiv.textContent = 'Erro ao carregar dados do patrimônio.';
        }
    });
});
