// Função auxiliar para validar campo vazio
const validarCampo = (id, nomeCampo) => {
    const campo = document.getElementById(id);
    if (!campo || !campo.value.trim()) {
        Swal.fire({
            title: 'Atenção!',
            text: `O campo "${nomeCampo}" é obrigatório.`,
            background: '#ff0000b3',
            color: '#ffffff',
            position: 'center',
            width: 300,
            padding: '20px',
            confirmButtonText: 'Ok'
        });
        return false;
    }
    return true;
};

// Função para recuperar o ID do datalist
const getIdFromDatalist = (inputId, datalistId) => {
    const input = document.getElementById(inputId);
    if (!input) return null;
    const value = input.value;
    const options = document.getElementById(datalistId)?.options || [];
    for (let i = 0; i < options.length; i++) {
        if (options[i].value === value) {
            return options[i].dataset.id;
        }
    }
    return null;
};

// Função principal para validar e enviar
const validarEEnviar = (form, isNovo) => {
    // Validando todos os campos requeridos
     if (!validarCampo('tipoLocal', 'Tipo de Local')) return;
    if (!validarCampo('secretaria', 'Secretaria')) return;
    if (!validarCampo('nome', 'Nome')) return;
    if (!validarCampo('diretoria', 'Diretoria')) return;
    if (!validarCampo('endereco', 'Endereço')) return;
   

    const tipoLocalId = getIdFromDatalist('tipoLocal', 'tipoLocalList');
    const secretariaId = getIdFromDatalist('secretaria', 'secretariaList');

    const localData = {
        locNome: document.getElementById('nome').value.toUpperCase(),
        locDiretoria: document.getElementById('diretoria').value.toUpperCase(),
        locEndereco: document.getElementById('endereco').value,
        locTelefone: document.getElementById('telefone')?.value || '',
        locCelular: document.getElementById('celular')?.value || '',
        tplId: tipoLocalId,
        secId: secretariaId
    };

    if (isNovo) {
        fetch('/salvarLocal', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(localData)
        })
        .then(response => {
            if (response.ok) return response.text();
            else throw new Error('Erro ao salvar local');
        })
        .then(mensagem => {
            Swal.fire({
                text: mensagem,
                icon: 'success',
                background: '#4CAF50',
                color: '#ffffff',
                position: 'center',
                showConfirmButton: false,
                timer: 2000,
                width: '300px',
                padding: '20px'
            }).then(() => { window.location.href = '/locais'; });
        })
        .catch(error => {
            Swal.fire({
                icon: 'error',
                title: 'Erro',
                text: error.message
            });
        });
    } else {
        form.submit(); // Editar envia normalmente
    }
};

// Ativa validação nos dois formulários
['formNovoLocal', 'formEditarLocal'].forEach(formId => {
    const form = document.getElementById(formId);
    if (form) {
        form.addEventListener('submit', function (e) {
            e.preventDefault();
            validarEEnviar(form, formId === 'formNovoLocal');
        });
    }
});

/******************* Title para inputs e selects *************************/

// Inputs com datalist (Novo Local)
['tipoLocal', 'secretaria'].forEach(id => {
    const input = document.getElementById(id);
    if (input) {
        input.addEventListener('input', function() {
            this.title = this.value;
        });
    }
});

// Selects (Editar Local)

const atualizarTitleSelect = (selectId) => {
    const select = document.getElementById(selectId);
    if (!select || !select.options || select.selectedIndex < 0) return;

    // Atualiza ao carregar
    select.title = select.options[select.selectedIndex]?.text || "";

    // Atualiza ao mudar
    select.addEventListener('change', function() {
        this.title = this.options[this.selectedIndex]?.text || "";
    });
};

// só executa nos selects que realmente existem
['tipoLocalSelect', 'secretariaSelect'].forEach(atualizarTitleSelect);



/****************************************************************** */


