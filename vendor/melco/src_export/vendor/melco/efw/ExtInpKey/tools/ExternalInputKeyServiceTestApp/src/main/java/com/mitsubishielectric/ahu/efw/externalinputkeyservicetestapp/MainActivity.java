/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservicetestapp;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.support.v7.app.AppCompatActivity;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.extinpkeytestapp3.R;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    IBinder eikBinder = null;
    private Button mStartESMButton;
    private Button mAddKeyButton;
    private Button mClearKeyListButton;
    private Button mClearLogButton;

    private EditText mEditKeyCodeText;
    private EditText mEditKeyPrioText;

    private Button mSuspendKeyEventsNotificationRandButton;
    private Button mSuspendKeyEventsNotificationListButton;
    private Button mSubscribeMonitorAllKeysButton;
    private Button mSubscribeRandButton;
    private Button mSubscribeLongRandButton;
    private Button mSubscribeShortRandButton;
    private Button mSubscribeMonitorRandButton;
    private Button mSubscribeListButton;
    private Button mSubscribeMonitorListButton;

    private Button mResumeKeyEventsNotificationRandButton;
    private Button mResumeKeyEventsNotificationListButton;
    private Button mUnsubscribeMonitorAllKeysButton;
    private Button mUnsubscribeRandButton;
    private Button mUnsubscribeLongRandButton;
    private Button mUnsubscribeShortRandButton;
    private Button mUnsubscribeMonitorRandButton;
    private Button mUnsubscribeAllButton;
    private Button mUnsubscribeMonitorListButton;

    private ListView mAddedKeysListView;

    private ArrayList<KeyPriorityPair> mKeysList = new ArrayList<>();
    private List<Integer> mKeys = new ArrayList<>();

    private TextView mLogTextView;

    private Spinner mListenerList;

    private TextView mSelectedListenerText;

    private Logger mLogger;

    private Handler mListenerHandler =
            new Handler() {
                @Override
                public void handleMessage(Message msg) {
                    super.handleMessage(msg);
                    switch (msg.what) {
                        case ExternalInputKeyEventListener.KEY_PRESS_CB:
                            mLogger.log(
                                    "onKeyCB(key:"
                                            + msg.getData().getInt("key", -1)
                                            + " value:"
                                            + msg.getData().getInt("value", -1)
                                            + " priority:"
                                            + msg.getData().getInt("priority", -1)
                                            + ", listener:"
                                            + Integer.toHexString(
                                                    msg.getData().getInt("listenerId", -1))
                                            + ")");
                            break;
                        case ExternalInputKeyEventListener.KEY_LONG_PRESS_CB:
                            mLogger.log(
                                    "onKeyLongPressCB(key:"
                                            + msg.getData().getInt("key", -1)
                                            + ", listener:"
                                            + Integer.toHexString(
                                                    msg.getData().getInt("listenerId", -1))
                                            + ")");
                            break;
                        case ExternalInputKeyEventListener.KEY_SHORT_PRESS_CB:
                            mLogger.log(
                                    "onKeyShortPressCB(key:"
                                            + msg.getData().getInt("key", -1)
                                            + ", listener:"
                                            + Integer.toHexString(
                                                    msg.getData().getInt("listenerId", -1))
                                            + ")");
                            break;
                        default:
                            break;
                    }
                }
            };

    private int mSelectedListener = 0;
    private ArrayList<ExternalInputKeyEventListener> mListeners = new ArrayList<>();
    private ArrayAdapter mAddedKeysAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mLogTextView = findViewById(R.id.logger);
        mLogTextView.setMovementMethod(new ScrollingMovementMethod());
        mLogger = new Logger(mLogTextView);

        mListeners.add(new ExternalInputKeyEventListener(mListenerHandler));
        mListeners.add(new ExternalInputKeyEventListener(mListenerHandler));
        mListeners.add(new ExternalInputKeyEventListener(mListenerHandler));

        mEditKeyCodeText = findViewById(R.id.editRandKeyText);
        mEditKeyPrioText = findViewById(R.id.editRandPrioText);

        mStartESMButton = findViewById(R.id.startESMButton);

        mAddKeyButton = findViewById(R.id.addToListButton);

        mAddedKeysAdapter =
                new KeysAdapter(getApplicationContext(), R.layout.added_item, mKeysList);

        mAddedKeysListView = findViewById(R.id.addedKeysListView);
        mAddedKeysListView.setAdapter(mAddedKeysAdapter);

        mAddKeyButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        addKey();
                    }
                });

        mSuspendKeyEventsNotificationRandButton =
                findViewById(R.id.suspendKeyEventsNotificationRandButton);
        mSuspendKeyEventsNotificationListButton =
                findViewById(R.id.suspendKeyEventsNotificationListButton);
        mSubscribeMonitorAllKeysButton = findViewById(R.id.subscribeMonitorAllKeysButton);
        mSubscribeRandButton = findViewById(R.id.subscribeRandButton);
        mSubscribeLongRandButton = findViewById(R.id.subscribeLongRandButton);
        mSubscribeShortRandButton = findViewById(R.id.subscribeShortRandButton);
        mSubscribeMonitorRandButton = findViewById(R.id.subscribeMonitorRandButton);

        mResumeKeyEventsNotificationRandButton =
                findViewById(R.id.resumeKeyEventsNotificationRandButton);
        mResumeKeyEventsNotificationListButton =
                findViewById(R.id.resumeKeyEventsNotificationListButton);
        mUnsubscribeMonitorAllKeysButton = findViewById(R.id.unsubscribeMonitorAllKeysButton);
        mUnsubscribeRandButton = findViewById(R.id.unsubscribeRandButton);
        mUnsubscribeLongRandButton = findViewById(R.id.unsubscribeLongRandButton);
        mUnsubscribeShortRandButton = findViewById(R.id.unsubscribeShortRandButton);
        mUnsubscribeMonitorRandButton = findViewById(R.id.unsubscribeMonitorRandButton);

        mClearKeyListButton = findViewById(R.id.clearListButton);

        mSubscribeListButton = findViewById(R.id.subscribeListButton);
        mSubscribeMonitorListButton = findViewById(R.id.subscribeMonitorListButton);
        mUnsubscribeAllButton = findViewById(R.id.unsubscribeAllButton);
        mUnsubscribeMonitorListButton = findViewById(R.id.unsubscribeMonitorListButton);

        mClearLogButton = findViewById(R.id.clearLogButton);
        mSelectedListenerText = findViewById(R.id.selectedListener);
        mListenerList = findViewById(R.id.listenerList);

        ArrayAdapter<String> listenersAdapter =
                new ArrayAdapter<String>(
                        this, android.R.layout.simple_spinner_item, android.R.id.text1);
        listenersAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mListenerList.setAdapter(listenersAdapter);
        for (ExternalInputKeyEventListener ext : mListeners) {
            listenersAdapter.add("ID:" + Integer.toHexString(ext.getListenerId()));
        }

        listenersAdapter.notifyDataSetChanged();
        mListenerList.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parentView,
                            View selectedItemView,
                            int position,
                            long id) {
                        mSelectedListener = position;
                        mSelectedListenerText.setText(
                                mListenerList.getItemAtPosition(position).toString());
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parentView) {}
                });

        buttonsEnabled(false);

        mSuspendKeyEventsNotificationRandButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        int keyCode = Integer.valueOf(mEditKeyCodeText.getText().toString());
                        suspendKeyEventsNotification(keyCode);
                    }
                });

        mSuspendKeyEventsNotificationListButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        suspendKeyEventsNotificationList(mKeys);
                    }
                });

        mResumeKeyEventsNotificationRandButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        int keyCode = Integer.valueOf(mEditKeyCodeText.getText().toString());
                        resumeKeyEventsNotification(keyCode);
                    }
                });

        mResumeKeyEventsNotificationListButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        resumeKeyEventsNotificationList(mKeys);
                    }
                });
        mSubscribeMonitorAllKeysButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        subscribeMonitorAllKeys();
                    }
                });

        mSubscribeRandButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        int keyCode = Integer.valueOf(mEditKeyCodeText.getText().toString());
                        int keyPriority = Integer.valueOf(mEditKeyPrioText.getText().toString());
                        subscribeKeyPressCB(keyCode, keyPriority);
                    }
                });

        mSubscribeLongRandButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        int keyCode = Integer.valueOf(mEditKeyCodeText.getText().toString());
                        subscribeKeyLongPressCB(keyCode);
                    }
                });

        mSubscribeShortRandButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        int keyCode = Integer.valueOf(mEditKeyCodeText.getText().toString());
                        subscribeKeyShortPressCB(keyCode);
                    }
                });

        mSubscribeMonitorRandButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        int keyCode = Integer.valueOf(mEditKeyCodeText.getText().toString());
                        subscribeMonitorKey(keyCode);
                    }
                });

        mUnsubscribeMonitorAllKeysButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        unsubscribeMonitorAllKeys();
                    }
                });

        mUnsubscribeRandButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        int keyCode = Integer.valueOf(mEditKeyCodeText.getText().toString());
                        unsubscribeKeyPressCB(keyCode);
                    }
                });

        mUnsubscribeLongRandButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        int keyCode = Integer.valueOf(mEditKeyCodeText.getText().toString());
                        unsubscribeKeyLongPressCB(keyCode);
                    }
                });

        mUnsubscribeShortRandButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        int keyCode = Integer.valueOf(mEditKeyCodeText.getText().toString());
                        unsubscribeKeyShortPressCB(keyCode);
                    }
                });

        mUnsubscribeMonitorRandButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        int keyCode = Integer.valueOf(mEditKeyCodeText.getText().toString());
                        unsubscribeMonitorKey(keyCode);
                    }
                });

        mSubscribeListButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        subscribeKeyListCB(mKeysList);
                    }
                });

        mSubscribeMonitorListButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        subscribeMonitorKeyList(mKeys);
                    }
                });

        mUnsubscribeAllButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        unsubscribeAllKeys();
                    }
                });

        mUnsubscribeMonitorListButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        unsubscribeMonitorKeyList(mKeys);
                    }
                });

        mStartESMButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        connectToEsm();
                    }
                });

        mClearKeyListButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        mKeysList.clear();
                        mKeys.clear();
                        mAddedKeysAdapter.notifyDataSetChanged();
                    }
                });

        mClearLogButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        mLogTextView.setText("");
                    }
                });
    }

    public static void hideKeyboard(Activity activity) {
        InputMethodManager imm =
                (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        View view = activity.getCurrentFocus();
        if (view == null) {
            view = new View(activity);
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    public void buttonsEnabled(boolean enabled) {
        mSuspendKeyEventsNotificationRandButton.setEnabled(enabled);
        mSuspendKeyEventsNotificationListButton.setEnabled(enabled);
        mSubscribeMonitorAllKeysButton.setEnabled(enabled);
        mSubscribeRandButton.setEnabled(enabled);
        mSubscribeLongRandButton.setEnabled(enabled);
        mSubscribeShortRandButton.setEnabled(enabled);
        mSubscribeMonitorRandButton.setEnabled(enabled);
        mSubscribeListButton.setEnabled(enabled);
        mSubscribeMonitorListButton.setEnabled(enabled);
        mResumeKeyEventsNotificationRandButton.setEnabled(enabled);
        mResumeKeyEventsNotificationListButton.setEnabled(enabled);
        mUnsubscribeRandButton.setEnabled(enabled);
        mUnsubscribeLongRandButton.setEnabled(enabled);
        mUnsubscribeShortRandButton.setEnabled(enabled);
        mUnsubscribeMonitorRandButton.setEnabled(enabled);
        mSubscribeListButton.setEnabled(enabled);
        mUnsubscribeAllButton.setEnabled(enabled);
        mUnsubscribeMonitorAllKeysButton.setEnabled(enabled);
        mUnsubscribeMonitorListButton.setEnabled(enabled);
        mAddKeyButton.setEnabled(enabled);
        mClearKeyListButton.setEnabled(enabled);
    }

    private void connectToEsm() {
        ServiceConnection sConn;
        Intent intent;
        intent = new Intent();
        intent.setClassName(
                "com.mitsubishielectric.ahu.efw.extendedservicemanager",
                "com.mitsubishielectric.ahu.efw.extendedservicemanager.ExtSrvMngService");
        sConn =
                new ServiceConnection() {
                    public void onServiceConnected(ComponentName name, IBinder binder) {
                        mLogger.log("Connected to ESM service");
                        if (binder == null) {
                            mLogger.log("ESM binder is null");
                        } else {
                            ExtSrvManager.setBinder(binder);
                            setupService();
                        }
                    }

                    public void onServiceDisconnected(ComponentName name) {
                        mLogger.log("Disconnected from ESM service");
                        buttonsEnabled(false);
                        mStartESMButton.setEnabled(true);
                    }
                };
        bindService(intent, sConn, BIND_AUTO_CREATE);
    }

    private void setupService() {
        eikBinder = ExtSrvManager.getInstance().getService(Const.EXTERNAL_INPUT_KEY_SERVICE);
        if (eikBinder != null) {
            ExternalInputKeyManager.setBinder(eikBinder);
            buttonsEnabled(true);
            mStartESMButton.setEnabled(false);
            mLogger.log("Connected to ExternalInputKeyService");
        } else {
            mLogger.log("Connection to ExternalInputKeyService failed");
        }
    }

    private void addKey() {
        if (!mEditKeyCodeText.getText().toString().isEmpty()
                || !mEditKeyPrioText.getText().toString().isEmpty()) {
            int keyCode = Integer.valueOf(mEditKeyCodeText.getText().toString());
            int keyPrio = Integer.valueOf(mEditKeyPrioText.getText().toString());
            KeyPriorityPair kPair = new KeyPriorityPair(keyCode, keyPrio);
            mLogger.log(
                    "Add key with Key Code: "
                            + String.valueOf(keyCode)
                            + " and Key Priority"
                            + String.valueOf(keyPrio));
            mKeysList.add(kPair);
            mKeys.add(keyCode);
            mAddedKeysAdapter.notifyDataSetChanged();
            hideKeyboard(this);
        } else {
            mLogger.log("Fields are empty!; \n");
        }
    }

    private void suspendKeyEventsNotification(int key) {
        if (eikBinder != null) {
            int result = ExternalInputKeyManager.getInstance().suspendKeyEventsNotification(key);
            mLogger.log(
                    "suspendKeyEventsNotification(key: "
                            + String.valueOf(key)
                            + ") ret: "
                            + result);
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void suspendKeyEventsNotificationList(List<Integer> keys) {
        if (eikBinder != null) {
            int result =
                    ExternalInputKeyManager.getInstance().suspendKeyEventsNotificationList(keys);
            mLogger.log(
                    "suspendKeyEventsNotificationList(keys count:"
                            + keys.size()
                            + ") ret:"
                            + result);
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void subscribeMonitorAllKeys() {
        if (eikBinder != null) {
            int result =
                    ExternalInputKeyManager.getInstance()
                            .subscribeMonitorAllKeys(
                                    mListeners
                                            .get(mSelectedListener)
                                            .getExternalInputKeyServiceListener());
            mLogger.log(
                    "subscribeMonitorAllKeys(listener:"
                            + Integer.toHexString(mListeners.get(mSelectedListener).getListenerId())
                            + ") ret:"
                            + result);
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void subscribeKeyPressCB(int key, int keyPrio) {
        if (eikBinder != null) {
            KeyPriorityPair keyPrioPair = new KeyPriorityPair(key, keyPrio);
            int result =
                    ExternalInputKeyManager.getInstance()
                            .subscribeKeyPress(
                                    keyPrioPair,
                                    mListeners
                                            .get(mSelectedListener)
                                            .getExternalInputKeyServiceListener());
            mLogger.log(
                    "subscribe(key:"
                            + String.valueOf(key)
                            + ", priority:"
                            + String.valueOf(keyPrio)
                            + ", listener:"
                            + Integer.toHexString(mListeners.get(mSelectedListener).getListenerId())
                            + ") ret:"
                            + result);
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void subscribeKeyLongPressCB(int key) {
        if (eikBinder != null) {
            int result =
                    ExternalInputKeyManager.getInstance()
                            .subscribeKeyLongPress(
                                    key,
                                    mListeners
                                            .get(mSelectedListener)
                                            .getExternalInputKeyServiceListener());
            mLogger.log(
                    "subscribeLongPress(key:"
                            + String.valueOf(key)
                            + ", listener:"
                            + Integer.toHexString(mListeners.get(mSelectedListener).getListenerId())
                            + ") ret:"
                            + result);
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void subscribeKeyShortPressCB(int key) {
        if (eikBinder != null) {
            int result =
                    ExternalInputKeyManager.getInstance()
                            .subscribeKeyShortPress(
                                    key,
                                    mListeners
                                            .get(mSelectedListener)
                                            .getExternalInputKeyServiceListener());
            mLogger.log(
                    "subscribeShortPress(key:"
                            + String.valueOf(key)
                            + ", listener:"
                            + Integer.toHexString(mListeners.get(mSelectedListener).getListenerId())
                            + ") ret:"
                            + result);
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void subscribeMonitorKey(int key) {
        if (eikBinder != null) {
            int result =
                    ExternalInputKeyManager.getInstance()
                            .subscribeMonitorKey(
                                    key,
                                    mListeners
                                            .get(mSelectedListener)
                                            .getExternalInputKeyServiceListener());
            mLogger.log(
                    "subscribeMonitorKey(key:"
                            + String.valueOf(key)
                            + ", listener:"
                            + Integer.toHexString(mListeners.get(mSelectedListener).getListenerId())
                            + ") ret:"
                            + result);
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void subscribeKeyListCB(final List<KeyPriorityPair> addedKeysList) {
        if (eikBinder != null) {
            int result =
                    ExternalInputKeyManager.getInstance()
                            .subscribeKeyList(
                                    addedKeysList,
                                    mListeners
                                            .get(mSelectedListener)
                                            .getExternalInputKeyServiceListener());
            mLogger.log(
                    "subscribeKeyList(keys count:"
                            + addedKeysList.size()
                            + ", listener:"
                            + Integer.toHexString(mListeners.get(mSelectedListener).getListenerId())
                            + ") ret:"
                            + result);
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void subscribeMonitorKeyList(List<Integer> keys) {
        if (eikBinder != null) {
            int result =
                    ExternalInputKeyManager.getInstance()
                            .subscribeMonitorKeyList(
                                    keys,
                                    mListeners
                                            .get(mSelectedListener)
                                            .getExternalInputKeyServiceListener());
            mLogger.log("subscribeMonitorKeyList(keys count:" + keys.size() + ") ret:" + result);
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void resumeKeyEventsNotification(int key) {
        if (eikBinder != null) {
            int result = ExternalInputKeyManager.getInstance().resumeKeyEventsNotification(key);
            mLogger.log(
                    "resumeKeyEventsNotification(key: " + String.valueOf(key) + ") ret: " + result);
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void resumeKeyEventsNotificationList(List<Integer> keys) {
        if (eikBinder != null) {
            int result =
                    ExternalInputKeyManager.getInstance().resumeKeyEventsNotificationList(keys);
            mLogger.log(
                    "resumeKeyEventsNotificationList(keys count:"
                            + keys.size()
                            + ") ret:"
                            + result);
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void unsubscribeMonitorAllKeys() {
        if (eikBinder != null) {
            ExternalInputKeyManager.getInstance()
                    .unsubscribeMonitorAllKeys(
                            mListeners.get(mSelectedListener).getExternalInputKeyServiceListener());
            mLogger.log("unsubscribeMonitorAllKeys()");
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void unsubscribeKeyPressCB(int key) {
        if (eikBinder != null) {
            ExternalInputKeyManager.getInstance()
                    .unsubscribeKeyPress(
                            key,
                            mListeners.get(mSelectedListener).getExternalInputKeyServiceListener());
            mLogger.log(
                    "unsubscribeKey(key:"
                            + String.valueOf(key)
                            + ", listener:"
                            + Integer.toHexString(mListeners.get(mSelectedListener).getListenerId())
                            + ")");
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void unsubscribeKeyLongPressCB(int key) {
        if (eikBinder != null) {
            ExternalInputKeyManager.getInstance()
                    .unsubscribeKeyLongPress(
                            key,
                            mListeners.get(mSelectedListener).getExternalInputKeyServiceListener());
            mLogger.log(
                    "unsubscribeLong(key:"
                            + String.valueOf(key)
                            + ", listener:"
                            + Integer.toHexString(mListeners.get(mSelectedListener).getListenerId())
                            + ")");
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void unsubscribeKeyShortPressCB(int key) {
        if (eikBinder != null) {
            ExternalInputKeyManager.getInstance()
                    .unsubscribeKeyShortPress(
                            key,
                            mListeners.get(mSelectedListener).getExternalInputKeyServiceListener());
            mLogger.log(
                    "unsubscribeShort(key:"
                            + String.valueOf(key)
                            + ", listener:"
                            + Integer.toHexString(mListeners.get(mSelectedListener).getListenerId())
                            + ")");
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void unsubscribeMonitorKey(int key) {
        if (eikBinder != null) {
            ExternalInputKeyManager.getInstance()
                    .unsubscribeMonitorKey(
                            key,
                            mListeners.get(mSelectedListener).getExternalInputKeyServiceListener());
            mLogger.log(
                    "unsubscribeMonitorKey(key:"
                            + String.valueOf(key)
                            + ", listener:"
                            + Integer.toHexString(mListeners.get(mSelectedListener).getListenerId())
                            + ")");
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void unsubscribeAllKeys() {
        if (eikBinder != null) {
            ExternalInputKeyManager.getInstance().unsubscribeAllKeys();
            mLogger.log("unsubscribeAllKeys()");
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }

    private void unsubscribeMonitorKeyList(List<Integer> keys) {
        if (eikBinder != null) {
            ExternalInputKeyManager.getInstance()
                    .unsubscribeMonitorKeyList(
                            keys,
                            mListeners.get(mSelectedListener).getExternalInputKeyServiceListener());
            mLogger.log("unsubscribeMonitorKeyList(keys count:" + keys.size());
        } else {
            mLogger.log("Connection to ExternalInputKeyService not established");
        }
        hideKeyboard(this);
    }
}
