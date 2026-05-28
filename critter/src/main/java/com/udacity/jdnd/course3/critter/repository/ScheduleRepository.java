package com.udacity.jdnd.course3.critter.repository;

import com.udacity.jdnd.course3.critter.entity.CareSchedule;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleRepository extends JpaRepository<CareSchedule, Long> {
    List<CareSchedule> findDistinctByEmployeesId(Long employeeId);

    List<CareSchedule> findDistinctByPetsId(Long petId);

    List<CareSchedule> findDistinctByPetsOwnerId(Long customerId);
}
