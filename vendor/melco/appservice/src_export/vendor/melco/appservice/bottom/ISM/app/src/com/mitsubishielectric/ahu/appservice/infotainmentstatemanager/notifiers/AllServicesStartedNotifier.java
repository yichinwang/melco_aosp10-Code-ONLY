package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.notifiers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ASNTF_APP_SERVICES_STARTED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ASNTF_APP_SERVICES_STARTED_DELAY_FAILED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ASNTF_APP_SERVICES_STARTED_WAITING;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ASNTF_FW_SERVICES_STARTED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ASNTF_FW_SERVICES_STARTED_DELAY_FAILED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ASNTF_FW_SERVICES_STARTED_WAITING;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ASNTF_START_WAITING;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ASNTF_WAITING_ALL_SERVICES_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.AsyncTask;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.Objects;

/**
 * Stores handlers to be called when VehiclePowerService reports that all Normal App and Normal FW
 * services started and calls them at the eligible moment.
 */
public final class AllServicesStartedNotifier {
    private static final int WAIT_LOOP_DELAY = 20;

    private final VehiclePowerServiceManager mVehiclePowerServiceManager;

    private final INotificationHandler mNormalFwServicesStartedHandler;
    private final INotificationHandler mNormalAppServicesStartedHandler;

    /**
     * Constructor
     *
     * @param vehiclePowerServiceManager VehiclePowerManager instance
     * @param fwServicesStartedHandler handler to be called when all FW services started
     * @param appServicesStartedHandler handler to be called when all App services started
     */
    public AllServicesStartedNotifier(
            VehiclePowerServiceManager vehiclePowerServiceManager,
            INotificationHandler fwServicesStartedHandler,
            INotificationHandler appServicesStartedHandler) {
        mVehiclePowerServiceManager =
                Objects.requireNonNull(
                        vehiclePowerServiceManager,
                        "ServicesStartedNotifier: VPM instance is null");
        mNormalFwServicesStartedHandler =
                Objects.requireNonNull(
                        fwServicesStartedHandler,
                        "ServicesStartedNotifier: Normal FW services started handler is null");
        mNormalAppServicesStartedHandler =
                Objects.requireNonNull(
                        appServicesStartedHandler,
                        "ServicesStartedNotifier: Normal App services started handler is null");
    }

    /** Start async waiting for all App and FW services started. */
    public void startAllServicesStartedWaiting() {
        MLog.i(ISM_FUNCTION_ID, ASNTF_START_WAITING);

        new AsyncTask<Void, Void, Void>() {
            @Override
            protected Void doInBackground(Void... voids) {
                return startAllServicesStarted();
            }
        }.execute();
    }

    private Void startAllServicesStarted() {
        try {
            waitNormalFwServicesStarted();
            mNormalFwServicesStartedHandler.handle();
            waitNormalAppServicesStarted();
            mNormalAppServicesStartedHandler.handle();
        } catch (RemoteException e) {
            logException(ASNTF_WAITING_ALL_SERVICES_REMOTE_EXCEPTION, e);
        }

        return null;
    }

    private void waitNormalFwServicesStarted() throws RemoteException {
        MLog.i(ISM_FUNCTION_ID, ASNTF_FW_SERVICES_STARTED_WAITING);
        while (!mVehiclePowerServiceManager.isNormalEfwServicesStartComplete()) {
            try {
                Thread.sleep(WAIT_LOOP_DELAY);
            } catch (InterruptedException e) {
                logException(ASNTF_FW_SERVICES_STARTED_DELAY_FAILED, e);
                Thread.currentThread().interrupt();
            }
        }
        MLog.i(ISM_FUNCTION_ID, ASNTF_FW_SERVICES_STARTED);
    }

    private void waitNormalAppServicesStarted() throws RemoteException {
        MLog.i(ISM_FUNCTION_ID, ASNTF_APP_SERVICES_STARTED_WAITING);
        while (!mVehiclePowerServiceManager.normalAppServicesStarted()) {
            try {
                Thread.sleep(WAIT_LOOP_DELAY);
            } catch (InterruptedException e) {
                logException(ASNTF_APP_SERVICES_STARTED_DELAY_FAILED, e);
                Thread.currentThread().interrupt();
            }
        }
        MLog.i(ISM_FUNCTION_ID, ASNTF_APP_SERVICES_STARTED);
    }
}
