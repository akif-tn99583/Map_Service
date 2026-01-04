package com.technonext.map_service.service.listener;

import com.technonext.map_service.service.PlacePopularitySyncService;
import com.technonext.map_service.service.event.PlacePopularityChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class PlacePopularitySyncListener {

    private final PlacePopularitySyncService syncService;
    @Qualifier("taskExecutor")
    private final TaskExecutor taskExecutor;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onChange(PlacePopularityChangedEvent event) {
        log.info("PlacePopularityChangedEvent: {}", event);
        taskExecutor.execute(() ->
                syncService.syncByPlaceId(event.placeId())
        );
    }
}
