/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.USB_MANAGER_IMPL;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbManagerImplEnum.*;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubType.MICRON;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.getSerialNumber;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_BUSNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_GROUP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_GROUP_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDVENDOR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_PORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.INVALID_DEVICE_ID;

import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.FileObserver;
import android.os.IBinder;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.android.CmsUEventObserver;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.GenericFsmController;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.IFsmContext;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.FileActionListenerImpl;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.FilesystemObserver;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.FsFsmContext;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.FsFsmManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ReadyState;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.SimpleFileObserver;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.CallbackListenerProvider;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.ICallbackListenerProvider;
import com.mitsubishielectric.ahu.efw.cms.utils.RequestQueue;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Implementation of IUsbManager service.
 *
 * @see IUsbManager
 */
public class UsbManagerImpl implements IUsbManager {

    private static final String ROOT = "/";

    public static final String USB_HUB_DEVICE_PATH = ROOT + "dev/bus/usb";

    public static final String LINUX_USB_DEVICE_PATH = ROOT + "sys/bus/usb/devices";

    private static final LogdogCMS mLog = new LogdogCMSImpl(USB_MANAGER_IMPL);
    public static final String DEV_NCM_DEVICE_PATH = ROOT + "dev/usb491x";

    public static final String DEV_FS_PATH = "/dev";

    private static final String DEV_NCM_DEVICE_PATH_KEY = "cms.usb.ncm_device_file_path";

    private static final String DEV_FS_PATH_KEY = "cms.usb.dev_fs_path";

    private final ICmsContext mContext;

    private RoleSwitcher mRoleSwitcher;

    private SysfsAdapter mSysfsAdapter;

    private NcmObserver mNcmObserver;

    private MediaHubDescriptorProvider mMHDescriptorProvider;

    private MediaHubInformationProvider mMHInfoProvider;

    private UsbGroupResetHandler mUsbGroupResetHandler;

    private final RequestQueue<UsbSwitchQueuePerformer> mUsbSwitcherQueue = new RequestQueue<>();

    private int mConfiguredDevice = INVALID_DEVICE_ID;

    private int mLastRoleSwitchedDevice = INVALID_DEVICE_ID;

    private final List<UsbDescriptor> mUsbDescriptors = new ArrayList<>();

    private SuspendRetriever mSuspendRetriever;
    private final UsbPortController mUsbPortController;
    private final FsFsmManager mFsFsmManager;
    private final FilesystemObserver mFilesystemObserver;

    public UsbManagerImpl(@NonNull ICmsContext ctx) {
        mContext = ctx;
        mRoleSwitcher = new RoleSwitcher(ctx);
        mSuspendRetriever = new SuspendRetriever(mContext);
        mUsbPortController = new UsbPortController(mContext);
        mMHDescriptorProvider = new MediaHubDescriptorProvider(ctx);
        mSysfsAdapter = new SysfsAdapter(ctx.getProperties(), this::getMediaHubInternalDescriptors);
        mNcmObserver = new NcmObserver(ctx);
        mUsbGroupResetHandler = new UsbGroupResetHandler(ctx);
        mMHInfoProvider = new MediaHubInformationProvider(mMHDescriptorProvider, mContext);

        FileActionListenerImpl listener = new FileActionListenerImpl();
        mFilesystemObserver = new FilesystemObserver(listener);
        IFsmContext fsmContext =
                new FsFsmContext(
                        mContext.getSharedPreferences(),
                        Objects.requireNonNull(mContext.getLocalService(CmsUEventObserver.class)),
                        mFilesystemObserver);
        GenericFsmController fsmController = new GenericFsmController(new ReadyState(), fsmContext);
        mFsFsmManager = new FsFsmManager(fsmController);
        listener.setFsFsmManager(mFsFsmManager);

        UsbDisconnectListener usbDisconnectListener = new UsbDisconnectListener(mContext);
        IBinder iBinder = (IBinder) ctx.getLocalService(IConnectionManagementService.class);
        ConnectionManagementServiceManager.setBinder(iBinder);
        ConnectionManagementServiceManager.getInstance().registerListener(usbDisconnectListener);

        UsbPortStatusListener usbPortStatusListener = new UsbPortStatusListener(mContext);
        ConnectionManagementServiceManager.getInstance().registerListener(usbPortStatusListener);

        ctx.getLocalService(ICmsdClient.class)
                .registerListener(new UsbAddObserver(mMHDescriptorProvider, mSysfsAdapter));
    }

