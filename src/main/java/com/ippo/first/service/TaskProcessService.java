package com.ippo.first.service;

import com.ippo.first.model.Task;
import com.ippo.first.repository.TaskRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class TaskProcessService {
    private final TaskRepository taskRepository;
    private final TaskSinkService taskSinkService;
    private final Timer pollTimer;
    private final Counter taskCounter;

    public TaskProcessService(TaskRepository taskRepository, TaskSinkService taskSinkService, MeterRegistry registry) {
        this.taskRepository = taskRepository;
        this.taskSinkService = taskSinkService;
        pollTimer = registry.timer("tasks.poll.duration");
        taskCounter = registry.counter("tasks.processed");
    }

    //TODO: might have to try transaction programmatically later
    @Transactional
    @SneakyThrows
    public void process(){
        List<Task> first10 = taskRepository.fetch(150);
        first10.forEach(task -> {
            pollTimer.record(() -> {
                taskSinkService.accept(task);
                taskRepository.markProcessed(task);
                taskCounter.increment();
            });
        });
        log.debug("Processed the list: {}",  first10);
    }

}
