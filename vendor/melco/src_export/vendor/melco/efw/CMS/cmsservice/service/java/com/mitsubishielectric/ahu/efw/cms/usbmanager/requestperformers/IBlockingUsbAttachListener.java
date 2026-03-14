/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import android.hardware.usb.UsbDevice;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import java.util.function.Predicate;

public interface IBlockingUsbAttachListener extends IConnectionManagementServiceListener {

    void startListening(@NonNull Predicate<UsbDevice> deviceFilter);

    boolean waitAttach(int timeout);
}
