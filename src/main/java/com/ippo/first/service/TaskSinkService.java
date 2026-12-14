package com.ippo.first.service;

import com.ippo.first.model.Task;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@Component
public class TaskSinkService {
    private final Queue<Long> taskSink = new ConcurrentLinkedQueue<>();

    public void accept(Task task) {
        taskSink.add(task.id());
    }

    public List<Long> getProcessedIds() {
        return List.copyOf(taskSink);
    }

    public void clear() {
        taskSink.clear();
    }
}
