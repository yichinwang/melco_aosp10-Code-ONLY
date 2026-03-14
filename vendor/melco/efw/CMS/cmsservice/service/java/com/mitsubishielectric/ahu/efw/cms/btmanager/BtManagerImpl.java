/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue.SWITCH_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue.SWITCH_STATE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue.SWITCH_STATE_SKIPPED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtManagerImplEnum.GET_BT_STATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtManagerImplEnum.ON_APP_RESTART;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtManagerImplEnum.ON_APP_RESUME;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtManagerImplEnum.ON_APP_START;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtManagerImplEnum.ON_APP_STOP;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtManagerImplEnum.ON_REGISTER_EVENT_LISTENER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtManagerImplEnum.REMOVE_BOND;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtManagerImplEnum.RESTORE_WIRELESS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtManagerImplEnum.SAVE_BT_STATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtManagerImplEnum.SWITCH_BT_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtManagerImplEnum.TURN_OFF_WIRELESS1;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtManagerImplEnum.TURN_ON_WIRELESS1;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtManagerImplEnum.UPDATE_BT_STATE2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtManagerImplEnum.WAIT_SWITCH_BT_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.BT_MANAGER_IMPL;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiManagerImplEnum.SUSPEND_WIRELESS2;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.BT_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ACTION_SKIPPED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_BT_ALL;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_NONE;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.LocalCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.ISwitchCallback;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfigBuilder;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Class used as wrapper around {@link BluetoothAdapter} to handle case when adapter is null and
 * invocation of any method leads to NPE.
 *
 * <p>See CACDF-17474, MRL-8062
 */
public class BtManagerImpl implements IBtManager {
    public static final String CMS_WIRELESS_TURN_ON_MODE_BT_KEY = "cms.wireless.turnon_mode.bt";
    public static final String CMS_WIRELESS_TURN_OFF_MODE_BT_KEY = "cms.wireless.turnoff_mode.bt";
    public static final String CMS_WIRELESS_START_MODE_BT_KEY = "cms.wireless.start_mode.bt";
    public static final String CMS_WIRELESS_STOP_MODE_BT_KEY = "cms.wireless.stop_mode.bt";
    public static final String PERSIST_VENDOR_BT_ALLOWED = "persist.vendor.bt_allowed";
    public static final String SUSPEND_BT_KEY = "suspend.bt.state.";

    private static final int WAIT_ENABLING_ADAPTER_IN_MS = 3000;
    private static final String BT_SWITCH_TIMEOUT = "bt_switch_timeout";
    private final LogdogCMS mLogdog = new LogdogCMSImpl(BT_MANAGER_IMPL.ordinal());
    private final ICmsContext mContext;
    private final BtAdapterWrapper mBtAdapterWrapper;
    private final BtStateSwitcher mBtStateSwitcher;
    private final BluetoothProfileListenerAdapter mBtProfileAdapter =
            new BluetoothProfileListenerAdapter();
    private final SwitcherQueue mBtSwitcherQueue;

    public BtManagerImpl(@NonNull ICmsContext context, @NonNull BtAdapterWrapper btAdapterWrapper) {
        mContext = context;
        mBtAdapterWrapper = btAdapterWrapper;

        SwitchBtAdapterPerformer btAdapterPerformer =
                new SwitchBtAdapterPerformer(mBtAdapterWrapper);
        Handler handler = new Handler();
        mBtSwitcherQueue = new SwitcherQueue(btAdapterPerformer, handler);
        mBtStateSwitcher = new BtStateSwitcher(mBtAdapterWrapper, mBtSwitcherQueue);
    }

    @Override
    public void onAppStart() {
        mLogdog.m(ON_APP_START);
        mBtStateSwitcher.onAppStart();
        startBluetooth(ON_APP_START);
    }

    @Override
    public void onAppResume() {
        mLogdog.m(ON_APP_RESUME);
        startBluetooth(ON_APP_RESUME);
    }

