package com.example.helpdesk.config;

import com.example.helpdesk.domain.user.entity.Role;
import com.example.helpdesk.domain.ticket.entity.TicketPriority;
import com.example.helpdesk.domain.ticket.entity.TicketStatus;
import com.example.helpdesk.domain.user.repository.RoleRepository;
import com.example.helpdesk.domain.ticket.repository.TicketPriorityRepository;
import com.example.helpdesk.domain.ticket.repository.TicketStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final TicketStatusRepository ticketStatusRepository;
    private final TicketPriorityRepository ticketPriorityRepository;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Проверка и инициализация справочных данных...");

        initializeRoles();
        initializeTicketStatuses();
        initializeTicketPriorities();

        log.info("Инициализация справочных данных завершена");
    }

    private void initializeRoles() {
        List<String> roleNames = List.of("customer", "agent", "admin");
        for (String roleName : roleNames) {
            if (roleRepository.findByRoleName(roleName).isEmpty()) {
                Role role = new Role();
                role.setRoleName(roleName);
                roleRepository.save(role);
                log.info("Создана роль: {}", roleName);
            }
        }
    }

    private void initializeTicketStatuses() {
        List<StatusData> statuses = List.of(
                new StatusData("open", 1),
                new StatusData("in_progress", 2),
                new StatusData("on_hold", 3),
                new StatusData("resolved", 4),
                new StatusData("closed", 5)
        );

        for (StatusData statusData : statuses) {
            if (ticketStatusRepository.findByStatusName(statusData.name).isEmpty()) {
                TicketStatus status = new TicketStatus();
                status.setStatusName(statusData.name);
                status.setStatusOrder(statusData.order);
                ticketStatusRepository.save(status);
                log.info("Создан статус: {}", statusData.name);
            }
        }
    }

    private void initializeTicketPriorities() {
        List<PriorityData> priorities = List.of(
                new PriorityData("low", 1),
                new PriorityData("medium", 2),
                new PriorityData("high", 3),
                new PriorityData("critical", 4)
        );

        for (PriorityData priorityData : priorities) {
            if (ticketPriorityRepository.findByPriorityName(priorityData.name).isEmpty()) {
                TicketPriority priority = new TicketPriority();
                priority.setPriorityName(priorityData.name);
                priority.setPriorityLevel(priorityData.level);
                ticketPriorityRepository.save(priority);
                log.info("Создан приоритет: {}", priorityData.name);
            }
        }
    }

    private record StatusData(String name, Integer order) {}
    private record PriorityData(String name, Integer level) {}
}

