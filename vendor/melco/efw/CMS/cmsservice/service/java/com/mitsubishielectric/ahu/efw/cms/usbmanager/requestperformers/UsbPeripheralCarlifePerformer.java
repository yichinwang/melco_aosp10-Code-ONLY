/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.USB_PERIPHERAL_CARLIFE_PERFORMER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbPeripheralCarlifePerformerEnum.IS_MODE_ACTIVATED2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbPeripheralCarlifePerformerEnum.PERFORM_PERIPHERAL_CARLIFE_MODE2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbPeripheralCarlifePerformerEnum.PERFORM_WITH_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbPeripheralCarlifePerformerEnum.START_CARLIFE_MODE2;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubType.APTIVE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubType.MICRON;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.APTIVE_MEDIA_HUB_PATH_NODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.MICROCHIP_MEDIA_HUB_PATH_NODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.DEBUG_DMM_USBROLE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_OTG_MODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_CONFIG;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_PORT_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.DMM_USBROLE_PERIPHERAL;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.SYS_OTG_MODE_PERIPHERAL;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.SYS_USB_CONFIG_IAP_EANT;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.delay;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.getSerialNumber;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.CMS_TIMEOUT;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.STATUS_FAILED;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.SUCCEED;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubDescriptorProvider;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class UsbPeripheralCarlifePerformer extends RequestPerformer {

    public static final String ROLE_SWITCH_CARLIFE_TIMEOUT_PREFERENCE_KEY =
            "cms.usb.roleswitch_carlife_timeout_ms";
    public static final int ROLE_SWITCH_CARLIFE_TIMEOUT_DEFAULT_VALUE = 3000;
    private static final LogdogCMS mLog = new LogdogCMSImpl(USB_PERIPHERAL_CARLIFE_PERFORMER);
    private final MediaHubDescriptorProvider mMHDescriptorProvider;
    private final IBlockingUsbAttachListener mUsbAttachListener;
    private final IBlockingUsbDetachListener mUsbDetachListener;
    private final IUsbManager mUsbManager;
    private final ICmsdClient mCmsdClient;
    private final ICmsContext mContext;

    public UsbPeripheralCarlifePerformer(
            @NonNull ICmsContext context,
            @NonNull MediaHubDescriptorProvider mediaHubDescriptorProvider,
            @NonNull ICallbackListenerProvider callbackListenerProvider) {
        super(context);
        mContext = context;
        mUsbManager = Objects.requireNonNull(context.getLocalService(IUsbManager.class));
        mCmsdClient = Objects.requireNonNull(context.getLocalService(ICmsdClient.class));
        mMHDescriptorProvider = Objects.requireNonNull(mediaHubDescriptorProvider);
        mUsbAttachListener = callbackListenerProvider.provideAttachListener();
        mUsbDetachListener = callbackListenerProvider.provideDetachListener();
    }

    @NonNull
    @Override
    protected Result performWithDevice(int portNum, @NonNull DeviceInformation device) {
        mLog.m(PERFORM_WITH_DEVICE, "p: " + portNum + ", device: " + device);
        Objects.requireNonNull(device);
        int status = STATUS_FAILED;
        Result result;
        int timeout =
                mCmsContext
                        .getSharedPreferences()
                        .getInt(
                                ROLE_SWITCH_CARLIFE_TIMEOUT_PREFERENCE_KEY,
                                ROLE_SWITCH_CARLIFE_TIMEOUT_DEFAULT_VALUE);
        String serial = Objects.requireNonNull(device.getExtraData(USB_ID));
        mUsbDetachListener.startListening(usbDevice -> serial.equals(getSerialNumber(usbDevice)));

        boolean carlifeSucceed = startCarlifeMode(serial);
        if (carlifeSucceed) {
            if (mUsbDetachListener.waitDetach(timeout)) {
                mUsbAttachListener.startListening(
                        usbDevice -> serial.equals(getSerialNumber(usbDevice)));
                performPeripheralCarlifeMode(portNum);
                delay(50);
                if (MICRON.equals(mMHDescriptorProvider.getMediaHubType())) {
                    mUsbManager.startListeningDevUsb491x();
                }
                if (mUsbAttachListener.waitAttach(timeout)) {
                    status = SUCCEED;
                } else {
                    status = CMS_TIMEOUT;
                    mLog.w(PERFORM_WITH_DEVICE, "attach timeout");
                }
            } else {
                status = CMS_TIMEOUT;
                mLog.w(PERFORM_WITH_DEVICE, "detach timeout");
            }
        } else {
            mLog.w(PERFORM_WITH_DEVICE, "startCarlifeMode failed");
        }
        if (MICRON.equals(mMHDescriptorProvider.getMediaHubType())) {
            mUsbManager.stopListeningDevUsb491x();
        }
        if (status == SUCCEED) {
            String usbPath = getUsbPath();
            result =
                    new Result(
                            SUCCEED, mUsbManager.getCachedUsbDeviceById(device.getId()), usbPath);
        } else {
            result = new Result(status);
        }
        return result;
    }

    @Override
    @NonNull
    protected List<IConnectionManagementServiceListener> getCallbacks() {
        return Arrays.asList(mUsbAttachListener, mUsbDetachListener);
    }

    @Override
    protected boolean isModeActivated(int portNum) {
        mLog.m(IS_MODE_ACTIVATED2, portNum);
        return false;
    }

    private boolean startCarlifeMode(@NonNull String serial) {
        mLog.m(START_CARLIFE_MODE2, serial);
        boolean result;
        result = mCmsdClient.requestPeripheralCarlifeMode(serial);
        mLog.i(START_CARLIFE_MODE2, result);
        return result;
    }

    private void performPeripheralCarlifeMode(int portNum) {
        mLog.m(PERFORM_PERIPHERAL_CARLIFE_MODE2, portNum);
        mCmsContext.setSystemProperty(SYS_USB_PORT_DEVICE, String.valueOf(portNum));
        if (MICRON.equals(mMHDescriptorProvider.getMediaHubType())) {
            mLog.i(
                    PERFORM_PERIPHERAL_CARLIFE_MODE2,
                    "set \"debug.dmm.usbrole=dmm.usbrole.peripheral\"");
            mCmsContext.setSystemProperty(DEBUG_DMM_USBROLE, DMM_USBROLE_PERIPHERAL);
        } else {
            mLog.i(PERFORM_PERIPHERAL_CARLIFE_MODE2, "set \"sys.usb.config=iap,eant\"");
            mCmsContext.setSystemProperty(SYS_USB_CONFIG, SYS_USB_CONFIG_IAP_EANT);
        }
        mCmsContext.setSystemProperty(SYS_OTG_MODE, SYS_OTG_MODE_PERIPHERAL);
    }

    @Nullable
    private String getUsbPath() {
        String usbPath;
        if (APTIVE.equals(mMHDescriptorProvider.getMediaHubType())
                && mContext.checkFileExists(APTIVE_MEDIA_HUB_PATH_NODE)) {
            usbPath = APTIVE_MEDIA_HUB_PATH_NODE;
        } else if (MICRON.equals(mMHDescriptorProvider.getMediaHubType())
                && mContext.checkFileExists(MICROCHIP_MEDIA_HUB_PATH_NODE)) {
            usbPath = MICROCHIP_MEDIA_HUB_PATH_NODE;
        } else {
            usbPath = null;
        }
        return usbPath;
    }
}
