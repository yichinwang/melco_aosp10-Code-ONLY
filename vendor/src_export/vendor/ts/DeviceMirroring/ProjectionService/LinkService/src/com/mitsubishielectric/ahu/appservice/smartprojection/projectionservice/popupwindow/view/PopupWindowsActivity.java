///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    PopupWindowsActivity.java
/// @brief   PopupWindowsActivity.java
/// @details Activity of showing popup window
/// @version 1.0
/// @author  Dening-Feng
/// @date    2019-08-12
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2019-08-12                  Dening-Feng                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst.PopupWindowType;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.R;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view.BaseFragment;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view.NoButtonLayoutFragment;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view.OneButtonLayoutFragment;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view.RequestBtPairFragment;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view.CarLifeConnectingFragment;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view.CarLifeOneButtonFragment;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view.CarLifeTwoButtonFragment;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view.CarLifeHelpFragment;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view.CarLifeThreeButtonFragment;

/**
 * PopupWindowsActivity is used for showing popup window.
 *
 * @author fengdn
 * @version 1.0
 */
public class PopupWindowsActivity extends Activity {
    private static final String TAG = PopupWindowsActivity.class.getSimpleName();

    private static final String DEVICE_MODE_KEY = "devmode";
    private static final String START_MODE_KEY = "startmode";
    private static final int START_MODE_LAUNCHER = 0;

    private DeviceMirrorDevice mDeviceMirrorDevice = null;
    private Object mLock = new Object();
    private Context mContext;
    private BaseFragment mFragment;
    private boolean mHasFragmentTimer = false;
    /**
     * It is used for 'help' fragment back to correct fragment.
     */
    private PopupWindowType mLastHelpFragmentType = PopupWindowType.POPUP_DEFAULT;

