const form = document.getElementById('novoPatrimonioForm');

form.addEventListener('submit', async function(event) {
    event.preventDefault();

    // Campos obrigatórios com id e nome amigável
    const camposObrigatorios = [
        {id: 'pat_tombo', nome: 'Nº do Patrimônio'},
        {id: 'pat_descricao', nome: 'Descrição'},
        {id: 'pat_situacao', nome: 'Situação'},
        {id: 'tpp_id', nome: 'Tipo de Patrimônio'},
        {id: 'loc_id', nome: 'Local'},
        {id: 'sec_id', nome: 'Secretaria'}
    ];

    // Validação dinâmica
    for (const campo of camposObrigatorios) {
        const valor = document.getElementById(campo.id).value.trim();
        if (!valor) {
            Swal.fire({
                title: 'Atenção!',
                text: `O campo "${campo.nome}" é obrigatório.`,
                background: '#ff0000b3',
                color: '#ffffff',
                position: 'center',
                width: 300,
                padding: '20px',
                confirmButtonText: 'Ok'
            });
            return; // Para o envio se algum campo estiver vazio
        }
    }

    // Preparar dados
    const data = {
        patTombo: document.getElementById('pat_tombo').value.trim().toUpperCase(),
        patDescricao: document.getElementById('pat_descricao').value.trim().toUpperCase(),
        patSituacao: parseInt(document.getElementById('pat_situacao').value),
        tppId: parseInt(document.getElementById('tpp_id').value),
        locId: parseInt(document.getElementById('loc_id').value),
        secId: parseInt(document.getElementById('sec_id').value)
    };

    // Envio via fetch
    const response = await fetch('/salvarPatrimonio', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(data)
    });

    if (response.ok) {
        Swal.fire({
            text: 'Patrimônio salvo com sucesso!',
            icon: 'success',
            background: '#4CAF50',
            color: '#ffffff',
            position: 'center',
            showConfirmButton: false,
            timer: 2000,
            width: '300px',
            padding: '20px'
        }).then(() => {
            window.location.href = '/patrimonios';
        });
    } else {
        const msg = await response.text();
        Swal.fire({
            title: 'Erro!',
            text: msg,
            icon: 'error',
            background: '#ff0000b3',
            color: '#ffffff',
            confirmButtonText: 'Ok'
        });
    }
});
