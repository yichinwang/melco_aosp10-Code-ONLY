/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.USB_GROUP_RESET_HANDLER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbGroupResetHandlerEnum.CONTINUE_RESET2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbGroupResetHandlerEnum.DO_RESET2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbGroupResetHandlerEnum.RESET_USB_GROUP;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbGroupResetHandlerEnum.SHOULD_BE_RESET;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbGroupResetHandlerEnum.TRY_READ_GROUP_RESET_REQUEST_QUEUE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbGroupResetHandlerEnum.TRY_RESET_USB_GROUP;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbGroupResetHandlerEnum.WRITE_GROUP_RESET_REQUEST_QUEUE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.HW_USB_PORT_NUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_GROUP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_GROUP_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.GroupMode.RESET_WHEN_PROJ_FINISHED;
import static java.util.Objects.requireNonNull;

import android.os.Handler;
import android.os.Looper;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class UsbGroupResetHandler {

    public static final String EXTRA_LOCAL_RESET = "extra_local_reset";

    private static final LogdogCMS mLog = new LogdogCMSImpl(USB_GROUP_RESET_HANDLER);

    private static final String VBUS_DISABLE_DELAY_STR = "VBUS_DISABLE_DELAY";

    private static final String VBUS_ENABLE_DELAY_STR = "VBUS_ENABLE_DELAY";

    private static final String SYS_USB_PORT_DEVICE = "sys.usb.port.device";

    private static final String SYS_OTG_PORT_POWER = "sys.otg.port.power";

    private static final String USB_POWER_ENABLE = "enable";

    private static final String USB_POWER_DISABLE = "disable";

    private static final String INCORRECT_PORT_NUMBER = "-1";

    private static final int DEFAULT_POWER_DISABLE_DELAY = 5000;

    private static final int DEFAULT_POWER_ENABLE_DELAY = 200;

    private static final boolean RESET_STATE_IN_PROGRESS = true;

    private static final boolean RESET_STATE_IDLE = false;

    private final ICmsContext mContext;

    private final Queue<UsbGroupResetRequest> mGroupResetRequestQueue = new LinkedList<>();

    private boolean mResetState = RESET_STATE_IDLE;

    private LooperThread mLooperThread;

    public UsbGroupResetHandler(@NonNull ICmsContext context) {
        mContext = context;
    }

    @NonNull
    private synchronized LooperThread getLooperThread() {
        if (mLooperThread == null) {
            mLooperThread = new LooperThread();
            mLooperThread.start();
        }

        return mLooperThread;
    }

    @NonNull
    private Handler getHandler() {
        LooperThread looperThread = getLooperThread();

        return looperThread.getHandler();
    }

    public void resetUsbGroup(int deviceId) {
        mLog.m(RESET_USB_GROUP, deviceId);

        DeviceInformation usbDevice =
                mContext.getLocalService(IDeviceInfoManager.class).getDeviceInformation(deviceId);

        UsbGroupResetRequest request = createRequest(deviceId, usbDevice);

        if (request != null && shouldReset(request)) {
            writeGroupResetRequestQueue(request);
        }
    }

    @Nullable
    private UsbGroupResetRequest createRequest(
            int deviceId, @Nullable DeviceInformation usbDevice) {
        UsbGroupResetRequest result = null;
        if (usbDevice != null) {
            String usbGroup = usbDevice.getExtraData(USB_GROUP);
            if (usbGroup != null) {
                String groupMode = usbDevice.getExtraData(USB_GROUP_MODE);
                if (groupMode != null) {
                    result = new UsbGroupResetRequest(deviceId, usbGroup, groupMode);
                }
            }
        }
        return result;
    }

    private void writeGroupResetRequestQueue(@NonNull UsbGroupResetRequest request) {
        mLog.m(WRITE_GROUP_RESET_REQUEST_QUEUE, request);

        boolean result;

        synchronized (mGroupResetRequestQueue) {
            result = mGroupResetRequestQueue.offer(request);
        }
        mLog.i(WRITE_GROUP_RESET_REQUEST_QUEUE, "added: " + result);
        getHandler().post(this::tryReadGroupResetRequestQueue);
    }

    private void tryReadGroupResetRequestQueue() {
        mLog.m(TRY_READ_GROUP_RESET_REQUEST_QUEUE);
        synchronized (mGroupResetRequestQueue) {
            if (!mGroupResetRequestQueue.isEmpty()) {
                Map<UsbGroupResetRequest, AtomicInteger> result =
                        CmsUtils.dropDuplicatedEntries(mGroupResetRequestQueue);
                mLog.i(TRY_READ_GROUP_RESET_REQUEST_QUEUE, result);
                UsbGroupResetRequest req = Objects.requireNonNull(mGroupResetRequestQueue.peek());
                if (getResetState() == RESET_STATE_IDLE) {
                    setResetState(RESET_STATE_IN_PROGRESS);
                    getHandler().post(() -> tryResetUsbGroup(req));
                }
            }
        }
    }

    private boolean shouldReset(@Nullable UsbGroupResetRequest request) {
        boolean result = false;

        if (request != null) {
            if (RESET_WHEN_PROJ_FINISHED.toString().equals(request.getUsbGroupMode())) {
                result =
                        getConnectedDevicesInGroup(request).stream()
                                .noneMatch(UsbGroupResetHandler::hasActivatedProjection);
            }
        }
        mLog.i(SHOULD_BE_RESET, "result: " + result);
        return result;
    }

    private static boolean hasActivatedProjection(@NonNull DeviceInformation di) {
        return DeviceCapability.getUsbProjectionCapabilities().stream()
                .mapToInt(di::getCapabilityState)
                .filter(state -> state != DeviceCapabilityState.DISACTIVE)
                .findAny()
                .isPresent();
    }

    private void tryResetUsbGroup(@NonNull UsbGroupResetRequest request) {
        mLog.m(TRY_RESET_USB_GROUP, request.getDeviceId());

        List<DeviceInformation> connectedDevices = getConnectedDevicesInGroup(request);

        mLog.i(TRY_RESET_USB_GROUP, "sending " + connectedDevices.size() + " ports to reset");
        getHandler().post(() -> doReset(connectedDevices.iterator()));
    }

    @NonNull
    private List<DeviceInformation> getConnectedDevicesInGroup(@NonNull UsbGroupResetRequest req) {
        String usbGroup = req.getUsbGroup();

        Predicate<DeviceInformation> deviceFilter =
                d ->
                        d.getId() != req.getDeviceId()
                                && d.getConnected().contains(CONN_USB)
                                && usbGroup.equals(d.getExtraData(USB_GROUP))
                                && !INCORRECT_PORT_NUMBER.equals(d.getExtraData(HW_USB_PORT_NUM));

        return mContext.getLocalService(IDeviceInfoManager.class).getDevices().stream()
                .filter(deviceFilter)
                .collect(Collectors.toList());
    }

    private void doReset(@NonNull Iterator<DeviceInformation> iter) {
        mLog.m(DO_RESET2);
        if (iter.hasNext()) {
            DeviceInformation info = iter.next();
            iter.remove();
            String portnum = info.getExtraData(HW_USB_PORT_NUM);

            int vBusDisableDelay =
                    mContext.getSharedPreferences()
                            .getInt(VBUS_DISABLE_DELAY_STR, DEFAULT_POWER_DISABLE_DELAY);

            mLog.i(DO_RESET2, "disableDelay: " + vBusDisableDelay + ",portnum: " + portnum);
            info.setExtraData(EXTRA_LOCAL_RESET, Boolean.TRUE.toString());
            mContext.setSystemProperty(SYS_USB_PORT_DEVICE, portnum);
            mContext.setSystemProperty(SYS_OTG_PORT_POWER, USB_POWER_DISABLE);
            getHandler().postDelayed(() -> continueReset(iter, info, portnum), vBusDisableDelay);
        } else {
            finishRequest();
        }
    }

    private void finishRequest() {
        mLog.i(DO_RESET2, "no more devices to reset in this iteration");
        setResetState(RESET_STATE_IDLE);
        synchronized (mGroupResetRequestQueue) {
            mGroupResetRequestQueue.poll();
        }
        getHandler().post(this::tryReadGroupResetRequestQueue);
    }

    private void continueReset(
            @NonNull Iterator<DeviceInformation> iter,
            @NonNull DeviceInformation info,
            @Nullable String portnum) {
        mLog.m(CONTINUE_RESET2);
        int vBusEnableDelay =
                mContext.getSharedPreferences()
                        .getInt(VBUS_ENABLE_DELAY_STR, DEFAULT_POWER_ENABLE_DELAY);

        mLog.i(CONTINUE_RESET2, "enableDelay: " + vBusEnableDelay + ", portnum: " + portnum);
        info.setExtraData(EXTRA_LOCAL_RESET, Boolean.FALSE.toString());
        if (!info.getConnected().contains(Constants.ConnectionMethodKey.CONN_USB)) {
            mLog.i(CONTINUE_RESET2, "Device not connected");
            mContext.setSystemProperty(SYS_USB_PORT_DEVICE, portnum);
            mContext.setSystemProperty(SYS_OTG_PORT_POWER, USB_POWER_ENABLE);
        }
        getHandler().postDelayed(() -> doReset(iter), vBusEnableDelay);
    }

    private static class UsbGroupResetRequest {
        private final int mDeviceId;
        private final String mUsbGroup;
        private final String mUsbGroupMode;

        public UsbGroupResetRequest(
                int deviceId, @NonNull String usbGroup, @NonNull String usbGroupMode) {
            mDeviceId = deviceId;
            mUsbGroup = requireNonNull(usbGroup);
            mUsbGroupMode = requireNonNull(usbGroupMode);
        }

        public int getDeviceId() {
            return mDeviceId;
        }

        @NonNull
        public String getUsbGroup() {
            return mUsbGroup;
        }

        @NonNull
        public String getUsbGroupMode() {
            return mUsbGroupMode;
        }

        @Override
        public boolean equals(@Nullable Object o) {
            boolean result = false;
            if (o != null && o.getClass().equals(this.getClass())) {
                UsbGroupResetRequest r = (UsbGroupResetRequest) o;
                result =
                        mDeviceId == r.getDeviceId()
                                && mUsbGroup.equals(r.getUsbGroup())
                                && mUsbGroupMode.equals(r.getUsbGroupMode());
            }

            return result;
        }

        @Override
        public int hashCode() {
            return mDeviceId + mUsbGroup.hashCode() + mUsbGroupMode.hashCode();
        }

        @NonNull
        public String toString() {
            return "id: " + mDeviceId + ", ug: " + mUsbGroup + ", ugm: " + mUsbGroupMode.charAt(0);
        }
    }

    protected boolean getResetState() {
        return mResetState;
    }

    private void setResetState(boolean state) {
        mResetState = state;
    }

    private static class LooperThread extends Thread {
        private Handler mHandler;

        @Override
        public void run() {
            synchronized (this) {
                Looper.prepare();
                mHandler = new Handler();
                this.notifyAll();
            }

            Looper.loop();
        }

        @NonNull
        public Handler getHandler() {
            synchronized (this) {
                while (mHandler == null) {
                    try {
                        this.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }

            return mHandler;
        }
    }
}
