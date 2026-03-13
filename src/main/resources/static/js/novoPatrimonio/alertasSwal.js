document.addEventListener("DOMContentLoaded", function () {

    // Função genérica para criar alertas Swal de confirmação
    function adicionarSwal(formId, titulo, corBackground) {
        const form = document.getElementById(formId);
        if (!form) return; // se não existir, sai

        form.addEventListener("submit", function (e) {
            e.preventDefault();
            Swal.fire({
                title: titulo,
                showCancelButton: true,
                confirmButtonText: 'Sim, salvar',
                cancelButtonText: 'Cancelar',
                background: corBackground,
                color: '#ffffff',
                position: 'center',
                width: '300px',
                padding: '20px'
            }).then((result) => {
                if (result.isConfirmed) {
                    e.target.submit();
                }
            });
        });
    }

    // Função genérica para validar campo obrigatório (input ou textarea)
    function validarCampoObrigatorio(formId, campoId, mensagem) {
        const form = document.getElementById(formId);
        const campo = document.getElementById(campoId);
        if (!form || !campo) return;

        form.addEventListener("submit", function (e) {
            if (!campo.value.trim()) {
                e.preventDefault();
                Swal.fire({
                    title: 'Atenção!',
                    text: mensagem,
                    background: '#ff0000b3',
                    color: '#ffffff',
                    position: 'center',
                    width: 300,
                    padding: '20px',
                    confirmButtonText: 'Ok'
                }).then(() => campo.focus());
            }
        });
    }

    // Função genérica para validar radio ou checkbox obrigatório
    function validarRadioObrigatorio(formId, name, mensagem) {
        const form = document.getElementById(formId);
        if (!form) return;

        form.addEventListener("submit", function (e) {
            const selecionado = document.querySelector(`input[name="${name}"]:checked`);
            if (!selecionado) {
                e.preventDefault();
                Swal.fire({
                    title: 'Atenção!',
                    text: mensagem,
                    background: '#ff0000b3',
                    color: '#ffffff',
                    position: 'center',
                    width: 300,
                    padding: '20px',
                    confirmButtonText: 'Ok'
                });
            }
        });
    }

    // Função genérica para validar select obrigatório
    function validarSelectObrigatorio(formId, selectId, mensagem) {
        const form = document.getElementById(formId);
        const select = document.getElementById(selectId);
        if (!form || !select) return;

        form.addEventListener("submit", function (e) {
            if (!select.value) {
                e.preventDefault();
                Swal.fire({
                    title: 'Atenção!',
                    text: mensagem,
                    background: '#ff0000b3',
                    color: '#ffffff',
                    position: 'center',
                    width: 300,
                    padding: '20px',
                    confirmButtonText: 'Ok'
                }).then(() => select.focus());
            }
        });
    }

    // ===== Adiciona alertas Swal de confirmação =====
    adicionarSwal("osFormEditarOs", "Confirmar a edição?", '#007bffb3');
    adicionarSwal("osFormPorEmServico", "Por em Serviço?", '#007bffb3');
    adicionarSwal("osFormAtender", "Por em Avaliação?", '#007bffb3');
    adicionarSwal("osFormEditarServico", "Confirma a edição?", '#007bffb3');
    adicionarSwal("osFormEnviarLab", "Enviar para o Laboratório?", '#007bffb3');
    adicionarSwal("osFormEditarLaboratorio", "Confirma a edição?", '#007bffb3');

    // ===== Validações de campos obrigatórios =====
    validarCampoObrigatorio("osFormEditarOs", "ddefeito", "Por favor, descreva o defeito");
    validarCampoObrigatorio("osFormEditarServico", "dservico", "O campo Descrição do Serviço é obrigatório!");
    validarSelectObrigatorio("osFormPorEmServico", "usuIdTecResp", "Por favor, selecione um Técnico Responsável.");
    validarRadioObrigatorio("osFormAvaliarOs", "odsAvaliacaoServico", "Por favor, escolha uma avaliação de 0 a 5.");
    validarRadioObrigatorio("osFormAvaliarOs", "odsSolucionada", "Por favor, indique se a OS foi resolvida.");

    // ===== Validações de campos obrigatórios - Novo Local =====
    validarCampoObrigatorio("formNovoLocal", "tipoLocal", "O campo Tipo é obrigatório!");
    validarCampoObrigatorio("formNovoLocal", "secretaria", "O campo Secretaria é obrigatório!");
    validarCampoObrigatorio("formNovoLocal", "nome", "O campo Nome é obrigatório!");
});