    @Override
    public void onAppRestart() {
        mLogdog.m(ON_APP_RESTART);
        startBluetooth(ON_APP_RESTART);
    }

    @Override
    public void updateBtState(
            @NonNull List<String> btPropList, @Nullable IConnectionManagementServiceCallback cb) {
        mLogdog.m(UPDATE_BT_STATE2, btPropList, cb);
        WirelessModeConfig btConfig = WirelessModeConfigBuilder.getWirelessModeConfig(btPropList);

        String propState = btConfig.getPropState();
        String adapterState = btConfig.getAdapterState();

        CmsUtils.updateSystemProperty(mContext, PERSIST_VENDOR_BT_ALLOWED, propState);

        if (WirelessModeConfig.ENABLED_VALUE.equals(adapterState)) {
            switchWireless(true, cb);
        } else if (WirelessModeConfig.DISABLED_VALUE.equals(adapterState)) {
            switchWireless(false, cb);
        } else if (WirelessModeConfig.IGNORE_VALUE.equals(adapterState)) {
            boolean enabled = getState() == BluetoothState.ENABLED;
            CmsUtils.safeOnFinish(cb, enabled ? BT_ADAPTER_ENABLED : BT_ADAPTER_DISABLED);
            mLogdog.i(UPDATE_BT_STATE2, "no BT adapter state update required");
        } else {
            CmsUtils.safeOnFinish(cb, BT_ACTION_ERROR);
            mLogdog.e(UPDATE_BT_STATE2, "BT config is invalid: " + btConfig);
        }
    }

    private void startBluetooth(@NonNull LogDogEnums.BtManagerImplEnum method) {
        List<String> btConfig = mContext.getWirelessConfig(CMS_WIRELESS_START_MODE_BT_KEY);
        mLogdog.i(method, CMS_WIRELESS_START_MODE_BT_KEY + " property is " + btConfig);
        updateBtState(btConfig, null);
    }

    @Override
    public void onAppStop() {
        mLogdog.m(ON_APP_STOP);
        mBtSwitcherQueue.clearRequestsQueue();

        List<String> btConfig = mContext.getWirelessConfig(CMS_WIRELESS_STOP_MODE_BT_KEY);
        updateBtState(btConfig, null);
    }

    @Nullable
    @Override
    public String getAddress() {
        return mBtAdapterWrapper.getAddress();
    }

    @Nullable
    @Override
    public String getName() {
        return mBtAdapterWrapper.getName();
    }

    @Override
    public boolean switchBtMode(@NonNull WirelessModeInfo info) {
        boolean result = false;

        mLogdog.m(SWITCH_BT_MODE, info);
        try {
            result = waitSwitchBtMode(info);
        } catch (InterruptedException e) {
            mLogdog.w(SWITCH_BT_MODE, "Lock acquire error " + e.getMessage());
            Thread.currentThread().interrupt();
        }
        mLogdog.i(SWITCH_BT_MODE, "result: " + result);

        return result;
    }

    private boolean waitSwitchBtMode(@NonNull WirelessModeInfo info) throws InterruptedException {
        final AtomicBoolean result = new AtomicBoolean();
        final int waitPermit = 1;
        final Semaphore lock = new Semaphore(waitPermit);

        lock.acquire();
        LocalCmsCallback cb =
                status -> {
                    if (status != BT_ACTION_ERROR) {
                        result.set(true);
                    }
                    lock.release();
                };

        asyncSwitchBtMode(info, cb);

        int waitTimeout =
                mContext.getSharedPreferences()
                        .getInt(BT_SWITCH_TIMEOUT, WAIT_ENABLING_ADAPTER_IN_MS);
        if (!lock.tryAcquire(waitTimeout, TimeUnit.MILLISECONDS)) {
            mLogdog.w(WAIT_SWITCH_BT_MODE, "timeout");
        }

        return result.get();
    }

