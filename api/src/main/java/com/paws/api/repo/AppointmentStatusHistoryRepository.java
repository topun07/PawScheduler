// src/main/java/com/paws/api/repo/AppointmentStatusHistoryRepository.java
package com.paws.api.repo;

import com.paws.api.model.AppointmentStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AppointmentStatusHistoryRepository extends JpaRepository<AppointmentStatusHistory, String> {
    List<AppointmentStatusHistory> findByAppointmentIdOrderByChangedAtAsc(String appointmentId);
}
