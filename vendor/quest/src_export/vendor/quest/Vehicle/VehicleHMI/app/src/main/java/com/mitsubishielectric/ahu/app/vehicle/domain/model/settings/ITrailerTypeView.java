package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

public interface ITrailerTypeView {
    /**
     * @brief Interface updates the trailer type values in view.
     * @param id : Property Id.
     * @param value : updated value.
     */
    void notifyTrailerType(int id, int value);
}
