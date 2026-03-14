package com.siriusxm.emmademo;

import android.util.Log;

import com.siriusxm.emma.generated.IServiceConfiguration;
import com.siriusxm.emma.generated.IServiceListener;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.LeaguesListChangeServiceEvent;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.TeamsListChangeServiceEvent;

public class SportsServiceListener extends IServiceListener {
    public static final String TAG = SportsServiceListener.class.getSimpleName();

    private ServiceManager mServiceManager;
    private MainViewCallback mMainViewCallback;
    private IServiceListenerWeakPtr mWeakPtr;

    public SportsServiceListener(ServiceManager serviceManager, MainViewCallback mainViewCallback) {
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
        Log.d(TAG, "onUpdate: serviceId=" + event.getServiceId() + " eventId=" + event.getEventId()
                + " name=" + event.getName() + " desc=" + event.getDescription());
        if (0 == LeaguesListChangeServiceEvent.compare(event)) {
            Log.d(TAG, "LeaguesListChangeEvent received.");
        } else if (0 == TeamsListChangeServiceEvent.compare(event)) {
            Log.d(TAG, "TeamsListChangeEvent received.");
        }
    }

    void registerListener() {
        ISportsService sportsService = ServiceUtil.getSportsService();
        if (sportsService == null) {
            throw new IllegalStateException("Could not register listener to a null service.");
        }

        mWeakPtr = new IServiceListenerWeakPtr(this);
        if(!sportsService.addServiceListener(mWeakPtr).isSuccessful()) {
            Log.e(TAG, "Error in registerListener");
        }
    }

    void unregisterListener() {
        ISportsService sportsService = ServiceUtil.getSportsService();
        if (sportsService == null) {
            throw new IllegalStateException("Could not register listener to a null service.");
        }
        mWeakPtr = new IServiceListenerWeakPtr(this);
        if(!sportsService.removeServiceListener(mWeakPtr).isSuccessful()) {
            Log.e(TAG, "Error in unregisterListener");
        }
    }
}