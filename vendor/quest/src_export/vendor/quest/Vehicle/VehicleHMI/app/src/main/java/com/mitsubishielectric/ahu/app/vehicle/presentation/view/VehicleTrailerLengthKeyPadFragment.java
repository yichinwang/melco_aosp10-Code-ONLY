package com.mitsubishielectric.ahu.app.vehicle.presentation.view;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Handler;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.mitsubishielectric.ahu.app.vehicle.R;

import com.mitsubishielectric.ahu.app.vehicle.common.components.CustomActionMode;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Timer;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.ITrailerPopupSettingsView;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



public class VehicleTrailerLengthKeyPadFragment extends DialogFragment implements  View.OnClickListener,
         View.OnTouchListener, View.OnLongClickListener, IRootUpdater, ITrailerPopupSettingsView {

    /**
     * Value when popup is enabled
     */
    public static boolean sPopEnabled = false;

    /**
     * Variable is used to keep the instance of DialogInterface.
     */
    private DialogInterface.OnDismissListener mOnPopupDismissListener;

    /**
     * ImageButton instance for close button
     */
    private ImageButton mImageCloseButton;

    /**
     * Button instance for number one key
     */
    private Button mButtonOne;

    /**
     * Button instance for number two key
     */
    private Button mButtonTwo;

    /**
     * Button instance for number three key
     */
    private Button mButtonThree;

    /**
     * Button instance for number four key
     */
    private Button mButtonFour;

    /**
     * Button instance for number five key
     */
    private Button mButtonFive;

    /**
     * Button instance for number six key
     */
    private Button mButtonSix;

    /**
     * Button instance for number seven key
     */
    private Button mButtonSeven;

    /**
     * Button instance for number eight key
     */
    private Button mButtonEight;

    /**
     * Button instance for number nine key
     */
    private Button mButtonNine;

    /**
     * Button instance for number zero key
     */
    private Button mButtonZero;

    /**
     * Button instance for ok key
     */
    private Button mButtonOk;

    /**
     * Button instance for backspace key
     */
    private ImageView mImageButtonBack;

    /**
     * Button instance for plus key
     */
    private Button mButtonPlus;

    /**
     * Button instance for minus key
     */
    private Button mButtonMinus;

    /**
     * Variable to store Ft is selected
     */
    private boolean mIsFt = true;

    /**
     * Variable to store In is selected
     */
    private boolean mIsIn = false;

    /**
     * Edittext instance for Ft
     */
    private EditText mEditFt;

    /**
     * Edittext instance for In
     */
    private EditText mEditIn;

    /**
     * Textview reference for set the title.
     */
    private TextView mTextviewMeasureTitle;

    /**
     * This variable is to hold the trailer measurement title.
     */
    private String mTitleMeasurement;

    /**
     * This variable is to hold the SVC kind constant value.
     */
    private int mKindConstant = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * holding the context
     */
    private Context mContext;

    /**
     * Instance of boolean to check Backspace auto decrement.
     */
    private boolean mBackspaceAutoDecrement = false;

    /**
     * Handler instance for Pressure text.
     */
    private Handler mBackSpaceHandler = new Handler();

    /**
     * Runnable Variable to auto run backspace decrement.
     */
    Runnable mBackspaceUpdateRunnable = () -> {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VTLKF Backspace runnable");
        if (mBackspaceAutoDecrement) {
            onLongClickBackspace();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VTLKF invalid Pressure value");
        }
    };

    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(this);


    /**
     * Member variable to hold the instance of timer
     */
    private Timer mTraileLengthKeyPadTimer = new Timer(VehicleHmiConstants.TEN_SEC) {
        @Override
        public void onTimerStopped() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, "Time_out", "onTimerStopped called");
            mTraileLengthKeyPadTimer.stop();
            dismiss();
            TraceLog.exitLog();
        }
    };

    /**
     * This method is used to set the listener instance.
     *
     * @param mOnPopupDismissListener : instance of DialogInterface.
     */
    public void setOnPopupDismissListener(DialogInterface.OnDismissListener mOnPopupDismissListener) {
        this.mOnPopupDismissListener = mOnPopupDismissListener;
    }

    /**
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return VehicleTrailerLengthKeyPadFragment.
     * @brief Method invokes when view is created.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        entryLog();
        View view = inflater.inflate(R.layout.trailer_length_popup, container, false);
        Bundle bundleData = getArguments();
        mContext = view.getContext();

        if (bundleData != null) {
            mTitleMeasurement = bundleData.getString(VehicleHmiConstants.TRAILER_KEYPAD_POPUP_TITLE_KEY);
        }
        TraceLog.log(Log.INFO, "VTLKPF_onCreateView", "mTitleMeasurement " + mTitleMeasurement);
        // Inflate the layout for this fragment
        initializeUi(view);
        mTraileLengthKeyPadTimer.start();
        exitLog();
        return view;
    }


    /**
     * @param view : Instance of view
     * @brief Method to initialize ui components of valet mode keypad
     */
    private void initializeUi(View view) {
        mButtonZero = view.findViewById(R.id.button_zero);
        mButtonOne = view.findViewById(R.id.button_one);
        mButtonTwo = view.findViewById(R.id.button_two);
        mButtonThree = view.findViewById(R.id.button_three);
        mButtonFour = view.findViewById(R.id.button_four);
        mButtonFive = view.findViewById(R.id.button_five);
        mButtonSix = view.findViewById(R.id.button_six);
        mButtonSeven = view.findViewById(R.id.button_seven);
        mButtonEight = view.findViewById(R.id.button_eight);
        mButtonNine = view.findViewById(R.id.button_nine);
        mButtonOk = view.findViewById(R.id.button_ok);
        mImageCloseButton = view.findViewById(R.id.button_close);
        mImageButtonBack = view.findViewById(R.id.button_backspace);
        mButtonPlus = view.findViewById(R.id.button_plus);
        mButtonMinus = view.findViewById(R.id.button_minus);
        mEditFt = view.findViewById(R.id.ft_field);
        mEditIn = view.findViewById(R.id.in_field);
        mTextviewMeasureTitle = view.findViewById(R.id.textview_measure_title);

        mButtonOne.setText(VehicleHmiConstants.BTN_ONE);
        mButtonTwo.setText(VehicleHmiConstants.BTN_TWO);
        mButtonThree.setText(VehicleHmiConstants.BTN_THREE);
        mButtonFour.setText(VehicleHmiConstants.BTN_FOUR);
        mButtonFive.setText(VehicleHmiConstants.BTN_FIVE);
        mButtonSix.setText(VehicleHmiConstants.BTN_SIX);
        mButtonSeven.setText(VehicleHmiConstants.BTN_SEVEN);
        mButtonEight.setText(VehicleHmiConstants.BTN_EIGHT);
        mButtonNine.setText(VehicleHmiConstants.BTN_NINE);
        mButtonZero.setText(VehicleHmiConstants.BTN_ZERO);
        mButtonPlus.setText(VehicleHmiConstants.BTN_PLUS);
        mButtonMinus.setText(VehicleHmiConstants.BTN_MINUS);
        sPopEnabled = true;
        setTitle();
        enableKeysOnInitial(getFeetMaxValue());
        setGhostText();
        setButtonOnClicks();
    }

    /**
     * This method is used to set the title
     */
    private void setTitle() {
        if (!mTitleMeasurement.isEmpty()) {
            mTextviewMeasureTitle.setText(mTitleMeasurement);
        }
    }

    /**
     * This method is used to set the title
     */
    private void setGhostText() {
        convertInchToUnits(getData());
    }

    /**
     * @brief Method to initialize ui components click
     */
    private void setButtonOnClicks() {
        mButtonZero.setOnClickListener(this);
        mButtonOne.setOnClickListener(this);
        mButtonTwo.setOnClickListener(this);
        mButtonThree.setOnClickListener(this);
        mButtonFour.setOnClickListener(this);
        mButtonFive.setOnClickListener(this);
        mButtonSix.setOnClickListener(this);
        mButtonSeven.setOnClickListener(this);
        mButtonEight.setOnClickListener(this);
        mButtonNine.setOnClickListener(this);
        //mButtonOk.setOnClickListener(this);
        mButtonOk.setOnClickListener(this);
        mButtonMinus.setOnClickListener(this);
        mButtonPlus.setOnClickListener(this);
        mImageButtonBack.setOnClickListener(this);
        mImageCloseButton.setOnClickListener(this);
        mImageButtonBack.setOnLongClickListener(this);
        mImageButtonBack.setOnTouchListener(this);
        //mEditFt.setOnClickListener(this);
        //mEditIn.setOnClickListener(this);

        //Disable cut,copy,paste actions on edittext
        CustomActionMode customActionMode = new CustomActionMode();
        mEditFt.setCustomSelectionActionModeCallback(customActionMode);
        mEditFt.setCustomInsertionActionModeCallback(customActionMode);
        mEditIn.setCustomSelectionActionModeCallback(customActionMode);
        mEditIn.setCustomInsertionActionModeCallback(customActionMode);

        mEditFt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAndRestartTimer();
                mIsIn = false;
                mIsFt = true;
                int feetMax = getFeetMaxValue();
                if (mEditFt.getText().toString().isEmpty()) {
                    enableKeysOnInitial(feetMax);
                } else {
                    int input = Integer.parseInt(mEditFt.getText().toString());
                    enableKeysOnInput(input, feetMax);
                }
            }
        });

        mEditIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAndRestartTimer();
                mIsIn = true;
                mIsFt = false;
                int inchMax = getInchMaxValue();
                if (mEditIn.getText().toString().isEmpty()) {
                    enableKeysOnInitial(inchMax);
                } else {
                    int input = Integer.parseInt(mEditIn.getText().toString());
                    enableKeysOnInput(input, inchMax);
                }
            }
        });
    }

    @Override
    public void onClick(View view) {
        int viewId = view.getId();
        if (viewId == R.id.button_close || viewId == R.id.button_ok) {
            //Do nothing
            TraceLog.log(Log.INFO, "TrailerSettingsKeypadFrag:", "clicked Ok or close button");
        } else {
            checkAndRestartTimer();
        }
        switch (viewId) {
            case R.id.button_close:
                dismiss();
                mTraileLengthKeyPadTimer.stop();
                break;
            case R.id.button_backspace:
                onClickBackspace();
                break;
            case R.id.button_ok:
                sendData();
                mTraileLengthKeyPadTimer.stop();
                break;
            case R.id.button_zero:
                setTrailerLengthValue("0");
                break;
            case R.id.button_one:
                setTrailerLengthValue("1");
                break;
            case R.id.button_two:
                setTrailerLengthValue("2");
                break;
            case R.id.button_three:
                setTrailerLengthValue("3");
                break;
            case R.id.button_four:
                setTrailerLengthValue("4");
                break;
            case R.id.button_five:
                setTrailerLengthValue("5");
                break;
            case R.id.button_six:
                setTrailerLengthValue("6");
                break;
            case R.id.button_seven:
                setTrailerLengthValue("7");
                break;
            case R.id.button_eight:
                setTrailerLengthValue("8");
                break;
            case R.id.button_nine:
                setTrailerLengthValue("9");
                break;
            case R.id.button_minus:
                if (mEditFt.getText().length() != 0 || mEditIn.getText().length() != 0) {
                    if (mIsFt) {
                        try {
                            int value = Integer.parseInt(mEditFt.getText().toString());
                            int result = value - 1;
                            if (result >= VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                mEditFt.setText("" + result);
                            }
                        } catch (NumberFormatException e) {
                            TraceLog.exceptionLog("onClick button_minus mIsFt", e);
                        }
                    }
                    if (mIsIn) {
                        try {
                            int value = Integer.parseInt(mEditIn.getText().toString());
                            int result = value - 1;
                            if (result >= VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                mEditIn.setText("" + result);
                            }
                        } catch (NumberFormatException e) {
                            TraceLog.exceptionLog("onClick button_minus mIsIn", e);
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VTLKF Minus button text length is zero");
                }
                break;
            case R.id.button_plus:
                if (mIsFt && mEditFt.getText().length() != 0) {
                    try {
                        int value = Integer.parseInt(mEditFt.getText().toString());
                        int result = value + 1;
                        if ((String.valueOf(result).length()) <= VehicleHmiConstants.SECOND_INDEX) {
                            mEditFt.setText("" + result);
                        }
                    } catch (NumberFormatException e) {
                        TraceLog.exceptionLog("onClick button_plus mIsFt", e);
                    }
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VTLKF Plus button FT text length is zero");
                    if (mIsFt) {
                        mEditFt.setText("1");
                    }
                }
                if (mIsIn && mEditIn.getText().length() != 0) {
                    try {
                        int value = Integer.parseInt(mEditIn.getText().toString());
                        int result = value + 1;
                        if ((String.valueOf(result).length()) <= VehicleHmiConstants.THIRD_INDEX) {
                            mEditIn.setText("" + result);
                        }
                    } catch (NumberFormatException e) {
                        TraceLog.exceptionLog("onClick button_plus mIsIn", e);
                    }
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VTLKF Plus button IN text length is zero");
                    if (mIsIn) {
                        mEditIn.setText("1");
                    }
                }
                break;
            default:
                break;
        }
        enableDisableKeys(viewId);
    }

    /**
     * @brief This method is used to enable and disable keys on keypad.
     */
    private void enableDisableKeys(int viewId) {
        int inputValue = VehicleHmiConstants.DEFAULT_INT_VALUE;
        int maxValue = VehicleHmiConstants.DEFAULT_INT_VALUE;
        if (mIsFt) {
            if ((mEditFt.getText().length() == VehicleHmiConstants.SECOND_INDEX)
                    && (viewId != R.id.button_plus && viewId != R.id.button_minus
                    && viewId != R.id.button_ok && viewId != R.id.button_backspace)) {
                mIsFt = false;
                mIsIn = true;
            } else {
                if (!mEditFt.getText().toString().isEmpty()) {
                    inputValue = Integer.parseInt(mEditFt.getText().toString());
                }
                maxValue = getFeetMaxValue();
            }
        }
        if (mIsIn) {
            if (!mEditIn.getText().toString().isEmpty()) {
                inputValue = Integer.parseInt(mEditIn.getText().toString());
            }
            maxValue = getInchMaxValue();
        }
        enableKeysOnInput(inputValue, maxValue);
    }

    /**
     * @brief This method is used to get the maximum Feet value for length/width/height.
     * @return maxValue : int maxValue.
     */
    private int getFeetMaxValue() {
        int maxValue = VehicleHmiConstants.DEFAULT_INT_VALUE;
        int inch = VehicleHmiConstants.DEFAULT_INT_VALUE;
        int titleMeasurement = getTrailerSourroundCameraSettingsId(mTitleMeasurement);
        if (!mEditIn.getText().toString().isEmpty()) {
            inch = Integer.parseInt(mEditIn.getText().toString());
        }
        if (titleMeasurement == SysInterfaceConstant.Kind.TRAILER_LENGTH) {
            maxValue = (VehicleHmiConstants.MAX_LENGTH_INCH - inch) / 12;
        } else if (titleMeasurement == SysInterfaceConstant.Kind.TRAILER_WIDTH) {
            maxValue = (VehicleHmiConstants.MAX_WIDTH_INCH - inch) / 12;
        } else if (titleMeasurement == SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT) {
            maxValue = (VehicleHmiConstants.MAX_HEIGHT_INCH - inch) / 12;
        } else {
            TraceLog.log(Log.INFO, "VTLKPF", "else invoked in getFeetMaxValue()");
        }
        return maxValue;
    }

    /**
     * @brief This method is used to get the maximum Inch value for length/width/height.
     * @return maxValue : int maxValue.
     */
    private int getInchMaxValue() {
        int maxValue = VehicleHmiConstants.DEFAULT_INT_VALUE;
        int feet = VehicleHmiConstants.DEFAULT_INT_VALUE;
        int titleMeasurement = getTrailerSourroundCameraSettingsId(mTitleMeasurement);
        if (!mEditFt.getText().toString().isEmpty()) {
            feet = Integer.parseInt(mEditFt.getText().toString());
        }
        if (titleMeasurement == SysInterfaceConstant.Kind.TRAILER_LENGTH) {
            maxValue = VehicleHmiConstants.MAX_LENGTH_INCH - (feet * 12);
        } else if (titleMeasurement == SysInterfaceConstant.Kind.TRAILER_WIDTH) {
            maxValue = VehicleHmiConstants.MAX_WIDTH_INCH - (feet * 12);
        } else if (titleMeasurement == SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT) {
            maxValue = VehicleHmiConstants.MAX_HEIGHT_INCH - (feet * 12);
        } else {
            TraceLog.log(Log.INFO, "VTLKPF", "else invoked in getInchMaxValue()");
        }
        return maxValue;
    }

    /**
     * @brief This method is used to enable keys Initially.
     * @param maxValue : int maxValue.
     */
    private void enableKeysOnInitial(int maxValue) {
        int input = VehicleHmiConstants.DEFAULT_INT_VALUE;
        int limit;
        if (maxValue < VehicleHmiConstants.DEFAULT_INT_VALUE_NINE) {
            limit = maxValue;
        } else {
            limit = VehicleHmiConstants.DEFAULT_INT_VALUE_NINE;
        }
        enableButtons(limit, input, maxValue);
    }

    /**
     * @brief This method is used to enable keys on Input.
     * @param value : int value.
     * @param max : int max.
     */
    private void enableKeysOnInput(int value, int max) {
        int limit;
        if (value == VehicleHmiConstants.DEFAULT_INT_VALUE) {
            enableKeysOnInitial(max);
        } else {
            if (value < (max / 10)) {
                limit = VehicleHmiConstants.DEFAULT_INT_VALUE_NINE;
            } else if (value > (max / 10)) {
                limit = VehicleHmiConstants.INVALID_INT_VALUE;
            } else {
                limit = max % 10;
            }
            enableButtons(limit, value, max);
        }
    }

    /**
     * @brief This method is used to enable the keys.
     * @param limit : int limit.
     * @param input : int input.
     * @param maxValue : int maxValue.
     */
    private void enableButtons(int limit, int input, int maxValue) {

        for (int i = 0; i < 12; i++) {

            Button button = getButtonType(i);
            if (button != null) {
                button.setActivated(true);
                if (i <= limit) {
                    button.setEnabled(true);
                    continue;
                }
                button.setEnabled(false);
            }
        }
        if (input < maxValue) {
            mButtonPlus.setEnabled(true);
        }
        if (input > VehicleHmiConstants.DEFAULT_INT_VALUE) {
            mButtonMinus.setEnabled(true);
        }
    }

    /**
     * @brief This method is used to get the Button type.
     * @param buttonValue : Button buttonValue.
     */
    private Button getButtonType(int buttonValue) {
        Button bt;
        switch (buttonValue) {
            case 0:
                bt = mButtonZero;
                break;
            case 1:
                bt = mButtonOne;
                break;
            case 2:
                bt = mButtonTwo;
                break;
            case 3:
                bt = mButtonThree;
                break;
            case 4:
                bt = mButtonFour;
                break;
            case 5:
                bt = mButtonFive;
                break;
            case 6:
                bt = mButtonSix;
                break;
            case 7:
                bt = mButtonSeven;
                break;
            case 8:
                bt = mButtonEight;
                break;
            case 9:
                bt = mButtonNine;
                break;
            case 10:
                bt = mButtonPlus;
                break;
            case 11:
                bt = mButtonMinus;
                break;
            default:
                bt = null;
                break;
        }
        return bt;
    }

    /**
     * This method is used on long click for buttons
     */
    @Override
    public boolean onLongClick(View view) {
        removeCallback();
        if (view.getId() == R.id.button_backspace) {
            mBackspaceAutoDecrement = true;
            mBackSpaceHandler.postDelayed(mBackspaceUpdateRunnable, 200);
        }
        return false;
    }

    /**
     * This method is used on touch click for buttons
     */
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleTrailerLengthKeypadFragment onTouch");
        if ((event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL)) {
            if (view.getId() == R.id.button_backspace) {
                mBackspaceAutoDecrement = false;
                removeCallback();
                enableDisableKeys(view.getId());
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "VehicleTrailerLengthKeypadFragment onTouch: Unknown ViewId");
            }
        }
        return false;
    }

    /**
     * @brief Method to handle backspace button
     */
    private void onLongClickBackspace() {
        onClickBackspace();
        mBackSpaceHandler.postDelayed(mBackspaceUpdateRunnable, 200);
    }

    /**
     * @brief: Method used to remove callback.
     */
    private void removeCallback() {
        TraceLog.entryLog();
        mBackSpaceHandler.removeCallbacks(mBackspaceUpdateRunnable);
        TraceLog.exitLog();
    }

    /**
     * This method is used to set the value
     */

    private void setTrailerLengthValue(String value) {
        if (mIsFt) {
            if (null == mEditFt.getText() || null == mEditFt.getText().toString()
                    || mEditFt.getText().toString().length() == 0) {
                mEditFt.setText(value);
            } else if (mEditFt.getText().toString().length() > 0
                    && mEditFt.getText().toString().length() < VehicleHmiConstants.SECOND_INDEX) {
                try {
                    int fieldText = Integer.parseInt(String.valueOf(mEditFt.getText().toString().charAt(0)));
                    if (fieldText == 0) {
                        mEditFt.setText(value);
                    } else {
                        mEditFt.setText(mEditFt.getText() + value);
                    }
                } catch (NumberFormatException e) {
                    TraceLog.exceptionLog("setTrailerLengthValue mEditFt ", e);
                }
            } else {
                TraceLog.log(Log.INFO, "TrailerSettingsKeypadFrag:",
                    "FT EditText length is invalid");
            }
        } else {
            TraceLog.log(Log.INFO, "TrailerSettingsKeypadFrag:",
                "FT EditText is not active");
        }
        if (mIsIn) {
            if (null == mEditIn.getText() || null == mEditIn.getText().toString()
                    || mEditIn.getText().toString().length() == 0) {
                mEditIn.setText(value);
            } else if (mEditIn.getText().toString().length() > 0
                    && mEditIn.getText().toString().length() < VehicleHmiConstants.THIRD_INDEX) {
                try {
                    int fieldText = Integer.parseInt(String.valueOf(mEditIn.getText().toString().charAt(0)));
                    if (fieldText == 0) {
                        mEditIn.setText(value);
                    } else {
                        mEditIn.setText(mEditIn.getText() + value);
                    }
                } catch (NumberFormatException e) {
                    TraceLog.exceptionLog("setTrailerLengthValue mEditIn ", e);
                }
            } else {
                TraceLog.log(Log.INFO, "TrailerSettingsKeypadFrag:",
                    "IN EditText length is invalid");
            }
        } else {
            TraceLog.log(Log.INFO, "TrailerSettingsKeypadFrag:",
                "IN EditText is not active");
        }
    }

    /**
     * This method is used to send the trailer settings data.
     */
    private void sendData() {
        int settingId = getTrailerSourroundCameraSettingsId(mTitleMeasurement);
        mVehicleSettingsDetailPresenter.updateTrailerSurroundCameraData(settingId,
                    convertUnitsToInch());

        //inch = 0, feet = 1
        //conventional = 0, goosberg = 1
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                TraceLog.log(Log.INFO, "TrailerSettingsKeypadFrag:", "notified settings data"
                        + SystemSettingsInterfaceManager.getInstance().getStatus(mKindConstant));
                if (SystemSettingsInterfaceManager.getInstance().getStatus(mKindConstant) != -1) {
                    //mVehicleSettingsDetailPresenter.onNotifyPopupAutoClose();
                    dismiss();
                } else {
                    mTraileLengthKeyPadTimer.start();
                    TraceLog.log(Log.INFO, "TrailerSettingsKeypadFrag:", "Mismatch in Notified Settings Data");
                }
            }
        }, 500);
    }

    /**
     * @param mTitleMeasurement : string value.
     * @return settingsId : integer value.
     * @brief This method is used to get the settings id.
     */
    private int getTrailerSourroundCameraSettingsId(String mTitleMeasurement) {
        int settingsId = VehicleHmiConstants.DEFAULT_INT_VALUE;
        if (mTitleMeasurement.equalsIgnoreCase(Util.getStringResource(getContext().getApplicationContext(),
                UiResourceConstant.ENTER_CAMERA_HEIGHT))) {
            settingsId = SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT;
        } else if (mTitleMeasurement.equalsIgnoreCase(Util.getStringResource(getContext().getApplicationContext(),
                UiResourceConstant.ENTER_TRAILER_LENGTH))) {
            settingsId = SysInterfaceConstant.Kind.TRAILER_LENGTH;
        } else if (mTitleMeasurement.equalsIgnoreCase(Util.getStringResource(getContext().getApplicationContext(),
                UiResourceConstant.ENTER_TRAILER_WIDTH))) {
            settingsId = SysInterfaceConstant.Kind.TRAILER_WIDTH;
        } else {
            TraceLog.log(Log.INFO, "TrailerSurroundCamKeypad:", "else invoked in getsettingsId()");
        }
        mKindConstant = settingsId;
        return settingsId;
    }

    @Override
    public void onResume() {
        sPopEnabled = true;
        super.onResume();
    }

    @Override
    public void onDestroy() {
        sPopEnabled = false;
        super.onDestroy();
    }

    @Override
    public void onPause() {
        sPopEnabled = false;
        removeCallback();
        super.onPause();
    }

    /**
     * @return convertedUnitValue : integer value
     * @brief This method is used to convert units to inch
     */
    private int convertUnitsToInch() {
        int convertedUnitValue;
        if (!mEditFt.getText().toString().isEmpty()) {
            if (!mEditIn.getText().toString().isEmpty()) {
                convertedUnitValue = Integer.parseInt(mEditFt.getText().toString()) * 12
                        + Integer.parseInt(mEditIn.getText().toString());
            } else {
                convertedUnitValue = Integer.parseInt(mEditFt.getText().toString()) * 12;
            }
        } else if (!mEditIn.getText().toString().isEmpty()) {
            convertedUnitValue = Integer.parseInt(mEditIn.getText().toString());
        } else {
            TraceLog.log(Log.INFO, "TrailerSurroundCamKeypad:", "else invoked when FT & IN empty");
            convertedUnitValue = VehicleHmiConstants.DEFAULT_INT_VALUE;
        }

        return convertedUnitValue;
    }

    /**
     * This method is used to get the trailer settings data.
     */
    private int getData() {
        int settingId = getTrailerSourroundCameraSettingsId(mTitleMeasurement);
        TraceLog.log(Log.INFO, "TrailerSurroundCamKeypad", " settingId :: " + settingId);
        return mVehicleSettingsDetailPresenter.getTrailerSurroundCameraData(settingId);
    }

    /**
     * @brief This method is used to convert Inch to Unit
     * @return convertedInchValue : integer value
     */
    private void convertInchToUnits(int inchValue) {
        if (inchValue == VehicleHmiConstants.INVALID_INT_VALUE) {
            inchValue = VehicleHmiConstants.DEFAULT_INT_VALUE;
        }
        int convertedFeetValue = inchValue / VehicleHmiConstants.INT_FEET_VALUE_TWELVE;
        int convertedInchValue = inchValue % VehicleHmiConstants.INT_FEET_VALUE_TWELVE;

        TraceLog.log(Log.INFO, "TrailerSurroundCamKeypad", " inchValue "
                + inchValue + " convertedFeetValue :: " + convertedFeetValue
                + " convertedInchValue :: " + convertedInchValue);
        mEditFt.setHint("" + convertedFeetValue);
        mEditFt.setHintTextColor(Util.getColorFromResourceManager(mContext,
                UiResourceConstant.COLOR_TEXT_GHOST));
        mEditIn.setHint("" + convertedInchValue);
        mEditIn.setHintTextColor(Util.getColorFromResourceManager(mContext,
                UiResourceConstant.COLOR_TEXT_GHOST));
    }


    /**
     * @brief Method to handle backspace button
     */
    private void onClickBackspace() {
        if (mIsFt) {
            String text = mEditFt.getText().toString();

            if (text.length() > 0) {
                mEditFt.setText(text.substring(0,
                        text.length() - 1));
                if (mEditFt.getText().length() == 0) {
                    mEditFt.setText("0");
                }
            }
        }
        if (mIsIn) {
            String text = mEditIn.getText().toString();

            if (text.length() > 0) {
                mEditIn.setText(text.substring(0,
                        text.length() - 1));
                if (mEditIn.getText().length() == 0) {
                    mEditIn.setText("0");
                }
            }
        }
    }

    /**
     * @brief DialogFragment lifecycle method
     */
    @Override
    public void onStop() {
        exitLog();
        super.onStop();
        sPopEnabled = false;
        exitLog();
    }


    @Override
    public void onRootViewUpdate() {
        TraceLog.log(Log.INFO, "VehicleTrailerLengthKeyPadFragment:", "onRootViewUpdate()");

    }

    /**
     * @brief This method is used to notify on popup close.
     */
    @Override
    public void onNotifyPopupClosed() {
        entryLog();
        TraceLog.log(Log.INFO, "VehicleTrailerLengthKeyPadFragment:", "Called onNotifyPopupClosed");
        dismiss();

        exitLog();
    }

    /**
     * @param dialog : reference of DialogInterface.
     * @brief This method is used to notify on popup close.
     */
    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        if (mOnPopupDismissListener != null) {
            mOnPopupDismissListener.onDismiss(dialog);
        }
    }

    /**
     * @brief:- Method to stop currently running timer and restart
     */
    private void checkAndRestartTimer() {
        if (null != mTraileLengthKeyPadTimer) {
            if (mTraileLengthKeyPadTimer.isRunning()) {
                TraceLog.log(Log.INFO, "Time_out", "checkAndRestartTimer running");
                mTraileLengthKeyPadTimer.stop();
            }
            TraceLog.log(Log.INFO, "Time_out", "checkAndRestartTimer starting");
            mTraileLengthKeyPadTimer.start();
        } else {
            TraceLog.log(Log.INFO, "Time_out", "checkAndRestartTimer called else");
        }
    }


}
