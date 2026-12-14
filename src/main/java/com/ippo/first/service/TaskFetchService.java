package com.ippo.first.service;

import com.ippo.first.model.Task;
import com.ippo.first.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskFetchService {
    private final TaskRepository taskRepository;

    public List<Task> fetch(int limit){
        return taskRepository.fetch(limit);
    }
}
