package org.example.config;

import org.example.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledTasks {

    @Autowired
    private DeviceService deviceService;

    @Scheduled(fixedRate = 300000)
    public void checkOfflineDevices() {
        deviceService.checkAndUpdateOfflineDevices();
    }
}
