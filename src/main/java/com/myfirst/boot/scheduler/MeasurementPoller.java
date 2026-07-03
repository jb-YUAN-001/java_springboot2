package com.myfirst.boot.scheduler;

import com.myfirst.boot.model.Measurement;
import com.myfirst.boot.websocket.MeasurementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class MeasurementPoller {

    private final MeasurementService measurementService;
    private final AtomicLong lastId = new AtomicLong(0L);

    @Autowired
    public MeasurementPoller(MeasurementService measurementService) {
        this.measurementService = measurementService;
        this.lastId.set(measurementService.getLastSeenId());
    }

    @Scheduled(fixedDelay = 1000)
    public void poll() {
        long start = lastId.get();
        List<Measurement> newOnes = measurementService.pollNewSince(start);
        if (!newOnes.isEmpty()) {
            for (Measurement m : newOnes) {
                measurementService.publish("/topic/device." + m.getDeviceId(), m);
                measurementService.publish("/topic/measurements", m);
                lastId.updateAndGet(prev -> Math.max(prev, m.getId()));
            }
        }
    }
}
