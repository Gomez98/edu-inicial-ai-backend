package pe.edu.inicial.ai.domain;

public enum AreaCurricular {

    CIENCIA_TECNOLOGIA("Ciencia y Tecnología", "#2E7D32", 10),
    COMUNICACION("Comunicación", "#F9A825", 20),
    PSICOMOTRICIDAD("Psicomotricidad", "#6A1B9A", 30),
    MATEMATICA("Matemática", "#C62828", 40),
    PERSONAL_SOCIAL("Personal Social", "#4FC3F7", 50),
    ENTORNOS_VIRTUALES_TIC("Entornos virtuales TIC", "#00ACC1", 60),
    APRENDIZAJE_AUTONOMO("Aprendizaje autónomo", "#AB47BC", 70),
    CASTELLANO_SEGUNDA_LENGUA("Castellano como Segunda Lengua", "#F9A825", 80),
    DESCUBRIMIENTO_MUNDO("Descubrimiento del Mundo", "#2E7D32", 90);

    private final String label;
    private final String color;
    private final int order;

    AreaCurricular(String label, String color, int order) {
        this.label = label;
        this.color = color;
        this.order = order;
    }

    public String getLabel() {
        return label;
    }

    public String getColor() {
        return color;
    }

    public int getOrder() {
        return order;
    }
}