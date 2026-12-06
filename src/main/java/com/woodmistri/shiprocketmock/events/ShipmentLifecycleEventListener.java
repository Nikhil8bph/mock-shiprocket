package com.woodmistri.shiprocketmock.events;

import com.woodmistri.shiprocketmock.clients.GmailSmtpClient;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ShipmentLifecycleEventListener {

    private final GmailSmtpClient gmailSmtpClient;

    @EventListener
    public void onShipmentLifecycleEvent(ShipmentLifecycleEvent event) {
        gmailSmtpClient.sendLifecycleNotification(
                event.getEventType(),
                event.getSubject(),
                event.getBody(),
                event.getReferenceId()
        );
    }
}