    @Nullable
    @Override
    public UsbDescriptor getLastFrontPortDevice() {
        UsbDescriptor result;
        synchronized (mUsbDescriptors) {
            result =
                    mUsbDescriptors.stream()
                            .filter(desc -> mLastRoleSwitchedDevice == desc.getDeviceId())
                            .findFirst()
                            .orElse(null);
        }
        return result;
    }

    @Nullable
    @Override
    public UsbDevice getUsbDeviceById(int devId) {
        UsbDevice ret = null;
        DeviceInformation info =
                mContext.getLocalService(IDeviceInfoManager.class).getDeviceInformation(devId);

        if (info != null) {
            String serial = info.getExtraData(USB_ID);
            if (!TextUtils.isEmpty(serial)) {
                ret =
                        getDeviceList().stream()
                                .filter(dev -> serial.equals(getSerialNumber(dev)))
                                .findFirst()
                                .orElse(null);
            }
        }
        return ret;
    }

    @Override
    @NonNull
    public List<UsbDevice> getDeviceList() {
        List<UsbDevice> result = Collections.emptyList();
        UsbManager usbManager = getUsbManager();
        if (usbManager != null) {
            result =
                    usbManager.getDeviceList().values().stream()
                            .filter(
                                    d ->
                                            !TextUtils.equals(
                                                    mContext.getProperties()
                                                            .getProperty(USB_HUB_DEVICE_PATH),
                                                    d.getDeviceName()))
                            .collect(Collectors.toList());
        }
        return result;
    }

    @Override
    public boolean isRoleSwitch(int deviceId) {
        mLog.m(IS_ROLE_SWITCH, deviceId);
        return mRoleSwitcher.isRoleSwitch(deviceId);
    }

    @Override
    public void unsetSwitchModeFlag(int deviceId) {
        mLog.m(UNSET_SWITCH_MODE_FLAG, deviceId);
        mRoleSwitcher.unsetSwitchModeFlag(deviceId);
    }

    @Override
    public void setSwitchModeFlag(int deviceId) {
        mLog.m(SET_SWITCH_MODE_FLAG, deviceId);
        mRoleSwitcher.setSwitchModeFlag(deviceId);
        mLastRoleSwitchedDevice = deviceId;
    }

    @Override
    public void setConfigured(int deviceId) {
        mLog.m(SET_CONFIGURED, deviceId);
        mConfiguredDevice = deviceId;
    }

    @Override
    public int getConfigured() {
        return mConfiguredDevice;
    }

    @Override
    public boolean handleNcmAttach(@NonNull UsbDevice usbDevice) {
        mLog.m(HANDLE_NCM_ATTACH, usbDevice);
        boolean result = false;
        List<InternalUsbDevice> internalUsbDevices = mSysfsAdapter.getUsbConnectedDevicesLinux();
        InternalUsbDevice ncmDevice = getInternalUsbDevice(internalUsbDevices, usbDevice);
        if (ncmDevice != null) {
            result = mNcmObserver.handleNcmAttach(ncmDevice);
        }
        mLog.i(HANDLE_NCM_ATTACH, result);
        return result;
    }

    @Override
    public boolean handleNcmDetach(@NonNull UsbDevice usbDevice) {
        return mNcmObserver.handleNcmDetach(usbDevice);
    }

