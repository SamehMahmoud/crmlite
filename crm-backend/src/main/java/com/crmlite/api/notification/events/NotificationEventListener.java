package com.crmlite.api.notification.events;



import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import com.crmlite.api.notification.entities.Notification;
import com.crmlite.api.notification.services.NotificationSender;

@Component
public class NotificationEventListener {

    private final NotificationSender notificationSender;

    public NotificationEventListener(NotificationSender sender){
        this.notificationSender = sender;
    }


    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleEvent(NotificationEvent event){

        Notification notification = event.getNotification();

        this.notificationSender.send(notification);

    }

}
