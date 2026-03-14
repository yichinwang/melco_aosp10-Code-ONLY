/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.plugins.nativeif;

import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFLinkListener.ON_REMOVE_LINK_MONITORING_TARGET;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFPlugin.CHAIN_POST_ACTIONS;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFPlugin.CHECK_CUSTOM_OPTIONS;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFPlugin.GET_PLUGIN_CONFIG;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFPlugin.REGISTER_LISTENERS;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFPlugin.REGISTER_POSTPONED_CHAINS;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFPlugin.REMOVE_ENTITY;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFPlugin.SET_USB_EXTRA_DATA;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NIFPLG_IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NIFPLG_MODALIAS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NIFPLG_USB_BUS_NUMBER;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NIFPLG_USB_PORT_NUMBER;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NIFPLG_USB_PRODUCT_ID;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NIFPLG_USB_SERIAL_NUMBER;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NIFPLG_USB_VENDOR_ID;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.WHEN_ADD;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.PROP_NATIVE_IF_CHAIN_LOCK_TIMEOUT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.PROP_NATIVE_IF_EXTRA_DATA_LOCK_TIMEOUT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenUuid;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.BUS_TYPE_USB;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.WHEN_ADD_DETECTED;

import android.annotation.NonNull;
import android.content.Context;
import android.os.ConditionVariable;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.extnetservice.Properties;
import com.mitsubishielectric.ahu.efw.extnetservice.R;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.PluginUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.BasePlugin;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.ChainHolder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.DeviceMatcher;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.PluginConfigProvider;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class NativeIFPlugin extends BasePlugin {

    private static final int EXTRA_DATA_LOCK_TIMEOUT_MS =
            Properties.getOrDefault(PROP_NATIVE_IF_EXTRA_DATA_LOCK_TIMEOUT, 500);
    private static final int CHAIN_LOCK_TIMEOUT_MS =
            Properties.getOrDefault(PROP_NATIVE_IF_CHAIN_LOCK_TIMEOUT, 1000);
    private static final int PERMITS = 1;
    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();
    private static final Logger mLogger =
            new Logger(NativeIFPlugin.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);
    private final Context mContext;
    private final ExtNetworkManager mExtNetManager = ExtNetworkManager.getInstance();
    private final ExtNetworkControllerManager mController =
            ExtNetworkControllerManager.getInstance();
    private final IEntityController mEntityController;
    private final Semaphore mChainSync = new Semaphore(PERMITS);
    private ChainHolder mChainHolder;

    public NativeIFPlugin(Context ctx) {
        super("NativeIfPlugin");
        mContext = ctx;
        mEntityController = new NativeIFController(this);

        mLogger.d("NativeIFPlugin()");
    }

    @Override
    public int registerListeners() {
        mLogger.d("-> registerListeners()");
        mLogWrapper.d(REGISTER_LISTENERS).write();
        NativeIFLinkListener listener = new NativeIFLinkListener(getChainHolder(), this);
        return ExtNetworkManager.getInstance().registerLinkEventListener(listener, null);
    }

    @Override
    public IReader getPluginConfig() {
        mLogger.d("getPluginConfig()");
        mLogWrapper.d(GET_PLUGIN_CONFIG).write();
        PluginConfigProvider configProvider = new PluginConfigProvider(mContext);
        int xmlResourceId = R.xml.nativeifconfig;
        String configPath = Properties.get(Constants.PROP_NATIVE_IF_PLUGIN_DEBUG_CONFIG_PATH);
        return configProvider.getPluginConfig(xmlResourceId, configPath);
    }

    @Override
    public IEntityController getEntityController() {
        mLogger.d("getEntityController()");
        return mEntityController;
    }

    @Override
    public boolean chainPostActions(@NonNull ChainHolder chainHolder) {
        mLogger.d("chainPostActions()");
        mLogWrapper.d(CHAIN_POST_ACTIONS).write();
        mChainHolder = chainHolder;
        return true;
    }

    public ChainHolder getChainHolder() {
        return mChainHolder;
    }

    public int setUsbExtraData(@NonNull ParcelUuid uuid, @NonNull NetworkDeviceInformation info) {
        mLogger.d("setUsbExtraData. uuid:" + shortenUuid(uuid) + ", netInfo: " + info);
        mLogWrapper.d(SET_USB_EXTRA_DATA).add(shortenUuid(uuid)).write();
        int result = ResultCode.RC_ERROR.getCode();
        Entity link = mExtNetManager.getEntity(uuid);

        if (link != null && BUS_TYPE_USB.equals(info.getBusType())) {
            setExtraData(uuid, NIFPLG_USB_BUS_NUMBER, Integer.toString(info.getBus()));
            setExtraData(uuid, NIFPLG_USB_PORT_NUMBER, Integer.toString(info.getPortNumber()));
            setExtraData(uuid, NIFPLG_USB_SERIAL_NUMBER, info.getSerialNumber());
            setExtraData(uuid, NIFPLG_USB_PRODUCT_ID, Integer.toString(info.getDeviceId()));
            setExtraData(uuid, NIFPLG_USB_VENDOR_ID, Integer.toString(info.getVendorId()));
            setExtraData(uuid, NIFPLG_MODALIAS, info.getModAlias());
            setExtraData(uuid, NIFPLG_IFNAME, info.getIfname());
            result = ResultCode.RC_OK.getCode();
        } else {
            mLogger.d("setUsbExtraData: Can't find entity with uuid: " + uuid);
        }

        return result;
    }

    @Override
    public int checkCustomOptions() {
        int result = ResultCode.RC_OK.getCode();
        mLogger.d("checkCustomOptions()");
        mLogWrapper.d(CHECK_CUSTOM_OPTIONS).write();

        mChainHolder.getStartupLinks().forEach(PluginUtils::configureLinkByEntity);
        registerPostponedChains();

        return result;
    }

    public void registerPostponedChains() {
        mLogger.d("registerPostponedChains");
        mLogWrapper.d(REGISTER_POSTPONED_CHAINS).write();
        if (tryLockChain()) {
            List<Entity> postponedLinks =
                    mChainHolder.getEntityList(
                            new EntityQuery().isLink().matchExtraData(WHEN_ADD, WHEN_ADD_DETECTED));
            for (Entity link : postponedLinks) {
                NetworkDeviceInformation info = DeviceMatcher.matchDevice(link);
                if (info != null && doesNetworkRequireRegistration(link.getId())) {
                    mChainHolder.registerPostponedChain(link.getName());
                    PluginUtils.configureLinkByEntity(link);
                    if (setUsbExtraData(link.getId(), info) != ResultCode.RC_OK.getCode()) {
                        mLogger.d("registerPostponedChains: setUsbExtraData failed");
                    } else {
                        mLogger.d("registerPostponedChains: setUsbExtraData succeeded");
                    }
                } else {
                    mLogger.d(
                            "registerPostponedChains: no match on startup with postponed network: "
                                    + link.getName());
                }
            }
            unlockChain();
        } else {
            mLogger.d("registerPostponedChains: chain lock timeout");
        }
    }

    public void removeEntity(ParcelUuid uuid) {
        mLogger.d("removeEntity.");
        mLogWrapper.d(REMOVE_ENTITY).write();
        if (tryLockChain()) {
            mController.removeEntity(
                    uuid,
                    new IResultCallback.Stub() {
                        @Override
                        public void onFinish(int result, String msg) {
                            mLogger.d(
                                    "removeEntity() is done with "
                                            + ResultCode.getStringRepresentationFor(result));
                            mLogWrapper
                                    .d(
                                            ON_REMOVE_LINK_MONITORING_TARGET,
                                            "result="
                                                    + ResultCode.getStringRepresentationFor(result))
                                    .write();
                        }
                    });
            unlockChain();
        } else {
            mLogger.d("removeEntity. chain lock timeout");
        }
    }

    public boolean tryLockChain() {
        boolean result = false;
        mLogger.d("tryLockChain");
        try {
            result = mChainSync.tryAcquire(CHAIN_LOCK_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            mLogger.d("tryLockChain: exception: " + e.getMessage());
            Thread.currentThread().interrupt();
        }

        mLogger.d("tryLockChain. result: " + result);

        return result;
    }

    public void unlockChain() {
        mLogger.d("unlockChain");
        mChainSync.release();
    }

    private void setExtraData(@NonNull ParcelUuid uuid, @NonNull String key, String value) {
        ConditionVariable condVar = new ConditionVariable();
        IResultCallback callback =
                new IResultCallback.Stub() {
                    @Override
                    public void onFinish(int i, String s) {
                        mLogger.d(
                                "-> setUsbExtraData. SetExtraData callback rc"
                                        + ResultCode.getStringRepresentationFor(i));
                        condVar.open();
                    }
                };

        mController.setExtraData(uuid, key, value, callback);
        if (!condVar.block(EXTRA_DATA_LOCK_TIMEOUT_MS)) {
            mLogger.d("setUsbExtraData: timeout");
        }
    }

    private boolean doesNetworkRequireRegistration(ParcelUuid uuid) {
        List<Entity> links =
                mExtNetManager.getEntitiesByQuery(new EntityQuery().isLink().eqId(uuid));

        return links.isEmpty();
    }
}
