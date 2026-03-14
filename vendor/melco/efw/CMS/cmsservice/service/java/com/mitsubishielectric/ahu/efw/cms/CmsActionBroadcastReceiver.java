/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsActionBroadcastReceiverEnum;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.CMS_ACTION_BROADCAST_RECEIVER;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.LogCatTags.TAG_CMSPUBLIC;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_AP_STATE_FAILED;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbManager;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

/**
 * This receiver handles system events and triggers connection managements service operations which
 * depend on system intents in a long term.
 *
 * <p>e.g. Discovery cannot be started while bluetooth adapter is disable. So we have to enable
 * adapter and try to start discovery after <code>BluetoothAdapter.ACTION_STATE_CHANGED</code>
 * intent is received.
 *
 * <p>Object of this class will be used in different threads so before adding new actions lock must
 * be occurred and synchronized. See {@link #getLock()}
 */
public class CmsActionBroadcastReceiver extends BroadcastReceiver {

    private static final LogdogCMS mLogdogEvent = new LogdogCMSImpl(CMS_ACTION_BROADCAST_RECEIVER);

    private static final LogCMS mLog =
            new LogCMS(CmsActionBroadcastReceiver.class.getSimpleName(), TAG_CMSPUBLIC);

    /** Lock for synchronizing this receiver */
    private final Object mLock = new Object();

    /**
     * Event for actions which should be triggered when bluetooth adapter is switched to enable
     * state.
     */
    protected static final String BLUETOOTH_ENABLED = "BLUETOOTH_ENABLED_EVENT";

    /**
     * Event for actions which should be triggered when bluetooth adapter is switched to disable
     * state.
     */
    protected static final String BLUETOOTH_DISABLED = "BLUETOOTH_DISABLED_EVENT";

    /** Event for actions which should be triggered when Wi-Fi hotspot state changed */
    protected static final String WIFI_AP_STATE_CHANGED = "WIFI_AP_STATE_CHANGED_ACTION";

    /**
     * Event for actions which should be triggered when WiFi adapter is switched to enabled state.
     */
    protected static final String WIFI_ENABLED = "WIFI_ENABLED_EVENT";

    /**
     * Event for actions which should be triggered when WiFi adapter is switched to disabled state.
     */
    protected static final String WIFI_DISABLED = "WIFI_DISABLED_EVENT";

    /**
     * Map with actions which should be in according to events. e.g. {@link #WIFI_AP_STATE_CHANGED}
     */
    private final Map<Object, List<Consumer<Intent>>> mEventToActions = new ArrayMap<>();

    /** Used to process post action with delays */
    private final Handler mHandler = new Handler();

    /** Contains bluetooth MAC address for filtering devices diring bonding */
    private String mValidPairingMacAddress;

    /** Local intent queue. Used to avoid freezing UI thread during local synchronization locks. */
    private ExecutorService mExecutor;

    public CmsActionBroadcastReceiver(@NonNull ICmsContext ctx) {
        mExecutor =
                ctx.getSingleThreadExecutorByName(
                        ConnectionManagementService.CMS_ACTION_RECEIVER_EXECUTOR);
    }

    /** Prepare IntentFileter for registering CmsActionBroadcastReceiver */
    @NonNull
    protected static IntentFilter getFilter() {
        mLogdogEvent.m(
                CmsActionBroadcastReceiverEnum.GET_FILTER,
                CmsActionBroadcastReceiverEnum.GET_FILTER.ordinal());
        mLog.d("call getFilter()");
        IntentFilter result = new IntentFilter();
        result.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        result.addAction(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        result.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        result.addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        result.addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED);
        return result;
    }

    /** @see {@link BroadcastReceiver#onReceive(Context, Intent)} */
    @Override
    public void onReceive(@NonNull Context context, @NonNull Intent intent) {
        mLogdogEvent.m(CmsActionBroadcastReceiverEnum.ON_RECEIVE, context, intent);
        int apState = intent.getIntExtra(WifiManager.EXTRA_WIFI_AP_STATE, WIFI_AP_STATE_FAILED);
        if (WifiManager.WIFI_AP_STATE_ENABLING != apState
                && WifiManager.WIFI_AP_STATE_DISABLING != apState) {
            mExecutor.submit(() -> handleIntent(intent));
        }
    }