/**********************************Editar Tipo Local************************************************ */
document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("formEditarTipoLocal");
    if (!form) return;

    form.addEventListener("submit", function(e) {
        e.preventDefault(); // impede envio padrão

        // 🔹 valida campo obrigatório
        if (!validarCampo('tpl_nome', 'Nome do Tipo Local')) return;

        const formData = new FormData(form);

        fetch(form.action, {
            method: "POST",
            body: formData
        })
        .then(response => {
            if (response.ok) return response.text();
            else throw new Error("Erro ao salvar o Tipo de Local");
        })
        .then(() => {
            Swal.fire({
                icon: "success",
                title: "Sucesso!",
                text: "Tipo de Local salvo com sucesso!",
                background: '#4CAF50',
                color: '#ffffff',
                position: 'center',
                showConfirmButton: false,
                timer: 2000,
                width: '300px',
                padding: '20px'
            }).then(() => {
                window.location.href = "/tipoLocal";
            });
        })
        .catch(error => {
            Swal.fire({
                icon: "error",
                title: "Erro!",
                text: error.message
            });
        });
    });

    // Função local para validar campo obrigatório
    function validarCampo(campoId, nomeCampo) {
        const campo = document.getElementById(campoId);
        if (!campo || !campo.value.trim()) {
            Swal.fire({
                text: `O campo "${nomeCampo}" é obrigatório.`,
                title: 'Atenção!',
                background: '#ff0000b3',
                color: '#ffffff',
                position: 'center',
                width: 300,
                padding: '20px',
                confirmButtonText: 'Ok'
            }).then(() => {
                if (campo) campo.focus();
            });
            return false;
        }
        return true;
    }
});

/*******************************Editar Secretarias********************************************** */
document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("formEditarSecretaria");
    if (!form) return;

    form.addEventListener("submit", function(e) {
        e.preventDefault(); // impede envio padrão

        // 🔹 valida campo obrigatório
        if (!validarCampo('sec_nome', 'Nome da Secretaria')) return;

        const formData = new FormData(form);

        fetch(form.action, {
            method: "POST",
            body: formData
        })
        .then(response => {
            if (response.ok) return response.text();
            else throw new Error("Erro ao salvar a Secretaria");
        })
        .then(() => {
            Swal.fire({
                icon: "success",
                title: "Sucesso!",
                text: "Secretaria salva com sucesso!",
                background: '#4CAF50',
                color: '#ffffff',
                position: 'center',
                showConfirmButton: false,
                timer: 2000,
                width: '300px',
                padding: '20px'
            }).then(() => {
                window.location.href = "/secretarias";
            });
        })
        .catch(error => {
            Swal.fire({
                icon: "error",
                title: "Erro!",
                text: error.message
            });
        });
    });

    // Função local para validar campo obrigatório
    function validarCampo(campoId, nomeCampo) {
        const campo = document.getElementById(campoId);
        if (!campo || !campo.value.trim()) {
            Swal.fire({
                text: `O campo "${nomeCampo}" é obrigatório.`,
                title: 'Atenção!',
                background: '#ff0000b3',
                color: '#ffffff',
                position: 'center',
                width: 300,
                padding: '20px',
                confirmButtonText: 'Ok'
            }).then(() => {
                if (campo) campo.focus();
            });
            return false;
        }
        return true;
    }
});

