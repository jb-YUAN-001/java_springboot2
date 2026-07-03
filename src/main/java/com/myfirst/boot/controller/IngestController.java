package com.myfirst.boot.controller;

import com.myfirst.boot.entity.dto.IngestRequestDTO;
import com.myfirst.boot.model.Measurement;
import com.myfirst.boot.websocket.MeasurementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

@RestController
@RequestMapping("/system/device")
@Api(tags = "设备信息推送")
public class IngestController {

    private final MeasurementService service;

    @Autowired
    public IngestController(MeasurementService service) { this.service = service; }

    @ApiOperation("上报设备数据")
    @PostMapping("/ingest")
    public ResponseEntity<?> ingest(@RequestBody IngestRequestDTO req) {
        if (req.getDeviceId() == null || req.getValue() == null) {
            return ResponseEntity.badRequest().body("deviceId and numeric value required");
        }
        Measurement m = service.ingest(req.getDeviceId(), req.getValue(), req.getTs());
        return ResponseEntity.ok(Collections.singletonMap("id", m.getId()));
    }
}
