package com.mitsubishielectric.ahu.appservice.vehicleservice.data.keysense;

public interface IKeysensePopupCallback {
    /**
     * @brief Notify popup button selected
     */
    void onButtonSelected(int popupId, int buttonId, int receiptNo);
}
