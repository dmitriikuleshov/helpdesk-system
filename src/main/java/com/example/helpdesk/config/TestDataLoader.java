package com.example.helpdesk.config;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;


@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class TestDataLoader implements CommandLineRunner {

    private final EntityManager entityManager;
    private final DataSource dataSource;

    @Value("${helpdesk.test-data.enabled:false}")
    private boolean testDataEnabled;

    @Override
    public void run(String... args) {
        if (!testDataEnabled) {
            log.info("Заполнение тестовыми данными отключено (helpdesk.test-data.enabled=false)");
            return;
        }

        log.info("==========================================");
        log.info("Проверка необходимости заполнения БД тестовыми данными...");
        log.info("==========================================");

        try {
            Long userCount;
            Long existingTicketCount;
            
            try {
                userCount = entityManager.createQuery("SELECT COUNT(u) FROM User u", Long.class)
                        .getSingleResult();
                existingTicketCount = entityManager.createQuery("SELECT COUNT(t) FROM Ticket t", Long.class)
                        .getSingleResult();
            } catch (Exception e) {
                log.warn("Ошибка при проверке данных в БД: {}. Пропускаем заполнение.", e.getMessage());
                return;
            }

            if (userCount > 100 || existingTicketCount > 1000) {
                log.info("В БД уже есть данные: {} пользователей, {} тикетов. Пропускаем заполнение тестовыми данными.", 
                        userCount, existingTicketCount);
                log.info("Для повторного заполнения очистите БД (docker-compose down -v) и перезапустите приложение.");
                return;
            }

            log.info("==========================================");
            log.info("Начало заполнения БД тестовыми данными...");
            log.info("Выполнение может занять несколько минут...");
            log.info("==========================================");

            ClassPathResource resource = new ClassPathResource("db/data/fill_tables_realistic_data.sql");

            ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
            populator.addScript(resource);
            populator.setContinueOnError(false);
            populator.setSeparator(";");
            populator.setCommentPrefix("--");
            populator.setBlockCommentStartDelimiter("/*");
            populator.setBlockCommentEndDelimiter("*/");


            try (Connection connection = dataSource.getConnection()) {
                connection.setNetworkTimeout(null, 30 * 60 * 1000);

                try (var stmt = connection.createStatement()) {
                    stmt.execute("SET synchronous_commit = OFF");
                }

                populator.populate(connection);

                try (var stmt = connection.createStatement()) {
                    stmt.execute("SET synchronous_commit = ON");
                }
            }

            log.info("==========================================");
            log.info("Заполнение тестовыми данными завершено!");
            log.info("==========================================");

        } catch (Exception e) {
            log.error("Ошибка при заполнении тестовыми данными: {}", e.getMessage(), e);
            log.error("Приложение продолжит работу без тестовых данных");
        }
    }
}

