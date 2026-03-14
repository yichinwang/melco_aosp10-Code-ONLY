/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.applicationmanager;

import android.annotation.NonNull;
import android.content.Context;

import com.fca.uconnectservice.connections.ism.InfortaimentStateManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.fca.uconnectservice.saver.InstallerSaver;
import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.RemoteCallbacks;
import com.fca.uconnectservice.SecondAppSts;
import com.fca.uconnectservice.AppManagerService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EWifiPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * ApplicationManager is a class which stores and manages instances of
 * Application class.
 * <p>
 *
 * @author Oleksandr Nikitin
 */
public final class ApplicationManager {

    private static class InstanceHolder {
        public static final ApplicationManager INSTANCE = new ApplicationManager();
    }

    private int mInitialStatus = AppManagerConstants.AVAILABLE;
    private List<String> mValetDependentApps = new ArrayList<>();
    private AtomicBoolean mIsValetModeOn = new AtomicBoolean(false);

    private Map<String, Application> mApp = new HashMap<String, Application>();

    private final CompletableResponse.IPostponedResult<EWifiPresence> mWifiPresencePostponedCb =
            new CompletableResponse.IPostponedResult<EWifiPresence>() {
        @Override
        public void receive(EWifiPresence value) {
            setWIFI_ERR(isStatusSet(AppManagerConstants.WIFI_ERR));
        }
    };

    private ApplicationManager() {
        mValetDependentApps.add(AppManagerConstants.IVA_APK);
    }

    public static ApplicationManager getInstance() {
        return InstanceHolder.INSTANCE;
    }

