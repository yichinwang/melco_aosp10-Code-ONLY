/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.USB_PERIPHERAL_PERFORMER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbPeripheralPerformerEnum.PERFORM2;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_OTG_MODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_PORT_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.SYS_OTG_MODE_PERIPHERAL;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.SUCCEED;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Objects;

public class UsbPeripheralPerformer implements IRequestPerformer {
    private static final LogdogCMS mLog = new LogdogCMSImpl(USB_PERIPHERAL_PERFORMER);
    private final ICmsContext mCmsContext;

    public UsbPeripheralPerformer(@NonNull ICmsContext context) {
        mCmsContext = Objects.requireNonNull(context);
    }

    @NonNull
    @Override
    public Result perform(int portNum) {
        mLog.m(PERFORM2, "p: " + portNum);
        performPeripheralMode(portNum);
        return new Result(SUCCEED);
    }

    private void performPeripheralMode(int portNum) {
        mCmsContext.setSystemProperty(SYS_USB_PORT_DEVICE, String.valueOf(portNum));
        mCmsContext.setSystemProperty(SYS_OTG_MODE, SYS_OTG_MODE_PERIPHERAL);
    }
}
