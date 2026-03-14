/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.eiksampleappmanager;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.eiksampleappservice.IeikBrowseEnterListener;
import com.mitsubishielectric.ahu.appservice.eiksampleappservice.IeikSampleAppService;
import com.mitsubishielectric.ahu.appservice.eiksampleappservice.IeikTuneScrollListener;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;


public class EIKSampleAppManager {

    private static final String TAG = "EIKSampleAppManager";
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    private static EIKSampleAppManager sInstance;
    private static IeikSampleAppService sService;
    private static IeikBrowseEnterListener ieikBrowseEnterListener;
    private static IeikTuneScrollListener ieikTuneScrollListener;

    /**
     * This function returns an instance of EIKSampleAppManager class.
     *
     * @return Instance of EIKSampleAppManager class.
     */
    public static synchronized EIKSampleAppManager getInstance() {
        if (sInstance == null) {
            sInstance = new EIKSampleAppManager();
        }

        return sInstance;
    }


    /**
     * This function sets IBinder of EIKSampleAppService as interface.
     *
     * @param iBinder IBinder of EIKSampleAppService.
     */
    public static void setBinder(IBinder iBinder) {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "setBinder()");

        if (iBinder == null) {
            throw new NullPointerException("binder is null.");
        }

        sService = IeikSampleAppService.Stub.asInterface(iBinder);
        //Subscribe the previously stored listeners
        subscribeKeyListeners();
    }


    /**
     * This function Subscribes the  BROWSE_ENTER KeyEvents through EIKSampleAppService
     *
     * @param ieikeyListener Object of IeikBrowseEnterListener for getting the callback when the key events occur
     * @throws RemoteException exception
     */
    public void subscribeBrowseEnterEvents(IeikBrowseEnterListener ieikeyListener) throws RemoteException {
        if (sService == null) {
            //The service binding is not completed. So keep the listener and register it in EikSampleAppService when binding is success (in setBinder)
            ieikBrowseEnterListener = ieikeyListener;
        } else {
            sService.subscribeBrowseEnterEvents(ieikeyListener);
        }
    }


    /**
     * This function Subscribes the TUNE_SCROLL KeyEvents through EIKSampleAppService
     *
     * @param ieikeyListener Object of IeikTuneScrollListener for getting the callback when the key events occur
     * @throws RemoteException exception
     */
    public void subscribeTuneScrollEvents(IeikTuneScrollListener ieikeyListener) throws RemoteException {
        if (sService == null) {
            //The service binding is not completed. So keep the listener and register it in EikSampleAppService when binding is success (in setBinder)
            ieikTuneScrollListener = ieikeyListener;
        } else {
            sService.subscribeTuneScrollEvents(ieikeyListener);
        }
    }


    /**
     * Subscribe the List of keyListeners which is stored previously as the binding is not completed
     */
    private static void subscribeKeyListeners() {
        try {
            if (ieikBrowseEnterListener != null) {
                sService.subscribeBrowseEnterEvents(ieikBrowseEnterListener);
            }
            if (ieikTuneScrollListener != null) {
                sService.subscribeTuneScrollEvents(ieikTuneScrollListener);
            }
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in subscribeKeyListeners()");
        }
    }

}