/****************************Nova Secretaria********************************* */
document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById('formNovaSecretaria');
    if (!form) return;

    form.addEventListener('submit', function(e) {
        e.preventDefault();

        const secNomeEl = document.getElementById('secNome');
        const secNome = secNomeEl ? secNomeEl.value.trim() : '';

        if (!secNome) {
            Swal.fire({
                text: 'O campo Nome da Secretaria é obrigatório.',
                title: 'Atenção!',
                background: '#ff0000b3',
                color: '#ffffff',
                position: 'center',
                width: 300,
                padding: '20px',
                confirmButtonText: 'Ok'
            }).then(() => {
                if (secNomeEl) secNomeEl.focus();
            });
            return;
        }

        const data = { sec_nome: secNome };

        fetch('/salvarNovaSecretaria', {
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
                window.location.href = '/secretarias'; // redireciona para listagem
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

/*****************************Editar Os Laboratorio***************************** */
document.addEventListener("DOMContentLoaded", function () {
  const form = document.getElementById("osFormEditarLaboratorio");
  if (!form) return;

  const selectTecLab = document.getElementById("usuIdTecLab");
  const descLab = document.getElementById("ods_descricao_lab");

  form.addEventListener("submit", function (e) {
    e.preventDefault(); // impede envio automático

    // 🔹 Valida select Técnico Laboratório
    if (!selectTecLab || !selectTecLab.value.trim()) {
      Swal.fire({
        title: 'Atenção!',
        text: 'Por favor, selecione um Técnico Laboratório.',
        background: '#ff0000b3',
        color: '#ffffff',
        position: 'center',
        width: 300,
        padding: '20px',
        confirmButtonText: 'Ok'
      }).then(() => {
        if (selectTecLab) selectTecLab.focus();
      });
      return;
    }

    // 🔹 Valida textarea Serviço realizado no Laboratório
    if (!descLab || !descLab.value.trim()) {
      Swal.fire({
        title: 'Atenção!',
        text: 'O campo "Serviço realizado no Laboratório" é obrigatório!',
        background: '#ff0000b3',
        color: '#ffffff',
        position: 'center',
        width: 300,
        padding: '20px',
        confirmButtonText: 'Ok'
      }).then(() => {
        if (descLab) descLab.focus();
      });
      return;
    }

    // 🔹 Se passou nas validações, abre confirmação
    Swal.fire({
      title: "Confirma a edição?",
      showCancelButton: true,
      confirmButtonText: 'Sim, salvar',
      cancelButtonText: 'Cancelar',
      background: '#007bffb3',
      color: '#ffffff',
      position: 'center',
      width: '300px',
      padding: '20px'
    }).then((result) => {
      if (result.isConfirmed) {
        form.submit();
      }
    });
  });
});

/***********************************Editar Patrimonio**************** */


document.addEventListener('DOMContentLoaded', function () {
    const form = document.querySelector('form'); // pega o único form da página
    if (!form) return; // segurança

    form.addEventListener('submit', function (event) {
        event.preventDefault(); // bloqueia envio inicial

        // Campos obrigatórios com id e nome amigável
        const camposObrigatorios = [
            {id: 'pat_tombo', nome: 'Nº do Patrimônio'},
            {id: 'pat_descricao', nome: 'Descrição'},
            {id: 'pat_situacao', nome: 'Situação'},
            {id: 'tpp_id', nome: 'Tipo de Patrimônio'},
            {id: 'loc_id', nome: 'Local'},
            {id: 'sec_id', nome: 'Secretaria'}
        ];

        for (const campo of camposObrigatorios) {
            const elemento = document.getElementById(campo.id);
            if (!elemento) {
                console.warn(`Elemento com id "${campo.id}" não encontrado no DOM`);
                continue; // ou return se quiser abortar
            }
            const valor = elemento.value.trim();
            if (!valor) {
                Swal.fire({
                    title: 'Atenção!',
                    text: `O campo "${campo.nome}" é obrigatório.`,
                    icon: 'warning',
                    background: '#ff0000b3',
                    color: '#ffffff',
                    position: 'center',
                    width: '300px',
                    padding: '20px',
                    confirmButtonText: 'Ok'
                });
                return; // interrompe se houver vazio
            }
        }

        // Se passou da validação, envia o formulário normalmente
        form.submit();
    });

     // Alerta de sucesso usando Thymeleaf
    const sucesso = document.body.dataset.sucesso === 'true';
if (sucesso) {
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
    });
}

}); 




