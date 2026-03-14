/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.eiksampleappservice;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;

import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.BROWSE_ENTER;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.TUNE_SCROLL;
import static com.mitsubishielectric.ahu.appservice.eiksampleappservice.EIKSampleAppServiceLog.SAMPLE_FUNCTION_ID;

public class EIKSampleAppService extends Service {

    private EIKSampleServiceConnecter mServiceConnecter;
    private IeikBrowseEnterListener mBrowseEnterListener;
    private IeikTuneScrollListener mTuneScrollListener;
    private ServiceLog mServiceLog;

    /**
     * Lifecycle onCreate.
     */
    @Override
    public void onCreate() {
        super.onCreate();

        // Required if using logdog.
        MLog.initialize(SAMPLE_FUNCTION_ID, EIKSampleAppServiceLog.logMessageFormats);
        String className = EIKSampleAppService.class.getCanonicalName();
        mServiceLog = new ServiceLog(SAMPLE_FUNCTION_ID, className);
        mServiceLog.logOnCreate();

        mServiceConnecter = new EIKSampleServiceConnecter(this, className, SAMPLE_FUNCTION_ID);

        // Should implement for using Extended FW.
        // register BroadcastReceiver of Extended Service Manager.
        mServiceConnecter.registerEsmBroadcastReceiver();
    }

    /**
     * Lifecycle onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();

        // Should implement for using Extended FW.
        // unsubscribe to Vehicle Power Service.
        // unregister BroadcastReceiver of Extended Service Manager.
        mServiceLog.logOnDestroy();
        mServiceConnecter.disconnect();
    }

    /**
     * onStartCommand.
     * called from VehiclePowerService at coldboot or from ActiveManager at selfreboot.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mServiceLog.logOnStartCommand();
        super.onStartCommand(intent, flags, startId);

        // Should implement for using Extended FW.
        // connect to Extended FW Manager.
        // and should return START_STICKY.
        mServiceConnecter.connectToEsm(intent);
        return START_STICKY;
    }

    /**
     * onBind().
     * Implementation that considers the operation when called before onStartCommand.
     *
     * @param intent The Intent that was used to bind to this service.
     */
    @Override
    public IBinder onBind(Intent intent) {
        mServiceLog.logOnBind();
        mServiceConnecter.connectToEsm(null);
        return mBinder;

    }

    /**
     * Define your application's IBinder.
     */
    private final IeikSampleAppService.Stub mBinder = new IeikSampleAppService.Stub() {

        @Override
        public void subscribeBrowseEnterEvents(IeikBrowseEnterListener ieikBrowseEnterListener) {

            mBrowseEnterListener = ieikBrowseEnterListener;
            //Create the object of KeyPriorityPair for BROWSE_ENTER
            KeyPriorityPair channelUpPriorityPair = new KeyPriorityPair();
            channelUpPriorityPair.setKeyCode(BROWSE_ENTER);
            channelUpPriorityPair.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);
            //Subscribe the keyPress event for CHANNEL_UP in ExternalInputKeyManager
            ExternalInputKeyManager.getInstance().subscribeKeyPress(channelUpPriorityPair, mExternalInputKeyServiceListener);
        }

        @Override
        public void subscribeTuneScrollEvents(IeikTuneScrollListener ieikTuneScrollListener) {

            mTuneScrollListener = ieikTuneScrollListener;
            //Create the object of KeyPriorityPair for TUNE_SCROLL
            KeyPriorityPair soureUpPriorityPair = new KeyPriorityPair();
            soureUpPriorityPair.setKeyCode(TUNE_SCROLL);
            soureUpPriorityPair.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);
            //Subscribe the keyPress event for SOURCE_UP in ExternalInputKeyManager
            ExternalInputKeyManager.getInstance().subscribeKeyPress(soureUpPriorityPair, mExternalInputKeyServiceListener);
        }

    };


    private final IExternalInputKeyServiceListener.Stub mExternalInputKeyServiceListener =
            new IExternalInputKeyServiceListener.Stub() {
                /**
                 * @param key      : key pressed
                 * @param action   : value
                 * @param priority : Priority of the key
                 * @brief Function invoked when a hard key is pressed
                 */
                @Override
                public void onKeyCB(int key, int action, int priority) {
                    try {
                        switch (key) {
                            case BROWSE_ENTER:
                                String actionValue = "";
                                switch (action) {
                                    case EKeyAction.LONG_PRESS:
                                        actionValue = "LONG_PRESS";
                                        break;
                                    case EKeyAction.PRESS:
                                        actionValue = "PRESS";
                                        break;
                                    case EKeyAction.RELEASE:
                                        actionValue = "RELEASE";
                                        break;
                                    case EKeyAction.SHORT_PRESS:
                                        actionValue = "SHORT_PRESS";
                                        break;

                                    default:
                                        break;
                                }
                                if (mBrowseEnterListener != null) {
                                    mBrowseEnterListener.onBrowseEnterPress(actionValue);
                                }
                                break;

                            case TUNE_SCROLL:
                                if (mTuneScrollListener != null) {
                                    mTuneScrollListener.onTuneScrollPress(action);
                                }
                                break;

                            default:
                                break;
                        }

                    } catch (RemoteException e) {
                        MLog.i(SAMPLE_FUNCTION_ID, EIKSampleAppServiceLog.LogID.ONKEYCB_ERROR);
                    }
                }

                /**
                 * @param key : key pressed
                 * @brief Function invoked when a hard key is long pressed
                 */
                @Override
                public void onKeyLongPressCB(int key) {

                }

                /**
                 * @param key : key pressed
                 * @brief Function invoked when a hard key is short pressed
                 */
                @Override
                public void onKeyShortPressCB(int key) {

                }
            };

}
