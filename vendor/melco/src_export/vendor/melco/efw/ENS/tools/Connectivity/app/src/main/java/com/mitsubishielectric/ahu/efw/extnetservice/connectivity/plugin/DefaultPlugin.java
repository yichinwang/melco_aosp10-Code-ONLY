package com.mitsubishielectric.ahu.efw.extnetservice.connectivity.plugin;

import static com.mitsubishielectric.ahu.efw.extnetservice.connectivity.Utils.CONDVAR_WAIT_TIME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_TYPE;

import android.os.ConditionVariable;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import java.util.concurrent.atomic.AtomicBoolean;

public class DefaultPlugin extends IExtNetworkPlugin.Stub {

    private static final String TAG = Utils.getTag(DefaultPlugin.class.getSimpleName());
    private static final int CONDVAR_WAIT_TIME = 10000;
    private static final int TEST_PPP_ID = 404;
    private static final int TEST_VLAN_ID = 123;
    private ExtNetworkControllerManager mControllerManager;
    private final Logger mLog = new Logger(TAG);
    private DefaultController mController;

    @Override
    public void onRegister(IExtNetworkControllerBinder iExtNetworkControllerBinder) {
        mLog.d("onRegister(" + Utils.isNull(iExtNetworkControllerBinder) + ")");
        if (iExtNetworkControllerBinder != null) {
            ExtNetworkControllerManager.setBinder(iExtNetworkControllerBinder.asBinder());
            mControllerManager = ExtNetworkControllerManager.getInstance();
            mController = new DefaultController(mControllerManager);
        }
    }

    public ExtNetworkControllerManager getController() {
        return mControllerManager;
    }

    public void setAvailableWithRequest(Entity link, boolean status) {

        ConditionVariable condVar = new ConditionVariable();

        if (link != null) {
            mControllerManager.setAvailable(
                    link.getId(),
                    status,
                    new IResultCallback.Stub() {
                        @Override
                        public void onFinish(int i, String s) {
                            mLog.d(
                                    "setAvailable("
                                            + link.getName()
                                            + ", "
                                            + status
                                            + ")"
                                            + " result: "
                                            + ResultCode.getStringRepresentationFor(i));
                            condVar.open();
                        }
                    });
            if (!condVar.block(CONDVAR_WAIT_TIME)) {
                mLog.d("setAvailableWithRequest setAvailable timeout");
            }
        }
    }

    public int setAvailableWithoutRequest(@NonNull Entity link, boolean status) {
        int result = mControllerManager.setAvailableWithoutRequest(link.getId(), status);
        mLog.d(
                "setAvailableWithoutRequest("
                        + link.getName()
                        + ", "
                        + status
                        + ")"
                        + " result: "
                        + ResultCode.getStringRepresentationFor(result));

        return result;
    }

    public boolean setFlagWithRequest(@NonNull Entity link, String name, boolean add) {
        final AtomicBoolean result = new AtomicBoolean(false);
        ConditionVariable condVar = new ConditionVariable();

        mControllerManager.setFlag(
                link.getId(),
                name,
                add,
                new IResultCallback.Stub() {
                    @Override
                    public void onFinish(int i, String s) {
                        mLog.d(
                                "setFlagWithRequest("
                                        + link.getName()
                                        + ", "
                                        + name
                                        + ")"
                                        + " result: "
                                        + ResultCode.getStringRepresentationFor(i));
                        result.set(i == ResultCode.RC_OK.getCode());
                        condVar.open();
                    }
                });

        if (!condVar.block(CONDVAR_WAIT_TIME)) {
            mLog.d("setFlagWithRequest timeout");
            result.set(false);
        }
        return result.get();
    }

