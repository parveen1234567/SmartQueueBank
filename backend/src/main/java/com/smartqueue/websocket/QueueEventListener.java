package com.smartqueue.websocket;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.smartqueue.dto.ApproachingAlert;
import com.smartqueue.dto.QueueEvent;
import com.smartqueue.dto.SocketNotification;
import com.smartqueue.service.NotificationService;
import com.smartqueue.service.QueueService;

/**
 * Runs after the database transaction that changed the queue has committed. It sends "turn approaching"
 * notifications and broadcasts the new queue state over STOMP.
 *
 * Topics:
 *   /topic/queue/{branchId}/{serviceId}  - QueueSnapshot for everybody tracking that queue
 *   /topic/staff/{branchId}              - QueueEvent for staff and admin dashboards
 *   /topic/customer/{userId}             - SocketNotification for one customer
 */
@Component
public class QueueEventListener {

    private static final Logger log = LoggerFactory.getLogger(QueueEventListener.class);

    private final SimpMessagingTemplate messagingTemplate;
    private final QueueService queueService;
    private final NotificationService notificationService;

    public QueueEventListener(SimpMessagingTemplate messagingTemplate, QueueService queueService,
                              NotificationService notificationService) {
        this.messagingTemplate = messagingTemplate;
        this.queueService = queueService;
        this.notificationService = notificationService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onQueueEvent(QueueEvent event) {
        try {
            List<ApproachingAlert> alerts = notificationService.notifyApproaching(event.branchId(), event.serviceId());

            messagingTemplate.convertAndSend("/topic/queue/" + event.branchId() + "/" + event.serviceId(),
                    queueService.snapshot(event.branchId(), event.serviceId()));
            messagingTemplate.convertAndSend("/topic/staff/" + event.branchId(), event);

            if (event.customerUserId() != null && event.message() != null) {
                messagingTemplate.convertAndSend("/topic/customer/" + event.customerUserId(),
                        new SocketNotification(event.type(), event.message(), event.tokenId(), event.tokenNumber()));
            }
            for (ApproachingAlert alert : alerts) {
                messagingTemplate.convertAndSend("/topic/customer/" + alert.userId(),
                        new SocketNotification("TURN_APPROACHING", alert.message(), alert.tokenId(), alert.tokenNumber()));
            }
        } catch (RuntimeException ex) {
            log.warn("Could not publish queue event {}: {}", event.type(), ex.getMessage());
        }
    }
}