    /**
     * Resets information about role switching state for all devices and check and updates
     * information about connection states
     */
    @Override
    public void onAppStart() {
        mLog.m(ON_APP_START);

        mLog.i(
                LogDogEnums.UsbManagerImplEnum.ON_APP_START,
                "clear role switch map and last role switched device");

        mRoleSwitcher.clearRoleSwitchMap();
        mLastRoleSwitchedDevice = INVALID_DEVICE_ID;
        mMHDescriptorProvider.setMediaHubId(
                MediaHubDescriptorProvider.INVALID_MEDIAHUB_ID,
                MediaHubDescriptorProvider.INVALID_MEDIAHUB_ID);

        List<InternalUsbDevice> usbDevices = mSysfsAdapter.getUsbConnectedDevicesLinux();

        List<DeviceInformation> cmsDevices =
                mContext.getLocalService(IDeviceInfoManager.class).getDevices().stream()
                        .filter(
                                devInfo ->
                                        devInfo.getExtraData(USB_ID) != null
                                                || devInfo.getExtraData(USB_IDVENDOR) != null)
                        .collect(Collectors.toList());

        cmsDevices.forEach(d -> d.unsetConnected(CONN_USB));

        updateUsbDevices(usbDevices, cmsDevices);

        mRoleSwitcher.clearRoleSwitchMap();

        mUsbPortController.onAppStart();
    }

    @Override
    @NonNull
    public UsbDescriptor handleUsbAttach(int deviceId, @NonNull UsbDevice usbDevice) {
        List<InternalUsbDevice> internalUsbDevices = mSysfsAdapter.getUsbConnectedDevicesLinux();
        if (!mMHDescriptorProvider.isMediaHubDetected()) {
            updateMediaHubs(internalUsbDevices);
        }
        return handleUsbAttach(
                deviceId, usbDevice, () -> getInternalUsbDevice(internalUsbDevices, usbDevice));
    }

    @NonNull
    private UsbDescriptor handleUsbAttach(
            int deviceId,
            @Nullable UsbDevice usbDevice,
            @NonNull Supplier<InternalUsbDevice> internalUsbDeviceSupplier) {
        mLog.m(HANDLE_USB_ATTACH2, deviceId, usbDevice);
        UsbDescriptor descriptor;
        synchronized (mUsbDescriptors) {
            descriptor =
                    mUsbDescriptors.stream()
                            .filter(desc -> deviceId == desc.getDeviceId())
                            .findFirst()
                            .orElseGet(
                                    () -> {
                                        UsbDescriptor newDescriptor = new UsbDescriptor(deviceId);
                                        mUsbDescriptors.add(newDescriptor);
                                        return newDescriptor;
                                    });
        }

        String serial = usbDevice != null ? getSerialNumber(usbDevice) : null;
        if (serial != null) {

            InternalUsbDevice cmsUsbDevice = internalUsbDeviceSupplier.get();

            if (cmsUsbDevice != null) {
                MediaHubDescriptor mediaHubDescriptor = cmsUsbDevice.getMediaHubDescriptor();
                descriptor.setHubPort(mediaHubDescriptor.getPort());
                mContext.getLocalService(IDeviceInfoManager.class)
                        .setRuntimeData(deviceId, cmsUsbDevice.toMap());
            }
        }

        descriptor.setUsbDevice(usbDevice);
        return descriptor;
    }

    @Nullable
    private UsbManager getUsbManager() {
        return mContext.getAndroidService(UsbManager.class);
    }

    @NonNull
    @Override
    public List<InternalMHDescriptor> getMediaHubInternalDescriptors() {
        List<InternalMHDescriptor> result = mMHDescriptorProvider.getMediaHubDescriptors();
        mLog.i(GET_MEDIA_HUB_DESCRIPTORS, result.toString());
        return result;
    }

    @NonNull
    @Override
    public MediaHubType getMediaHubType() {
        return mMHDescriptorProvider.getMediaHubType();
    }

