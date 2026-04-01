// field-form.js - Validaciones y comportamiento del formulario de cancha
(function() {
    'use strict';

    const form = document.getElementById('fieldForm');
    if (!form) return;

    // Validación HTML5 con Bootstrap
    form.addEventListener('submit', function(event) {
        if (!form.checkValidity()) {
            event.preventDefault();
            event.stopPropagation();
        }
        form.classList.add('was-validated');
    });

    // Validación extra: precio no negativo
    const priceInput = form.querySelector('#pricePerHour');
    if (priceInput) {
        priceInput.addEventListener('input', function() {
            if (this.value < 0) this.value = 0;
        });
    }

    // Validación extra: horario (apertura < cierre)
    const openHour = form.querySelector('#openHour');
    const closeHour = form.querySelector('#closeHour');
    if (openHour && closeHour) {
        function validateHours() {
            const open = parseInt(openHour.value);
            const close = parseInt(closeHour.value);
            if (!isNaN(open) && !isNaN(close) && open >= close) {
                openHour.setCustomValidity('La hora de apertura debe ser menor que la de cierre.');
                openHour.classList.add('is-invalid');
            } else {
                openHour.setCustomValidity('');
                openHour.classList.remove('is-invalid');
            }
        }
        openHour.addEventListener('change', validateHours);
        closeHour.addEventListener('change', validateHours);
    }
})();