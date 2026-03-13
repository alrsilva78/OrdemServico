document.addEventListener('DOMContentLoaded', () => {
  const inputLocal = document.getElementById('localSearch');
  const inputSecretaria = document.getElementById('secretaria');
  const datalistPatrimonios = document.getElementById('patrimonioList');

  inputLocal.addEventListener('change', () => {
    const localSelecionado = inputLocal.value.trim();

    if (localSelecionado !== '') {
      // Buscar SECRETARIA
      fetch(`/api/locais/secretaria?local=${encodeURIComponent(localSelecionado)}`)
        .then(resp => {
          if (!resp.ok) throw new Error('Secretaria não encontrada');
          return resp.json();
        })
        .then(sec => {
          inputSecretaria.value = sec.secNome || '';
        })
        .catch(() => {
          inputSecretaria.value = '';
        });

      // Buscar PATRIMÔNIOS
      if (datalistPatrimonios) {
        fetch(`/api/patrimonios/por-local?local=${encodeURIComponent(localSelecionado)}`)
          .then(response => {
            if (!response.ok) throw new Error('Erro ao buscar patrimônios');
            return response.json();
          })
          .then(patrimonios => {
            datalistPatrimonios.innerHTML = '';

            if (patrimonios.length === 0) {
              const option = document.createElement('option');
              option.value = 'Nenhum patrimônio encontrado';
              datalistPatrimonios.appendChild(option);
              return;
            }

            patrimonios.forEach(pat => {
              const option = document.createElement('option');
              option.value = `${pat.patDescricao} - ${pat.patTombo}`;
              datalistPatrimonios.appendChild(option);
            });
          })
          .catch(() => {
            datalistPatrimonios.innerHTML = '';
            const option = document.createElement('option');
            option.value = 'Nenhum patrimônio encontrado';
            datalistPatrimonios.appendChild(option);
          });
      }
    } else {
      // Campo local vazio: limpa os campos
      inputSecretaria.value = '';
      if (datalistPatrimonios) {
        datalistPatrimonios.innerHTML = '';
      }
    }
  });
});


/************************************************************ */

document.addEventListener('DOMContentLoaded', () => {
    const select = document.getElementById('defeitoId');

    fetch('/api/defeitos')
        .then(r => r.json())
        .then(defeitos => {
            defeitos.forEach(d => {
                const opt = document.createElement('option');
                opt.value = d.defId;      // será enviado
                opt.textContent = d.defNome; // usuário vê o nome
                select.appendChild(opt);
            });
        });
});

/****************************************************************/ 


