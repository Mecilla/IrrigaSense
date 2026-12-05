package org.ppke.itk.irrigasense;

import static org.ppke.itk.irrigasense.ApiModels.*;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class IrrigationController {
    private final IrrigationService service;
    private final PdfReport pdf;
    public IrrigationController(IrrigationService service, PdfReport pdf) { this.service = service; this.pdf = pdf; }

    @GetMapping("/farms")
    public List<FarmView> farms(Authentication auth) { return service.listFarms(auth); }
    @PostMapping("/farms") @ResponseStatus(HttpStatus.CREATED)
    public FarmView createFarm(@Valid @RequestBody FarmInput input, Authentication auth) { return service.createFarm(input, auth); }
    @GetMapping("/farms/{id}")
    public FarmView farm(@PathVariable long id, Authentication auth) { return service.getFarm(id, auth); }
    @GetMapping("/fields")
    public FieldPage fields(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int limit,
                            @RequestParam(defaultValue="name") String sort, Authentication auth) {
        return service.listFields(page, limit, sort, auth);
    }
    @PostMapping("/fields") @ResponseStatus(HttpStatus.CREATED)
    public FieldView createField(@Valid @RequestBody FieldInput input, Authentication auth) { return service.createField(input, auth); }
    @GetMapping("/fields/{id}")
    public FieldView field(@PathVariable long id, Authentication auth) { return service.getField(id, auth); }
    @PutMapping("/fields/{id}")
    public FieldView updateField(@PathVariable long id, @Valid @RequestBody FieldInput input, Authentication auth) { return service.updateField(id, input, auth); }
    @DeleteMapping("/fields/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteField(@PathVariable long id, Authentication auth) { service.deleteField(id, auth); }
    @PostMapping("/sensors") @ResponseStatus(HttpStatus.CREATED)
    public SensorView createSensor(@Valid @RequestBody SensorInput input, Authentication auth) { return service.createSensor(input, auth); }
    @GetMapping("/fields/{id}/sensors")
    public List<SensorView> sensors(@PathVariable long id, Authentication auth) { return service.listSensors(id, auth); }
    @PostMapping("/fields/{id}/readings") @ResponseStatus(HttpStatus.CREATED)
    public ReadingView recordReading(@PathVariable long id, @Valid @RequestBody ReadingInput input, Authentication auth) { return service.recordReading(id, input, auth); }
    @GetMapping("/fields/{id}/readings")
    public List<ReadingView> readings(@PathVariable long id, Authentication auth) { return service.listReadings(id, auth); }
    @GetMapping("/fields/{id}/recommendation")
    public Recommendation recommendation(@PathVariable long id, Authentication auth) { return service.recommendation(id, auth); }
    @PostMapping("/fields/{id}/irrigation-events") @ResponseStatus(HttpStatus.CREATED)
    public EventView createEvent(@PathVariable long id, @Valid @RequestBody EventInput input, Authentication auth) { return service.createEvent(id, input, auth); }
    @GetMapping("/fields/{id}/irrigation-events")
    public List<EventView> events(@PathVariable long id, Authentication auth) { return service.listEvents(id, auth); }
    @GetMapping(value="/fields/{id}/report.pdf", produces=MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> report(@PathVariable long id, Authentication auth) throws IOException {
        byte[] content = pdf.create(service.getField(id, auth), service.recommendation(id, auth), service.listReadings(id, auth));
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=field-" + id + ".pdf").body(content);
    }
    @GetMapping("/admin/users")
    public List<UserView> users(Authentication auth) { return service.listUsers(auth); }
}
