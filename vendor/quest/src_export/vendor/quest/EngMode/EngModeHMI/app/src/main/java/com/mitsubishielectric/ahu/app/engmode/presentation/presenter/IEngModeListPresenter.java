/**
 * @file       IEngModeListPresenter.java
 * @brief      IEngModeListPresenter This class contains the interface from
 *             EngModeListPresenter to EngModeListMode.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.presenter;

/**
 * @brief IEngModeListPresenter class contains the interface from
 *        EngModeListPresenter to EngModeListMode.
 */
public interface IEngModeListPresenter {

    /**
     * @brief Interface to load EngMode list item.
     *        Interface provided by EngModeListPresenter Class to load the EngMode list
     *        item.
     */
    void loadEngModeList();

    /**
     * @brief Interface to call when EngMode is selected.
     * @param propertyId : EngMode id of EngMode list.
     */
    void loadEngModeDetails(int propertyId);

    /**
     * @brief Interface method to call start observer.
     */
    void startObserver();

    /**
     * @brief Interface method to call stop observer.
     */
    void stopObserver();

    /**
     * @brief Interface method to call register usb receiver.
     */
    void registerUsbReciever();

    /**
     * @brief Interface method to call unregister usb receiver.
     */
    void unregisterUsbReciever();

    /**
     * @brief Method to perform download function.
     * @param position : position of the list item
     */
    void downloadOrRestoreData(int position);
}
