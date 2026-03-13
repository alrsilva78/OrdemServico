function limitarLinhasVisuais(textarea, maxLinhas) {
    const cols = textarea.cols; // número de colunas definidas
    const linhas = textarea.value.split('\n');
    let novoValor = [];

    for (let i = 0; i < linhas.length; i++) {
        let linha = linhas[i];
        while (linha.length > cols) {
            // Quebra a linha em pedaços de 'cols' caracteres
            novoValor.push(linha.substring(0, cols));
            linha = linha.substring(cols);
        }
        novoValor.push(linha);
    }

    // Limita ao máximo de linhas visuais
    if (novoValor.length > maxLinhas) {
        novoValor = novoValor.slice(0, maxLinhas);
    }

    textarea.value = novoValor.join('\n');
}