    /**
     * Delayed processing intents from {@link #onReceive(Context, Intent)} calls
     *
     * @param intent
     */
    private void handleIntent(@NonNull Intent intent) {
        int methodNum = CmsActionBroadcastReceiverEnum.HANDLE_INTENT.ordinal();
        mLogdogEvent.m(CmsActionBroadcastReceiverEnum.HANDLE_INTENT, intent);
        mLog.d("call handleIntent(intent=" + intent + ")");
        String action = intent.getAction();

        synchronized (mLock) {
            if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)) {
                mLog.d("handleIntent if(BluetoothAdapter.ACTION_STATE_CHANGED)=true");
                mLogdogEvent.i(methodNum, "if(BluetoothAdapter.ACTION_STATE_CHANGED)=true");
                final int state =
                        intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                if (BluetoothAdapter.STATE_ON == state) {
                    mLog.d("handleIntent if(BluetoothAdapter.STATE_ON)=true");
                    mLogdogEvent.i(methodNum, "if(BluetoothAdapter.STATE_ON)=true");
                    runActions(BLUETOOTH_ENABLED, intent);
                } else if (BluetoothAdapter.STATE_OFF == state) {
                    mLog.d("handleIntent if(BluetoothAdapter.STATE_OFF)=true");
                    mLogdogEvent.i(methodNum, "if(BluetoothAdapter.STATE_OFF)=true");
                    runActions(BLUETOOTH_DISABLED, intent);
                } else {
                    mLogdogEvent.i(methodNum, "Unknown state: " + state);
                }
            } else if (WifiManager.WIFI_AP_STATE_CHANGED_ACTION.equals(action)) {
                mLog.d("handleIntent if(WifiManager.WIFI_AP_STATE_CHANGED_ACTION)=true");
                mLogdogEvent.i(methodNum, "if(WifiManager.WIFI_AP_STATE_CHANGED_ACTION)=true");
                runActions(WIFI_AP_STATE_CHANGED, intent);
            } else if (WifiManager.WIFI_STATE_CHANGED_ACTION.equals(action)) {
                mLog.d("handleIntent if(WifiManager.WIFI_STATE_CHANGED_ACTION)=true");
                mLogdogEvent.i(methodNum, "if(WifiManager.WIFI_STATE_CHANGED_ACTION)=true");
                final int state =
                        intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.ERROR);
                if (state == WifiManager.WIFI_STATE_DISABLED) {
                    mLog.d("handleIntent if(WifiManager.WIFI_STATE_DISABLED)=true");
                    mLogdogEvent.i(methodNum, "if(WifiManager.WIFI_STATE_DISABLED)=true");
                    runActions(WIFI_DISABLED, intent);
                } else if (state == WifiManager.WIFI_STATE_ENABLED) {
                    mLog.d("handleIntent if(WifiManager.WIFI_STATE_ENABLED)=true");
                    mLogdogEvent.i(methodNum, "if(WifiManager.WIFI_STATE_ENABLED)=true");
                    runActions(WIFI_ENABLED, intent);
                } else {
                    mLogdogEvent.i(methodNum, "Unknown state: " + state);
                }
            } else if (mValidPairingMacAddress != null
                    && BluetoothDevice.ACTION_BOND_STATE_CHANGED.equals(action)) {
                mLog.d(
                        "handleIntent if(mValidPairingMacAddress != null &&"
                                + " BluetoothDevice.ACTION_BOND_STATE_CHANGED)=true");
                mLogdogEvent.i(
                        methodNum,
                        "if(mValidPairingMacAddress != null &&"
                                + " BluetoothDevice.ACTION_BOND_STATE_CHANGED)=true");
                int bondState = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, -1);

                if (bondState == BluetoothDevice.BOND_BONDING) {
                    mLog.d("handleIntent if(bondState == BluetoothDevice.BOND_BONDING)=true");
                    mLogdogEvent.i(methodNum, "if(bondState == BluetoothDevice.BOND_BONDING)=true");
                    final BluetoothDevice device =
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                    if (!device.getAddress().equals(mValidPairingMacAddress)) {
                        mLog.d(
                                "handleIntent if(!device.getAddress().equals(mValidPairingMacAddress))=true");
                        mLogdogEvent.i(
                                methodNum,
                                "if(!device.getAddress().equals(mValidPairingMacAddress))=true");
                        device.cancelBondProcess();
                    }
                }
            } else if (UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(action)) {
                mLog.d("handleIntent if(UsbManager.ACTION_USB_DEVICE_ATTACHED)=true");
                mLogdogEvent.i(methodNum, "if(UsbManager.ACTION_USB_DEVICE_ATTACHED)=true");
                runActions(UsbManager.ACTION_USB_DEVICE_ATTACHED, intent);
            } else {
                mLogdogEvent.i(methodNum, "Unknown action: " + action);
            }
        }
    }

    /**
     * Return object for synchronization block during adding delayed actions
     *
     * @return lock object
     */
    @NonNull
    protected Object getLock() {
        int methodNum = CmsActionBroadcastReceiverEnum.GET_LOCK.ordinal();
        mLogdogEvent.m(CmsActionBroadcastReceiverEnum.GET_LOCK, methodNum);
        mLog.d("call getLock()");
        return mLock;
    }

    /**
     * Set pairing filter by bluetooth MAC address. If set <code>null</code> then filter will pass
     * all mac addresses for pairing.
     *
     * @param mac for filtering.
     */
    protected void setPairingFilter(@Nullable String mac) {
        mLogdogEvent.m(CmsActionBroadcastReceiverEnum.SET_PAIRING_FILTER, mac);
        mLog.d("call setPairingFilter(mac=" + mac + ")");
        mValidPairingMacAddress = mac;
    }

    /**
     * Get pairing filter bluetooth MAC address value.
     *
     * @return mValidPairingMacAddress for filtering.
     */
    @Nullable
    protected String getPairingFilter() {
        mLogdogEvent.m(CmsActionBroadcastReceiverEnum.GET_PAIRING_FILTER, mValidPairingMacAddress);
        mLog.d("call getPairingFilter(mac=" + mValidPairingMacAddress + ")");
        return mValidPairingMacAddress;
    }

    /**
     * Get the list of action which stored with a key.
     *
     * @param action is a key for stored actions.
     * @return non <code>null</code> value.
     */
    @NonNull
    protected List<Consumer<Intent>> getActionList(@NonNull String action) {
        mLogdogEvent.m(CmsActionBroadcastReceiverEnum.GET_ACTION_LIST, action);
        mLog.d("call getActionList(action=" + action + ")");
        synchronized (mEventToActions) {
            List<Consumer<Intent>> list =
                    mEventToActions.computeIfAbsent(action, key -> new ArrayList<>());
            mLog.d("return getActionList(size=" + list.size() + ")");
            return list;
        }
    }

    /**
     * Add an action into actions list which should be invoked if some event will happen.
     *
     * <p>For example a list of actions which should be invoked if ConnectionManagerService receives
     * intent about bluetooth state.
     *
     * @param action is a String key for stored actions.
     * @param consumer is a Runnable instance with instructions to be done.
     */
    protected void addAction(@NonNull String action, @NonNull Consumer<Intent> consumer) {
        mLogdogEvent.m(CmsActionBroadcastReceiverEnum.ADD_ACTION1, action);
        mLog.d("call addAction(action=" + action + ")");
        List<Consumer<Intent>> actionList = getActionList(action);
        synchronized (mEventToActions) {
            actionList.add(consumer);
        }
    }

    protected void addAction(
            @NonNull String action, @NonNull Consumer<Intent> consumer, int removeTimeoutInMs) {
        addAction(action, consumer);
        mHandler.postDelayed(() -> removeAction(action, consumer), removeTimeoutInMs);
    }

    protected void removeAction(@NonNull String action, @NonNull Consumer<Intent> consumer) {
        mLogdogEvent.m(CmsActionBroadcastReceiverEnum.REMOVE_ACTION, action);
        mLog.d("call removeAction(action=action" + action + ")");
        List<Consumer<Intent>> actionList = getActionList(action);
        synchronized (mEventToActions) {
            actionList.remove(consumer);
        }
    }

    /**
     * Run all action stored with an action key. List of the action will be cleared when the last
     * action is done.
     *
     * @param action is a key for stored actions.
     */
    private void runActions(@NonNull String action, @NonNull Intent intent) {
        mLogdogEvent.m(CmsActionBroadcastReceiverEnum.RUN_ACTIONS, action, intent);
        mLog.d("call runActions(action=" + action + ",intent=" + intent + ")");
        List<Consumer<Intent>> actionList = getActionList(action);
        synchronized (mEventToActions) {
            List<Consumer<Intent>> runList = new ArrayList<>(actionList);
            for (Consumer<Intent> r : runList) {
                r.accept(intent);
            }
            actionList.removeAll(runList);
        }
    }

    public void destroy() {
        mHandler.removeCallbacksAndMessages(null);
    }

    /**
     * This is consumer wrapper which will invoke #accept by timer if it was not invoked manually.
     *
     * <p><code>
     * ConsumerWithTimeout c = new ConsumerWithTimeout(intent -> someAction(intent));
     * pass(c);
     * c.start(TIMEOUT_IN_MS);
     * </code>
     */
    public static final class ConsumerWithTimeout implements Consumer<Intent> {

        private final Consumer<Intent> mConsumer;
        private final String mAction;
        private boolean mDone = false;

        public ConsumerWithTimeout(@NonNull String action, @NonNull Consumer<Intent> consumer) {
            mAction = action;
            mConsumer = consumer;
        }

        @Override
        public void accept(@NonNull Intent intent) {
            synchronized (mConsumer) {
                if (!mDone) {
                    mConsumer.accept(intent);
                    mDone = true;
                }
            }
        }

        public void start(
                int timeoutInMiliseconds,
                @NonNull Intent intent,
                @NonNull CmsActionBroadcastReceiver receiver) {
            new Thread(
                            () -> {
                                try {
                                    Thread.sleep(timeoutInMiliseconds);
                                } catch (InterruptedException ie) {
                                    mLogdogEvent.w(
                                            0,
                                            "Interrupted exception during ConsumerWithTimeout start "
                                                    + ie.getMessage());
                                    mLog.e(
                                            "Interrupted exception during ConsumerWithTimeout start",
                                            ie);
                                    Thread.currentThread().interrupt();
                                }

                                accept(intent);
                                receiver.removeAction(mAction, mConsumer);
                            })
                    .start();
        }

        @Override
        @NonNull
        public String toString() {
            return getClass().getSimpleName();
        }
    }
}
