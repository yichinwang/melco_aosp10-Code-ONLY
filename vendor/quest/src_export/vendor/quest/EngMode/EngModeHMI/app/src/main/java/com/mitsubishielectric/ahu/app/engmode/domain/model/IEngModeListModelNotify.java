package com.mitsubishielectric.ahu.app.engmode.domain.model;

public interface IEngModeListModelNotify {

    /**
     * @brief Interface to dismiss progress bar.
     */
    void dismissDialog();

    /**
     * @brief Interface to display Toast message.
     */
    void displayToast(String displaymessage);
}