    private Handler mHandler = new Handler() {

        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case PopupWindowConst.MESSAGE_CHANGE_POPUP:
                    mHasFragmentTimer = false;
                    showPopupWindow((PopupWindowType)msg.obj);
                    break;
                case PopupWindowConst.MESSAGE_SHOW_EXIT_DIALOG:
                    //TODO: show exit dialog.
                    /*
                    CommonDialog.Builder builder = new CommonDialog.Builder(mContext);
                    builder.setTitle(R.string.exit);
                    builder.setMessage(R.string.exit_dialog_message);
                    builder.setPositiveButton(R.string.confirm, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                            finish();
                            LogUtil.debug(TAG, "exit popup window.");
                        }
                    });
                    builder.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                            LogUtil.debug(TAG, "exit dialog.");
                        }
                    });
                    CommonDialog dialog = builder.create();
                    dialog.setCanceledOnTouchOutside(false);
                    dialog.show();
                    Window window = dialog.getWindow();
                    window.setBackgroundDrawableResource(android.R.color.transparent);
                    WindowManager.LayoutParams lp = window.getAttributes();
                    lp.width = (int) getResources().getDimension(R.dimen.common_dialog_layout_width);
                    lp.height = (int) getResources().getDimension(R.dimen.common_dialog_layout_height);
                    window.setAttributes(lp);
                    */
                    break;
                case PopupWindowConst.MESSAGE_FINISH_ACTIVITY:
                    LogUtil.debug(TAG,"finish activity");
                    finish();
                    break;
                default:
                    break;
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        LogUtil.debug(TAG,"Lifecycle --- onCreate: " + this);
        setContentView(R.layout.popup_windows_main);
        mContext = this;
        initPopup();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        LogUtil.debug(TAG,"Lifecycle --- onNewIntent: " + this);
        setIntent(intent);
        super.onNewIntent(intent);
        initPopup();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LogUtil.debug(TAG,"Lifecycle --- onStart: " + this);
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        LogUtil.debug(TAG,"Lifecycle --- onRestart: " + this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        LogUtil.debug(TAG,"Lifecycle --- onResume: " + this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        LogUtil.debug(TAG,"Lifecycle --- onPause: " + this);
    }

    @Override
    protected void onStop() {
        super.onStop();
        LogUtil.debug(TAG,"Lifecycle --- onStop: " + this);
        mHandler.removeCallbacksAndMessages(null);
        mHandler = null;
        finish();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        LogUtil.debug(TAG,"Lifecycle --- onDestroy: " + this);
    }

    /**
     * Show popup window.
     *
     * @param popupType type of popup window.
     */
    private void showPopupWindow(PopupWindowType popupType) {
        LogUtil.info(TAG, "showPopupWindow --- popupType: " + popupType);
        if (popupType == PopupWindowType.POPUP_DEFAULT) {
            return;
        }
        if (popupType != PopupWindowType.CL_HELP) {
            if (mHandler != null) {
                if (mHandler.hasMessages(PopupWindowConst.MESSAGE_CHANGE_POPUP)) {
                    LogUtil.info(TAG, "showPopupWindow remove MESSAGE_CHANGE_POPUP");
                    mHandler.removeMessages(PopupWindowConst.MESSAGE_CHANGE_POPUP);
                }
            }
        }

        if (mFragment != null) {
            mFragment = null;
        }

        switch (popupType) {
            case AA_LOADING:
            case CP_LOADING:
                mFragment = new NoButtonLayoutFragment(popupType);
                break;
            case AA_FRX:
            case AA_TIME_OUT:
            case CP_TIME_OUT:
            case AA_CONNECT_FAILURE:
            case AA_CONNECT_SSL_FAILURE:
            case CP_CONNECT_FAILURE:
            case AA_USER_REFUSE:
            case AA_LOW_BATTERY:
            case AA_WIRELESS_NETWORK:
            case AA_USER_SWITCH_CAN_NOT_STARTED:
            case AA_USER_SWITCH_SECOND_FAILED:
            case AA_MD_AUTH_FAILED:
                mFragment = new OneButtonLayoutFragment(this, popupType);
                break;
            case CL_UNPLUG:
                mFragment = new CarLifeOneButtonFragment(this, popupType);
                finishAfterUnplugTimeout();
                break;
            case REQ_BT_PAIR:
                String deviceName = getIntent().getStringExtra(PopupWindowConst.BT_NAME_KEY);
                int pairCode = getIntent().getIntExtra(PopupWindowConst.BT_PIN_CODE_KEY, -1);
                LogUtil.debug(TAG,"Lifecycle --- deviceName: " + deviceName);
                LogUtil.debug(TAG,"Lifecycle --- pairCode: " + pairCode);
                mFragment = new RequestBtPairFragment(deviceName, pairCode);
                break;
            case CL_CONNECTING:
                mFragment = new CarLifeConnectingFragment();
                break;
            case CL_NO_DEVICE:
            case CL_CONNECT_FAILED:
            case CL_CONNECT_LOST:
                mLastHelpFragmentType = popupType;
                mFragment = new CarLifeThreeButtonFragment(this, popupType);
                break;
            case CL_CONNECT_HIGHER_SYSTEM:
                mLastHelpFragmentType = popupType;
                mFragment = new CarLifeTwoButtonFragment(this, popupType);
                break;
            case CL_HELP:
                mFragment = new CarLifeHelpFragment(this, mLastHelpFragmentType);
                break;
            case CL_PHONE_BACKGROUND:
                mFragment = new CarLifePhoneBackgroundFragment(this, popupType);
                break;
            default:
                break;
        }

        if (mFragment != null) {
            mFragment.setFragment();
            FragmentManager fragmentManager = getFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.replace(R.id.popup_fragment, mFragment);
            fragmentTransaction.commitAllowingStateLoss();
            changeToHelpAfterTimeout(popupType);
        }
    }

    /**
     * Set popup window type and show popup window.
     *
     */
    private void initPopup() {
        PopupWindowType popupWindowType = PopupWindowType.POPUP_DEFAULT;
        if (getIntent().getIntExtra(START_MODE_KEY, -1) == START_MODE_LAUNCHER) {
            DeviceMirrorDevice device = PopupWindowManager.getInstance().getLinkDevice();
            if (device != null && device.getStatus() == DeviceMirrorConst
                    .DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal()) {
                PopupWindowManager.getInstance().showProjection();
                finish();
            } else {
                // popupWindowType = PopupWindowType.CARLIFE_UNCONNECT;
            }
        } else {
            popupWindowType = (PopupWindowType)getIntent()
                .getSerializableExtra(PopupWindowConst.POPUP_TYPE_KEY);
        }
        mHasFragmentTimer = true;
        if (popupWindowType != null) {
            showPopupWindow(popupWindowType);
        }
    }

    /**
     * Change popup window.
     *
     * @param popupType type of popup window.
     */
    public void changePopupWindow(PopupWindowType popupType) {
        LogUtil.info(TAG, "changePopupWindow --- popupType: " + popupType);
        Message message = new Message();
        message.what = PopupWindowConst.MESSAGE_CHANGE_POPUP;
        message.obj = popupType;
        mHandler.sendMessageDelayed(message, PopupWindowConst.POST_DELAY_TIME);
    }

    /**
     * Show exit dialog.
     *
     */
    public void showExitDialog() {
        LogUtil.info(TAG, "showExitDialog");
        Message message = new Message();
        message.what = PopupWindowConst.MESSAGE_SHOW_EXIT_DIALOG;
        mHandler.sendMessageDelayed(message, PopupWindowConst.POST_DELAY_TIME);
    }

    /**
     * Change to help after 5s timeout.
     *
     * @param popupType type of popup window.
     */
    private void changeToHelpAfterTimeout(PopupWindowType popupType) {
        LogUtil.info(TAG, "changeToHelpAfterTimeout popupType " + popupType);
        if (popupType == PopupWindowType.CL_CONNECT_FAILED
                || popupType == PopupWindowType.CL_CONNECT_LOST
                || popupType == PopupWindowType.CL_CONNECT_HIGHER_SYSTEM) {
            LogUtil.info(TAG, "changeToHelpAfterTimeout mHasFragmentTimer " + mHasFragmentTimer);
            if (mHasFragmentTimer) {
                Message message = new Message();
                message.what = PopupWindowConst.MESSAGE_CHANGE_POPUP;
                message.obj = PopupWindowType.CL_HELP;
                if (mHandler != null) {
                    mHandler.sendMessageDelayed(message, PopupWindowConst.CARLIFE_POPUP_TIMEOUT);
                }
            }
        }
    }

    /**
     * Finish activity after 3s timeout.
     *
     */
    private void finishAfterUnplugTimeout() {
        LogUtil.info(TAG, "finishAfterUnplugTimeout");
        Message message = new Message();
        message.what = PopupWindowConst.MESSAGE_FINISH_ACTIVITY;
        if (mHandler != null) {
            mHandler.sendMessageDelayed(message, PopupWindowConst.CARLIFE_UNPLUG_POPUP_TIMEOUT);
        }
    }
}