    @Override
    @NonNull
    public WirelessModeInfo getWirelessMode() {
        WirelessModeInfo result = new WirelessModeInfo();
        int enabled = MODE_NONE.getMask();
        int persist = MODE_NONE.getMask();

        if (getState() == BluetoothState.ENABLED) {
            enabled |= WirelessModeInfo.WirelessMode.MODE_BT_ALL.getMask();
        }
        if (Boolean.parseBoolean(mContext.getSystemProperty(PERSIST_VENDOR_BT_ALLOWED))) {
            persist |= WirelessModeInfo.WirelessMode.MODE_BT_ALL.getMask();
        }

        result.setEnabled(enabled);
        result.setPermissions(persist);
        return result;
    }

    @Nullable
    public Set<BluetoothDevice> getBondedDevices() {
        return mBtAdapterWrapper.getBondedDevices();
    }

    @Nullable
    public BluetoothDevice getRemoteDevice(@NonNull String mac) {
        return mBtAdapterWrapper.getRemoteDevice(mac);
    }

    public boolean isEnabled() {
        return mBtAdapterWrapper.isEnabled();
    }

    public boolean isDiscovering() {
        return mBtAdapterWrapper.isDiscovering();
    }

    public boolean enable() {
        return mBtAdapterWrapper.enable();
    }

    public boolean setScanMode(int scanMode) {
        return mBtAdapterWrapper.setScanMode(scanMode);
    }

    public boolean startDiscovery() {
        return mBtAdapterWrapper.startDiscovery();
    }

    public <T extends BluetoothProfile> boolean closeProfileProxy(int type, @Nullable T profile) {
        return mBtAdapterWrapper.closeProfileProxy(type, profile);
    }

    public boolean getProfileProxy(
            @NonNull Context context,
            @Nullable BluetoothProfile.ServiceListener listener,
            int type) {
        return mBtAdapterWrapper.getProfileProxy(context, listener, type);
    }

    @NonNull
    public BluetoothState getState() {
        return mBtAdapterWrapper.getState();
    }

    public boolean disable() {
        return mBtAdapterWrapper.disable();
    }

    @Override
    public void turnOffWireless(@Nullable IConnectionManagementServiceCallback cb) {
        mLogdog.m(TURN_OFF_WIRELESS1, cb);
        List<String> btConfig = mContext.getWirelessConfig(CMS_WIRELESS_TURN_OFF_MODE_BT_KEY);
        updateBtState(btConfig, cb);
    }

    @Override
    public void turnOnWireless(@Nullable IConnectionManagementServiceCallback cb) {
        mLogdog.m(TURN_ON_WIRELESS1, cb);
        List<String> btConfig = mContext.getWirelessConfig(CMS_WIRELESS_TURN_ON_MODE_BT_KEY);
        updateBtState(btConfig, cb);
    }

    private void switchWireless(
            boolean btEnabled, @Nullable IConnectionManagementServiceCallback cb) {
        ISwitchCallback switchCallback =
                status -> {
                    switch (status) {
                        case SWITCH_STATE_ENABLED:
                            CmsUtils.safeOnFinish(cb, BT_ADAPTER_ENABLED);
                            break;
                        case SWITCH_STATE_DISABLED:
                            CmsUtils.safeOnFinish(cb, BT_ADAPTER_DISABLED);
                            break;
                        case SWITCH_STATE_SKIPPED:
                            CmsUtils.safeOnFinish(cb, BT_ACTION_SKIPPED);
                            break;
                        default:
                            CmsUtils.safeOnFinish(cb, BT_ACTION_ERROR);
                    }
                };
        mBtSwitcherQueue.switchAdapter(switchCallback, btEnabled);
    }

