package com.siriusxm.emmademo;

import android.util.Log;

import com.siriusxm.emma.generated.IVoiceSearchService;
import com.siriusxm.emma.generated.IServiceConfiguration;
import com.siriusxm.emma.generated.IServiceListener;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;

public class VoiceSearchListener extends IServiceListener {

    public static final String TAG = VoiceSearchListener.class.getSimpleName();

    private ServiceManager mServiceManager;
    private MainViewCallback mMainViewCallback;

    private IServiceListenerWeakPtr mWeakPtr;

    public VoiceSearchListener(ServiceManager serviceManager, MainViewCallback mainViewCallback) {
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
    }

    void registerListener() {
        IVoiceSearchService voiceSearchService = ServiceUtil.getVoiceSearchService();
        if(voiceSearchService == null) {
            throw new IllegalStateException("Could not register listener to null service");
        }
        mWeakPtr = new IServiceListenerWeakPtr(this);
        if(!voiceSearchService.addServiceListener(mWeakPtr).isSuccessful()) {
            Log.e(TAG, "Error in registerListener");
        }
    }

     void unregisterListener() {
        IVoiceSearchService voiceSearchService = ServiceUtil.getVoiceSearchService();
         if(voiceSearchService == null) {
             throw new IllegalStateException("Could not unregister listener to null service");
         }
        mWeakPtr = new IServiceListenerWeakPtr(this);
        if(!voiceSearchService.removeServiceListener(mWeakPtr).isSuccessful()) {
            Log.e(TAG, "Error in unregisterListener");
        }
    }

}
