package com.lugo.teams.reservs.domain.model;

public enum FieldType {
    // Nuevos formatos genéricos (por cantidad de jugadores)
    ONE_VS_ONE,
    TWO_VS_TWO,
    THREE_VS_THREE,
    FOUR_VS_FOUR,
    FIVE_VS_FIVE,
    SIX_VS_SIX,
    SEVEN_VS_SEVEN,
    EIGHT_VS_EIGHT,
    NINE_VS_NINE,
    TEN_VS_TEN,

    // Deportes específicos (opcional)
    RUGBY_7,
    RUGBY_15,
    BASKETBALL_3x3,
    BASKETBALL_5x5,
    TENNIS,
    PADEL,
    VOLLEYBALL,

    // Valores antiguos (compatibilidad con datos existentes)
    FUTBOL_5,
    FUTBOL_6,
    FUTBOL_7,
    FUTBOL_8,
    FUTBOL_9,
    FUTBOL_10,
    FUTBOL_11,
    Cancha_5,    // valor que puede existir en la base de datos
    cancha_6;    // valor que puede existir en la base de datos

    /**
     * Devuelve un nombre amigable para mostrar en la interfaz de usuario.
     */
    public String getDisplayName() {
        return switch (this) {
            case ONE_VS_ONE -> "1 vs 1";
            case TWO_VS_TWO -> "2 vs 2";
            case THREE_VS_THREE -> "3 vs 3";
            case FOUR_VS_FOUR -> "4 vs 4";
            case FIVE_VS_FIVE -> "5 vs 5";
            case SIX_VS_SIX -> "6 vs 6";
            case SEVEN_VS_SEVEN -> "7 vs 7";
            case EIGHT_VS_EIGHT -> "8 vs 8";
            case NINE_VS_NINE -> "9 vs 9";
            case TEN_VS_TEN -> "10 vs 10";

            case RUGBY_7 -> "Rugby 7";
            case RUGBY_15 -> "Rugby 15";
            case BASKETBALL_3x3 -> "Básquet 3x3";
            case BASKETBALL_5x5 -> "Básquet 5x5";
            case TENNIS -> "Tenis";
            case PADEL -> "Pádel";
            case VOLLEYBALL -> "Voleibol";

            case FUTBOL_5 -> "Fútbol 5";
            case FUTBOL_6 -> "Fútbol 6";
            case FUTBOL_7 -> "Fútbol 7";
            case FUTBOL_8 -> "Fútbol 8";
            case FUTBOL_9 -> "Fútbol 9";
            case FUTBOL_10 -> "Fútbol 10";
            case FUTBOL_11 -> "Fútbol 11";


            default -> name().replace("_", " ").toLowerCase();
        };
    }
}