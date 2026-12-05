package org.ppke.itk.irrigasense;

import static org.ppke.itk.irrigasense.ApiModels.*;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class IrrigationService {
    private final UserRepository users;
    private final FarmRepository farms;
    private final FieldRepository fields;
    private final SensorRepository sensors;
    private final ReadingRepository readings;
    private final EventRepository events;

    public IrrigationService(UserRepository users, FarmRepository farms, FieldRepository fields,
                             SensorRepository sensors, ReadingRepository readings, EventRepository events) {
        this.users = users; this.farms = farms; this.fields = fields;
        this.sensors = sensors; this.readings = readings; this.events = events;
    }

    private AppUser user(Authentication auth) {
        return users.findByEmail(auth.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
    private boolean admin(AppUser user) { return "ADMIN".equals(user.role); }
    private ResponseStatusException missing(String entity) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, entity + " not found");
    }
    private void checkOwner(Farm farm, AppUser user) {
        if (!admin(user) && !farm.owner.id.equals(user.id))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not own this farm");
    }
    private Farm authorizedFarm(long id, AppUser user) {
        Farm farm = farms.findById(id).orElseThrow(() -> missing("Farm"));
        checkOwner(farm, user);
        return farm;
    }
    private Field authorizedField(long id, AppUser user) {
        Field field = fields.findById(id).orElseThrow(() -> missing("Field"));
        checkOwner(field.farm, user);
        return field;
    }
    private FarmView view(Farm f) { return new FarmView(f.id, f.owner.id, f.name, f.location); }
    private FieldView view(Field f) { return new FieldView(f.id, f.farm.id, f.name, f.cropType, f.areaM2, f.thresholdPct); }
    private SensorView view(Sensor s) { return new SensorView(s.id, s.field.id, s.code, s.active); }
    private ReadingView view(Reading r) { return new ReadingView(r.id, r.sensor.id, r.moisturePct, r.recordedAt); }
    private EventView view(IrrigationEvent e) { return new EventView(e.id, e.field.id, e.startedAt, e.durationMin, e.status); }

    public List<FarmView> listFarms(Authentication auth) {
        AppUser user = user(auth);
        return (admin(user) ? farms.findAll(Sort.by("id")) : farms.findByOwnerIdOrderById(user.id))
            .stream().map(this::view).toList();
    }
    public FarmView createFarm(FarmInput input, Authentication auth) {
        Farm farm = new Farm(); farm.owner = user(auth); farm.name = input.name(); farm.location = input.location();
        return view(farms.save(farm));
    }
    public FarmView getFarm(long id, Authentication auth) { return view(authorizedFarm(id, user(auth))); }

    public FieldPage listFields(int page, int limit, String sort, Authentication auth) {
        if (page < 0 || limit < 1 || limit > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be >= 0 and limit 1-100");
        if (!Set.of("id", "name", "areaM2", "cropType", "thresholdPct").contains(sort))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported sort field");
        AppUser user = user(auth);
        var pageable = PageRequest.of(page, limit, Sort.by(sort).ascending().and(Sort.by("id")));
        var result = admin(user) ? fields.findAll(pageable) : fields.findByFarmOwnerId(user.id, pageable);
        return new FieldPage(result.getContent().stream().map(this::view).toList(), page, limit,
            result.getTotalElements(), result.getTotalPages());
    }
    public FieldView createField(FieldInput input, Authentication auth) {
        Field field = new Field();
        return saveField(field, input, user(auth));
    }
    private FieldView saveField(Field field, FieldInput input, AppUser user) {
        field.farm = authorizedFarm(input.farmId(), user);
        field.name = input.name(); field.cropType = input.cropType();
        field.areaM2 = input.areaM2(); field.thresholdPct = input.thresholdPct();
        return view(fields.save(field));
    }
    public FieldView getField(long id, Authentication auth) { return view(authorizedField(id, user(auth))); }
    public FieldView updateField(long id, FieldInput input, Authentication auth) {
        AppUser user = user(auth);
        return saveField(authorizedField(id, user), input, user);
    }
    public void deleteField(long id, Authentication auth) { fields.delete(authorizedField(id, user(auth))); }

    public SensorView createSensor(SensorInput input, Authentication auth) {
        Field field = authorizedField(input.fieldId(), user(auth));
        if (sensors.existsByCode(input.code()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sensor code already exists");
        Sensor sensor = new Sensor(); sensor.field = field; sensor.code = input.code(); sensor.active = true;
        return view(sensors.save(sensor));
    }
    public List<SensorView> listSensors(long fieldId, Authentication auth) {
        authorizedField(fieldId, user(auth));
        return sensors.findByFieldIdOrderById(fieldId).stream().map(this::view).toList();
    }
    public ReadingView recordReading(long fieldId, ReadingInput input, Authentication auth) {
        authorizedField(fieldId, user(auth));
        Sensor sensor = sensors.findById(input.sensorId()).orElseThrow(() -> missing("Sensor"));
        if (!sensor.field.id.equals(fieldId))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sensor does not belong to this field");
        if (!sensor.active) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sensor is inactive");
        Reading reading = new Reading(); reading.sensor = sensor;
        reading.moisturePct = input.moisturePct(); reading.recordedAt = input.recordedAt();
        return view(readings.save(reading));
    }
    public List<ReadingView> listReadings(long fieldId, Authentication auth) {
        authorizedField(fieldId, user(auth));
        return readings.findBySensorFieldIdOrderByRecordedAtDescIdDesc(fieldId).stream().map(this::view).toList();
    }
    public Recommendation recommendation(long fieldId, Authentication auth) {
        Field field = authorizedField(fieldId, user(auth));
        Double moisture = readings.findFirstBySensorFieldIdOrderByRecordedAtDescIdDesc(fieldId)
            .map(r -> r.moisturePct).orElse(null);
        String status = IrrigationRule.evaluate(moisture, field.thresholdPct);
        return new Recommendation(field.id, field.thresholdPct, moisture, status);
    }
    public EventView createEvent(long fieldId, EventInput input, Authentication auth) {
        IrrigationEvent event = new IrrigationEvent();
        event.field = authorizedField(fieldId, user(auth)); event.startedAt = input.startedAt();
        event.durationMin = input.durationMin(); event.status = input.status();
        return view(events.save(event));
    }
    public List<EventView> listEvents(long fieldId, Authentication auth) {
        authorizedField(fieldId, user(auth));
        return events.findByFieldIdOrderByStartedAtDescIdDesc(fieldId).stream().map(this::view).toList();
    }
    public List<UserView> listUsers(Authentication auth) {
        if (!admin(user(auth))) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return users.findAll(Sort.by("id")).stream().map(u -> new UserView(u.id, u.email, u.role)).toList();
    }
}
