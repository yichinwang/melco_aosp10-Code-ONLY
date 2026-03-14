/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.vps;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSSC_SUBSCRIBED;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSSC_SUBSCRIBE_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSSC_UNSUBSCRIBED;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSSC_UNSUBSCRIBE_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.logException;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.Objects;

/** VpsSubscriptionControl - is a class which allows to subscribe listener to VPS. */
public final class VpsSubscriptionControl implements IVpsSubscriptionConrol {
    private static final String EPMS_CLASS_NAME = EndPointManagerService.class.getCanonicalName();
    private final VehiclePowerServiceManager mVehiclePowerServiceManager;
    private final IVehiclePowerServiceListener mIVehiclePowerServiceListener;

    public VpsSubscriptionControl(
            VehiclePowerServiceManager vpsManager, IVehiclePowerServiceListener vpsListener) {
        mVehiclePowerServiceManager =
                Objects.requireNonNull(
                        vpsManager, "EPMS. " + "VpsSubscriptionControl. vpsManager is null");

        mIVehiclePowerServiceListener =
                Objects.requireNonNull(
                        vpsListener, "EPMS. " + "VpsSubscriptionControl. vpsListener is null");
    }

    @Override
    public void subscribeVpsListener() {
        try {
            mVehiclePowerServiceManager.subscribeApp(
                    mIVehiclePowerServiceListener, EPMS_CLASS_NAME);
            MLog.i(EPMS_FUNCTION_ID, VPSSC_SUBSCRIBED);
        } catch (final RemoteException e) {
            logException(VPSSC_SUBSCRIBE_REMOTE_EXCEPTION, e);
        }
    }

    @Override
    public void unsubscribeVpsListener() {
        try {
            mVehiclePowerServiceManager.unsubscribe(mIVehiclePowerServiceListener, EPMS_CLASS_NAME);
            MLog.i(EPMS_FUNCTION_ID, VPSSC_UNSUBSCRIBED);
        } catch (final RemoteException e) {
            logException(VPSSC_UNSUBSCRIBE_REMOTE_EXCEPTION, e);
        }
    }
}