    public synchronized void init() {
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_INIT);
        if (mApp.size() == 0) {
            Context ctx = AppManagerService.getContext();
            Map<String, ?> appsList = new InstallerSaver(ctx).getAllInstalledAplication();
            for (Map.Entry<String, ?> entry : appsList.entrySet()) {
                addInitApplication(entry.getKey());
            }
        }
    }

    public synchronized void initEmptyList() {
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_INIT_EMPTY_LIST);
        RemoteCallbacks.getInstance().sendAppStatuses(new SecondAppSts[0]);
    }

    public synchronized void addInitApplication(@NonNull String name) {
        if (mValetDependentApps.contains(name) && mIsValetModeOn.get()) {
            return;
        }
        if (mApp.containsKey(name)) {
            removeApplication(name);
        }
        if (new PackageManagerApi().isPackageExist(name)) {
            MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_ADD_INIT_APP, name);
            Application app = new Application(name);
            mApp.put(name, app);
            setINITIALIZING(name, true);
            setInitialStatusToApps();
        }
    }

    public synchronized void addApplication(@NonNull String name) {
        if (mValetDependentApps.contains(name) && mIsValetModeOn.get()) {
            return;
        }
        if (mApp.containsKey(name)) {
            removeApplication(name);
        }
        if (new PackageManagerApi().isPackageExist(name)) {
            MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_ADD_APP, name);
            Application app = new Application(name);
            mApp.put(name, app);
            setInitialStatusToApps();
            sendToSubscribers();
        }
    }

    private void setCurrentStatus(int statusType, boolean status){
        if (status) {
            mInitialStatus |= statusType;
        } else {
            mInitialStatus &= ~statusType;
        }

    }

    public synchronized void removeApplication(@NonNull String name) {
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_REMOVE, name);
        mApp.remove(name);
        sendToSubscribers();
    }

    public synchronized void removeAllApplications() {
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_REMOVE_ALL);
        mApp.clear();
        sendToSubscribers();
    }

    public synchronized void setAOTA_UPDATE(@NonNull String name) {
        Application app = mApp.get(name);
        if (app != null) {
            MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_AOTA_UPDATE, name);
            setValue(app, AppManagerConstants.AOTA_UPDATE);
            sendToSubscribers();
        }
    }

    public synchronized void setTBMupdate(@NonNull Boolean status) {
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_TBM_UPDATE,
                Boolean.compare(status, false));
        setStatusUpdateWithTBM(AppManagerConstants.TBM_UPDATE, status);
        setCurrentStatus(AppManagerConstants.TBM_UPDATE, status);
    }

    public synchronized void setWIFI_ERR(@NonNull Boolean status) {
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_WIFI_ERR,
                Boolean.compare(status, false));
        Application app = mApp.get(AppManagerConstants.WIFIHOTSPOT_APK);
        if (app != null) {
            int currentStatus = app.getmErrorStatus();

            CompletableResponse<EWifiPresence> wifiPresenceRes =
                    VehicleConfigManagerAdapter.getInstance().getWifiPresence();

            // if data is not available (null is returned from getNow() call),
            // then it is considered as PRESENT
            final EWifiPresence wifiPresence = wifiPresenceRes.getNow();
            if (wifiPresence == EWifiPresence.NOT_PRESENT) {
                status = true;
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_AM_SET_WIFI_ERR_FORCED);
            }
            if (wifiPresence == null) {
                wifiPresenceRes.getPostponed(mWifiPresencePostponedCb);
            }

            if (isStatusChanged(currentStatus, AppManagerConstants.WIFI_ERR, status)) {
                if (status) {
                    setValue(app, AppManagerConstants.WIFI_ERR);
                } else {
                    resetValue(app, AppManagerConstants.WIFI_ERR);
                }
                sendToSubscribers();
            }
        }
        setCurrentStatus(AppManagerConstants.WIFI_ERR, status);
    }

    public synchronized void setSYSTEM_ERR(@NonNull Boolean status) {
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_SYS_ERR,
                Boolean.compare(status, false));
        setStatusUpdateWithTBM(AppManagerConstants.SYSTEM_ERR, status);
        setCurrentStatus(AppManagerConstants.SYSTEM_ERR, status);
    }

    public synchronized void setECALL_ERR(@NonNull Boolean status) {
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_ECALL_ERR,
                Boolean.compare(status, false));
        boolean change = false;
        for (Map.Entry<String, Application> entry : mApp.entrySet()) {
            Application app = entry.getValue();
            if (app.getmErrorCaller()) {
                int currentStatus = app.getmErrorStatus();
                if (isStatusChanged(currentStatus, AppManagerConstants.ECALL_ERR, status)) {
                    change = true;
                    if (status) {
                        setValue(app, AppManagerConstants.ECALL_ERR);
                    } else {
                        resetValue(app, AppManagerConstants.ECALL_ERR);
                    }
                }
            }
        }
        if (change) {
            sendToSubscribers();
        }
        setCurrentStatus(AppManagerConstants.ECALL_ERR, status);
    }

    public synchronized void setECALL_ACTIVE(@NonNull Boolean status) {
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_ECALL_ACTIVE,
                Boolean.compare(status, false));
        boolean change = false;
        for (Map.Entry<String, Application> entry : mApp.entrySet()) {
            Application app = entry.getValue();
            if (app.getmECaller()) {
                int currentStatus = app.getmErrorStatus();
                if (isStatusChanged(currentStatus, AppManagerConstants.ECALL_ACTIVE, status)) {
                    change = true;
                    if (status) {
                        setValue(app, AppManagerConstants.ECALL_ACTIVE);
                    } else {
                        resetValue(app, AppManagerConstants.ECALL_ACTIVE);
                    }
                }
            }
        }
        if (change) {
            sendToSubscribers();
        }
        setCurrentStatus(AppManagerConstants.ECALL_ACTIVE, status);
    }

    public synchronized void setINITIALIZING(@NonNull String packageName, boolean status) {
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_INITIALIZING,
                Boolean.compare(status, false), packageName);
        Application app = mApp.get(packageName);
        if (app != null) {
            if (status) {
                setValue(app, AppManagerConstants.INITIALIZING);
            } else {
                resetValue(app, AppManagerConstants.INITIALIZING);
            }
            sendToSubscribers();
        }
    }

    public synchronized void setAPKHASH_ERR(@NonNull String packageName, boolean status) {
        Application app = mApp.get(packageName);
        if (app != null) {
            int currentStatus = app.getmErrorStatus();
            if (isStatusChanged(currentStatus, AppManagerConstants.APKHASH_ERR, status)) {
                if (status) {
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_AM_SET_APKHASHERROR, packageName);
                    setValue(app, AppManagerConstants.APKHASH_ERR);
                } else {
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_AM_RESET_APKHASHERROR, packageName);
                    resetValue(app, AppManagerConstants.APKHASH_ERR);
                }
                sendToSubscribers();
            }
        }
    }

    public synchronized void setSIGNATURE_ERR(@NonNull String packageName, boolean status) {
        Application app = mApp.get(packageName);
        if (app != null) {
            int currentStatus = app.getmErrorStatus();
            if (isStatusChanged(currentStatus, AppManagerConstants.SIGNATURE_ERR, status)) {
                if (status) {
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_AM_SET_SIGERROR, packageName);
                    setValue(app, AppManagerConstants.SIGNATURE_ERR);
                } else {
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_AM_RESET_SIGERROR, packageName);
                    resetValue(app, AppManagerConstants.SIGNATURE_ERR);
                }
                sendToSubscribers();
            }
        }
    }

    public synchronized void setValetMode(boolean valetMode) {
        Context ctx = AppManagerService.getContext();
        InstallerSaver installerSaver = new InstallerSaver(ctx);
        if (mIsValetModeOn.compareAndSet(!valetMode, valetMode)) {
            for (String valetDependentApp : mValetDependentApps) {
                if (valetMode) {
                    removeApplication(valetDependentApp);
                } else {
                    if (installerSaver.isAppInstalled(valetDependentApp)) {
                        addApplication(valetDependentApp);
                    }
                }
            }
        }
    }

    private boolean isStatusChanged(int currentStatus, int status, boolean value) {
        boolean isStatusSet = ((currentStatus & status) == status);
        return (isStatusSet != value);
    }

    public synchronized void setInitManualApps() {
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_SET_INIT_STATUS_ALL);
        for (Map.Entry<String, Application> entry : mApp.entrySet()) {
            resetValue(entry.getValue(), AppManagerConstants.INITIALIZING);
        }
        sendToSubscribers();
    }

    private void setStatusUpdateWithTBM(int indicator, Boolean status) {
        Boolean change = false;
        for (Map.Entry<String, Application> entry : mApp.entrySet()) {
            Application app = entry.getValue();
            if (app.getmTbmPresent()) {
                int currentStatus = app.getmErrorStatus();
                if (isStatusChanged(currentStatus, indicator, status)) {
                    change = true;
                    if (status) {
                        setValue(app, indicator);
                    } else {
                        resetValue(app, indicator);
                    }
                }
            }
        }
        if (change) {
            sendToSubscribers();
        }
    }

    private synchronized void setValue(Application app, int status) {
        int value = app.getmErrorStatus();
        value |= status;
        app.setmErrorStatus(value);
    }

    private synchronized void resetValue(Application app, int status) {
        int value = app.getmErrorStatus();
        value &= ~status;
        app.setmErrorStatus(value);
    }

    public synchronized void sendToSubscribers() {
        List<SecondAppSts> list = new ArrayList<>();
        List<String> listAppStatus = new ArrayList<>();
        List<String> listAppStatusValue = new ArrayList<>();
        for (Map.Entry<String, Application> entry : mApp.entrySet()) {
            boolean status = false;
            int errorStatus = entry.getValue().getmErrorStatus();
            if (errorStatus == 0) {
                status = true;
            }
            String packageName = entry.getKey();
            SecondAppSts appSts = new SecondAppSts(packageName, status);
            list.add(appSts);

            //arrays for logging of notified information
            String appName = packageName.replace("com.fca.uconnect.", "");
            listAppStatus.add(appName + " " + Boolean.toString(status));
            listAppStatusValue.add(appName + " " + Integer.toHexString(errorStatus));
        }
        SecondAppSts[] arr = new SecondAppSts[list.size()];
        list.toArray(arr);

        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_AM_SEND, listAppStatus.toString());

        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_AM_STATUS, listAppStatusValue.toString());

        RemoteCallbacks.getInstance().sendAppStatuses(arr);
    }

    public synchronized void setInitialStatusToApps() {
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_AM_SET_INIT_STS);
        setWIFI_ERR(isStatusSet(AppManagerConstants.WIFI_ERR));
        setSYSTEM_ERR(isStatusSet(AppManagerConstants.SYSTEM_ERR));
        setECALL_ERR(isStatusSet(AppManagerConstants.ECALL_ERR));
        boolean eCallFromIsm = new InfortaimentStateManager().
                isECallFromIsm();
        boolean setStatus = isStatusSet(AppManagerConstants.ECALL_ACTIVE);
        setECALL_ACTIVE(setStatus || eCallFromIsm);
        setTBMupdate(isStatusSet(AppManagerConstants.TBM_UPDATE));
    }

    private boolean isStatusSet(int status){
        return ((mInitialStatus & status) == status);
    }

    public void setInitialStatus(int currentStatus){
        mInitialStatus = currentStatus;
    }

    public synchronized int getStatusForApp(@NonNull String name) {
        int result = AppManagerConstants.OTHER_ERROR;
        Application app = mApp.get(name);
        if (app != null) {
            result = app.getmErrorStatus();
        }
        return result;
    }
}
