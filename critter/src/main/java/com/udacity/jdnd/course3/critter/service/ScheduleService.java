package com.udacity.jdnd.course3.critter.service;

import com.udacity.jdnd.course3.critter.entity.CareSchedule;
import com.udacity.jdnd.course3.critter.entity.Employee;
import com.udacity.jdnd.course3.critter.entity.Pet;
import com.udacity.jdnd.course3.critter.exception.ResourceNotFoundException;
import com.udacity.jdnd.course3.critter.repository.EmployeeRepository;
import com.udacity.jdnd.course3.critter.repository.PetRepository;
import com.udacity.jdnd.course3.critter.repository.ScheduleRepository;
import com.udacity.jdnd.course3.critter.user.EmployeeSkill;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class ScheduleService {
    private final ScheduleRepository scheduleRepository;
    private final EmployeeRepository employeeRepository;
    private final PetRepository petRepository;

    public ScheduleService(ScheduleRepository scheduleRepository,
                           EmployeeRepository employeeRepository,
                           PetRepository petRepository) {
        this.scheduleRepository = scheduleRepository;
        this.employeeRepository = employeeRepository;
        this.petRepository = petRepository;
    }

    public CareSchedule createSchedule(List<Long> employeeIds,
                                       List<Long> petIds,
                                       LocalDate date,
                                       Set<EmployeeSkill> activities) {
        ScheduleRequest request = new ScheduleRequest(employeeIds, petIds, date, activities);
        return scheduleRepository.save(buildAppointment(request));
    }

    public List<CareSchedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    public List<CareSchedule> getScheduleForPet(long petId) {
        return scheduleRepository.findDistinctByPetsId(petId);
    }

    public List<CareSchedule> getScheduleForEmployee(long employeeId) {
        return scheduleRepository.findDistinctByEmployeesId(employeeId);
    }

    public List<CareSchedule> getScheduleForCustomer(long customerId) {
        return scheduleRepository.findDistinctByPetsOwnerId(customerId);
    }

    private CareSchedule buildAppointment(ScheduleRequest request) {
        CareSchedule appointment = new CareSchedule();
        appointment.setDate(request.date());
        appointment.setActivities(request.activities());
        appointment.setEmployees(new LinkedHashSet<>(loadRequested("employee", request.employeeIds(), employeeRepository, Employee::getId)));
        appointment.setPets(new LinkedHashSet<>(loadRequested("pet", request.petIds(), petRepository, Pet::getId)));
        return appointment;
    }

    private <T> List<T> loadRequested(String label,
                                      List<Long> rawIds,
                                      JpaRepository<T, Long> repository,
                                      Function<T, Long> idReader) {
        List<Long> requestedIds = cleanIds(label, rawIds);
        List<T> records = new ArrayList<>();
        repository.findAllById(requestedIds).forEach(records::add);

        Set<Long> foundIds = records.stream()
                .map(idReader)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        List<Long> missingIds = requestedIds.stream()
                .filter(id -> !foundIds.contains(id))
                .toList();

        if (!missingIds.isEmpty()) {
            throw new ResourceNotFoundException("Cannot schedule unknown " + label + " id(s): " + missingIds);
        }
        return records;
    }

    private List<Long> cleanIds(String label, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new ResourceNotFoundException("A schedule needs at least one " + label);
        }
        List<Long> cleanIds = ids.stream()
                .filter(id -> id != null && id > 0)
                .distinct()
                .toList();
        if (cleanIds.isEmpty()) {
            throw new ResourceNotFoundException("A schedule needs a valid " + label + " id");
        }
        return cleanIds;
    }

    private record ScheduleRequest(List<Long> employeeIds,
                                   List<Long> petIds,
                                   LocalDate date,
                                   Set<EmployeeSkill> activities) {
        private ScheduleRequest {
            if (date == null) {
                throw new ResourceNotFoundException("A schedule date is required");
            }
            activities = activities == null ? Collections.emptySet() : new HashSet<>(activities);
        }
    }
}
