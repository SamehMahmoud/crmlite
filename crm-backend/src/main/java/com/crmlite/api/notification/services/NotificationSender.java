package com.crmlite.api.notification.services;


import com.crmlite.api.notification.entities.Notification;


public interface NotificationSender {


    public void send(Notification notification);

}