    @NonNull
    @Override
    public List<MediaHubDescriptor> getMediaHubDescriptors() {
        List<InternalUsbDevice> usbDevices = mSysfsAdapter.getUsbConnectedDevicesLinux();
        if (!mMHDescriptorProvider.isMediaHubDetected()) {
            updateMediaHubs(usbDevices);
        }
        return getMediaHubInternalDescriptors().stream()
                .map(InternalMHDescriptor::getDescriptor)
                .collect(Collectors.toList());
    }

    private void updateMediaHubs(@NonNull List<InternalUsbDevice> usbDevices) {
        mLog.m(UPDATE_MEDIA_HUBS2, "update media hubs");
        usbDevices.sort(new InternalUsbDeviceComparator());

        List<DeviceInformation> cmsDevices =
                mContext.getLocalService(IDeviceInfoManager.class).getDevices().stream()
                        .filter(
                                devInfo ->
                                        devInfo.getExtraData(USB_ID) != null
                                                || devInfo.getExtraData(USB_IDVENDOR) != null)
                        .collect(Collectors.toList());

        updateUsbDevices(usbDevices, cmsDevices, UsbUtils::isMediaHub);
    }

    private void updateUsbDevices(
            @NonNull List<InternalUsbDevice> usbDevices,
            @NonNull List<DeviceInformation> cmsDevices) {
        updateUsbDevices(usbDevices, cmsDevices, d -> true);
    }

    public void updateUsbDevices(
            @NonNull List<InternalUsbDevice> usbDevices,
            @NonNull List<DeviceInformation> cmsDevices,
            @NonNull Predicate<InternalUsbDevice> filter) {
        mLog.m(UPDATE_USB_DEVICES2, "conn: " + usbDevices.size(), "act: " + cmsDevices.size());
        IDeviceInfoManager devInfoMng = mContext.getLocalService(IDeviceInfoManager.class);

        usbDevices.sort(
                (o1, o2) -> {
                    if (UsbUtils.isMediaHub(o1)) {
                        return UsbUtils.isMediaHub(o2) ? 0 : -1;
                    } else {
                        return UsbUtils.isMediaHub(o2) ? 1 : 0;
                    }
                });

        clearAllPortInformationForUnconnectedDevices(usbDevices);

        for (InternalUsbDevice usbDevice : usbDevices) {
            if (!filter.test(usbDevice)) {
                continue;
            }
            mLog.i(
                    UPDATE_USB_DEVICES2,
                    "conn: "
                            + usbDevice.getPathEntry()
                            + ",s:"
                            + usbDevice.getSerialNumber()
                            + ",v:"
                            + usbDevice.getVendorId()
                            + ",p:"
                            + usbDevice.getProductId());
            String serial = usbDevice.getSerialNumber();
            String product = usbDevice.getProductName();

            if (usbDevice.getDevClass() == 9) {
                if (usbDevice.getPathEntry() != null
                        && !usbDevice.getPathEntry().matches("[0-9]+-[0-9]$")) {
                    // skip USB hub if they are not connected to
                    // USB bus directly
                    continue;
                }
            }

            DeviceInformation info =
                    UsbUtils.findDeviceByUsbDevice(devInfoMng.getDevices(), usbDevice);
            if (info == null) {
                info = devInfoMng.createDevice();
                String name = CmsUtils.nameForUsb(product, serial);
                name = name == null ? "null" : name;
                info.setName(name);
                devInfoMng.setExtraData(info.getId(), usbDevice.toMap());
                mLog.i(UPDATE_USB_DEVICES2, "new device info created");
            }

            // should be replaced with transition event
            info.setConnected(CONN_USB);
            info.setState(TransitionState.CONNECTED_USB.toString());

            if (UsbUtils.isMediaHub(usbDevice)) {
                mMHDescriptorProvider.setMediaHubId(
                        usbDevice.getVendorId(), usbDevice.getProductId());
                mContext.getLocalService(IDeviceInfoManager.class)
                        .setRuntimeData(info.getId(), usbDevice.toMap());
            } else if (mNcmObserver.handleNcmAttach(usbDevice)) {
                mLog.i(UPDATE_USB_DEVICES2, "ncm device detected: " + usbDevice.getNcmIface());
            } else {
                usbDevice.toMap().forEach(info::setExtraData);
                UsbDevice aospUsbDevice = getUsbDeviceById(info.getId());
                handleUsbAttach(info.getId(), aospUsbDevice, () -> usbDevice);
            }
        }
    }

