package org.ppke.itk.irrigasense;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

public final class ApiModels {
    private ApiModels() {}
    public record FarmInput(@NotBlank @Size(max=150) String name, @NotBlank @Size(max=200) String location) {}
    public record FarmView(Long id, Long ownerId, String name, String location) {}
    public record FieldInput(@NotNull @Positive Long farmId, @NotBlank @Size(max=150) String name,
                             @NotBlank @Size(max=100) String cropType, @NotNull @Positive Double areaM2,
                             @NotNull @DecimalMin("0") @DecimalMax("100") Double thresholdPct) {}
    public record FieldView(Long id, Long farmId, String name, String cropType, double areaM2, double thresholdPct) {}
    public record SensorInput(@NotNull @Positive Long fieldId, @NotBlank @Size(max=100) String code) {}
    public record SensorView(Long id, Long fieldId, String code, boolean active) {}
    public record ReadingInput(@NotNull @Positive Long sensorId, @NotNull @DecimalMin("0") @DecimalMax("100") Double moisturePct,
                               @NotNull Instant recordedAt) {}
    public record ReadingView(Long id, Long sensorId, double moisturePct, Instant recordedAt) {}
    public record EventInput(@NotNull Instant startedAt, @NotNull @Positive Integer durationMin,
                             @NotNull @Pattern(regexp="PLANNED|COMPLETED|CANCELLED") String status) {}
    public record EventView(Long id, Long fieldId, Instant startedAt, int durationMin, String status) {}
    public record Recommendation(Long fieldId, double thresholdPct, Double latestMoisturePct, String status) {}
    public record FieldPage(List<FieldView> items, int page, int limit, long totalElements, int totalPages) {}
    public record UserView(Long id, String email, String role) {}
}