    public int setFlagWithoutRequest(@NonNull Entity link, String name, boolean add) {
        int result = mControllerManager.setFlagWithoutRequest(link.getId(), name, add);
        mLog.d(
                "setFlagWithoutRequest("
                        + link.getName()
                        + ", "
                        + name
                        + ", "
                        + add
                        + ")"
                        + " result: "
                        + ResultCode.getStringRepresentationFor(result));

        return result;
    }

    public boolean setExtraDataWithRequest(@NonNull Entity link, String key, String value) {
        final AtomicBoolean result = new AtomicBoolean(false);
        ConditionVariable condVar = new ConditionVariable();

        mControllerManager.setExtraData(
                link.getId(),
                key,
                value,
                new IResultCallback.Stub() {
                    @Override
                    public void onFinish(int i, String s) {
                        mLog.d(
                                "setExtraDataWithRequest("
                                        + link.getName()
                                        + ", "
                                        + key
                                        + ", "
                                        + value
                                        + ")"
                                        + " result: "
                                        + ResultCode.getStringRepresentationFor(i));
                        result.set(i == ResultCode.RC_OK.getCode());
                        condVar.open();
                    }
                });

        if (!condVar.block(CONDVAR_WAIT_TIME)) {
            mLog.d("setExtraDataWithRequest timeout");
            result.set(false);
        }
        return result.get();
    }

    public int setExtraDataWithoutRequest(@NonNull Entity link, String key, String value) {
        int result = mControllerManager.setExtraDataWithoutRequest(link.getId(), key, value);
        mLog.d(
                "setAvailableWithoutRequest("
                        + link.getName()
                        + ", "
                        + key
                        + ", "
                        + value
                        + ")"
                        + " result: "
                        + ResultCode.getStringRepresentationFor(result));

        return result;
    }

    public void performIpRuleCmd(
            @Nullable LinuxIpRule ipRule, @NonNull IResultCallback cb, boolean status) {
        if (mControllerManager != null) {
            if (ipRule != null) {
                if (status) {
                    mControllerManager.addIpRule(ipRule, cb);
                } else {
                    mControllerManager.removeIpRule(ipRule, cb);
                }
            } else {
                String errorMessage =
                        "IP Rule is NULL. Ignore its " + (status ? "adding" : "removing");
                mLog.e(errorMessage);
                try {
                    cb.onFinish(ResultCode.RC_ERROR.getCode(), errorMessage);
                } catch (RemoteException ex) {
                    ex.printStackTrace();
                }
            }
        } else {
            mLog.e(
                    "Failed to call "
                            + (status ? "addIpRule():" : "removeIpRule():")
                            + " ExtNetworkControllerManager is NULL");
        }
    }

    public void prepareTestConfig() {

        Entity entity = new Entity(Entity.EntityType.LINK);
        ConditionVariable condVar = new ConditionVariable();
        entity.setName("VLAN1_TEST_APP");
        entity.setExtraData(IFNAME, "eth0");
        entity.setExtraData(NETWORK_TYPE, "1");
        mLog.d("entity link = " + entity.toString());
        mControllerManager.addEntity(
                entity,
                mController,
                new IResultCallback.Stub() {
                    @Override
                    public void onFinish(int i, String s) {
                        mLog.d(
                                "prepareTestConfig.addEntity"
                                        + " result: "
                                        + ResultCode.getStringRepresentationFor(i));
                        condVar.open();
                    }
                });

        if (!condVar.block(CONDVAR_WAIT_TIME)) {
            mLog.d("prepareTestConfig addEntity timeout");
        }
    }