    private void clearAllPortInformationForUnconnectedDevices(List<InternalUsbDevice> usbDevices) {
        IDeviceInfoManager devInfoManager = mContext.getLocalService(IDeviceInfoManager.class);

        List<Integer> connectedDevices = new ArrayList<>();
        for (InternalUsbDevice device : usbDevices) {
            DeviceInformation connectedDevice =
                    UsbUtils.findDeviceByUsbDevice(devInfoManager.getDevices(), device);

            if (connectedDevice != null) {
                connectedDevices.add(connectedDevice.getId());
            }
        }

        for (DeviceInformation info : devInfoManager.getDevices()) {
            if (!connectedDevices.contains(info.getId())) {
                devInfoManager.setExtraData(info.getId(), USB_HUBPORTNUM, null);
                devInfoManager.setExtraData(info.getId(), USB_BUSNUM, null);
                devInfoManager.setExtraData(info.getId(), USB_PORTNUM, null);
            }
        }
    }

    @Override
    public void setMediaHubGroupMode(int group, int groupMode) {
        mLog.m(SET_MEDIA_HUB_GROUP_MODE, group, groupMode);
        List<InternalMHDescriptor> list =
                getMediaHubInternalDescriptors().stream()
                        .filter(
                                desc ->
                                        Integer.parseInt(desc.getDescriptor().getUsb().getGroup())
                                                == group)
                        .collect(Collectors.toList());
        for (InternalMHDescriptor desc : list) {
            desc.getDescriptor().setGroupMode(groupMode);
        }

        @SuppressWarnings("ConstantConditions")
        List<DeviceInformation> cmsDevices =
                mContext.getLocalService(IDeviceInfoManager.class).getDevices().stream()
                        .filter(
                                devInfo ->
                                        devInfo.getExtraData(USB_ID) != null
                                                && devInfo.getExtraData(USB_GROUP) != null
                                                && Integer.parseInt(devInfo.getExtraData(USB_GROUP))
                                                        == group)
                        .collect(Collectors.toList());

        for (DeviceInformation dev : cmsDevices) {
            dev.setExtraData(
                    USB_GROUP_MODE,
                    String.valueOf(MediaHubDescriptor.GroupMode.valueOf(groupMode)));
        }
    }

    @Override
    public int getMediaHubGroupMode(int group) {
        mLog.m(GET_MEDIA_HUB_GROUP_MODE, group);
        int groupMode = MediaHubDescriptor.GroupMode.UNKNOWN.getGroupMode();
        InternalMHDescriptor mHDesc =
                getMediaHubInternalDescriptors().stream()
                        .filter(
                                desc ->
                                        Integer.parseInt(desc.getDescriptor().getUsb().getGroup())
                                                == group)
                        .findFirst()
                        .orElse(null);
        if (mHDesc != null) {
            groupMode = mHDesc.getDescriptor().getGroupMode();
        }
        return groupMode;
    }

    @Override
    @NonNull
    public MediaHubInfoResult getMediaHubInformation() {
        if (!mMHDescriptorProvider.isMediaHubDetected()) {
            updateMediaHubs(mSysfsAdapter.getUsbConnectedDevicesLinux());
        }
        return mMHInfoProvider.getMediaHubInformation();
    }

    @Override
    @NonNull
    public String getNcmInterface() {
        String result = mNcmObserver.getNcmInterface();
        mLog.i(GET_NCM_INTERFACE, result);
        return result;
    }

