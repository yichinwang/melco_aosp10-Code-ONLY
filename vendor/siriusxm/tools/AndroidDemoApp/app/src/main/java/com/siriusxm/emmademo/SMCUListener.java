package com.siriusxm.emmademo;

import android.util.Log;

import com.siriusxm.emma.generated.FirmwareFileUpdateStatus;
import com.siriusxm.emma.generated.FirmwareUpdateProgressEvent;
import com.siriusxm.emma.generated.FirmwareUpdateProgressServiceEvent;
import com.siriusxm.emma.generated.FirmwareUpdateStatusEvent;
import com.siriusxm.emma.generated.ISMCUService;
import com.siriusxm.emma.generated.ISatSystemService;
import com.siriusxm.emma.generated.IServiceConfiguration;
import com.siriusxm.emma.generated.IServiceListener;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;

public class SMCUListener extends IServiceListener {

    public static final String TAG = SatSystemListener.class.getSimpleName();

    private ServiceManager mServiceManager;
    private MainViewCallback mMainViewCallback;

    private IServiceListenerWeakPtr mWeakPtr;

    public SMCUListener(ServiceManager serviceManager, MainViewCallback mainViewCallback) {
        mServiceManager = serviceManager;
        mMainViewCallback = mainViewCallback;
    }

    @Override
    public void onServiceStateUpdate(ServiceState state) {
        Log.d(TAG, "onServiceStateUpdate: " + state.toString());
    }

    @Override
    public void onServiceConfigurationChange(IServiceConfiguration configuration) {
        Log.d(TAG, "onServiceConfigurationChange: " + configuration.toString());
    }

    @Override
    public void onUpdate(ServiceEvent event) {
        Log.d(TAG, "onUpdate: " + event.getName());

        if (0 == FirmwareUpdateProgressServiceEvent.compare(event)) {
            FirmwareUpdateProgressEvent firmwareUpdateProgressEvent = FirmwareUpdateProgressEvent.typeCast(event);
            long amountDoneOutOfAThousand = firmwareUpdateProgressEvent.getData().getFileProgress();
            String st = "FirmwareUpdateProgress Event Received with Progress: " + amountDoneOutOfAThousand + "/1000";
            Log.d(TAG, st);
            mMainViewCallback.updateFirmwareStatus(st);
        } else if (0 == FirmwareUpdateStatusEvent.compare(event)) {
            FirmwareUpdateStatusEvent updateStatusEvent = FirmwareUpdateStatusEvent.typeCast(event);
            boolean isFirmwareUpdateSuccessful = updateStatusEvent.getData().getFileStatus() == FirmwareFileUpdateStatus.Success;
            String fwUpdateStatus = "FirmwareUpdateStatusEvent: Firmware updated Successfully:" + ((isFirmwareUpdateSuccessful) ? "true" : "false");
            Log.d(TAG, fwUpdateStatus);
            mMainViewCallback.updateFirmwareStatus(fwUpdateStatus);
            if (isFirmwareUpdateSuccessful) {
                StringBuilder msg = new StringBuilder("Firmware Update Status Event\n");
                ISMCUService smcuService = ServiceUtil.getSmcuService();
                if(smcuService == null) {
                    msg.append("Can't get the SMCUService");
                    mMainViewCallback.displayError(TAG, msg.toString());
                    return;
                }
                msg.append("Resetting the Module\n");
                StatusCode status = smcuService.resetModuleAfterUpdate();
                Log.d(TAG,"StatusCode for resetModuleAfterUpdate: " + status.getMStatusCode());
                if( status.getMStatusCode() == StatusCode.SXM_E_OK) {
                    Log.d(TAG,"Update success");
                    msg.append("Module Reset success\n");
                } else if (status.getMStatusCode() == StatusCode.SXM_E_UPDATING) {
                    Log.d(TAG,"Still Resetting the module");
                    msg.append("Still Resettingp\n");
                } else if (status.getMStatusCode() == StatusCode.SXM_E_ERROR) {
                    Log.d(TAG,"Error");
                    msg.append("Error Resetting the Module");
                    mMainViewCallback.displayError(TAG, msg.toString());
                    return;
                }
                mMainViewCallback.displaySuccess(msg.toString());
            }
        }
    }

    void registerListener() {
        ISMCUService smcuService = ServiceUtil.getSmcuService();
        if(smcuService == null) {
            throw new IllegalStateException("Could not register listener to null service");
        }
        mWeakPtr = new IServiceListenerWeakPtr(this);
        if(!smcuService.addServiceListener(mWeakPtr).isSuccessful()) {
            Log.e(TAG, "Error in registerListener");
        }
    }

    void unregisterListener() {
        ISMCUService smcuService = ServiceUtil.getSmcuService();
        if(smcuService == null) {
            throw new IllegalStateException("Could not unregister listener to null service");
        }
        mWeakPtr = new IServiceListenerWeakPtr(this);
        if(!smcuService.removeServiceListener(mWeakPtr).isSuccessful()) {
            Log.e(TAG, "Error in unregisterListener");
        }
    }
}

