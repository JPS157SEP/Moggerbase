$(document).ready(function () {
    function mascaraTelefone(valor) {
        var numeros = valor.replace(/\D/g, "");

        if (numeros.length === 11) {
            return "(00) 00000-0000";
        }

        return "(00) 0000-00009";
    }

    var opcoesTelefone = {
        onKeyPress: function (valor, evento, campo, opcoes) {
            campo.mask(mascaraTelefone(valor), opcoes);
        }
    };

    $(".telefone").mask(mascaraTelefone, opcoesTelefone);
    $(".cpf").mask("000.000.000-00", {clearIfNotMatch: true});
    $(".cnpj").mask("00.000.000/0000-00", {clearIfNotMatch: true});

    $("input[type='email']").on("input", function () {
        this.value = this.value.replace(/\s/g, "");
    });

    $(".registro-profissional").on("input", function () {
        this.value = this.value.toUpperCase().replace(/[^0-9A-Z./-]/g, "");
    });

    $(".estado").on("input", function () {
        this.value = this.value.toUpperCase().replace(/[^A-Z]/g, "").slice(0, 2);
    });

    var ontem = new Date();
    ontem.setDate(ontem.getDate() - 1);

    var ano = ontem.getFullYear();
    var mes = String(ontem.getMonth() + 1).padStart(2, "0");
    var dia = String(ontem.getDate()).padStart(2, "0");

    $(".data-passada").attr("max", ano + "-" + mes + "-" + dia);
});
