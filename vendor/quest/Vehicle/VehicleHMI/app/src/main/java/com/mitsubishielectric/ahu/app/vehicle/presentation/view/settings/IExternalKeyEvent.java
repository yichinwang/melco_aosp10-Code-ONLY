package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

/**
 * @brief IExternalKeyEvent class contains the interface to Handle Tune knob Hard Control behaviour.
 */
public interface IExternalKeyEvent {

    /**
     * @brief Handle Tune Knob Enter Button Pressed.
     */
    void handleTuneKnobEnterPressed();

    /**
     * @brief Handle Tune knob rotate left side.
     */
    void handleTuneKnobLeftScroll();

    /**
     * @brief Handle Tune knob rotate right side.
     */
    void handleTuneKnobRightScroll();

    /**
     * @brief Handle Tune knob rotate right side.
     */
    void handleBackKyPress();

}
