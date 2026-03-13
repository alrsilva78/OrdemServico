// ----------------------------
// Variáveis globais
// ----------------------------
const meses = ['Jan','Fev','Mar','Abr','Mai','Jun','Jul','Ago','Set','Out','Nov','Dez'];
let modoDiario = false;
let mesAtual = null;

// ----------------------------
// Configuração inicial do gráfico
// ----------------------------
let options = {
    chart: { type: 'bar', height: 450, toolbar: { show: false } },
    series: [{ name: 'Ordens de Serviço', data: quantidades }],
    xaxis: { categories: meses.map(m => `${m}/${anoSelecionado.toString().slice(-2)}`) },
    yaxis: { title: { text: 'Quantidade de OS' } },
    plotOptions: { bar: { borderRadius: 6, columnWidth: '45%' } },
    dataLabels: { enabled: true },
    colors: ['#2980b9'],
    tooltip: { y: { formatter: val => val + " OS" } },
    title: { 
        text: 'Distribuição Mensal de Ordens de Serviço - Clique no Mês para Diária', 
        align: 'center' 
    }
};

let chart = new ApexCharts(document.querySelector("#grafico"), options);
chart.render();

// ----------------------------
// Clique na barra do gráfico
// ----------------------------
chart.addEventListener('dataPointSelection', function(event, chartContext, config) {
    if (!modoDiario) {
        let mesIndex = config.dataPointIndex;
        let mes = mesIndex + 1;
        mesAtual = mes;
        modoDiario = true;

        fetch(`/api/os/porDia?ano=${anoSelecionado}&mes=${mes}`)
            .then(resp => resp.json())
            .then(data => {
                let dias = data.map(item => item[0]);
                let valores = data.map(item => item[1]);

                chart.updateOptions({
                    title: { text: `Ordens de Serviço - ${meses[mes-1]} / ${anoSelecionado}` },
                    xaxis: { categories: dias.map(d => d.toString().padStart(2, '0')) },
                    series: [{ name: 'Ordens de Serviço', data: valores }],
                    colors: ['#5dade2']
                });

                document.getElementById("btnVoltar").style.display = "inline-block";
                atualizarTabelaDefeitos(mes, anoSelecionado);
            });
    }
});

// ----------------------------
// Voltar ao gráfico mensal
// ----------------------------
function voltarParaMensal() {
    modoDiario = false;
    mesAtual = null;

    chart.updateOptions({
        title: { text: 'Distribuição Mensal de Ordens de Serviço - Clique no Mês para Diária' },
        xaxis: { categories: meses.map(m => `${m}/${anoSelecionado.toString().slice(-2)}`) },
        series: [{ name: 'Ordens de Serviço', data: quantidades }],
        colors: ['#2980b9']
    });

    document.getElementById("btnVoltar").style.display = "none";
    atualizarTabelaDefeitos(null, anoSelecionado);
}

// ----------------------------
// Atualiza tabela de defeitos
// ----------------------------
function atualizarTabelaDefeitos(mes, ano) {
    let url = `/api/defeitos/porTipo?ano=${ano}`;
    if (mes !== null) {
        url += `&mes=${mes}`;
    }

    fetch(url)
        .then(resp => resp.json())
        .then(data => {
            let tbody = document.querySelector("#tabelaDefeitos tbody");
            tbody.innerHTML = '';
            data.forEach(item => {
                let tr = document.createElement('tr');
                tr.innerHTML = `<td>${item[0]}</td><td>${item[1]}</td>`;
                tbody.appendChild(tr);
            });
        });
}

// ----------------------------
// Atualiza ano selecionado
// ----------------------------
function atualizarGrafico() {
    let ano = document.getElementById('anoSelect').value;
    window.location.href = '/osGrafico?ano=' + ano;
}

// ----------------------------
// Exibir tabela ao carregar a página
// ----------------------------
document.addEventListener('DOMContentLoaded', function() {
    atualizarTabelaDefeitos(null, anoSelecionado);
});
