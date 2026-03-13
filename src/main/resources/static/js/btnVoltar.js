document.addEventListener("DOMContentLoaded", function () {
    const btnVoltar = document.getElementById("btnVoltar");

    btnVoltar.addEventListener("click", function (event) {
        event.preventDefault();

        if (window.history.length > 1) {
            history.back(); 
        } else {
            window.location.href = "/home"; 
        }
    });
});
