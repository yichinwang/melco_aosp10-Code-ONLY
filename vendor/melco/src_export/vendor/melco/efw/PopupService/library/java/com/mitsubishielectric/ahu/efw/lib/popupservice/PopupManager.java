/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import android.annotation.NonNull;
import android.content.Intent;
import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * The class providing interfaces to control popups.
 */
public class PopupManager {

    static final String TAG = "PopupManager";

    private static final String SERVICE_NULL = "sService is null.";
    private static final String INTENT_NUMBER = "intentNumber";

    /**
     * Instance.
     */
    private static PopupManager sInstance;
    /**
     * IPopupService connection.
     */
    private static IPopupService sService;
    /**
     * Lock object.
     */
    private final Object mLock = new Object();

    private final Map<Integer, ExtPopupNotificationListener> mListenerMap = new HashMap<>();

    private final Map<Integer, Integer> mIntentMap = new HashMap<>();

    private int mIntentNumber;

    /**
     * Constructor.
     */
    private PopupManager() {
    }

    /**
     * Get an instance of the PopupManager class.
     *
     * @return Instance of the class which controls popups in App.
     */
    public static synchronized PopupManager getInstance() {
        if (sInstance == null) {
            sInstance = new PopupManager();
            LogdogCyclic.getInstance(LogConstants.POPM_FID).initialize();
        }
        return sInstance;
    }

