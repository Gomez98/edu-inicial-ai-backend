package pe.edu.inicial.ai.controller;

import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.inicial.ai.dto.BimestralEvaluationDtos.*;
import pe.edu.inicial.ai.service.evaluation.BimestralEvaluationDocxService;
import pe.edu.inicial.ai.service.evaluation.BimestralEvaluationPdfService;
import pe.edu.inicial.ai.service.evaluation.BimestralEvaluationService;
import pe.edu.inicial.ai.service.reportcard.ReportCardExcelService;

import java.util.List;

@RestController
@RequestMapping("/api/bimestral-evaluations")
public class BimestralEvaluationController {
    private final BimestralEvaluationService service;
    private final BimestralEvaluationPdfService pdfService;
    private final BimestralEvaluationDocxService docxService;
    private final ReportCardExcelService reportCardExcelService;

    public BimestralEvaluationController(BimestralEvaluationService service,
                                         BimestralEvaluationPdfService pdfService,
                                         BimestralEvaluationDocxService docxService,
                                         ReportCardExcelService reportCardExcelService) {
        this.service = service;
        this.pdfService = pdfService;
        this.docxService = docxService;
        this.reportCardExcelService = reportCardExcelService;
    }

    @GetMapping
    public List<EvaluationResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public EvaluationResponse find(@PathVariable Long id) {
        return service.find(id);
    }

    @PostMapping
    public ResponseEntity<EvaluationResponse> create(@Valid @RequestBody EvaluationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    public EvaluationResponse update(@PathVariable Long id, @Valid @RequestBody EvaluationRequest request) {
        return service.update(id, request);
    }

    @GetMapping("/{id}/heatmap")
    public List<HeatmapEntryResponse> getHeatmap(@PathVariable Long id) {
        return service.getHeatmap(id);
    }

    @PutMapping("/{id}/heatmap")
    public List<HeatmapEntryResponse> saveHeatmap(@PathVariable Long id, @Valid @RequestBody HeatmapBulkRequest request) {
        return service.saveHeatmap(id, request);
    }

    @GetMapping("/{id}/consolidated")
    public ConsolidatedResponse getConsolidated(@PathVariable Long id) {
        return service.getConsolidated(id);
    }

    @PostMapping("/{id}/analysis/generate")
    public List<AnalysisResponse> generateAnalysis(@PathVariable Long id) {
        return service.generateAnalysis(id);
    }

    @GetMapping("/{id}/analysis")
    public List<AnalysisResponse> getAnalysis(@PathVariable Long id) {
        return service.getAnalysis(id);
    }

    @PutMapping("/{id}/analysis/{analysisId}")
    public AnalysisResponse updateAnalysis(@PathVariable Long id,
                                           @PathVariable Long analysisId,
                                           @Valid @RequestBody AnalysisUpdateRequest request) {
        return service.updateAnalysis(id, analysisId, request);
    }

    @PostMapping("/{id}/plan/generate")
    public List<PlanRowResponse> generatePlan(@PathVariable Long id) {
        return service.generatePlan(id);
    }

    @GetMapping("/{id}/plan")
    public List<PlanRowResponse> getPlan(@PathVariable Long id) {
        return service.getPlan(id);
    }

    @PutMapping("/{id}/plan/{rowId}")
    public PlanRowResponse updatePlanRow(@PathVariable Long id,
                                         @PathVariable Long rowId,
                                         @Valid @RequestBody PlanRowUpdateRequest request) {
        return service.updatePlanRow(id, rowId, request);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> generatePdf(@PathVariable Long id) {
        byte[] pdf = pdfService.generatePdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("evaluacion-bimestral-" + id + ".pdf")
                .build());
        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }


    @GetMapping("/{id}/docx")
    public ResponseEntity<byte[]> generateDocx(@PathVariable Long id) {
        byte[] docx = docxService.generateDocx(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"evaluacion-bimestral-" + id + ".docx\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .body(docx);
    }

    @GetMapping("/{id}/libreta-excel")
    public ResponseEntity<byte[]> downloadReportCardExcel(@PathVariable Long id) {
        byte[] excel = reportCardExcelService.generateReportCardExcel(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"libreta-evaluacion-" + id + ".xlsx\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excel);
    }

}