    public int testAddPpp() {
        ConditionVariable condVar = new ConditionVariable();
        DefaultPluginResultCallback callback =
                new DefaultPluginResultCallback() {
                    @Override
                    public void onFinish(int i, String s) {
                        mLog.d(
                                "testAddPpp onFinish"
                                        + " result: "
                                        + ResultCode.getStringRepresentationFor(i));
                        if (s != null && !"Permission denied".equals(s)) {
                            try {
                                mPppId = Integer.parseInt(s);
                            } catch (IllegalArgumentException e) {
                                mLog.d(
                                        "testAddPpp IAException: "
                                                + e.getMessage()
                                                + "\n"
                                                + e.getCause());
                            }
                            mResultCode = i;
                        }
                        condVar.open();
                    }
                };
        PppConnectionCommand connectionCommand =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        null,
                        null,
                        null,
                        "noauth debug nodetach",
                        "ABORT 'BUSY' ABORT 'NO CARRIER' ABORT 'NO DIALTONE' ABORT 'ERROR' '' "
                                + "'AT+CGDCONT=1,\"IP\"' 'OK' 'ATD*99***1#' 'CONNECT' ''",
                        null);
        connectionCommand.setChapUsername("testname");
        connectionCommand.setChapPassword("testpass");

        mControllerManager.addPpp(connectionCommand, callback);

        if (!condVar.block(CONDVAR_WAIT_TIME)) {
            mLog.d("testAddPpp addEntity timeout");
        }

        mLog.d("testAddPpp PPP PID = " + callback.getPppId());

        return callback.getPppId();
    }

    public boolean testRemovePpp(int pppId) {
        ConditionVariable condVar = new ConditionVariable();
        DefaultPluginResultCallback callback =
                new DefaultPluginResultCallback() {
                    @Override
                    public void onFinish(int i, String s) {
                        mLog.d(
                                "testRemovePpp"
                                        + " result: "
                                        + ResultCode.getStringRepresentationFor(i));
                        mResultCode = i;
                        condVar.open();
                    }
                };

        mControllerManager.removePpp(pppId, callback);

        if (!condVar.block(CONDVAR_WAIT_TIME)) {
            mLog.d("testRemovePpp addEntity timeout");
        }

        return callback.getResultCode() == ResultCode.RC_OK.getCode();
    }

    public boolean testAddVlan() {
        ConditionVariable condVar = new ConditionVariable();

        DefaultPluginResultCallback callback =
                new DefaultPluginResultCallback() {
                    @Override
                    public void onFinish(int i, String s) {
                        mLog.d(
                                "testAddVlan onFinish"
                                        + " result: "
                                        + ResultCode.getStringRepresentationFor(i));
                        condVar.open();
                    }
                };

        mControllerManager.addVlan("eth0", TEST_VLAN_ID, callback);

        if (!condVar.block(CONDVAR_WAIT_TIME)) {
            mLog.d("testAddVlan addEntity timeout");
        }

        return callback.getResultCode() == ResultCode.RC_OK.getCode();
    }

    public boolean testRemoveVlan() {

        ConditionVariable condVar = new ConditionVariable();

        DefaultPluginResultCallback callback =
                new DefaultPluginResultCallback() {
                    @Override
                    public void onFinish(int i, String s) {
                        mLog.d(
                                "testRemoveVlan onFinish"
                                        + " result: "
                                        + ResultCode.getStringRepresentationFor(i));
                        condVar.open();
                    }
                };

        mControllerManager.removeVlan("eth0", callback);

        if (!condVar.block(CONDVAR_WAIT_TIME)) {
            mLog.d("testAddVlan addEntity timeout");
        }

        return callback.getResultCode() == ResultCode.RC_OK.getCode();
    }

    public int getSetAvailableCounter() {
        return mController.getRequestSetAvailableCounter();
    }

    public int getSetFlagCounter() {
        return mController.getRequestSetFlagCounter();
    }

    public int getSetExtraDataCounter() {
        return mController.getRequestSetExtraDataCounter();
    }

    private static class DefaultPluginResultCallback extends IResultCallback.Stub {
        int mPppId = 0;
        int mResultCode = ResultCode.RC_ERROR.getCode();

        @Override
        public void onFinish(int i, String s) {}

        public int getPppId() {
            return mPppId;
        }

        public int getResultCode() {
            return mResultCode;
        }
    }
}
