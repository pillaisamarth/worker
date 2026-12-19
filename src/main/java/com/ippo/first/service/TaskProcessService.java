package com.ippo.first.service;

import com.ippo.first.model.Task;
import com.ippo.first.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskProcessService {
    private final TaskRepository taskRepository;
    private final TaskSinkService taskSinkService;

    //TODO: might have to try transaction programmatically later
    @Transactional
    @SneakyThrows
    public void process(){
        List<Task> first10 = taskRepository.fetch(150);
        first10.forEach(task -> {
            taskSinkService.accept(task);
            taskRepository.markProcessed(task);
        });
        log.info("Processed the list: {}",  first10);
        throw new RuntimeException("Something");
    }

}
