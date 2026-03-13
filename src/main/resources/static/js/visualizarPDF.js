async function visualizarPDF(id, 
    dataAbertura, 
    usuarioabertura, 
    usuCelular,
    status,
    patTombo,
    tppnome,
    patdescricao,
    secnome,
    patlocnome,
    locendereco,
    defnome,
    descricaodefeito,
    externo,
    prioridade,
    descricaoservico,
    tecnome,
    descricaolaboratorio,
    tecLab,
    nomeContato,
    telefoneContato) {
    if (!window.jspdf) {
        alert("Biblioteca jsPDF não carregada!");
        return;
    }

    /******************************************************** */

      // Função para converter número do status em texto
    function getStatusNome(status) {
        switch(parseInt(status)) {
            case 1: return "Aberta";
            case 2: return "Em Serviço";
            case 3: return "Finalizada";
            case 4: return "Em Avaliação";
            default: return "Desconhecido";
        }
    }

    /********************************************* */

    function getExternoNome(externo) {
    if (externo === true || externo === 'true' || externo === 1 || externo === '1') {
        return "Sim";
    } else {
        return "Não";
    }
    }

/********************************************************************* */

 function getPrioridade(prioridade) {
    if (prioridade === true || prioridade === 'true' || prioridade === 1 || prioridade === '1') {
        return "Prioridade";
    } else {
        return "Normal";
    }
    }
/******************************************************************* */

    const { jsPDF } = window.jspdf;
    const doc = new jsPDF();

    const imgPathPrefeitura = '/img/logoPrefeitura.png';
    const imgPathSigos = '/img/logoSigos.png';

    // Carregar as duas imagens antes de gerar
    const loadImage = (src) => {
        return new Promise((resolve, reject) => {
            const img = new Image();
            img.src = src;
            img.onload = () => resolve(img);
            img.onerror = () => reject(new Error(`Erro ao carregar imagem: ${src}`));
        });
    };

    try {
        const [imgSigos, imgPrefeitura] = await Promise.all([
            loadImage(imgPathSigos),
            loadImage(imgPathPrefeitura)
        ]);


           // Box Título
        doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 10, 190, 20, 'DF');

        // Dimensões das logos Prefeitura
        const logoWidth = 20;
        const logoHeight = 12;


        // Dimensões das logos SIGOS
        const logosWidth = 15;
        const logosHeight = 12;

        // Esquerda -> SIGOS
        doc.addImage(imgSigos, 'PNG', 12, 15, logosWidth, logosHeight);

        // Direita -> Prefeitura
        doc.addImage(imgPrefeitura, 'PNG', 175, 15, logoWidth, logoHeight);

        // Cabeçalho alinhado à esquerda (depois do logo SIGOS)
        doc.setFont("helvetica", "bold");
        doc.setFontSize(10);

        const startX = 35; // começa depois do logo SIGOS

        // doc.text("Estado do Rio de Janeiro", startX, 12);
        doc.text("PREFEITURA MUNICIPAL DE BELFORD ROXO", startX, 17);
        doc.text("SIGOS - SISTEMA INTEGRADO DE GESTÃO DE ORDENS DE SERVIÇO", startX, 22);
        doc.text("SECRETARIA MUNICIPAL DE CIÊNCIA E TECNOLOGIA E INOVAÇÃO - SMCTI", startX, 27);

      
        // Primeiro - Título
        doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 30, 60, 15, 'DF');
        doc.setFontSize(12);
        doc.setFont("helvetica", "bold");

        // Titulo 1)
        doc.text("Dados da Ordem de Serviço", 12, 40);

        // Nº da OS
        doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(70, 30, 25, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Nº da OS", 72, 35);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);
        doc.text(String(id), 72, 42);

         // Exibir Data de Abertura
         doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(95, 30, 40, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Data de Abertura", 97, 35);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);
        doc.text(dataAbertura, 97, 42);


        // Exibir usuário
        doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 45, 60, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Usuário", 12, 50);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);

        // Quebrar o texto se for muito longo para o retângulo
        let maxWidthx = 56; // 60 (largura do retângulo) - 4 (margem interna)
        let textoFormatado = doc.splitTextToSize(usuarioabertura, maxWidthx);

        // Ajustar o Y para que não ultrapasse o retângulo
        let y = 54;
        for (let i = 0; i < textoFormatado.length && y <= 60; i++) {
            doc.text(textoFormatado[i], 12, y);
            y += 4; // espaçamento entre linhas
        }

        // Exibir telefone usuário
         doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(70, 45, 30, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Telefone", 72, 50);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);
        // TRATAMENTO COMPLETO PARA TELEFONE
        let celularExibir = "Não cadastrado";
        if (usuCelular && usuCelular !== 'null' && usuCelular !== 'undefined' && usuCelular.trim() !== '') {
            celularExibir = usuCelular;
        }
        doc.text(celularExibir, 72, 57);

        // Exibir Nome do Contato
         doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(100, 45, 60, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Nome do Contato", 102, 50);

      doc.setFont("helvetica", "normal");
        doc.setFontSize(10);

        // TRATAMENTO PARA NOME DO CONTATO
        let nomeContatoExibir = "Não cadastrado";
        if (nomeContato && nomeContato !== 'null' && nomeContato !== 'undefined' && nomeContato.trim() !== '') {
            nomeContatoExibir = nomeContato;
        }
        doc.text(nomeContatoExibir, 102, 57);

        // Exibir Telefone do Contato
         doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(160, 45, 40, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Tel. do Contato", 162, 50);

        // TRATAMENTO COMPLETO PARA TELEFONE
        let telefoneExibir = "Não cadastrado";
        if (telefoneContato && telefoneContato !== 'null' && telefoneContato !== 'undefined' && telefoneContato.trim() !== '') {
            telefoneExibir = telefoneContato;
        }

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);
        doc.text(telefoneExibir, 162, 57);

             // Exibir Externo
         doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(135, 30, 20, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Externo", 137, 35);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);
        const externoTexto = getExternoNome(externo);
        doc.text(externoTexto, 137, 42);

              // Exibir Prioridade
         doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(155, 30, 20, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Tipo", 157, 35);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);
        const textoPrioridade = getPrioridade (prioridade)
        doc.text(textoPrioridade, 157, 42);

         // Exibir Status
         doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(175, 30, 25, 15, 'DF');


        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Status", 177, 35);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);
        const statusTexto = getStatusNome(status); 
        doc.text(statusTexto, 177, 42);

        // Segundo Título
        doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 60, 190, 10, 'DF');
        doc.setFontSize(14);
        doc.setFont("helvetica", "bold");

        // Centralizar no retângulo (de X=10 até X=200)
        const centerX1 = 10 + (190 / 2); // posição central
        doc.text("Dados do Patrimônio", centerX1, 67, { align: "center" });


        // Exibir N Patrimônio
         doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 70, 40, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Nº Patrimônio", 12, 75);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);
        doc.text(patTombo ? String(patTombo) : "N/A", 12, 82);


        // Exibir Tipo de Patrimônio
         doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(50, 70, 150, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Tipo", 52, 75);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);
        doc.text(tppnome ? String(tppnome) : "N/A", 52, 82);

        // Exibir Descrição Patrimônio
         doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 85, 190, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Descrição", 12, 90);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);
        doc.text(patdescricao ? String(patdescricao) : "N/A", 12, 97);

        // Exibir Secretaria
         doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 100, 190, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Secretaria", 12, 105);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);
        doc.text(secnome ? String(secnome) : "N/A", 12, 112);


       // Exibir Local do Patrimônio
        doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 115, 90, 15, 'DF'); // x, y, largura, altura, estilo

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Local", 12, 120);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);

        const localPatrimonio = patlocnome ? String(patlocnome) : "N/A";

        // Define largura máxima do texto (em mm)
        const maxWidthLocal = 86; // um pouco menor que a largura da caixa (90)
        const startXLocal = 12;
        let startYLocal = 125;

        // Divide o texto automaticamente dentro do limite
        const linhasLocal = doc.splitTextToSize(localPatrimonio, maxWidthLocal);

        // Imprime cada linha (vai quebrando dentro do box)
        linhasLocal.forEach((linha, i) => {
        // Verifica se ultrapassa o limite inferior da caixa (115 + 15 = 130)
        if (startYLocal + (i * 4) <= 130) {
            doc.text(linha, startXLocal, startYLocal + (i * 4));
        } else {
            // Se ultrapassar, começa "na linha logo abaixo" do box
            startYLocal += 15; // desce o bloco inteiro
            doc.text(linha, startXLocal, startYLocal + (i * 4));
        }
        });


       
        // Exibir Endereço do Local
        doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(100, 115, 100, 15, 'DF'); // x, y, largura, altura, estilo

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Endereço", 102, 120);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);

        const endereco = locendereco ? String(locendereco) : "N/A";

        // Define largura máxima do texto (em mm)
        const maxWidth = 96; // um pouco menor que a largura da caixa (100)
        const startZ = 102;
        let startY = 125;

        // Divide o texto automaticamente dentro do limite
        const linhas = doc.splitTextToSize(endereco, maxWidth);

        // Imprime cada linha (vai quebrando dentro do box)
        linhas.forEach((linha, i) => {
        // Verifica se ultrapassa o limite inferior da caixa
        if (startY + (i * 4) <= 130) {
            doc.text(linha, startZ, startY + (i * 4));
        } else {
            // Se ultrapassar, começa "na linha logo abaixo"
            startY += 15; // desce o bloco inteiro
            doc.text(linha, startZ, startY + (i * 4));
        }
        });

         // Segundo Título
        doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 130, 190, 10, 'DF');
        doc.setFontSize(14);
        doc.setFont("helvetica", "bold");

        // Centralizar no retângulo (de X=10 até X=200)
        const centerX2 = 10 + (190 / 2); // posição central
        doc.text("Dados do Defeito", centerX2, 137, { align: "center" });

        // Exibir Tipo
         doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 140, 190, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Tipo", 12, 145);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);
        doc.text(defnome ? String(defnome) : "N/A", 12, 152);

         // Exibir Descrição do Defeito
        doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 155, 190, 20, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Descrição do Defeito", 12, 160);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);

        const defeitoText = descricaodefeito ? String(descricaodefeito) : "N/A";
        const linesDefeito = doc.splitTextToSize(defeitoText, 186); // largura ajustada (190 - margens)

        // Exibir até 3 linhas (altura do retângulo é 15px → cabe menos que no serviço)
       const maxLinesDefeito = Math.min(linesDefeito.length, 3);

        for (let i = 0; i < maxLinesDefeito; i++) {
            let line = linesDefeito[i];

            // Se for a última linha e tiver mais texto, adiciona "..."
            if (i === maxLinesDefeito - 1 && linesDefeito.length > maxLinesDefeito) {
                if (line.length > 3) {
                    line = line.substring(0, line.length - 3) + '...';
                } else {
                    line += '...';
                }
            }

            doc.text(line, 12, 164 + (i * 5)); // espaçamento entre linhas
        }



      // Exibir Descrição do Serviço com múltiplas linhas
        doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 175, 190, 20, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Descrição do Serviço", 12, 180);

        // Configurar o texto para quebrar automaticamente
        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);

        const descricaoText = descricaoservico ? String(descricaoservico) : "N/A";
        const lines = doc.splitTextToSize(descricaoText, 186); // 190px - 4px margem

        // Exibir até 3 linhas (ajuste conforme a altura do seu campo)
        const maxLines = Math.min(lines.length, 3);
        for (let i = 0; i < maxLines; i++) {
            doc.text(lines[i], 12, 184 + (i * 5)); // 5px de espaçamento entre linhas
        }

        // Se houver mais texto do que cabe, adicionar "..." na última linha
        if (lines.length > 3) {
            let lastLine = lines[2];
            if (lastLine.length > 3) {
                lastLine = lastLine.substring(0, lastLine.length - 3) + '...';
            }
            doc.text(lastLine, 12, 184 + (2 * 5));
        }

        // Exibir Técnico Responsável
         doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 195, 190, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Técnico Responsável", 12, 200);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);
        doc.text(tecnome ? String(tecnome).toUpperCase() : "N/A", 12, 207);


         // Exibir Descrição do Laboratório com múltiplas linhas
        doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 210, 190, 20, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Descrição do Laboratório", 12, 215);

        // Configurar o texto para quebrar automaticamente
        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);

        const descricaoLabText = descricaolaboratorio ? String(descricaolaboratorio) : "N/A";
        const linesLab = doc.splitTextToSize(descricaoLabText, 186); // 190px - 4px margem

        // Exibir até 3 linhas (ajuste conforme a altura do seu campo)
        const maxLinesLab = Math.min(linesLab.length, 3);
        for (let i = 0; i < maxLinesLab; i++) {
            doc.text(linesLab[i], 12, 219 + (i * 5)); // 5px de espaçamento entre linhas
        }

        // Se houver mais texto do que cabe, adicionar "..." na última linha
        if (linesLab.length > 3) {
            let lastLine = linesLab[2];
            if (lastLine.length > 3) {
                lastLine = lastLine.substring(0, lastLine.length - 3) + '...';
            }
            doc.text(lastLine, 12, 219 + (2 * 5));
        }

        // Exibir Técnico do Laboratório
         doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 230, 190, 15, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Técnico do Laboratório", 12, 235);

        doc.setFont("helvetica", "normal");
        doc.setFontSize(10);
        doc.text(tecLab ? String(tecLab).toUpperCase() : "N/A", 12, 242);


        //Assinaturas

        doc.setDrawColor(0, 0, 0);
        doc.setFillColor(255, 255, 255);
        doc.rect(10, 245, 190, 50, 'DF');

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("_____________________________________________________________", 30, 260);

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Técnico Responsável", 80, 265);


        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("_____________________________________________________________", 30, 280);

        doc.setFont("helvetica", "bold");
        doc.setFontSize(12);
        doc.text("Solicitante", 90, 285);


        // doc.setFont("helvetica", "bold");
        // doc.setFontSize(12);
        // doc.text("ATENÇÃO: Sr(a) Solicitante, após o atendimento ser concluído, é importante sua avaliação!", 12, 285);


        // Exibe PDF em nova aba
        window.open(doc.output('bloburl'), '_blank');

    } catch (e) {
        console.error("Erro ao gerar PDF:", e);
        alert("Erro ao gerar PDF. Verifique imagens e jsPDF.");
    }
}

