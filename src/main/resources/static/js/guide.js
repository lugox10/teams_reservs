document.addEventListener('DOMContentLoaded', function() {
    // Cargar contenido de ayuda desde #pageGuideContent
    const modalBody = document.getElementById('guideModalBody');
    const pageGuide = document.getElementById('pageGuideContent');
    if (modalBody && pageGuide) {
        modalBody.innerHTML = pageGuide.innerHTML;
    } else if (modalBody) {
        modalBody.innerHTML = '<p>No hay información de ayuda disponible para esta página.</p>';
    }

    // Inicializar tooltips (si los elementos tienen data-bs-toggle="tooltip")
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });
});