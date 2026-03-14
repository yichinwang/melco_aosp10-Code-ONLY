package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.FwServiceRebootReceiverEnum.ON_RECEIVE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.FW_SERVICE_REBOOT_RECEIVER;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.IBinder;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

/**
 * Used for handling action about restart Melco services. Please see AndroidManifest.xml to get info
 * about BR registration.
 */
public class FwServiceRebootReceiver extends BroadcastReceiver {

    private static final LogdogCMS mLog = new LogdogCMSImpl(FW_SERVICE_REBOOT_RECEIVER);
    private final ICmsContext mCmsContext;

    public FwServiceRebootReceiver(@NonNull ICmsContext context) {
        mCmsContext = context;
    }

    @NonNull
    public static IntentFilter getFilter() {
        return new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
    }

    @Override
    public void onReceive(@NonNull Context context, @NonNull Intent intent) {
        mLog.m(ON_RECEIVE, intent);

        Bundle bundle = intent.getExtras();
        IBinder binder = bundle.getBinder(Const.FIREWALL_SERVICE);
        if (binder != null) {
            mCmsContext.getMelcoService(FirewallWrapper.class).setFirewallBinder(binder);
            mLog.i(ON_RECEIVE, "FW binder updated");
        }

        binder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
        if (binder != null) {
            VehicleConfigManager.setReaderBinder(binder);
            mLog.i(ON_RECEIVE, "VCS binder updated");
        }
    }
}
