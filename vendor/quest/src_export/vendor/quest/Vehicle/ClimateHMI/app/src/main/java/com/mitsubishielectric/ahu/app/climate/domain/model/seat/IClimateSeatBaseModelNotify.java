package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

/**
 * @breif Interface class for the Climate seat base model.
 */
public interface IClimateSeatBaseModelNotify {

    /**
     * @breif Method gets called on service connection.
     */
    void  onServiceConnected();

    /**
     * @breif Method gets called on service disconnection.
     */
    void onServiceConnectionError();

    /**
     * @breif Method to update the status update completed.
     */
    void statusUpdateCompleted(int status);
}