/**************************************************************** */

// Event delegation para os botões de visualizar PDF

document.addEventListener('click', function(e) {
    if (e.target.closest('.visualizar-pdf')) {
        const button = e.target.closest('.visualizar-pdf');
        
        // Verifica se o botão não está desabilitado
        if (!button.disabled) {
            const id = button.getAttribute('data-id');
            const dataAbertura = button.getAttribute('data-dataabertura');
            const usuarioabertura = button.getAttribute('data-usuarioabertura')
            const usuCelular = button.getAttribute('data-usucelular')
            const status = button.getAttribute('data-status')
            const patTombo = button.getAttribute('data-patTombo');
            const tppnome = button.getAttribute('data-tppnome')
            const patdescricao = button.getAttribute('data-patdescricao')
            const secnome = button.getAttribute('data-secnome')
            const patlocnome = button.getAttribute('data-patlocnome')
            const locendereco = button.getAttribute('data-locendereco')
            const defnome = button.getAttribute('data-defnome')
            const descricaodefeito = button.getAttribute('data-descricaodefeito')
            const externo = button.getAttribute('data-externo')
            const prioridade = button.getAttribute('data-prioridade')
            const descricaoservico = button.getAttribute('data-descricaoservico')
            const tecnome = button.getAttribute('data-tecnome')
            const descricaolaboratorio = button.getAttribute('data-descricaolaboratorio')
            const tecLab = button.getAttribute('data-teclab')
            const nomeContato = button.getAttribute('data-nomecontato')
            const telefoneContato = button.getAttribute('data-contato')
            visualizarPDF(id, 
                dataAbertura,
                usuarioabertura,
                usuCelular,
                status,
                patTombo,
                tppnome,
                patdescricao,
                secnome,
                patlocnome,
                locendereco,
                defnome,
                descricaodefeito,
                externo,
                prioridade,
                descricaoservico,
                tecnome,
                descricaolaboratorio,
                tecLab,
                nomeContato,
                telefoneContato);
        }
    }
});

