package com.crmlite.api.notification.services;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.crmlite.api.notification.dto.NotificationDTO;
import com.crmlite.api.notification.entities.Notification;
import com.crmlite.api.notification.entities.NotificationTarget;


@Component
public class SseNotificationSender implements NotificationSender {

    private final EmitterRegistery registery;

    @Autowired
    public SseNotificationSender(EmitterRegistery registery){
        this.registery = registery;
    }

    @Override
    public void send(Notification notification) {

        Collection<SseEmitter> emitters = getEmitters(notification);

        NotificationDTO dto = NotificationDTO.fromEntity(notification);

        for(SseEmitter emitter : emitters){
            try {
                emitter.send(dto);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }

    protected Collection<SseEmitter> getEmitters(Notification notification){
        List<SseEmitter> emitters = new ArrayList<SseEmitter>();
        Set<NotificationTarget> targets = notification.getTargets();
        if(targets != null){
            String orgId = notification.getOrgId();
            for(NotificationTarget target : targets){
                emitters.addAll(this.registery.getUserEmitters(orgId, target.getUserId()));
            }
        }
        return emitters;
    }


}
