package com.ippo.first.repository;

import com.ippo.first.model.Task;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class TaskRepository {
    private final JdbcTemplate jdbcTemplate;

    //TODO: should we batch send messages to a kafka topic and then process from there?
    public List<Task> fetch(int limit){
        String sql = "select id, name from task where status = 'PENDING' fetch first %d rows only for update skip locked".formatted(limit);

        return jdbcTemplate.query(sql, (rs, rowNum) -> new Task(
                rs.getLong("id"),
                rs.getString("name"),
                "PENDING"
        ));
    }

    public Task markProcessed(Task task){
        String sql = "update task set status = 'PROCESSED' where id = ?";

        jdbcTemplate.update(sql, task.id());

        return new Task(task.id(), task.name(), "PROCESSED");
    }

}
