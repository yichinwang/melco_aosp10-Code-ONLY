/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.common.fragment;

import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.util.Log;

import java.lang.reflect.InvocationTargetException;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

/**
 * Helper to register for and send broadcasts of Intents to local objects
 * within your process.  This is has a number of advantages over sending
 * global broadcasts with {@link android.content.Context#sendBroadcast}:
 * <ul>
 * <li> You know that the data you are broadcasting won't leave your app, so
 * don't need to worry about leaking private data.
 * <li> It is not possible for other applications to send these broadcasts to
 * your app, so you don't need to worry about having security holes they can
 * exploit.
 * <li> It is more efficient than sending a global broadcast through the
 * system.
 * </ul>
 */
public final class MeaaLocalBroadcastManager {

    private static final String TAG = MeaaLocalBroadcastManager.class.getSimpleName();
    /**
     * Used to track whether Log.isLoggable was enabled at reset time.
     */
    private static boolean sDisabledLog = !Log.isLoggable(TAG, Log.VERBOSE);

    /**
     * Broadcast the given intent to all interested BroadcastReceivers.  This
     * call is asynchronous; it returns immediately, and you will continue
     * executing while the receivers are run.
     *
     * @param androidLocalBroadcastManager {@link MeaaFragment#getLocalBroadcastManager()}
     * @param intent The Intent to broadcast; all receivers matching this
     *     Intent will receive the broadcast.
     *
     * @see #registerReceiver
     */
    public static final void sendBroadcast(Object androidLocalBroadcastManager, Intent intent) {
        Object localBroadcastManager = androidLocalBroadcastManager;
        if (localBroadcastManager != null) {
            try {
                localBroadcastManager.getClass().getMethod("sendBroadcast", Intent.class).invoke(localBroadcastManager, intent);
            } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException | NullPointerException e) {//NOSONAR
                printLog("Failed to start sendBroadcast", e);
            }
        } else {
            printLog("sendBroadcast, localBroadcastManager is null");
        }
    }

    /**
     * Register a receive for any local broadcasts that match the given IntentFilter.
     *
     * @param androidLocalBroadcastManager {@link MeaaFragment#getLocalBroadcastManager()}
     * @param receiver The BroadcastReceiver to handle the broadcast.
     * @param filter   Selects the Intent broadcasts to be received.
     * @see #unregisterReceiver
     */
    public static final void registerReceiver(Object androidLocalBroadcastManager, BroadcastReceiver receiver, IntentFilter filter) {
        Object localBroadcastManager = androidLocalBroadcastManager;
        if (localBroadcastManager != null) {
            try {
                localBroadcastManager.getClass().getMethod("registerReceiver", BroadcastReceiver.class,
                        IntentFilter.class).invoke(localBroadcastManager, receiver, filter);
            } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException | NullPointerException e) {//NOSONAR
                printLog("Failed to start registerReceiver", e);
            }
        } else {
            printLog("registerReceiver, localBroadcastManager is null");
        }
    }

    /**
     * Unregister a previously registered BroadcastReceiver.  <em>All</em>
     * filters that have been registered for this BroadcastReceiver will be
     * removed.
     *
     * @param androidLocalBroadcastManager {@link MeaaFragment#getLocalBroadcastManager()}
     * @param receiver The BroadcastReceiver to unregister.
     * @see #registerReceiver
     */
    public static final void unregisterReceiver(Object androidLocalBroadcastManager, BroadcastReceiver receiver) {
        Object localBroadcastManager = androidLocalBroadcastManager;
        if (localBroadcastManager != null) {
            try {
                localBroadcastManager.getClass().getMethod("unregisterReceiver", BroadcastReceiver.class).
                        invoke(localBroadcastManager, receiver);
            } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException | NullPointerException e) {//NOSONAR
                printLog("Failed to start unregisterReceiver", e);
            }
        } else {
            printLog("unregisterReceiver, localBroadcastManager is null");
        }
    }


    private static void printLog(String message) {
        if (sDisabledLog) {
            return;
        }
        Log.d(TAG, message);
    }

    private static void printLog(String message, Exception e) {
        if (sDisabledLog) {
            return;
        }
        Log.d(TAG, message, e);
    }
}
