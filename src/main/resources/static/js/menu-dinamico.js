document.addEventListener('DOMContentLoaded', () => {
  const toggle       = document.getElementById('toggleMenu');
  const submenu      = document.getElementById('submenu');
  const AUTO_CLOSE   = 10000;           // 10 s
  let   timerId      = null;
  let   isOpen       = false;

  // Detecta se é mobile
  function isMobile() {
    return window.innerWidth < 768; // breakpoint mobile
  }

  function openMenu() {
    submenu.style.maxHeight = submenu.scrollHeight + 'px';
    toggle.classList.add('active');
    isOpen = true;
    timerId = setTimeout(closeMenu, AUTO_CLOSE);
  }

  function closeMenu() {
    submenu.style.maxHeight = null;
    toggle.classList.remove('active');
    isOpen = false;
    clearTimeout(timerId);
    timerId = null;
  }

  toggle.addEventListener('click', (e) => {
    // Só aplica toggle se estiver em mobile
    if (!isMobile()) return;

    e.preventDefault();
    e.stopPropagation();

    if (isOpen) {
      closeMenu();
    } else {
      openMenu();
    }
  });

  // Ao carregar, se desktop => manter aberto
  if (!isMobile()) {
    submenu.style.maxHeight = 'none'; // já expandido
    toggle.classList.add('active');
  }
});


/***************************************************** */

document.addEventListener("DOMContentLoaded", () => {
  const botoes = document.querySelectorAll(".borda .btn-home");

  botoes.forEach((btn) => {
    btn.addEventListener("click", () => {
      // remove a seleção anterior
      botoes.forEach((b) => b.classList.remove("selecionado"));
      // adiciona no botão clicado
      btn.classList.add("selecionado");
    });
  });
});

