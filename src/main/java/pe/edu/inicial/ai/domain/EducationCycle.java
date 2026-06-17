package pe.edu.inicial.ai.domain;

public enum EducationCycle {
    CICLO_I,
    CICLO_II;

    public static EducationCycle fromAge(Integer age) {
        if (age == null) {
            return CICLO_II;
        }

        if (age >= 0 && age <= 2) {
            return CICLO_I;
        }

        return CICLO_II;
    }

    public String getLabel() {
        return switch (this) {
            case CICLO_I -> "Ciclo I: de 0 a 2 años";
            case CICLO_II -> "Ciclo II: de 3 a 5 años";
        };
    }
}