    private void asyncSwitchBtMode(
            @NonNull WirelessModeInfo info, @Nullable IConnectionManagementServiceCallback cb) {
        boolean btAllowed = (info.getPermissions() & MODE_BT_ALL.getMask()) != 0;
        boolean btEnabled = (info.getEnabled() & MODE_BT_ALL.getMask()) != 0;

        mContext.setSystemProperty(PERSIST_VENDOR_BT_ALLOWED, Boolean.toString(btAllowed));

        ISwitchCallback switchCallback =
                status -> {
                    switch (status) {
                        case SWITCH_STATE_ENABLED:
                            CmsUtils.safeOnFinish(cb, BT_ADAPTER_ENABLED);
                            break;
                        case SWITCH_STATE_DISABLED:
                            CmsUtils.safeOnFinish(cb, BT_ADAPTER_DISABLED);
                            break;
                        case SWITCH_STATE_SKIPPED:
                            CmsUtils.safeOnFinish(cb, BT_ACTION_SKIPPED);
                            break;
                        default:
                            CmsUtils.safeOnFinish(cb, BT_ACTION_ERROR);
                    }
                };

        mBtSwitcherQueue.switchAdapter(switchCallback, btEnabled);
    }

    @Override
    public void onRegisterEventListener(@NonNull IEventReceiver r) {
        mLogdog.m(ON_REGISTER_EVENT_LISTENER);
        r.registerListener(mBtStateSwitcher);
    }

    private void saveBtState(int suspendNum) {
        mLogdog.m(SAVE_BT_STATE, suspendNum);
        boolean btStateOn = getState() == BluetoothState.ENABLED;
        SharedPreferences.Editor prefs = mContext.getSharedPreferences().edit();
        prefs.putBoolean(SUSPEND_BT_KEY + suspendNum, btStateOn).apply();
    }

    private boolean getBtState(int suspendNum) {
        mLogdog.m(GET_BT_STATE, suspendNum);
        SharedPreferences prefs = mContext.getSharedPreferences();
        boolean btState = prefs.getBoolean(SUSPEND_BT_KEY + suspendNum, false);
        prefs.edit().remove(SUSPEND_BT_KEY + suspendNum).apply();
        return btState;
    }

    @Override
    public void suspendWireless(
            int suspendNum, @Nullable IConnectionManagementServiceCallback callback) {
        mLogdog.m(SUSPEND_WIRELESS2, suspendNum, callback);
        saveBtState(suspendNum);
        turnOffWireless(callback);
    }

    @Override
    public void restoreWireless(
            int suspendNum, @Nullable IConnectionManagementServiceCallback callback) {
        mLogdog.m(RESTORE_WIRELESS, suspendNum, callback);
        if (getBtState(suspendNum) && (getState() == BluetoothState.DISABLED)) {
            WirelessModeInfo info = new WirelessModeInfo();
            info.setEnabled(MODE_BT_ALL.getMask());
            info.setPermissions(MODE_BT_ALL.getMask());

            asyncSwitchBtMode(info, callback);
        }
    }

    @Override
    @NonNull
    public BluetoothProfileListenerAdapter getBtProfileAdapter() {
        return mBtProfileAdapter;
    }

    @Override
    public boolean removeBond(int deviceId) {
        mLogdog.m(REMOVE_BOND, deviceId);
        boolean result = false;
        IDeviceInfoManager mgr = mContext.getLocalService(IDeviceInfoManager.class);
        DeviceInformation devInfo = mgr.getDeviceInformation(deviceId);
        String address = null;
        if (devInfo != null) {
            address = devInfo.getExtraData(BT_ADDRESS);
        }

        BluetoothDevice device = null;
        if (address != null && mBtAdapterWrapper.checkBluetoothAddress(address)) {
            //noinspection ConstantConditions
            device = mBtAdapterWrapper.getRemoteDevice(address);
        }

        if (device != null) {
            result = device.removeBond();
        }
        mLogdog.i(REMOVE_BOND, "returned " + result);
        return result;
    }
}
