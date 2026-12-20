package com.ippo.first.integration;

import com.ippo.first.model.Task;
import com.ippo.first.service.TaskProcessService;
import com.ippo.first.service.TaskSinkService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = "ippo.cron=-")
@ActiveProfiles("test")
@Testcontainers
@Slf4j
class TaskDatabaseTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    TaskProcessService taskProcessService;

    @Autowired
    TaskSinkService taskSinkService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setup() {
        jdbcTemplate.execute("drop table if exists task");
        jdbcTemplate.execute("create table task (id bigint generated always as identity primary key, name varchar(255), status varchar(20) not null default 'PENDING')");
        taskSinkService.clear();


        for (int i = 1; i <= 1000; i++) {
            jdbcTemplate.update("INSERT INTO task (name) VALUES (?)", "Task " + i);
        }
    }

    @Test
    @SneakyThrows
    void concurrentFetch() {
        int threads = 5;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);

        Runnable worker = () -> {
            try {
                ready.countDown();
                ready.await();
                taskProcessService.process();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            futures.add(pool.submit(worker));
        }

        for(Future<?> future : futures) {
            try{
                future.get();
            } catch (InterruptedException | ExecutionException e) {
                log.error("future ended exceptionally", e);
            }
        }


        pool.shutdown();


        List<Long> all = taskSinkService.getProcessedIds();
        Set<Long> unique = new HashSet<>(all);

        List<Long> nonDuplicates = all.stream()
                .collect(Collectors.groupingBy(id -> id, Collectors.counting()))
                .entrySet().stream()
                .filter(e -> e.getValue() == 1)
                .map(Map.Entry::getKey)
                .toList();

        assertThat(all)
                .as("Non-duplicates (%d): %s", nonDuplicates.size(), nonDuplicates)
                .hasSize(unique.size());
    }

}
