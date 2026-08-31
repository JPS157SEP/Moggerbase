document.addEventListener("DOMContentLoaded", function () {
    var sinais = Array.from(document.querySelectorAll(".sinal-clinico"));
    var deficiencias = Array.from(document.querySelectorAll(".sinal-deficiencia"));
    var aviso = document.getElementById("avisoPrioridade");
    var detalhesAcessibilidade = document.getElementById("detalhesAcessibilidade");

    function atualizarQuestionario() {
        var possuiSinal = sinais.some(function (campo) { return campo.checked; });
        var possuiDeficiencia = deficiencias.some(function (campo) { return campo.checked; });

        if (aviso) {
            aviso.classList.toggle("d-none", !possuiSinal);
        }
        if (detalhesAcessibilidade) {
            detalhesAcessibilidade.classList.toggle("d-none", !possuiDeficiencia);
        }
    }

    sinais.forEach(function (campo) {
        campo.addEventListener("change", atualizarQuestionario);
    });
    atualizarQuestionario();
});
