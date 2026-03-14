/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters;

import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.FCA_ACCOUNT_EDIT_PROFILE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.FCA_ACCOUNT_GET_STARTED_COMPLETE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.FCA_ACCOUNT_LOCAL_PROFILE_COMPLETE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.TUTORIAL_REQUEST;

import android.annotation.NonNull;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountEventNotificationInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.OperationStatus;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;
import com.mitsubishielectric.ahu.lib.utillib.Utils;

public final class PersonalAccountAdapter implements ICaeAdapter<IPersonalAccountListenerService> {

    // Early Loading Singletone
    private final static PersonalAccountAdapter INSTANCE = new PersonalAccountAdapter();

    public static PersonalAccountAdapter getInstance() {
        return INSTANCE;
    }

    private PersonalAccountAdapter() {}

    // AIDL interface for registration/unregistration of the callbacks and other interfaces
    private IPersonalAccountListenerService mPASBinder = null;

    // AIDL interface for events management
    private IPersonalAccountEventNotificationInterface mPASEventsInterface = null;

    @Override
    public boolean initializeConnection(@NonNull IPersonalAccountListenerService binder) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }

        mPASBinder = binder;
        boolean result = false;
        try {
            mPASEventsInterface = mPASBinder.registerEventNotificationInterface();
            mPASBinder.registerCallBack(mPersonalAccountCallback);
            result = true;
            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_PERSONAL_ACC_REGISTER_CALLBACKS);
        } catch (RemoteException e) {
            MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_PERSONAL_ACC_EXCEPTION_REG_CALLBACKS);
        }
        return result;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            try {
                mPASBinder.unregisterCallback(mPersonalAccountCallback);
            } catch (RemoteException e) {
                MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                       FcaEventNotificationServiceLog.LOG_ID_PERSONAL_ACC_EXCEPTION_UNREG_CALLBACKS);
            } finally {
                mPASBinder = null;
                mPASEventsInterface = null;
            }
        }
        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mPASBinder != null && mPASEventsInterface != null;
    }

    private final IPersonalAccountListener mPersonalAccountCallback =
            new IPersonalAccountListener.Stub() {

        @Override
        public void notifyPersonalAccountChange(int updateStatus) {
            switch(updateStatus) {
                case TUTORIAL_REQUEST:
                    MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                            FcaEventNotificationServiceLog.LOG_ID_EVENT, updateStatus);
                    EventsDispatcher.getInstance()
                            .startActivity(FirmwareEventsManager.TUTORIAL_REQUEST);
                    break;
                case FCA_ACCOUNT_LOCAL_PROFILE_COMPLETE:
                case FCA_ACCOUNT_GET_STARTED_COMPLETE:
                    MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                            FcaEventNotificationServiceLog.LOG_ID_EVENT, updateStatus);
                    EventsDispatcher.getInstance()
                            .startActivity(FirmwareEventsManager.CPA_NEW_LOGIN);
                    break;
                case FCA_ACCOUNT_EDIT_PROFILE:
                    MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                            FcaEventNotificationServiceLog.LOG_ID_EVENT, updateStatus);
                    EventsDispatcher.getInstance()
                            .startActivity(FirmwareEventsManager.CPA_EDIT_LOGIN);
                    break;
                default:
                    /**
                     * Many others updateStatus constants could be notified, but
                     * EventNotificationManager should not hadle them, because they are out of scope
                     * of this subject area
                     */
                    break;
            }
        }
    };

    public boolean set(int event) {
        int status = OperationStatus.FAILURE;

        try {
            if (isAdapterInitialized()) {
                status = mPASEventsInterface.setEvent(event);
            }
        } catch (RemoteException e) {
            MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION,
                    Utils.getLastMethodFromThrowable(e));
        }
        return status == OperationStatus.SUCCESS;
    }

    public boolean remove(int event) {
        int status = OperationStatus.FAILURE;

        try {
            if (isAdapterInitialized()) {
                status = mPASEventsInterface.removeEvent(event);
            }
        } catch (RemoteException e) {
            MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION,
                    Utils.getLastMethodFromThrowable(e));
        }
        return status == OperationStatus.SUCCESS;
    }

    public int[] getEvents() {
        try {
            if (isAdapterInitialized()) {
                return mPASEventsInterface.getEvents();
            }
        } catch (RemoteException e) {
            MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION,
                    Utils.getLastMethodFromThrowable(e));
        }
        return new int[0];
    }
}
