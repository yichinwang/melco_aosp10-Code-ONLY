/**
 * @file        IUsbScannerListener.java
 * @brief       This interface class conveys triggers from UsbScannerListener to UsbScannerInterface
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */


package com.mitsubishielectric.ahu.appservice.mediaservice.data.usb;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;

/**
 * @brief This interface class conveys triggers from UsbScannerListener to UsbScannerInterface
 */
public interface IUsbScannerListener {

    /**
     * @brief Function called when device is mounted
     * @param storageVolumeInfo : Device details
     */
    void onMounted(StorageVolumeInfo storageVolumeInfo);

    /**
     * @brief This function called when scan status is changed
     * @param storageVolumeInfo : Device details
     * @param scanInfo : This object carries information related to scan status
     */
    void onScanInfoUpdated(StorageVolumeInfo storageVolumeInfo, ScanInfo scanInfo);

    /**
     * @brief This function called when content is updated
     * @param storageVolumeInfo : Device details
     * @param contentInfo : This object carries information related to updated content
     */
    void onContentUpdated(StorageVolumeInfo storageVolumeInfo, ContentInfo contentInfo);

    /**
     * @brief Function called when device unmounted
     * @param storageVolumeInfo : Device details
     */
    void onUnmounted(StorageVolumeInfo storageVolumeInfo);

    /**
     * @brief Function called when media scanner init completed
     */
    void onScannerInitialized();
}
