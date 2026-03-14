/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice;

import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyServiceLibLog.EIKM;

import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyServiceLibLog.LogID;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.List;

/** ExternalInputKeyManager. */
public class ExternalInputKeyManager {

    private static final String TAG = "ExternalInputKeyManager";
    private static IExternalInputKeyService sService;

    private ExternalInputKeyManager() {
        ExternalInputKeyServiceLibLog.initialize();
    }

    /**
     * This static inner class contain singleton instance of ExternalInputKeyManager. It allows
     * avoid to use any synchronization construct in getInstance() method.
     */
    private static class SingletonHolder {
        private static final ExternalInputKeyManager sInstance = new ExternalInputKeyManager();
    }
    /**
     * This method is entry point to get instance of ExternalInputKeyManager.
     *
     * @return ExternalInputKeyManager instance.
     */
    public static ExternalInputKeyManager getInstance() {
        return SingletonHolder.sInstance;
    }

    /**
     * This method sets binder interface to ExternalInputKeyService.
     *
     * @param binder This is binder interface to ExternalInputKeyService.
     * @return Nothing.
     */
    public static void setBinder(IBinder binder) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_setBinder);
        sService = IExternalInputKeyService.Stub.asInterface(binder);
        if (sService == null) {
            throw new IllegalStateException("Failed to find IExternalInputKeyService");
        }
    }

    /**
     * This method wraps suspendKeyEventsNotification method from ExternalInputKeyService.
     *
     * @param key This is an integer representation for a key.
     * @return Error code.
     */
    public int suspendKeyEventsNotification(int key) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SuspendKeyEventsNotification);
        int result = Error.ERR_FAILED;
        try {
            result = sService.suspendKeyEventsNotification(key);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_SuspendKeyEventsNotification_Exception,
                    ec.toString());
        }
        MLog.d(
                EIKM,
                LogID.ExternalInputKeyServiceManager_SuspendKeyEventsNotification_Result,
                result);
        return result;
    }

    /**
     * This method wraps suspendKeyEventsNotificationList method from ExternalInputKeyService.
     *
     * @param keys This is a list of integer values for keys.
     * @return Error code.
     */
    public int suspendKeyEventsNotificationList(List<Integer> keys) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SuspendKeyEventsNotificationList);
        int result = Error.ERR_FAILED;
        int[] keyList = keys.stream().mapToInt(Integer::intValue).toArray();
        try {
            result = sService.suspendKeyEventsNotificationList(keyList);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_SuspendKeyEventsNotificationList_Exception,
                    ec.toString());
        }
        MLog.d(
                EIKM,
                LogID.ExternalInputKeyServiceManager_SuspendKeyEventsNotification_Result,
                result);
        return result;
    }

    /**
     * This method wraps subscribeMonitorAllKeys method from ExternalInputKeyService. This is a
     * subscription the Monitor listener for all possible keys from EKey. Key information can be
     * retrieved using IExternalInputKeyServiceListener#onKeyCB(in int key, in int value, in int
     * priority). When the notified key is not regular subscribed(subscribeKeyList or
     * subscribeKeyPress) by anyone, As a priority, "0" value of default is filled.
     *
     * @param listener The listener interface for monitoring keys
     * @return Error code.
     */
    public int subscribeMonitorAllKeys(IExternalInputKeyServiceListener listener) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SubscribeMonitorAllKeys);
        int result = Error.ERR_FAILED;
        try {
            result = sService.subscribeMonitorAllKeys(listener);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_SubscribeMonitorAllKeys_Exception,
                    ec.toString());
        }
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SubscribeMonitorAllKeys_Result, result);
        return result;
    }

    /**
     * This method wraps subscribeKeyPress method from ExternalInputKeyService.
     *
     * @param keyPrioPair This is representation of a key object.
     * @param listener Interface of a button press type
     * @return Error code.
     */
    public int subscribeKeyPress(
            KeyPriorityPair keyPrioPair, IExternalInputKeyServiceListener listener) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SubscribeKeyPress);
        int result = Error.ERR_FAILED;
        try {
            result = sService.subscribeKeyPress(keyPrioPair, listener);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_SubscribeKeyPress_Exception,
                    ec.toString());
        }
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SubscribeKeyPress_Result, result);
        return result;
    }

    /**
     * This method wraps subscribeKeyLongPress method from ExternalInputKeyService.
     *
     * @param key This is a key code.
     * @param listener Interface of a button press type
     * @return Error code.
     */
    public int subscribeKeyLongPress(int key, IExternalInputKeyServiceListener listener) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SubscribeKeyLongPress);
        int result = Error.ERR_FAILED;
        try {
            result = sService.subscribeKeyLongPress(key, listener);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_SubscribeKeyLongPress_Exception,
                    ec.toString());
        }
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SubscribeKeyLongPress_Result, result);
        return result;
    }

    /**
     * Subscribe listener to short press key event
     *
     * @param key key
     * @param listener key event listener
     * @return subscription result
     */
    public int subscribeKeyShortPress(int key, IExternalInputKeyServiceListener listener) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SubscribeKeyShortPress);
        int result;
        try {
            result = sService.subscribeKeyShortPress(key, listener);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_SubscribeKeyShortPress_Exception,
                    ec.toString());
            result = Error.ERR_FAILED;
        }
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SubscribeKeyShortPress_Result, result);
        return result;
    }

    /**
     * Subscribe listener to monitor key event. This is a subscription the Monitor listener to a
     * specific key. Key information can be retrieved using IExternalInputKeyServiceListener#onKeyCB
     * (in int key, in int value, in int priority). When the notified key is not regular subscribed
     * (subscribeKeyList or subscribeKeyPress) by anyone, As a priority, "0" value of default is
     * filled.
     *
     * @param key This is an integer representation for a key.
     * @param listener The listener interface for monitoring key
     * @return Error code.
     */
    public int subscribeMonitorKey(int key, IExternalInputKeyServiceListener listener) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SubscribeMonitorKey);
        int result;
        try {
            result = sService.subscribeMonitorKey(key, listener);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_SubscribeMonitorKey_Exception,
                    ec.toString());
            result = Error.ERR_FAILED;
        }
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SubscribeMonitorKey_Result, result);
        return result;
    }

    /**
     * This method wraps subscribeKeyList method from ExternalInputKeyService.
     *
     * @param keyPrioList This is list of KeyPriorityPair objects.
     * @param listener Interface of a button press type
     * @return Error code.
     */
    public int subscribeKeyList(
            List<KeyPriorityPair> keyPrioList, IExternalInputKeyServiceListener listener) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SubscribeKeyList);
        int result = Error.ERR_FAILED;
        try {
            result = sService.subscribeKeyList(keyPrioList, listener);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_SubscribeKeyList_Exception,
                    ec.toString());
        }
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SubscribeKeyList_Result, result);
        return result;
    }

    /**
     * This method wraps subscribeMonitorKeyList method from ExternalInputKeyService. This is a
     * subscription the Monitor listener to keys from a specific list of keys. Key information can
     * be retrieved using IExternalInputKeyServiceListener#onKeyCB(in int key, in int value, in int
     * priority). When the notified key is not regular subscribed(subscribeKeyList or
     * subscribeKeyPress) by anyone, As a priority, "0" value of default is filled.
     *
     * @param keyList This is list of int objects.
     * @param listener The listener interface for monitoring keys
     * @return Error code.
     */
    public int subscribeMonitorKeyList(
            List<Integer> keyList, IExternalInputKeyServiceListener listener) {
        int[] keys = keyList.stream().mapToInt(Integer::intValue).toArray();
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SubscribeMonitorKeyList);
        int result = Error.ERR_FAILED;
        try {
            result = sService.subscribeMonitorKeyList(keys, listener);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_SubscribeMonitorKeyList_Exception,
                    ec.toString());
        }
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_SubscribeMonitorKeyList_Result, result);
        return result;
    }

    /**
     * This method wraps resumeKeyEventsNotification method from ExternalInputKeyService.
     *
     * @param key This is an integer representation for a key.
     * @return Error code.
     */
    public int resumeKeyEventsNotification(int key) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_ResumeKeyEventsNotification);
        int result = Error.ERR_FAILED;
        try {
            result = sService.resumeKeyEventsNotification(key);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_ResumeKeyEventsNotification_Exception,
                    ec.toString());
        }
        MLog.d(
                EIKM,
                LogID.ExternalInputKeyServiceManager_ResumeKeyEventsNotification_Result,
                result);
        return result;
    }

    /**
     * This method wraps resumeKeyEventsNotificationList method from ExternalInputKeyService.
     *
     * @param keys This is a list of integer values for keys.
     * @return Error code.
     */
    public int resumeKeyEventsNotificationList(List<Integer> keys) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_ResumeKeyEventsNotificationList);
        int result = Error.ERR_FAILED;
        int[] keyList = keys.stream().mapToInt(Integer::intValue).toArray();
        try {
            result = sService.resumeKeyEventsNotificationList(keyList);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_ResumeKeyEventsNotificationList_Exception,
                    ec.toString());
        }
        MLog.d(
                EIKM,
                LogID.ExternalInputKeyServiceManager_ResumeKeyEventsNotificationList_Result,
                result);
        return result;
    }

    /**
     * This method wraps unsubscribeMonitorAllKeys method from ExternalInputKeyService. This is an
     * unsubscribe the monitor listener from all keys from EKey.
     *
     * @param listener The listener interface for monitoring keys
     * @return Nothing.
     */
    public void unsubscribeMonitorAllKeys(IExternalInputKeyServiceListener listener) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_UnsubscribeMonitorAllKeys);
        try {
            sService.unsubscribeMonitorAllKeys(listener);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_UnsubscribeMonitorAllKeys_Exception,
                    ec.toString());
        }
    }

    /**
     * This method wrap unsubscribeKey method from ExternalInputKeyService.
     *
     * @param key This is key code.
     * @param listener Interface of a button press type
     * @return Nothing.
     */
    public void unsubscribeKeyPress(int key, IExternalInputKeyServiceListener listener) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_UnsubscribeKeyPress);
        try {
            sService.unsubscribeKeyPress(key, listener);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_UnsubscribeKeyPress_Exception,
                    ec.toString());
        }
    }

    /**
     * This method wraps unsubscribeKeyLongPress method from ExternalInputKeyService.
     *
     * @param key This is key code.
     * @param listener Interface of a button press type
     * @return Nothing.
     */
    public void unsubscribeKeyLongPress(int key, IExternalInputKeyServiceListener listener) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_UnsubscribeKeyLongPress);
        try {
            sService.unsubscribeKeyLongPress(key, listener);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_UnsubscribeKeyLongPress_Exception,
                    ec.toString());
        }
    }

    /**
     * Unsubscribe listener from short press key event
     *
     * @param key key
     * @param listener key event listener
     */
    public void unsubscribeKeyShortPress(int key, IExternalInputKeyServiceListener listener) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_UnsubscribeKeyShortPres);
        try {
            sService.unsubscribeKeyShortPress(key, listener);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_UnsubscribeKeyShortPres_Exception,
                    ec.toString());
        }
    }

    /**
     * Unsubscribe listener from monitor key event. This is an unsubscribe the monitor listener from
     * a specific key.
     *
     * @param key This is an integer representation for a key.
     * @param listener The listener interface for monitoring key
     */
    public void unsubscribeMonitorKey(int key, IExternalInputKeyServiceListener listener) {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_UnsubscribeMonitorKey);
        try {
            sService.unsubscribeMonitorKey(key, listener);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_UnsubscribeMonitorKey_Exception,
                    ec.toString());
        }
    }

    /**
     * This method wraps unsubscribeAllKeys method from ExternalInputKeyService.
     *
     * @return Nothing.
     */
    public void unsubscribeAllKeys() {
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_UnsubscribeAllKeys);
        try {
            sService.unsubscribeAllKeys();
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_UnsubscribeAllKeys_Exception,
                    ec.toString());
        }
    }

    /**
     * This method wraps unsubscribeMonitorKeyList method from ExternalInputKeyService. This is an
     * unsubscribe the monitor listener from a specific list of keys.
     *
     * @param keyList This is list of int objects.
     * @param listener The listener interface for monitoring keys
     * @return Nothing.
     */
    public void unsubscribeMonitorKeyList(
            List<Integer> keyList, IExternalInputKeyServiceListener listener) {
        int[] keys = keyList.stream().mapToInt(Integer::intValue).toArray();
        MLog.d(EIKM, LogID.ExternalInputKeyServiceManager_UnsubscribeMonitorKeyList);
        try {
            sService.unsubscribeMonitorKeyList(keys, listener);
        } catch (Exception ec) {
            MLog.w(
                    EIKM,
                    LogID.ExternalInputKeyServiceManager_UnsubscribeMonitorKeyList_Exception,
                    ec.toString());
        }
    }
}
