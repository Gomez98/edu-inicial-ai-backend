package pe.edu.inicial.ai.dto;

import java.util.List;

public class StudentImportDtos {

    public record StudentImportResponse(
            int totalRows,
            int created,
            int duplicated,
            int errors,
            List<String> createdStudents,
            List<StudentImportError> errorDetails
    ) {
    }

    public record StudentImportError(
            int rowNumber,
            String value,
            String message
    ) {
    }
}