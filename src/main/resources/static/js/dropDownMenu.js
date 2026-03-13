
    function toggleDropdown() {
        const menu = document.querySelector('.dropdown-user .dropdown-menu');
        menu.classList.toggle('show');
    }

    // Fecha o menu se clicar fora dele
    window.addEventListener('click', function (event) {
        const dropdown = document.querySelector('.dropdown-user');
        if (!dropdown.contains(event.target)) {
            const menu = dropdown.querySelector('.dropdown-menu');
            menu.classList.remove('show');
        }
    });

    //**************************************************** */

    let dropdownTimeout;

    function toggleDropdown() {
    const menu = document.querySelector('.dropdown-menu');

    if (menu.classList.contains('show')) {
        menu.classList.remove('show');
        clearTimeout(dropdownTimeout);
    } else {
        menu.classList.add('show');

        // Esconde o menu após 5 segundos
        dropdownTimeout = setTimeout(() => {
            menu.classList.remove('show');
        }, 5000); // 5000 ms = 5 segundos
    }
}


