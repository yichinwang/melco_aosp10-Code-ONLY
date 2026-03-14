/**
 * @file        IUsbManagerListener.java
 * @brief       This interface class conveys triggers from UsbScannerInterface to UsbManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.usb;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;

/**
 * @brief This interface class conveys triggers from UsbScannerInterface to UsbManager
 */
public interface IUsbManagerListener {

    /**
     * @brief This function called when content is updated
     * @param contentInfo : This object carries information related to updated content
     */
    void onContentUpdate(ContentInfo contentInfo);

    /**
     * @brief This function called when scan status is changed
     * @param scanInfo : This object carries information related to scan status
     */
    void onScanInfoUpdated(ScanInfo scanInfo);

    /**
     * @brief Function called when media scanner init completed
     */
    void onScannerInitialized();

    /**
     * @brief This function called to update indexing status
     * @param volumeId : Storage volume id
     * @param scanInfo : This object carries information related to scan status
     */
    void updateIndexingStatus(StorageVolumeInfo.Id volumeId, ScanInfo scanInfo);

    /**
     * @brief This method is triggered when changing mount volume status
     * @param volumeId : Storage volume id
     * @param mountStatus : mount status
     */
    void updateMountStatus(StorageVolumeInfo.Id volumeId, int mountStatus);
}
