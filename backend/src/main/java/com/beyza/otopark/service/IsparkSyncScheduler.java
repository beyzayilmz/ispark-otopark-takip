package com.beyza.otopark.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class IsparkSyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(IsparkSyncScheduler.class);

    private final IsparkSyncService syncService;
    private final boolean enabled;

    public IsparkSyncScheduler(IsparkSyncService syncService,
                               @Value("${ispark.sync-enabled}") boolean enabled) {
        this.syncService = syncService;
        this.enabled = enabled;
    }

    @Scheduled(initialDelay = 10_000, fixedDelayString = "${ispark.sync-interval-ms}")
    public void run() {
        if (!enabled) {
            return;
        }
        try {
            syncService.sync();
        } catch (Exception ex) {
            log.warn("İSPARK senkronizasyonu başarısız: {}", ex.getMessage());
        }
    }
}