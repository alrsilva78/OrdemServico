document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('osForm');
    const patIdHiddenInput = document.getElementById('patId');
    const defeitoSelect = document.getElementById('defeitoId');
    const descricaoDefeitoInput = document.getElementById('ddefeito');
    const responsabilidadeCheckbox = document.getElementById('responsabilidade');
    const nomeContato = document.getElementById('nomeContato');
    const telefoneContato = document.getElementById('telefoneContato');

    // Validação do formulário
    form.addEventListener('submit', async function(event) {
        event.preventDefault();
        
        // Validação dos campos
       if (!patIdHiddenInput.value) {
        Swal.fire({
            title: 'Atenção',
            text: 'Por favor, selecione um patrimônio válido',
            background: '#ff0000b3',
            color: '#ffffff',
            position: 'center',
            width: 300,
            padding: '20px'
        });
        return;
    }


        if (!defeitoSelect.value) {
    Swal.fire({
        title: 'Atenção',
        text: 'Por favor, selecione um tipo de defeito',
        background: '#ff0000b3', // vermelho semitransparente
        color: '#ffffff',
        position: 'center',
        width: 300,
        padding: '20px'
    });
    return;
}


        const descricaoDefeito = descricaoDefeitoInput.value.trim();
if (!descricaoDefeito) {
    Swal.fire({
        title: 'Atenção',
        text: 'Por favor, descreva o defeito',
        background: '#ff0000b3', // vermelho semitransparente
        color: '#ffffff',
        position: 'center',
        width: 300,
        padding: '20px'
    });
    return;
}

 if (!nomeContato.value) {
        Swal.fire({
            title: 'Atenção',
            text: 'Por favor, informe o Nome para Contato',
            background: '#ff0000b3',
            color: '#ffffff',
            position: 'center',
            width: 300,
            padding: '20px'
        });
        return;
    }

     if (!telefoneContato.value) {
        Swal.fire({
            title: 'Atenção',
            text: 'Por favor, informe o Telefone para Contato',
            background: '#ff0000b3',
            color: '#ffffff',
            position: 'center',
            width: 300,
            padding: '20px'
        });
        return;
    }

    if (!responsabilidadeCheckbox.checked) {
    Swal.fire({
        title: 'Atenção',
        text: 'Você deve aceitar os termos de responsabilidade',
        background: '#ff0000b3', // vermelho semitransparente
        color: '#ffffff',
        position: 'center',
        width: 300,
        padding: '20px'
    });
    responsabilidadeCheckbox.focus();
    return;
}


        // Mostrar loading
        const btnSalvar = document.getElementById('btnSalvar');
        btnSalvar.disabled = true;
        

        try {
            const formData = {
                patId: parseInt(patIdHiddenInput.value),
                defId: parseInt(defeitoSelect.value),
                odsDescricaoDefeito: descricaoDefeito,
                externo: document.getElementById('externo').checked,
                prioridade: document.getElementById('prioridade').checked,
                ods_nome_contato: nomeContato.value.trim(),
                ods_contato: telefoneContato.value.trim()
            };

            const response = await fetch('/ordem-servico', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(formData)
            });

            // Fechar loading
            Swal.close();

            if (!response.ok) {
                let errorMsg;
                try {
                    const errorData = await response.json();
                    errorMsg = errorData.message || 'Erro ao salvar ordem de serviço';
                } catch {
                    errorMsg = await response.text() || 'Erro desconhecido';
                }
                throw new Error(errorMsg);
            }

            // ✅ ÚNICA resposta de sucesso
            const responseData = await response.json();
            Swal.fire({
                text: responseData.message || 'Ordem de serviço cadastrada com sucesso',
                icon: 'success',
                background: '#4CAF50',
                color: '#ffffff',
                position: 'center',
                showConfirmButton: false,
                timer: 2000,
                width: '300px',
                padding: '20px',
                customClass: {
                    popup: 'custom-popup',
                    title: 'custom-title',
                    content: 'custom-content',
                    confirmButton: 'custom-btn'}
            }).then(() => {
                window.location.href = '/osAberta';
            });


        } catch (error) {
            console.error('Erro:', error);
                    Swal.fire({
                title: 'Erro!',
                text: error.message || 'Falha ao salvar ordem de serviço',
                background: '#ff0000b3',
                color: '#ffffff',
                position: 'center',
                width: '300px',
                padding: '20px'
            });
        } finally {
            btnSalvar.disabled = false;
        }
    });

    // Feedback visual para o checkbox de responsabilidade
    responsabilidadeCheckbox.addEventListener('change', function () {
        const checkboxContainer = this.closest('.custom-checkbox');
        if (checkboxContainer) {
            const feedback = checkboxContainer.querySelector('.invalid-feedback');
            if (feedback) {
                feedback.style.display = this.checked ? 'none' : 'block';
            }
        }
    });
        });
