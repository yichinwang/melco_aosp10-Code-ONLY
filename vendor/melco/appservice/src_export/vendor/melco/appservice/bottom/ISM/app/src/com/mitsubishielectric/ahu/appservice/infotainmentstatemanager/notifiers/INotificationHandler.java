package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.notifiers;

@FunctionalInterface
public interface INotificationHandler {
    /** Method to be called on notification from notifiers. */
    void handle();
}
