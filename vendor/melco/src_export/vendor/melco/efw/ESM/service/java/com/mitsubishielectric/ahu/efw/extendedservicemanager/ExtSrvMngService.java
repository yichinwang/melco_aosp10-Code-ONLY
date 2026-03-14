/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extendedservicemanager;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE;

import android.app.Service;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Process;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.IExtSrvMngService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * ExtSrvMngService is a android.app.Service which provides storage of the IBinder instances for
 * Melco apps and services to avoid asynchronous binding operation between them. Access to the
 * service must be restricted with "signature" permission. All applications must use {@link
 * com.mitsubishielectric.ahu.efw.ACCESS_MELCO_SERVICES} permission to access to this service.
 */
public final class ExtSrvMngService extends Service {

    private static final String RECEIVER_PERMISSION = Const.ACCESS_MELCO_SERVICES;
    private static final String REBOOT_INTENT_ACTION = Const.ESM_REBOOT_ACTION_INTENT;
    private static final String SERVICE_REBOOT_ACTION = Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT;
    private final Map<String, IBinder> mCache =
            Collections.synchronizedMap(new HashMap<String, IBinder>());

    static {
        System.loadLibrary("cpucomclient_jni");
    }

    private native void notifyVcpuAboutReRegisterService();

    private final IExtSrvMngService.Stub mBinder =
            new IExtSrvMngService.Stub() {

                /**
                 * Add a new element to storage of the Melco Services.
                 *
                 * @param name name of the service to register
                 * @param iBinder IBinder instance to register
                 */
                @Override
                public void addService(String name, IBinder iBinder) {
                    if (name == null) {
                        MLog.e(
                                ExtSrvMngServiceLog.FUNC_ID,
                                ExtSrvMngServiceLog.LOG_ID_ADD_SERVICE_NULL_NAME);
                    } else if (!name.startsWith(Const.FW_SERVICE_PREFIX)) {
                        MLog.e(
                                ExtSrvMngServiceLog.FUNC_ID,
                                ExtSrvMngServiceLog.LOG_ID_ADD_SERVICE_REJECTED,
                                name);
                    } else {
                        if (mCache.containsKey(name)) {
                            MLog.e(
                                    ExtSrvMngServiceLog.FUNC_ID,
                                    ExtSrvMngServiceLog.LOG_ID_RE_REGISTER,
                                    name);
                            notifyVcpuAboutReRegisterService();
                            if (!name.equals(VEHICLE_POWER_SERVICE)) {
                                sendBroadcastAboutReRegisterService(name, iBinder);
                            }
                        } else {
                            MLog.i(
                                    ExtSrvMngServiceLog.FUNC_ID,
                                    ExtSrvMngServiceLog.LOG_ID_ADD_SERVICE,
                                    name);
                        }
                        mCache.put(name, iBinder);
                    }
                }

                /**
                 * Return IBinder of the specified Melco service. Will return null if the service is
                 * not registered using addService().
                 *
                 * @param name service name to find
                 * @return IBinder instance of already registered service or null if the specified
                 *     name is not found
                 */
                @Override
                public IBinder getService(String name) {
                    if (name == null) {
                        MLog.e(
                                ExtSrvMngServiceLog.FUNC_ID,
                                ExtSrvMngServiceLog.LOG_ID_GET_SERVICE_NULL_NAME);
                        return null;
                    } else if (!mCache.containsKey(name)) {
                        MLog.w(
                                ExtSrvMngServiceLog.FUNC_ID,
                                ExtSrvMngServiceLog.LOG_ID_GET_SERVICE_NOT_REGISTERED,
                                name);
                        return null;
                    } else {
                        MLog.i(
                                ExtSrvMngServiceLog.FUNC_ID,
                                ExtSrvMngServiceLog.LOG_ID_GET_SERVICE,
                                name);
                        return mCache.get(name);
                    }
                }
            };

    /**
     * onBind request handler.
     *
     * @param intent intent that was used to bind to this service, as given to bindService()
     * @return IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(ExtSrvMngServiceLog.FUNC_ID, ExtSrvMngServiceLog.LOG_ID_ON_BIND);
        return mBinder;
    }

    /**
     * When ExtSrvMngService receives request to register a IBinder from same F/W Service twice or
     * more, ExtSrvMngService MUST broadcast "restart" information to other Services by using common
     * Broadcast Intent
     *
     * <p>Broadcast Intent Action:
     * "com.mitsubishielectric.ahu.efw.extendedservicemanager.action.EFW_REBOOT" Bundle key: package
     * name (Ex. "com.mitsubishielectric.ahu.efw.popupservice") value: IBinder receiverPermission:
     * "com.mitsubishielectric.ahu.efw.ACCESS_MELCO_SERVICES"
     *
     * @param name name of the service to reregister
     * @param iBinder IBinder instance to reregister
     */
    private void sendBroadcastAboutReRegisterService(String name, IBinder iBinder) {
        Intent intent = new Intent();
        intent.setAction(SERVICE_REBOOT_ACTION);
        Bundle bundle = new Bundle();
        bundle.putBinder(name, iBinder);
        intent.putExtras(bundle);
        sendBroadcastAsUser(intent, Process.myUserHandle(), RECEIVER_PERMISSION);
    }

    /**
     * Start service handler.
     *
     * @param intent Intent supplied to Context.startService()
     * @param flags additional data about this start request
     * @param startId an unique integer representing this specific request to start
     * @return value indicates what semantics the system should use for the service's current
     *     started state. Always returns START_REDELIVER_INTENT
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(
                ExtSrvMngServiceLog.FUNC_ID,
                ExtSrvMngServiceLog.LOG_ID_ON_START_COMMAND,
                flags,
                intent == null ? 0 : 1);
        if (intent == null) {
            Bundle bundle = new Bundle();
            bundle.putBinder(Const.ESM_SERVICE, this.onBind(intent));
            Intent sendIntent = new Intent();
            sendIntent.putExtras(bundle);
            sendIntent.setAction(REBOOT_INTENT_ACTION);
            sendBroadcastAsUser(sendIntent, Process.myUserHandle(), RECEIVER_PERMISSION);
        }
        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    /** Service creation handler. */
    @Override
    public void onCreate() {
        ExtSrvMngServiceLog.initializeLogFormat();
        MLog.i(ExtSrvMngServiceLog.FUNC_ID, ExtSrvMngServiceLog.LOG_ID_ON_CREATE);
        super.onCreate();
    }

    /** Service destruction handler. */
    @Override
    public void onDestroy() {
        MLog.i(ExtSrvMngServiceLog.FUNC_ID, ExtSrvMngServiceLog.LOG_ID_ON_DESTROY);
        ExtSrvMngServiceLog.terminateLogFormat();
        super.onDestroy();
    }
}
