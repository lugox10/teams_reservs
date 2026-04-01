document.addEventListener('DOMContentLoaded', function() {
    // Pequeño delay para asegurar que todo esté cargado
    setTimeout(function() {
        const toastEl = document.getElementById('globalToast');

        if (toastEl) {
            try {
                // Inicializar toast de Bootstrap
                const toast = new bootstrap.Toast(toastEl, {
                    autohide: true,
                    delay: 5000,
                    animation: true
                });

                // Mostrar automáticamente
                toast.show();

                // Auto-ocultar después de 8 segundos máximo (por si acaso)
                setTimeout(() => {
                    try {
                        toast.hide();
                    } catch (e) {
                        // Ignorar si ya está oculto
                    }
                }, 8000);

            } catch (error) {
                console.log('Toast no pudo inicializarse:', error);
            }
        }
    }, 300); // 300ms de delay para asegurar render
});