    /**
     * Set IBinder.
     *
     * @param binder Binder instance of PopupManager.
     */
    public static void setBinder(@NonNull IBinder binder) {
        if (binder == null) {
            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PM_SETBINDER)
                    .put(Process.myUid()).put(Process.myPid())
                    .put(0)
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end
            throw new NullPointerException("binder is null.");
        }
        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_SETBINDER)
                .put(Process.myUid()).put(Process.myPid())
                .put(binder.hashCode())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end
        sService = IPopupService.Stub.asInterface(binder);
    }

    private IPopupNotificationListener mListener = new IPopupNotificationListener.Stub() {
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) throws RemoteException {
            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PM_ONSTATECHANGED_RECEIVE)
                    .put(Process.myUid()).put(Process.myPid())
                    .put(displayStatus).put(extInfo).put(receiptNumber).make(),
                    displayStatus != PopupConstants.DISPLAY_STATUS_ERROR
                            ? LogdogConstants.LOG_LEVEL_INFO : LogdogConstants.LOG_LEVEL_ERROR);
            // logdogCyclic end

            synchronized (mLock) {
                ExtPopupNotificationListener listener = mListenerMap.get(receiptNumber);
                if (listener != null) {
                    // logdogCyclic start
                    LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_PM_ONSTATECHANGED_CALL)
                            .put(Process.myUid()).put(Process.myPid())
                            .make(), LogdogConstants.LOG_LEVEL_INFO);
                    // logdogCyclic end
                    listener.onStateChanged(displayStatus, extInfo, receiptNumber);
                }
                if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE
                    || displayStatus == PopupConstants.DISPLAY_STATUS_ERROR) {
                    unregisterIntent(receiptNumber);
                    mListenerMap.remove(receiptNumber);
                }
            }
        }

        @Override
        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId)
            throws RemoteException {

            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PM_ONLISTVIEWGETVIEW_RECEIVE)
                    .put(Process.myUid()).put(Process.myPid())
                    .put(position).put(receiptNumber).put(resourceId)
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end

            synchronized (mLock) {
                ExtPopupNotificationListener listener = mListenerMap.get(receiptNumber);

                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PM_ONLISTVIEWGETVIEW_CALL)
                        .put(Process.myUid()).put(Process.myPid())
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end

                return listener.onListViewGetView(position, receiptNumber, resourceId);
            }
        }

        @Override
        public void onSeekBarProgressChanged(int progress, int receiptNumber, int resourceId) throws RemoteException {
            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PM_ONSEEKBARPROGRESSCHANGED_RECEIVE)
                    .put(Process.myUid()).put(Process.myPid())
                    .put(progress).put(receiptNumber).put(resourceId)
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end

            synchronized (mLock) {
                ExtPopupNotificationListener listener = mListenerMap.get(receiptNumber);

                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PM_ONSEEKBARPROGRESSCHANGED_CALL)
                        .put(Process.myUid()).put(Process.myPid())
                        .put(progress).put(receiptNumber).put(resourceId)
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end

                listener.onSeekBarProgressChanged(progress, receiptNumber, resourceId);
            }
        }
    };

    /**
     * Show. Request for extended popup display.
     * The values held in PopupReqInfo are checked in this method.
     *
     * This check is executed on the properties whose setter methods defined
     * in PopupReqInfo class has restrictions on the argument ranges.
     *
     * The properties are checked if the values are within the corresponding range.
     *
     * Condition on which popup display request is rejected
     * (if at least one of the below holds, the condition is satisfied):
     *   ・argument popupReqInfo is null.
     *   ・argument listener is null.
     *   ・popupReqInfo setting range check is NG.
     *
     * Receipt number as the returned value. The range of the receipt number is
     * the positive integer up to the max value (2147483647).
     *
     * When the manager accepts a display request, it judges whether the popup
     * shall be shown or not in the PopupService process.
     *
     * And the popup will be shown, deleted or remained based on the judgment result.
     * Then, onStateChanged() of the listener will be called.
     *
     * @param popupReqInfo Instance of PopupReqInfo class having information of
     *                     the requested popup.
     *
     * @param listener     Listener (ExtPopupNotificationListener) for
     *                     receiving state change of the requested popup
     *
     * @return number      If popup display request is accepted, 0 or an integer
     *                     more than 0 is returned as a receipt number.
     * @throws RemoteException remote exception
     */
    public int show(@NonNull ExtPopupReqInfo popupReqInfo, @NonNull ExtPopupNotificationListener listener)
        throws RemoteException {
        int ret = -1;

        // logdogCyclic start
        LogdogCyclicData data = new LogdogCyclicData(LogConstants.LOGID_PM_SHOW_START)
            .put(Process.myUid()).put(Process.myPid());
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            popupReqInfo.log(data).make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        if (sService == null) {
            throw new RemoteException(SERVICE_NULL);
        }

        String result = popupReqInfo.checkValid();
        if (!result.isEmpty()) {
            throw new IllegalArgumentException("popupReqInfo checkValid error. [" + result + "]");
        }
        if (listener == null) {
            throw new IllegalArgumentException("listener is null.");
        }

        synchronized (mLock) {
            try {
                ret = sService.showExt(popupReqInfo, mListener);
                mListenerMap.put(ret, listener);
            } catch (RemoteException e) {
                e.printStackTrace();
                throw e;
            }
        }

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_SHOW_END)
                .put(Process.myUid()).put(Process.myPid())
                .put(ret)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        return ret;
    }

    /**
     * Request for cancelling popup display.
     *
     * If a cancel request is made immediately after a show request,
     * the return value may be false.
     *
     * This may be because the popup information stack has not yet been updated.
     * The cancel request should be made after onStateChanged is notified by the show request.
     *
     * @param receiptNumber The receipt number which is issued when the popup is
     *                      first requested to be shown.
     *
     * @param needReply     Necessity of result notification of cancel procedure.
     *
     * @return Return true if the request is accepted, Return false if
     *         the request is not accepted.
     * @throws RemoteException Service connection error.
     */
    public boolean cancel(int receiptNumber, boolean needReply) throws RemoteException {
        boolean ret = false;

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_CANCEL_START)
                .put(Process.myUid()).put(Process.myPid())
                .put(receiptNumber)
                .put(needReply)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        if (sService == null) {
            throw new RemoteException(SERVICE_NULL);
        }

        synchronized (mLock) {
            try {
                ret = sService.cancel(receiptNumber, needReply);
            } catch (RemoteException e) {
                e.printStackTrace();
                throw e;
            }
        }

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_CANCEL_END)
                .put(Process.myUid()).put(Process.myPid())
                .put(ret)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        return ret;
    }

    /**
     * Request for updating extended popup display.
     *
     * Condition on which updating popup display request is rejected
     * (if at least one of the below holds, the condition is satisfied):
     *  ・The specified receipt number is not in the Popup information stack.
     *  ・When the UID of the updating request issuer is different from that of
     *    the App for the original display request.
     *
     * If the specified popup is not shown but exists in the popup information stack,
     * updating request will be accepted and PopupService process will update the popup display.
     *
     * @param receiptNumber The receipt number which is issued when the popup is
     *                      first requested to be shown.
     *
     * @param updateInfo    Popup update information
     *
     * @return Whether the updating request is accepted or not.
     *         true: if the request is accepted.
     *         false: if the request is not accepted.
     * @throws RemoteException remote exception
     */
    public boolean update(int receiptNumber, @NonNull ExtPopupUpdateInfo updateInfo) throws RemoteException {
        boolean ret = false;

        // logdogCyclic start
        LogdogCyclicData data = new LogdogCyclicData(LogConstants.LOGID_PM_UPDATE_START)
            .put(Process.myUid()).put(Process.myPid())
            .put(receiptNumber);
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            updateInfo.log(data).make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        if (sService == null) {
            throw new RemoteException(SERVICE_NULL);
        }

        synchronized (mLock) {
            try {
                ret = sService.updateExt(receiptNumber, updateInfo);
            } catch (RemoteException e) {
                e.printStackTrace();
                throw e;
            }
        }

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_UPDATE_END)
                .put(Process.myUid()).put(Process.myPid())
                .put(ret)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        return ret;
    }

    /**
     * Observer addition request.
     *
     * Request to add IPopupObserver object for receiving Popup display information.
     * If the request is accepted, the Popup display information is notified via IPopupObserver.
     *
     * Also when the Popup display status is changed, the Popup display information
     * is notified via IPopupObserver.
     *
     * @param observer Observer. The observer for receiving Popup display information.
     * @return true: if the request is accepted.
     *         false: if the request is not accepted.
     *            Not accepted condition: the request is always acceptable.
     *            Not accepted value is for the future.
     * @throws RemoteException Service connection error.
     */
    public boolean addObserver(@NonNull IPopupObserver observer) throws RemoteException {
        boolean ret = false;

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_ADDOBSERVER_START)
                .put(Process.myUid()).put(Process.myPid())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        if (sService == null) {
            throw new RemoteException(SERVICE_NULL);
        }

        if (observer == null) {
            throw new IllegalArgumentException("observer is null.");
        }

        synchronized (mLock) {
            try {
                ret = sService.addObserver(observer);
            } catch (RemoteException e) {
                e.printStackTrace();
                throw e;
            }
        }

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_ADDOBSERVER_END)
                .put(Process.myUid()).put(Process.myPid())
                .put(ret)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        return ret;
    }

    /**
     * Observer removal request. Request to remove the observer for
     * receiving Popup display information.
     *
     * If the request is accepted, when the Popup display status changed,
     * the Popup display information is not notified.
     *
     * @param observer Observer.
     * @return True if accepted.
     * @throws RemoteException Service connection error.
     */
    public boolean removeObserver(@NonNull IPopupObserver observer) throws RemoteException {
        boolean ret = false;

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_REMOVEOBSERVER_START)
                .put(Process.myUid()).put(Process.myPid())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        if (sService == null) {
            throw new RemoteException(SERVICE_NULL);
        }

        if (observer == null) {
            throw new IllegalArgumentException("observer is null.");
        }

        synchronized (mLock) {
            try {
                ret = sService.removeObserver(observer);
            } catch (RemoteException e) {
                e.printStackTrace();
                throw e;
            }
        }

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_REMOVEOBSERVER_END)
                .put(Process.myUid()).put(Process.myPid())
                .put(ret)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        return ret;
    }

    /**
     * Checked.
     * Must be set the ResourceID of View that be extended
     * android.widget.CompoundButton as below:
     *  ・CheckBox
     *  ・RadioButton
     *  ・etc…
     *
     * If set the ResourceID of View that not be extended from
     * android.widget.CompoundButton, always return false.
     *
     * @param resourceId id Resource ID of a View that be extended from
     *                      android.widget.CompoundButton.
     * @return isChecked
     * @throws RemoteException remote exception
     */
    public boolean isChecked(int resourceId) throws RemoteException {
        boolean ret = false;

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_ISCHECKED_START)
                .put(Process.myUid()).put(Process.myPid())
                .put(resourceId)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        if (sService == null) {
            throw new RemoteException(SERVICE_NULL);
        }

        synchronized (mLock) {
            try {
                ret = sService.isChecked(resourceId);
            } catch (RemoteException e) {
                e.printStackTrace();
                throw e;
            }
        }

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_ISCHECKED_END)
                .put(Process.myUid()).put(Process.myPid())
                .put(ret)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        return ret;
    }

    /**
     * Create intent, stored sequential number, and returned intent.
     *
     * Extras (key: "IntentNumber", value: sequential number) is stored in
     * the created Intent. Do not rewrite this in App.
     *
     * @return intent
     */
    public synchronized Intent createIntent() {
        Intent intent = new Intent();
        if (mIntentNumber == Integer.MAX_VALUE) {
            mIntentNumber = 0;
        }
        intent.putExtra(INTENT_NUMBER, mIntentNumber);
        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_CREATEINTENT)
                .put(Process.myUid()).put(Process.myPid())
                .put(mIntentNumber)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end
        mIntentNumber++;
        return intent;
    }

    /**
     * Registration of intent and reception number.
     *
     * @param intent        Intent created with createIntent().
     * @param receiptNumber Receipt number returned at the time of show request.
     * @return registered
     *         true: registration successful
     *         false: registration failure
     */
    public synchronized boolean registerIntent(Intent intent, int receiptNumber) {
        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_REGISTERINTENT_START)
                .put(Process.myUid()).put(Process.myPid())
                .put(receiptNumber)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        final boolean ret = (intent != null);
        final int intentNumber;
        if (ret) {
            intentNumber = intent.getIntExtra(INTENT_NUMBER, -1);
            mIntentMap.put(intentNumber, receiptNumber);
        } else {
            intentNumber = -1;
        }

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_REGISTERINTENT_END)
                .put(Process.myUid()).put(Process.myPid())
                .put(ret)
                .put(intentNumber)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end
        return ret;
    }

    /**
     * Multiple registration of intent and receipt number.
     *
     * @param intents       List of Intents created by createIntent().
     * @param receiptNumber The receipt number returned at the time of show request.
     * @return registered
     *         true: registration successful
     *         false: registration failure
     */
    public synchronized boolean registerIntent(List<Intent> intents, int receiptNumber) {
        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_REGISTERINTENT_ARRAY_START)
                .put(Process.myUid()).put(Process.myPid())
                .put(receiptNumber)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        final int[] intentNumberArray = new int[5];
        int intentNumberArrayIndex = 0;
        final boolean ret = (intents != null) && (!intents.isEmpty());
        if (ret) {
            for (Intent intent : intents) {
                int intentNumber = intent.getIntExtra(INTENT_NUMBER, -1);
                mIntentMap.put(intentNumber, receiptNumber);
                if (intentNumberArrayIndex < intentNumberArray.length) {
                    intentNumberArray[intentNumberArrayIndex++] = intentNumber;
                }
            }
        }
        for (int i = intentNumberArrayIndex; i < intentNumberArray.length; i++) {
            intentNumberArray[i] = -1;
        }

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_REGISTERINTENT_ARRAY_END)
                .put(Process.myUid()).put(Process.myPid())
                .put(ret)
                .put(intentNumberArray[0]).put(intentNumberArray[1]).put(intentNumberArray[2])
                .put(intentNumberArray[3]).put(intentNumberArray[4])
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end
        return ret;
    }

    /**
     * Get receipt number.
     *
     * Acquire the receipt number from Intent. Must be sure to call
     * the registerIntent() and register Intent in advance.
     *
     * @param intent The Intent linked to the target control popup.
     * @return number receiptNumber
     */
    public synchronized int getReceiptNumber(Intent intent) {
        int intentNumber = intent.getIntExtra(INTENT_NUMBER, -1);
        Integer value = mIntentMap.get(intentNumber);
        if (value == null) {
            value = -1;
        }

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPM_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PM_GET_RECEIPT_NUMBER)
                .put(Process.myUid()).put(Process.myPid())
                .put(value)
                .put(intentNumber)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        return value;
    }

    private synchronized boolean unregisterIntent(int receiptNumber) {
        Iterator<Map.Entry<Integer, Integer>> iterator = mIntentMap.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, Integer> e = iterator.next();
            if (e.getValue() == receiptNumber) {
                iterator.remove();
            }
        }
        return true;
    }
}