    @Nullable
    private InternalUsbDevice getInternalUsbDevice(
            @NonNull List<InternalUsbDevice> internalUsbDevices, @NonNull UsbDevice usbDevice) {
        return internalUsbDevices.stream()
                .filter(dev -> TextUtils.equals(dev.getSerialNumber(), getSerialNumber(usbDevice)))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void resetUsbGroup(int deviceId) {
        mLog.m(RESET_USB_GROUP, "deviceId: " + deviceId);
        mUsbGroupResetHandler.resetUsbGroup(deviceId);
    }

    @Override
    public boolean checkSuspendConnection() {
        return mSuspendRetriever.performCheck();
    }

    @Override
    public boolean startDisconnectPolling() {
        boolean result = false;
        if (!MICRON.equals(mMHDescriptorProvider.getMediaHubType())) {
            result = mSuspendRetriever.startPolling(300);
        }
        return result;
    }

    @Override
    public boolean stopDisconnectPolling() {
        return mSuspendRetriever.stopPolling();
    }

    private static class InternalUsbDeviceComparator implements Comparator<InternalUsbDevice> {

        @Override
        public int compare(@NonNull InternalUsbDevice d1, @NonNull InternalUsbDevice d2) {
            int result;
            if (d1.getDevClass() == UsbUtils.MEDIAHUB_DEVICE_CLASS) {
                if (d2.getDevClass() == UsbUtils.MEDIAHUB_DEVICE_CLASS) {
                    result = 0;
                } else {
                    result = 1;
                }
            } else if (d2.getDevClass() == UsbUtils.MEDIAHUB_DEVICE_CLASS) {
                result = -1;
            } else {
                result = d1.getDevClass() - d2.getDevClass();
            }
            return result;
        }
    }

    @Override
    public void requestUsbMode(
            @NonNull UsbModeRequest request, @Nullable IUsbModeCallback callback) {
        mLog.m(REQUEST_USB_MODE2, request, CmsUtils.toHashStr(callback));
        Objects.requireNonNull(request);

        ICallbackListenerProvider callbackListenerProvider = new CallbackListenerProvider();
        UsbSwitchQueuePerformer switchPerformer =
                new UsbSwitchQueuePerformer(
                        request,
                        callback,
                        mContext,
                        mMHDescriptorProvider,
                        callbackListenerProvider);
        mUsbSwitcherQueue.add(switchPerformer);
        mUsbSwitcherQueue.processRequestIfNotBusy();
    }

    @Override
    public boolean startListeningDevUsb491x() {
        String devUsbPath =
                mContext.getSharedPreferences()
                        .getString(DEV_NCM_DEVICE_PATH_KEY, DEV_NCM_DEVICE_PATH);
        String devFsPath = mContext.getSharedPreferences().getString(DEV_FS_PATH_KEY, DEV_FS_PATH);
        SimpleFileObserver observer =
                new SimpleFileObserver(
                        new File(devFsPath), new File(devUsbPath), FileObserver.CREATE);
        mFilesystemObserver.setFileObservers(Collections.singletonList(observer));

        return mFsFsmManager.start();
    }

    @Override
    public int updateUsbPortUsageStatus(int portId) {
        return mUsbPortController.updateUsbPortUsageStatus(portId);
    }

    @Override
    public float updateUsbPortPowerLoadStatus(int portId) {
        return mUsbPortController.updateUsbPortPowerLoadStatus(portId);
    }

    @Override
    public boolean stopListeningDevUsb491x() {
        return mFsFsmManager.stop();
    }

    @Override
    @Nullable
    public UsbDevice getCachedUsbDeviceById(int deviceId) {
        UsbDevice result;
        synchronized (mUsbDescriptors) {
            result =
                    mUsbDescriptors.stream()
                            .filter(it -> it.getDeviceId() == deviceId)
                            .findFirst()
                            .map(UsbDescriptor::getUsbDevice)
                            .orElse(null);
        }
        return result;
    }

    @Override
    public Map<String, Integer> getUSBPortUsage() {
        return mUsbPortController.getUsbPortUsages();
    }

    @Override
    public Map<String, Float> getUsbPowerLoadStatus() {
        return mUsbPortController.getUsbPowerLoadStatus();
    }
}
