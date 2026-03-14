/**
 * @file EditNumberDialpadDialogFragment.java
 * @brief Fragment class used to show dialpad for editing numbers
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Aju P
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import static android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND;

import android.app.Dialog;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.ActionMode;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.CallBackgroundGrayOut;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.common.components.CustomSelectionActionModeCursor;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.FullscreenSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Objects;



/**
 * Fragment class used to show dialpad for editing numbers
 */
public class EditNumberDialpadDialogFragment extends DialogFragment implements View.OnClickListener,
        View.OnLongClickListener, View.OnTouchListener, IConnectionStatusListener,
        CallBackgroundGrayOut.BackgroundChangeListener, IRootUpdater, IProfileDetailsView,
        IDialogDismissListener, IContactInfoCloseDialogue {

    /**
     * Variable constant for numbers
     */
    private static final String NUMBER = "number";

    /**
     * Variable constant for call type
     */
    private static final String CALL_TYPE = "callType";

    /**
     * Variable constant for calling device.
     */
    private static final String CALLING_DEVICE = "calling_device";

    /**
     * instance of FragmentLog Log
     */
    private static FragmentLog sFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
            EditNumberDialpadDialogFragment.class.getSimpleName());
    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility
            = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * CountDownTimer instance for implementing long press on backspace button
     */
    private CountDownTimer mTimer = null;

    /**
     * Timer handler to keep a delay for starting delete in backspace press.
     */
    private Handler mTimerHandler = null;

    /**
     * Runnable task to delete in backspace press.
     */
    private Runnable mClearNumberRunnable;

    /**
     * Instance for context
     */
    private Context mContext;

    /**
     * variable used for showing grayout
     */
    private FrameLayout mIncomingCallBackgroundGrayout;

    /**
     * UI components
     */
    private Button mBtnDone;
    private View mView;
    private EditText mEditNumber;


    private LinearLayout mBtnContainerOne;
    private LinearLayout mBtnContainerTwo;
    private LinearLayout mBtnContainerThree;
    private LinearLayout mBtnContainerFour;
    private LinearLayout mBtnContainerFive;
    private LinearLayout mBtnContainerSix;
    private LinearLayout mBtnContainerSeven;
    private LinearLayout mBtnContainerEight;
    private LinearLayout mBtnContainerNine;
    private LinearLayout mBtnContainerZero;
    private LinearLayout mBtnContainerHash;
    private LinearLayout mBtnContainerStar;
    private LinearLayout mBtnContainerClear;
    private LinearLayout mBtnContainerClose;

    /**
     * Variable to store number
     */
    private String mNumber;
    /**
     * Variable to store call type
     */
    private int mCallType;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mIPhoneBookPresenter;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Variable to store Device address.
     */
    private String mDeviceId;

    /**
     * Instance of IPhonePresenter
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Instance of BaseActivityContext
     */
    private Context mBaseActivityContext;

    /**
     * @brief Method used to get the instance of EditNumberDialpadDialogFragment
     * @param number : default number
     * @param deviceId : represents the device id.
     * @return dialog : Return the sInstance value
     */
    public static EditNumberDialpadDialogFragment getInstance(String number, int callType, String deviceId) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putString(NUMBER, number);
        bundle.putInt(CALL_TYPE, callType);
        bundle.putString(CALLING_DEVICE, deviceId);
        EditNumberDialpadDialogFragment dialog = new EditNumberDialpadDialogFragment();
        dialog.setArguments(bundle);
        return dialog;
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        TraceLog.entryLog();
        sFragmentLog.logOnCreate();
        if (getArguments() != null && getArguments().containsKey(NUMBER)) {
            mNumber = (String) getArguments().get(NUMBER);
            mCallType = (int) getArguments().get(CALL_TYPE);
            mDeviceId = (String) getArguments().get(CALLING_DEVICE);
        }
        mIPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.EmergencyDialogTheme);
    }

    /**
     * @brief Method to handle menu bar and status bar visibility.
     */
    private void handleSystemMenuStatusVisibility() {
        TraceLog.entryLog();
        if (getDialog() != null && getDialog().getWindow() != null) {
            View decorView = Objects.requireNonNull(getDialog().getWindow()).getDecorView();
            if (decorView != null) {
                decorView.setSystemUiVisibility(
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                                | FLAG_DIM_BEHIND
                                | FullscreenSupport.MEAA_BARS_LOCK_FULLSCREEN);
            }
            WindowManager.LayoutParams layoutParams = getDialog().getWindow().getAttributes();
            layoutParams.dimAmount = PhoneHmiConstants.CONST_DIM_AMOUNT_VALUE;
            getDialog().getWindow().setAttributes(layoutParams);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.ENDDF_HSMSV_GET_DIALOG_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        super.onStart();
        TraceLog.entryLog();
        if (mScreenResolution != null) {
            int screenSize = mScreenResolution.getScreenSize();
            Dialog dialog = getDialog();
            if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                    || screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                if (dialog != null) {
                    int width = ViewGroup.LayoutParams.MATCH_PARENT;
                    int height = ViewGroup.LayoutParams.MATCH_PARENT;
                    dialog.getWindow().setLayout(width, height);
                    sLogUtility.info(PhoneHmiLogIds.EDIT_NUMBER_DIALPAD_DIALOG_FRAGMEMNT_FOR_TEN_POINT_TWO_FIVE);
                    WindowManager.LayoutParams p = getDialog().getWindow().getAttributes();
                    p.x = R.integer.dialog_fragment_xpos;
                    p.y = R.integer.dialog_fragment_ypos;
                    getDialog().getWindow().setAttributes(p);
                    setCancelable(false);

                } else {
                    sLogUtility.info(PhoneHmiLogIds.EDIT_NUMBER_DIALPAD_DIALOG_FRAGMEMNT_ON_RESUME_GET_DIALOG_IS_NULL);
                }
            } else {
                int width = ViewGroup.LayoutParams.MATCH_PARENT;
                int height = ViewGroup.LayoutParams.MATCH_PARENT;
                Objects.requireNonNull(dialog.getWindow()).setLayout(width, height);
                handleSystemMenuStatusVisibility();
            }
        } else {
            sLogUtility.info(PhoneHmiLogIds.EDIT_NUMBER_DIALPAD_DIALOG_FRAGMEMNT_SCREEN_RESOLUTION_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the
     *                           fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mView = inflater.inflate(R.layout.fragment_edit_number_dialpad, container);
        sFragmentLog.logOnCreateView();
        init();
        setNumber();
        mScreenResolution = ScreenResolution.getInstance(mContext);
        CallBackgroundGrayOut.getInstance().registerListener(this);
        mIPhoneBookPresenter.addConnectionListener(this);
        mDeviceDetailsPresenter.addProfileDeviceView(this);
        mPhoneFragmentPresenter.setDialogDismissListener(this);
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.setContactListFragmentWithConstantSearch(this);
        }
        TraceLog.exitLog();
        return mView;
    }

    /**
     * @brief This Overridden function is called to have the fragment is attached to the activity view.
     * @param context : activity context
     */
    @Override
    public void onAttach(Context context) {
        TraceLog.entryLog();
        mContext = context;
        super.onAttach(context);
        mBaseActivityContext = context;
        if (context instanceof BaseActivity) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid context");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment is onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        // CACDF-137355 : Fix for closing PU0351 (Emergency edit number popup) on clicking
        // phone menu icon
        sFragmentLog.logOnPause();
        closeDialog();
    }

    /**
     * @brief Overridden method used to set click listeners for Ui components.
     * @param view : Instance of View
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int id = view.getId();
        if (id == R.id.ll_edit_number_keypad_close) {
            closeDialog();
        } else if (id == R.id.btn_done) {
            handleDone();
        } else if (id == R.id.et_number) {
            int cursorPosition = mEditNumber.getSelectionStart();
            mEditNumber.setSelection(cursorPosition);
        } else if (id == R.id.button_one) {
            onItemClick(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_ONE);
        } else if (id == R.id.button_two) {
            onItemClick(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_TWO);
        } else if (id == R.id.button_three) {
            onItemClick(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_THREE);
        } else if (id == R.id.button_four) {
            onItemClick(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_FOUR);
        } else if (id == R.id.button_five) {
            onItemClick(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_FIVE);
        } else if (id == R.id.button_six) {
            onItemClick(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_SIX);
        } else if (id == R.id.button_seven) {
            onItemClick(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_SEVEN);
        } else if (id == R.id.button_eight) {
            onItemClick(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_EIGHT);
        } else if (id == R.id.button_nine) {
            onItemClick(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_NINE);
        } else if (id == R.id.button_zero) {
            onItemClick(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_ZERO);
        } else if (id == R.id.button_star) {
            onItemClick(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_STAR);
        } else if (id == R.id.button_hash) {
            onItemClick(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_HASH);
        } else {
            // Do Nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method used to set long click listeners for Ui components.
     * @param view : Instance of View.
     */
    @Override
    public boolean onLongClick(View view) {
        TraceLog.entryLog();
        int id = view.getId();
        if (id == R.id.button_zero) {
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                onItemClick(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_ZERO);
            } else {
                onItemClick(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_PLUS);
            }
        } else if (id == R.id.ll_edit_number_keypad_close) {
            closeDialog();
        } else if (id == R.id.linear_layout_button_backspace) {
            handleClear();
        } else {
            // Do Nothing
        }
        TraceLog.exitLog();
        return true;
    }

    /**
     * @brief Method is called when item is clicked.
     * @param data : Device Id of the particular device.
     */

    public void onItemClick(String data) {
        TraceLog.entryLog();
        addNumber(data.charAt(0));
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method used to set touch listeners for Ui components.
     * @param view : Instance of View
     * @param event : motion event.
     * @return boolean : Return true if the callback consumed the touch, false otherwise.
     */
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "UIComponent  : " + view.getId());
        int id = view.getId();
        if (id == R.id.linear_layout_button_backspace) {
            backspaceHandler(event);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid component-:");
            sLogUtility.warn(PhoneHmiLogIds.EDIT_NUMBER_DIALPAD_DIALOG_FRAGMENT_ON_TOUCH_INVALID_UICOMPONENT,
                    "Invalid Component", "Invalid component");
        }
        return false;
    }

    /**
     * @brief Initializing view components
     */
    private void init() {
        TraceLog.entryLog();
        mEditNumber = mView.findViewById(R.id.et_number);
        mEditNumber.setHighlightColor(
                PhoneUtilities.getResourceColor(mContext,
                        hmi.common.resources.R.color.color_master_text_input_highlight));
        mIncomingCallBackgroundGrayout = mView.findViewById(R.id.frame_layout_incoming_call_grayout);
        mBtnDone = mView.findViewById(R.id.btn_done);
        mBtnContainerOne = mView.findViewById(R.id.button_one);
        mBtnContainerTwo = mView.findViewById(R.id.button_two);
        mBtnContainerThree = mView.findViewById(R.id.button_three);
        mBtnContainerFour = mView.findViewById(R.id.button_four);
        mBtnContainerFive = mView.findViewById(R.id.button_five);
        mBtnContainerSix = mView.findViewById(R.id.button_six);
        mBtnContainerSeven = mView.findViewById(R.id.button_seven);
        mBtnContainerEight = mView.findViewById(R.id.button_eight);
        mBtnContainerNine = mView.findViewById(R.id.button_nine);
        mBtnContainerZero = mView.findViewById(R.id.button_zero);
        mBtnContainerHash = mView.findViewById(R.id.button_hash);
        mBtnContainerStar = mView.findViewById(R.id.button_star);
        mBtnContainerClear = mView.findViewById(R.id.linear_layout_button_backspace);
        mBtnContainerClose = mView.findViewById(R.id.ll_edit_number_keypad_close);

        TextView txtOne = mView.findViewById(R.id.txt_one);
        txtOne.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_ONE);
        TextView txtTwo = mView.findViewById(R.id.txt_two);
        txtTwo.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_TWO);
        TextView txtThree = mView.findViewById(R.id.txt_three);
        txtThree.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_THREE);
        TextView txtFour = mView.findViewById(R.id.txt_four);
        txtFour.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_FOUR);
        TextView txtFive = mView.findViewById(R.id.txt_five);
        txtFive.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_FIVE);
        TextView txtSix = mView.findViewById(R.id.txt_six);
        txtSix.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_SIX);
        TextView txtSeven = mView.findViewById(R.id.txt_seven);
        txtSeven.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_SEVEN);
        TextView txtEight = mView.findViewById(R.id.txt_eight);
        txtEight.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_EIGHT);
        TextView txtNine = mView.findViewById(R.id.txt_nine);
        txtNine.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_NINE);
        TextView txtZero = mView.findViewById(R.id.txt_zero);
        txtZero.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_ZERO);
        TextView txtHash = mView.findViewById(R.id.txt_hash);
        txtHash.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_HASH);
        TextView txtAbc = mView.findViewById(R.id.txt_abc);
        txtAbc.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_ABC);
        TextView txtDef = mView.findViewById(R.id.txt_def);
        txtDef.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_DEF);
        TextView txtGhi = mView.findViewById(R.id.txt_ghi);
        txtGhi.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_GHI);
        TextView txtJkl = mView.findViewById(R.id.txt_jkl);
        txtJkl.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_JKL);
        TextView txtMno = mView.findViewById(R.id.txt_mno);
        txtMno.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_MNO);
        TextView txtPqrs = mView.findViewById(R.id.txt_pqrs);
        txtPqrs.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_PQR);
        TextView txtTuv = mView.findViewById(R.id.txt_tuv);
        txtTuv.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_TUV);
        TextView txtWxyz = mView.findViewById(R.id.txt_wxyz);
        txtWxyz.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_WXY);
        TextView txtPlus = mView.findViewById(R.id.txt_plus);
        txtPlus.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_PLUS);
        mEditNumber.setCustomInsertionActionModeCallback(new CustomSelectionActionModeCursor());
        mEditNumber.setCustomSelectionActionModeCallback(new ActionModeCallBack());
        mEditNumber.setShowSoftInputOnFocus(false);
        KeypadEditWatcher keypadEditWatcher = new KeypadEditWatcher();
        mEditNumber.addTextChangedListener(keypadEditWatcher);
        mBtnDone.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.EditEmergencyTow.DONE_TEXT));

        addClickListener();
        TraceLog.exitLog();
    }


    /**
     * @brief Sets default number.
     */
    private void setNumber() {
        TraceLog.entryLog();
        mEditNumber.setText(mNumber);
        mEditNumber.setSelection(mEditNumber.getText().toString().length());
        TraceLog.exitLog();
    }

    /**
     * @brief Sets click listeners to view components.
     */
    private void addClickListener() {
        TraceLog.entryLog();
        mBtnDone.setOnClickListener(this);
        mEditNumber.setOnClickListener(this);
        mBtnContainerOne.setOnClickListener(this);
        mBtnContainerTwo.setOnClickListener(this);
        mBtnContainerThree.setOnClickListener(this);
        mBtnContainerFour.setOnClickListener(this);
        mBtnContainerFive.setOnClickListener(this);
        mBtnContainerSix.setOnClickListener(this);
        mBtnContainerSeven.setOnClickListener(this);
        mBtnContainerEight.setOnClickListener(this);
        mBtnContainerNine.setOnClickListener(this);
        mBtnContainerZero.setOnClickListener(this);
        mBtnContainerHash.setOnClickListener(this);
        mBtnContainerStar.setOnClickListener(this);
        mBtnContainerClear.setOnClickListener(this);
        mBtnContainerClear.setOnTouchListener(this);
        mBtnContainerClose.setOnClickListener(this);
        mBtnContainerZero.setOnLongClickListener(this);
        mBtnContainerClose.setOnLongClickListener(this);
        mBtnContainerClear.setOnLongClickListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to dismiss the edit dial keypad.
     */
    @Override
    public void dismiss() {
        super.dismiss();
        if (mIPhoneBookPresenter != null) {
            mIPhoneBookPresenter.removeConnectionListener(this);
        }
    }

    /**
     * @brief Function used to dismiss dialog.
     */
    private void closeDialog() {
        TraceLog.entryLog();
        this.dismiss();
        TraceLog.exitLog();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        sFragmentLog.logOnDestroyView();
        if (mBaseActivityContext != null) {
            ((BaseActivity) mBaseActivityContext).removeRootUpdater(this);
        }
        CallBackgroundGrayOut.getInstance().unRegisterListener(this);
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.removeProfileDeviceView(this);
        }
        mPhoneFragmentPresenter.removeDialogDismissListener(this);
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.removeContactListFragmentWithConstantSearch(this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to clear mEditNumber.
     */
    private void handleClear() {
        TraceLog.entryLog();
        mEditNumber.setText("");
        TraceLog.exitLog();
    }

    /**
     * @brief Handles done button click.
     */
    private void handleDone() {
        TraceLog.entryLog();
        String number = mEditNumber.getText().toString().trim();
        if (!number.isEmpty()) {
            mIPhoneBookPresenter.updateEmergencyTowNumber(mCallType, number);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "number is empty");
            sLogUtility.warn(PhoneHmiLogIds.ENDDF_HD_NMBR_EMPTY);
        }
        closeDialog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle backspace button touch event.
     * @param event : motion event
     */
    private void backspaceHandler(MotionEvent event) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Motion Event: " + event.getAction());
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (mTimerHandler != null) {
                    mTimerHandler.removeCallbacks(mClearNumberRunnable);
                    mTimerHandler = null;
                }
                mTimerHandler = new Handler();
                mClearNumberRunnable = new Runnable() {
                    @Override
                    public void run() {
                        clearNumbers();
                    }
                };
                mTimerHandler.postDelayed(mClearNumberRunnable, PhoneHmiConstants.KEYPAD_TIMER_DELAY);
                break;
            case MotionEvent.ACTION_UP:
                if (mTimer != null) {
                    mTimer.cancel();
                    mTimer = null;
                }
                if (mTimerHandler != null) {
                    mTimerHandler.removeCallbacks(mClearNumberRunnable);
                    mTimerHandler = null;
                }
                deleteNumber();
                break;
            case MotionEvent.ACTION_CANCEL:
                if (mTimer != null) {
                    mTimer.cancel();
                    mTimer = null;
                }
                if (mTimerHandler != null) {
                    mTimerHandler.removeCallbacks(mClearNumberRunnable);
                    mTimerHandler = null;
                }
                break;
            default:
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action");
                sLogUtility.warn(PhoneHmiLogIds.EDIT_NUMBER_DIALPAD_DIALOG_FRAGMENT_BACKSPACE_HANDLER_INVALID_ACTION,
                        "backspaceHandler Invalid action", "backspaceHandler Invalid action");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to delete the contents of the edit field when backspace key is pressed.
     */
    private void clearNumbers() {
        TraceLog.entryLog();
        if (mTimer != null) {
            mTimer.cancel();
            mTimer = null;
        }
        mTimer = new CountDownTimer(PhoneHmiConstants.KEYPAD_TIMER_MAX, PhoneHmiConstants
                .KEYPAD_TIMER_INTERVAL) {
            @Override
            public void onTick(long millisUntilFinished) {
                deleteNumber();
            }

            @Override
            public void onFinish() {
                // Not handled
            }
        };
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mTimer Not null");
        sLogUtility.info(PhoneHmiLogIds.EDIT_NUMBER_DIALPAD_DIALOG_FRAGMENT_CLEAR_NUMBERS_TIMER_NOT_NULL,
                "mTimer not Null", "mTimer Not Null");
        mTimer.start();

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set entered number to the edit field.
     * @param digit : The digit entered in the keypad
     */
    private void addNumber(char digit) {
        TraceLog.entryLog();

        String fullNumber = mEditNumber.getText().toString();
        int cursorPosition = mEditNumber.getSelectionStart();
        String cursorLeftNumber = fullNumber.substring(PhoneHmiConstants.DEFAULT_INDEX_ZERO,
                cursorPosition);
        String cursorRightNumber = fullNumber.substring(cursorPosition, fullNumber.length());
        String finalNumber = cursorLeftNumber + digit + cursorRightNumber;

        mEditNumber.setText(finalNumber);
        mEditNumber.setSelection(cursorPosition + PhoneHmiConstants.DEFAULT_INDEX_ONE);

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to delete a number in the edit field when backspace key is pressed.
     */
    private void deleteNumber() {
        TraceLog.entryLog();
        int cursorPosition = mEditNumber.getSelectionStart();
        String fullNumber = mEditNumber.getText().toString();
        String cursorLeftNumber = fullNumber.substring(PhoneHmiConstants.DEFAULT_INDEX_ZERO,
                cursorPosition);
        String cursorRightNumber = fullNumber.substring(cursorPosition, fullNumber.length());
        if (cursorLeftNumber.length() >= PhoneHmiConstants.DEFAULT_INDEX_ONE) {
            fullNumber = cursorLeftNumber.substring(PhoneHmiConstants.DEFAULT_INDEX_ZERO,
                    cursorLeftNumber.length() - PhoneHmiConstants.DEFAULT_INDEX_ONE)
                    + cursorRightNumber;
            cursorPosition -= PhoneHmiConstants.DEFAULT_INDEX_ONE;

            mEditNumber.setText(fullNumber);
            mEditNumber.setSelection(cursorPosition);

            TraceLog.exitLog();
        }

    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpConnectionStatusChanged(@NonNull String deviceId, @NonNull int hfpStatus) {
        if (mDeviceId != null && deviceId.equals(mDeviceId)
                && hfpStatus == BluetoothProfile.STATE_DISCONNECTED) {
            sLogUtility.info(PhoneHmiLogIds.EDIT_DIAL_PAD_DISMISSED_ON_DEVICE_DISCONNECTION);
            dismiss();
        }
    }

    /**
     * @brief Function to be invoked to grayout screen in incoming call
     */
    @Override
    public void displayBackgroundGrayOut() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "EditNumber Fragment display bgnd ");
        sLogUtility.info(PhoneHmiLogIds.EDIT_DIALPAD_DISPLAY_BG);
        Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_value);
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (mIncomingCallBackgroundGrayout != null) {
                    mIncomingCallBackgroundGrayout.setVisibility(View.VISIBLE);
                    mIncomingCallBackgroundGrayout.setClickable(true);
                    mIncomingCallBackgroundGrayout.setBackgroundColor(Color.BLACK);
                    mIncomingCallBackgroundGrayout.setAlpha(disableAlpha);
                    mIncomingCallBackgroundGrayout.setFocusable(true);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mIncomingCallBackgroundGrayout null");
                    sLogUtility.warn(PhoneHmiLogIds.END_INCOMING_BGND_NULL);
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Function to be invoked to remove grayout screen in incoming call
     */
    @Override
    public void removeBackgroundGrayOut() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.EDIT_DIALPAD_REMOVE_BG);
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (mIncomingCallBackgroundGrayout != null) {
                    mIncomingCallBackgroundGrayout.setVisibility(View.GONE);
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to handle theme change in recycler view
     */
    @Override
    public void onRootViewUpdate() {
        try {
            closeDialog();
        } catch (IllegalStateException e) {
            sLogUtility.warn(PhoneHmiLogIds.EDIT_NUM_DIAL_PAD_FRAGMENT_ON_ROOT_VIEW_UPDATE_EXCEPTION,
                    e.getMessage());
        }

    }

    /**
     * @brief Method to handle remove ContactListFragmentWithConstantSearch when in call
     */
    @Override
    public void removeContactListFragmentWithConstantSearch() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popup removed");
        closeDialog();
    }

    /**
     * @brief This method will be invoked when Hfp connection status change is received.
     * @param deviceId : Paired device details.
     * @param status   : Hfp status.
     */
    @Override
    public void onHfpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when A2DP connection status change is received.
     * @param deviceId : Paired device details.
     * @param status   : A2dp status.
     */
    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received.
     * @param deviceId : Paired device details.
     * @param status   : Avrcp status.
     */
    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when Projection connection status change is received.
     * @param deviceId       :  Paired device details.
     * @param status         :  Projection status.
     * @param projectionType : Type of Projection.
     */
    @Override
    public void onProjectionStatusChanged(String deviceId, int status, int projectionType) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.EDIT_EMERGENCY_DIALPAD_PROJECTION_STATUS_CHANGED,
                new Integer[]{status, projectionType});
        //Checking projection status to dismiss the screen
        if (status == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT) {
            dismiss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss Edit Number Dialog Fragment
     */
    @Override
    public void dismissDialogFragment() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Edit dismissDialogFragment");
        sLogUtility.info(PhoneHmiLogIds.EDIT_DIALPAD_DISMISS);
        dismiss();
        TraceLog.exitLog();
    }

    /**
     * @brief Call which implements interface for action modes
     */
    private class ActionModeCallBack implements ActionMode.Callback {

        /**
         * @brief Called when action mode is first created.
         * @param actionMode : ActionMode being created
         * @param menu : Menu used to populate action buttons
         * @return boolean : true if action mode created, otherwise false
         */
        public boolean onCreateActionMode(ActionMode actionMode, Menu menu) {
            return false;
        }

        /**
         * @brief Called to refresh an action mode
         * @param actionMode : ActionMode being created
         * @param menu : Menu used to populate action buttons
         * @return boolean : true if action mode created, otherwise false
         */
        public boolean onPrepareActionMode(ActionMode actionMode, Menu menu) {
            return false;
        }

        /**
         * @brief Called to report a user click
         * @param actionMode : ActionMode being created
         * @param item : The item that was clicked
         * @return boolean : true if action mode created, otherwise false
         */
        public boolean onActionItemClicked(ActionMode actionMode, MenuItem item) {
            return false;
        }

        /**
         * @brief Called when action mode is destroyed
         * @param actionMode : ActionMode being created
         */
        public void onDestroyActionMode(ActionMode actionMode) {
            //Do nothing
        }
    }


    /**
     * @brief Class used to track Keypad edit field changes.
     */
    public class KeypadEditWatcher implements TextWatcher {
        /**
         * @brief This method is called to notify that text in edit field changed.
         * @param text : The characters available in edit field.
         * @param start : Start position of change.
         * @param before : Old length of characters in edit field.
         * @param count : Number of characters available in edit field.
         */
        @Override
        public void onTextChanged(CharSequence text, int start, int before, int count) {
            TraceLog.entryLog();
            boolean selected = text.length() > PhoneHmiConstants.CONSTANT_ZERO;
            mBtnDone.setEnabled(selected);
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called to notify that text in edit field is about to be changed.
         * @param text : The characters available in edit field.
         * @param start : Start position of change.
         * @param count : Number of characters available in edit field.
         * @param after : Old length of characters in edit field.
         */
        @Override
        public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            // Do Nothing
        }

        /**
         * @brief This method is called to notify that text in edit field has been changed.
         * @param editable : The object of Editable.
         */
        @Override
        public void afterTextChanged(Editable editable) {
            // Do Nothing
        }
    }
}
