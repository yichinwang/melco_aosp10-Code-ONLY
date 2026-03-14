package com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut;

public interface IVehicleShortcutControlsModelNotify {

    /**
     * @brief Method to notify ExternalInputKey event to view.
     * @param externalInputKeyValue : external Input Key Value
     */
    void onExternalInputKeyObserved(int externalInputKeyValue);

}
