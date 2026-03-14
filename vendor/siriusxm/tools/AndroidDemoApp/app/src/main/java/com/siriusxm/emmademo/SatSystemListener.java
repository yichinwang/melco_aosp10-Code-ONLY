package com.siriusxm.emmademo;

import android.util.Log;

import com.siriusxm.emma.generated.FirmwareUpdateProgressEvent;
import com.siriusxm.emma.generated.FirmwareUpdateProgressServiceEvent;
import com.siriusxm.emma.generated.FirmwareUpdateProgress;
import com.siriusxm.emma.generated.FirmwareUpdateStatus;
import com.siriusxm.emma.generated.FirmwareUpdateStatusEvent;
import com.siriusxm.emma.generated.FirmwareFileUpdateStatus;
import com.siriusxm.emma.generated.ISatSystemService;
import com.siriusxm.emma.generated.IServiceConfiguration;
import com.siriusxm.emma.generated.IServiceListener;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.FAPackageReceivedEvent;

public class SatSystemListener extends IServiceListener {

    public static final String TAG = SatSystemListener.class.getSimpleName();

    private ServiceManager mServiceManager;
    private MainViewCallback mMainViewCallback;

    private IServiceListenerWeakPtr mWeakPtr;

    public SatSystemListener(ServiceManager serviceManager, MainViewCallback mainViewCallback) {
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

        if (0 == FAPackageReceivedEvent.compare(event)) {
            ISatSystemService satSystemService = ServiceUtil.getSatSystemService();
            if (satSystemService != null) {
                FactoryActivationUtil.displayPellet(satSystemService, mMainViewCallback);
            }
        }
    }

    void registerListener() {
        ISatSystemService satSystemService = ServiceUtil.getSatSystemService();
        if(satSystemService == null) {
            throw new IllegalStateException("Could not register listener to null service");
        }
        mWeakPtr = new IServiceListenerWeakPtr(this);
        if(!satSystemService.addServiceListener(mWeakPtr).isSuccessful()) {
            Log.e(TAG, "Error in registerListener");
        }
    }

     void unregisterListener() {
        ISatSystemService satSystemService = ServiceUtil.getSatSystemService();
         if(satSystemService == null) {
             throw new IllegalStateException("Could not unregister listener to null service");
         }
        mWeakPtr = new IServiceListenerWeakPtr(this);
        if(!satSystemService.removeServiceListener(mWeakPtr).isSuccessful()) {
            Log.e(TAG, "Error in unregisterListener");
        }
    }

}
