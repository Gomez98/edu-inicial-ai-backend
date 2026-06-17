package pe.edu.inicial.ai.service;

import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.inicial.ai.domain.Student;
import pe.edu.inicial.ai.dto.StudentImportDtos.StudentImportError;
import pe.edu.inicial.ai.dto.StudentImportDtos.StudentImportResponse;
import pe.edu.inicial.ai.repository.StudentRepository;

import java.text.Normalizer;
import java.util.*;

@Service
public class StudentExcelImportService {

    private final StudentRepository studentRepository;

    public StudentExcelImportService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional
    public StudentImportResponse importStudents(MultipartFile file,Integer age,String classroom, String section) {
        validateFile(file);

        List<String> createdStudents = new ArrayList<>();
        List<StudentImportError> errors = new ArrayList<>();

        List<Student> existingStudents = studentRepository
                .findByAgeAndClassroomIgnoreCaseAndSectionIgnoreCase(age, classroom, section);

        Set<String> existingKeys = new HashSet<>();

        for (Student student : existingStudents) {
            existingKeys.add(normalizeKey(student.getFullName()));
        }

        int totalRows = 0;
        int duplicated = 0;

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {

            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            for (int rowIndex = 0; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);

                if (row == null) {
                    continue;
                }

                Cell cell = row.getCell(0);

                String rawValue = formatter.formatCellValue(cell);

                if (rawValue == null || rawValue.isBlank()) {
                    continue;
                }

                rawValue = cleanSpaces(rawValue);

                if (isHeader(rawValue)) {
                    continue;
                }

                totalRows++;

                try {
                    ParsedStudentName parsed = parseStudentName(rawValue);

                    String fullName = parsed.lastNames() + ", " + parsed.firstNames();
                    String key = normalizeKey(fullName);

                    if (existingKeys.contains(key)) {
                        duplicated++;
                        continue;
                    }

                    Student student = new Student();
                    student.setFullName(fullName);
                    student.setAge(age);
                    student.setClassroom(classroom.trim());
                    student.setSection(section.trim());

                    studentRepository.save(student);

                    existingKeys.add(key);
                    createdStudents.add(fullName);

                } catch (Exception e) {
                    errors.add(new StudentImportError(
                            rowIndex + 1,
                            rawValue,
                            e.getMessage()
                    ));
                }
            }

            return new StudentImportResponse(
                    totalRows,
                    createdStudents.size(),
                    duplicated,
                    errors.size(),
                    createdStudents,
                    errors
            );

        } catch (Exception e) {
            throw new RuntimeException("No se pudo importar el Excel de alumnos: " + e.getMessage(), e);
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un archivo Excel.");
        }

        String filename = file.getOriginalFilename();

        if (filename == null ||
                (!filename.toLowerCase().endsWith(".xlsx") &&
                        !filename.toLowerCase().endsWith(".xls"))) {
            throw new IllegalArgumentException("El archivo debe ser Excel .xlsx o .xls.");
        }
    }

    private ParsedStudentName parseStudentName(String rawValue) {
        String[] parts = rawValue.split(",", 2);

        if (parts.length < 2) {
            throw new IllegalArgumentException(
                    "El nombre debe tener el formato: APELLIDOS, NOMBRES"
            );
        }

        String lastNames = cleanSpaces(parts[0]);
        String firstNames = cleanSpaces(parts[1]);

        if (lastNames.isBlank()) {
            throw new IllegalArgumentException("No se encontraron apellidos antes de la coma.");
        }

        if (firstNames.isBlank()) {
            throw new IllegalArgumentException("No se encontraron nombres después de la coma.");
        }

        return new ParsedStudentName(lastNames.toUpperCase(), firstNames.toUpperCase());
    }

    private boolean isHeader(String value) {
        String normalized = normalizeKey(value);

        return normalized.contains("APELLIDOS")
                || normalized.contains("NOMBRES")
                || normalized.equals("ALUMNO")
                || normalized.equals("ALUMNOS");
    }

    private String cleanSpaces(String value) {
        return value == null
                ? ""
                : value.trim().replaceAll("\\s+", " ");
    }

    private String normalizeKey(String value) {
        if (value == null) {
            return "";
        }

        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD);
        normalized = normalized.replaceAll("\\p{M}", "");
        normalized = normalized.toUpperCase(Locale.ROOT);
        normalized = normalized.replace(",", " ");
        normalized = normalized.replaceAll("[^A-ZÑ0-9\\s]", " ");
        normalized = normalized.replaceAll("\\s+", " ");

        return normalized.trim();
    }

    private record ParsedStudentName(
            String lastNames,
            String firstNames
    ) {
    }
}