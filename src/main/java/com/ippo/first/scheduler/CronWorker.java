package com.ippo.first.scheduler;

import com.ippo.first.service.TaskFetchService;
import com.ippo.first.service.TaskProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@EnableScheduling
@Component
@RequiredArgsConstructor
public class CronWorker {
    private final TaskProcessService taskProcessService;

    @Scheduled(cron = "${ippo.cron}")
    public void run(){
        taskProcessService.process();
    }
}
