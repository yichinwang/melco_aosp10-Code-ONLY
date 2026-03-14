package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.lcderror;

/** This interface is to separate implementation of HAL callback from business logic */
public interface ILcdErrorProcessor {
    /** This method will be called when LCD error occurs */
    void onLcdError();
}
