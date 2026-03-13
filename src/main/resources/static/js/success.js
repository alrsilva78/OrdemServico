document.addEventListener("DOMContentLoaded", function () {
    if (typeof sucesso !== 'undefined' && sucesso === 'editadoLocais') {
        Swal.fire({
            icon: 'success',
            text: 'Local atualizado com sucesso.',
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
                confirmButton: 'custom-btn'
            }
        });
    }

    if (typeof sucesso !== 'undefined' && sucesso === 'editadoUsuarios') {
        Swal.fire({
            icon: 'success',
            text: 'Usuário atualizado com sucesso.',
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
                confirmButton: 'custom-btn'
            }
        });
    }
});


