package com.myfirst.boot.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myfirst.boot.model.Device;
import com.myfirst.boot.model.Measurement;
import com.myfirst.boot.repo.DeviceRepository;
import com.myfirst.boot.repo.MeasurementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * MeasurementService（设备数据服务）
 * 说明：保存设备数据后，将通过 DeviceWebSocketServer 发送给订阅该 deviceId 的客户端
 */
@Service
public class MeasurementService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    private final MeasurementRepository measurementRepo;
    private final DeviceRepository deviceRepo;
    private final AtomicLong lastSeenId = new AtomicLong(0L);

    @Autowired
    public MeasurementService(MeasurementRepository measurementRepo,
                              DeviceRepository deviceRepo) {
        this.measurementRepo = measurementRepo;
        this.deviceRepo = deviceRepo;
    }

    @Transactional
    public Measurement ingest(String deviceId, Double value, Instant ts) {
        deviceRepo.findById(deviceId).orElseGet(() -> deviceRepo.save(new Device(deviceId, "{}")));
        Measurement m = new Measurement();
        m.setDeviceId(deviceId);
        m.setValue(value);
        m.setTs(ts == null ? Instant.now() : ts);
        Measurement saved = measurementRepo.save(m);

        lastSeenId.updateAndGet(prev -> Math.max(prev, saved.getId()));

        try {
            String json = OBJECT_MAPPER.writeValueAsString(saved);
            // 通过 DeviceWebSocketServer 将设备消息发送给订阅了该 deviceId 的客户端
            DeviceWebSocketServer.sendToDeviceSubscribers(deviceId, json);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return saved;
    }

    public List<Measurement> pollNewSince(Long lastId) {
        return measurementRepo.findByIdGreaterThanOrderByIdAsc(lastId);
    }

    public long getLastSeenId() {
        return lastSeenId.get();
    }

    /**
     * 向所有设备订阅客户端广播（兼容旧调用）
     */
    public void publish(String destination, Object payload) {
        try {
            String json = OBJECT_MAPPER.writeValueAsString(payload);
            DeviceWebSocketServer.broadcastToAllDevices(json);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
