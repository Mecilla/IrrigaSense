package org.ppke.itk.irrigasense;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);
}
interface FarmRepository extends JpaRepository<Farm, Long> {
    List<Farm> findByOwnerIdOrderById(Long ownerId);
}
interface FieldRepository extends JpaRepository<Field, Long> {
    Page<Field> findByFarmOwnerId(Long ownerId, Pageable pageable);
}
interface SensorRepository extends JpaRepository<Sensor, Long> {
    boolean existsByCode(String code);
    List<Sensor> findByFieldIdOrderById(Long fieldId);
}
interface ReadingRepository extends JpaRepository<Reading, Long> {
    List<Reading> findBySensorFieldIdOrderByRecordedAtDescIdDesc(Long fieldId);
    Optional<Reading> findFirstBySensorFieldIdOrderByRecordedAtDescIdDesc(Long fieldId);
}
interface EventRepository extends JpaRepository<IrrigationEvent, Long> {
    List<IrrigationEvent> findByFieldIdOrderByStartedAtDescIdDesc(Long fieldId);
}
