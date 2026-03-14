/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

/**
 * This interface is intended for create data for PopupService
 */
public interface IPopupDataStorage {

    /**
     * Creates TBM Error popup according to internal id.
     */
    PopupData getTbmErrorPopupData(InternalPopupNames popupName, int sequenceNumber);

    /**
     * Creates TBM Call State popup according to internal id.
     */
    PopupData getCallStatePopupData(InternalPopupNames popupName);

    PopupData getFullScreenPopup(InternalPopupNames popupName, int sequenceNumber);
}
