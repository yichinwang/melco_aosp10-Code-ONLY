package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import android.content.DialogInterface;
import android.os.Bundle;

import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleTrailerLengthKeyPadFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


public class TrailerSurroundSettingsFragment extends DialogFragment implements View.OnClickListener,
        IRootUpdater, ITrailerSurroundSettingsView, ITrailerPopupSettingsView {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = VehicleHmiConstants.TAG;

    /**
     * Reference of a textview to display trailer length
     */
    private TextView mTextViewTrailerLength;

    /**
     * Reference of a textview to display trailer length value
     */
    private TextView mTextViewTrailerLengthValue;

    /**
     * Reference of a textview to display trailer width
     */
    private TextView mTextViewTrailerWidth;

    /**
     * Reference of a textview to display trailer width value
     */
    private TextView mTextViewTrailerWidthValue;

    /**
     * Reference of a textview to display camera height
     */
    private TextView mTextViewCameraHeight;

    /**
     * Reference of a textview to display camera height value
     */
    private TextView mTextViewCameraHeightValue;

    /**
     * Reference of a textview to display trailer type
     */
    private TextView mTextViewTrailerType;

    /**
     * Reference of a textview to display trailer type
     */
    private TextView mTextViewTrailerTypeName;

    /**
     * Imageview for trailer type image.
     */
    private ImageView mImageViewTrailerType;

    /**
     * Imageview for trailer type image.
     */
    private ImageView mTrailerRightArrow;


    /**
     * Imageview for trailer type image.
     */
    private LinearLayout mLinearLayoutRightArrowContainer;


    /**
     * Reference of a textview to display trailer Settings title.
     */
    private TextView mTextViewHeaderTitle;

    /**
     * Reference ofconstarint layout to store trailer type.
     */
    private ConstraintLayout mConstraintLayoutTrailerTypeContainer;

    /**
     * Variable to store back button image.
     */
    private LinearLayout mLinarLayoutBackButtonContainer;

    /**
     * Variable to store trailer length.
     */
    private int mTrailerLengthValue = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * Variable to store trailer width.
     */
    private int mTrailerWidthValue = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * Variable to store camera height.
     */
    private int mCameraHeightValue = VehicleHmiConstants.INVALID_INT_VALUE;


    /**
     * Variable for VehicleTrailerLengthKeyPadFragment
     */

    private VehicleTrailerLengthKeyPadFragment mVehicleTrailerLengthKeyPadFragment;

    /**
     * Variable to store the instance of TrailertypeClickevent.
     */
    private ITrailerTypeClickEvent mItrailerTypeClickEvent = null;

    /**
     * Variable to store trailer Feet length.
     */
    private int mTrailerLengthFtValue = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * Variable to store trailer inch length.
     */
    private int mTrailerLengthInValue = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * Variable to store trailer width in feet value.
     */
    private int mTrailerWidthFtValue = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * Variable to store trailer width in inch value.
     */
    private int mTrailerWidthInValue = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * Variable to store trailer Camera Height value in feet
     */
    private int mCameraHeightFtValue = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * Variable to store trailer Camera Height value in inch
     */
    private int mCameraHeightInValue = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * temporary Variable to store trailer value to feet conversion.
     */
    private int mConvertedUnitFtValue = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * temporary Variable to store trailer value to inch conversion.
     */
    private int mConvertedUnitInValue = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * Instance of Data
     */
    private Data mData = Data.getInstance();

    /**
     * Variable to check trailer keypad is showing or not
     */
    private boolean mIsTrailerKeypadShowing = false;

    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(this);
    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

    public TrailerSurroundSettingsFragment() {
        // Required empty public constructor
    }


    /**
     * This methos is to return the instance of fragment.
     *
     * @param mItrailerTypeClickEvent : trailerTypeClickEvent
     */
    public static TrailerSurroundSettingsFragment newInstance(ITrailerTypeClickEvent
                                                                      mItrailerTypeClickEvent) {
        TrailerSurroundSettingsFragment mTrailerSurroundSettingsFragment
                = new TrailerSurroundSettingsFragment();
        mTrailerSurroundSettingsFragment.mItrailerTypeClickEvent = mItrailerTypeClickEvent;
        return mTrailerSurroundSettingsFragment;
    }


    /**
     * @brief Lifecycle method onStart.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        if (getDialog() == null) {
            return;
        }
        int width = ViewGroup.LayoutParams.MATCH_PARENT;
        int height = ViewGroup.LayoutParams.MATCH_PARENT;
        getDialog().getWindow().setLayout(width, height);
        getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        TraceLog.exitLog();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    /**
     * @param inflater           : inflater
     * @param container          : container
     * @param savedInstanceState : saved instance state
     * @return view
     * @brief Lifecycle method onCreateView
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_trailer_surround_settings, container, false);
        initView(view);

        TraceLog.exitLog();
        return view;
    }

    /**
     * @param view : key
     * @brief This method is used to initialize the view objects
     */
    private void initView(View view) {
        TraceLog.entryLog();
        mTextViewTrailerLength = view.findViewById(R.id.text_view_trailer_length);
        mTextViewTrailerLengthValue = view.findViewById(R.id.text_view_trailer_length_value);
        mTextViewTrailerWidth = view.findViewById(R.id.text_view_trailer_width);
        mTextViewTrailerWidthValue = view.findViewById(R.id.text_view_trailer_width_value);
        mTextViewCameraHeight = view.findViewById(R.id.text_view_camera_height);
        mTextViewCameraHeightValue = view.findViewById(R.id.text_view_camera_height_value);
        mTextViewTrailerType = view.findViewById(R.id.text_view_trailer_type);
        mConstraintLayoutTrailerTypeContainer = view
                .findViewById(R.id.constraint_layout_trailer_type_container);
        mImageViewTrailerType = view.findViewById(R.id.imageview_cmaera_place_holder);
        mLinarLayoutBackButtonContainer = view.findViewById(R.id.linar_layout_back_button_container);
        mTextViewHeaderTitle = view.findViewById(R.id.text_view_header_title);
        mTrailerRightArrow = view.findViewById(R.id.image_view_trailer_type_right_arrow);
        mTextViewTrailerTypeName = view.findViewById(R.id.text_view_trailer_type_name);
        mLinearLayoutRightArrowContainer = view.findViewById(R.id.linear_layout_bright_arrow_container);

        mLinarLayoutBackButtonContainer.setOnClickListener(this);
        mConstraintLayoutTrailerTypeContainer.setOnClickListener(this);
        mTextViewTrailerLengthValue.setOnClickListener(this);
        mTextViewTrailerLength.setOnClickListener(this);
        mTextViewTrailerWidth.setOnClickListener(this);
        mTextViewTrailerWidthValue.setOnClickListener(this);
        mTextViewCameraHeight.setOnClickListener(this);
        mTextViewCameraHeightValue.setOnClickListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief life cycle method of onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mVehicleSettingsDetailPresenter.startObserver();
        mIsTrailerKeypadShowing = false;
        if (mVehicleSettingsDetailPresenter.isSystemSettingServiceInterfaceAvailable()) {
            refreshData();
        } else {
            new Handler().postDelayed(() -> refreshData(), VehicleHmiConstants.TRAILER_NOTIFY_TIMEOUT_DELAY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to refresh the data.
     */
    private void refreshData() {
        mTrailerLengthValue = mVehicleSettingsDetailPresenter.getTrailerLengthValue();
        mTrailerWidthValue = mVehicleSettingsDetailPresenter.getTrailerWidthValue();
        mCameraHeightValue = mVehicleSettingsDetailPresenter.getTrailerCameraHeightValue();
        mTrailerLengthFtValue = convertUnitToFt(mTrailerLengthValue);
        mTrailerLengthInValue = convertUnitToIn(mTrailerLengthValue);
        mTrailerWidthFtValue = convertUnitToFt(mTrailerWidthValue);
        mTrailerWidthInValue = convertUnitToIn(mTrailerWidthValue);
        mCameraHeightFtValue = convertUnitToFt(mCameraHeightValue);
        mCameraHeightInValue = convertUnitToIn(mCameraHeightValue);
        updateView();
    }

    /**
     * @return convertedUnitValue : integer value
     * @brief This method is used to convert units to Ft value
     */
    private int convertUnitToFt(int trailerValues) {
        mConvertedUnitFtValue = VehicleHmiConstants.DEFAULT_INT_VALUE;
        mConvertedUnitFtValue = (trailerValues / 12);
        return mConvertedUnitFtValue;
    }

    /**
     * @return convertedUnitLnValue : integer value
     * @brief This method is used to convert units to Ft and inch values
     */
    private int convertUnitToIn(int trailerValue) {
        mConvertedUnitInValue = VehicleHmiConstants.DEFAULT_INT_VALUE;
        mConvertedUnitInValue = (trailerValue % 12);
        return mConvertedUnitInValue;
    }

    /**
     * @return value : concatenated string
     * @brief This method is used to concatenate units to Ft and inch values
     */
    private String trailerUnits(int feet, int inch) {
        String value = feet + "  " + (Util.getStringResource(getContext(),
                UiResourceConstant.TRAILER_FT_TEXT)) + "  " + inch + "  "
                + (Util.getStringResource(getContext(),
                UiResourceConstant.TRAILER_IN_TEXT));
        return value;
    }

    /**
     * @brief life cycle method of onPause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        mVehicleSettingsDetailPresenter.stopObserver();
        if (mExternalInputKeyServiceInterfaceManager != null) {
            mExternalInputKeyServiceInterfaceManager.unSubScribeBackPress();
            mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(VehicleHmiConstants
                .SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW);
        }
        super.onPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update trailer settings view.
     */
    private void updateView() {
        TraceLog.entryLog();
        if (mTextViewHeaderTitle != null) {
            mTextViewHeaderTitle.setText(Util.getStringResource(getContext(),
                    UiResourceConstant.TRAILER_SURROUND_CAMERA));
        }
        if (mTextViewTrailerLengthValue != null) {
            if (mTrailerLengthValue == VehicleHmiConstants.INVALID_INT_VALUE
                    || mTrailerLengthValue == VehicleHmiConstants.INVALID_MAX_INT_VALUE) {
                mTextViewTrailerLengthValue.setText(Util.getStringResource(getContext(),
                        UiResourceConstant.TRAILER_SETTINGS_REQUIRED));
            } else {
                mTextViewTrailerLengthValue.setText(trailerUnits(mTrailerLengthFtValue, mTrailerLengthInValue));
            }

        }
        if (mTextViewTrailerWidthValue != null) {
            if (mTrailerWidthValue == VehicleHmiConstants.INVALID_INT_VALUE
                    || mTrailerWidthValue == VehicleHmiConstants.INVALID_MAX_INT_VALUE) {
                mTextViewTrailerWidthValue.setText(Util.getStringResource(getContext(),
                        UiResourceConstant.TRAILER_SETTINGS_REQUIRED));
            } else {
                mTextViewTrailerWidthValue.setText(trailerUnits(mTrailerWidthFtValue, mTrailerWidthInValue));
            }
        }
        if (mTextViewCameraHeightValue != null) {
            if (mCameraHeightValue == VehicleHmiConstants.INVALID_INT_VALUE
                    || mCameraHeightValue == VehicleHmiConstants.INVALID_MAX_INT_VALUE) {
                mTextViewCameraHeightValue.setText(Util.getStringResource(getContext(),
                        UiResourceConstant.TRAILER_SETTINGS_REQUIRED));
            } else {
                mTextViewCameraHeightValue.setText(trailerUnits(mCameraHeightFtValue, mCameraHeightInValue));
            }
        }
        if (SystemSettingsInterfaceManager.getInstance().getStatus(
                SysInterfaceConstant.Kind.TRAILER_TYPE) == VehicleHmiConstants.DEFAULT_INT_VALUE) {
            mImageViewTrailerType.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.GRAPHICS_TRAILER_CONVENTIONAL));
            mTrailerRightArrow.setVisibility(View.INVISIBLE);
            mLinearLayoutRightArrowContainer.setVisibility(View.INVISIBLE);
            mTextViewTrailerTypeName.setVisibility(View.VISIBLE);
            mTextViewTrailerTypeName.setText(Util.getStringResource(getContext(),
                    UiResourceConstant.TRAILER_TYPE_CONVENTIONAL));

            String selectedTrailer = Util.getStringResource(getContext(),
                    UiResourceConstant.TRAILER_SETTINGS_TRAILER_TYPE);
            mTextViewTrailerType.setText(selectedTrailer);
        } else if (SystemSettingsInterfaceManager.getInstance().getStatus(
                SysInterfaceConstant.Kind.TRAILER_TYPE) == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            mImageViewTrailerType.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.GRAPHICS_TRAILER_GOOSENECK));
            mTrailerRightArrow.setVisibility(View.INVISIBLE);
            mLinearLayoutRightArrowContainer.setVisibility(View.INVISIBLE);
            mTextViewTrailerTypeName.setVisibility(View.VISIBLE);
            mTextViewTrailerTypeName.setText(Util.getStringResource(getContext(),
                    UiResourceConstant.TRAILER_TYPE_GOOSENECK_FIFTH_WHEEL));
            String selectedTrailer = Util.getStringResource(getContext(),
                    UiResourceConstant.TRAILER_SETTINGS_TRAILER_TYPE);
            mTextViewTrailerType.setText(selectedTrailer);
        } else {
            mTrailerRightArrow.setVisibility(View.VISIBLE);
            mLinearLayoutRightArrowContainer.setVisibility(View.VISIBLE);
            mTextViewTrailerTypeName.setVisibility(View.INVISIBLE);
            TraceLog.log(Log.WARN, "TrailerTypeFragment:", "None of the button selected");
        }
        TraceLog.exitLog();
    }

    /**
     * @param view : view
     * @brief Method to handle click listener of views.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "TrailerSurroundSettingsFrag:", "onclick()");
        int btnId = view.getId();
        switch (btnId) {
            case R.id.linar_layout_back_button_container:
                onBackButtonPressed();
                break;
            case R.id.text_view_trailer_length:
            case R.id.text_view_trailer_length_value:
                showDialog(Util.getStringResource(getContext(), UiResourceConstant.ENTER_TRAILER_LENGTH));
                mTextViewTrailerLength.setClickable(false);
                mTextViewTrailerLengthValue.setClickable(false);
                break;
            case R.id.text_view_trailer_width:
            case R.id.text_view_trailer_width_value:
                showDialog(Util.getStringResource(getContext(), UiResourceConstant.ENTER_TRAILER_WIDTH));
                mTextViewTrailerWidth.setClickable(false);
                mTextViewTrailerWidthValue.setClickable(false);
                break;
            case R.id.text_view_camera_height:
            case R.id.text_view_camera_height_value:
                showDialog(Util.getStringResource(getContext(), UiResourceConstant.ENTER_CAMERA_HEIGHT));
                mTextViewCameraHeight.setClickable(false);
                mTextViewCameraHeightValue.setClickable(false);
                break;
            case R.id.constraint_layout_trailer_type_container:
                viewTrierTypeFragment();
                break;
            default:
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * This method is used to show the popup
     *
     * @return
     */
    private void showDialog(String title) {
        if (!mIsTrailerKeypadShowing) {
            mIsTrailerKeypadShowing = true;
            clearPrevDialogBackstack();
            Bundle bundle = new Bundle();
            bundle.putString(VehicleHmiConstants.TRAILER_KEYPAD_POPUP_TITLE_KEY, title);
            // Create and show the dialog.
            mVehicleTrailerLengthKeyPadFragment = new VehicleTrailerLengthKeyPadFragment();
            mVehicleTrailerLengthKeyPadFragment.setOnPopupDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialogInterface) {
                    TraceLog.log(Log.INFO, "TrailerSurroundSettingsFrag:", "Popup:onDismiss()");
                    mIsTrailerKeypadShowing = false;
                    mVehicleTrailerLengthKeyPadFragment = null;
                    mTextViewTrailerLength.setClickable(true);
                    mTextViewTrailerWidth.setClickable(true);
                    mTextViewCameraHeight.setClickable(true);
                    mTextViewTrailerLengthValue.setClickable(true);
                    mTextViewCameraHeightValue.setClickable(true);
                    mTextViewTrailerWidthValue.setClickable(true);
                    refreshData();

                }
            });
            mVehicleTrailerLengthKeyPadFragment.setArguments(bundle);
            mVehicleTrailerLengthKeyPadFragment.show(getFragmentManager(), "dialog");
        } else {
            TraceLog.log(Log.INFO, "Trailer keypad is already showing ", "mIsTrailerKeypadShowing");
        }
    }

    /**
     * @brief This method is used for to lauch Trailer type fragment
     */
    private void viewTrierTypeFragment() {
        if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_TYPE) == -1) {
            SystemSettingsInterfaceManager.getInstance()
                    .setStatus(SysInterfaceConstant.Kind.TRAILER_TYPE, 0);
        }
        clearPrevDialogBackstack();
        // Create and show the dialog.
        TrailerTypeFragment newFragment = new TrailerTypeFragment();
        newFragment.setOnPopupDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                TraceLog.log(Log.INFO, "TrailerSurroundSettingsFrag:", "Popup:onDismiss()-TrailerTypeFragment");
                refreshData();
            }
        });
        newFragment.show(getFragmentManager(), "dialog");
    }

    /**
     * @brief This method is used to clear back stack.
     */
    private void clearPrevDialogBackstack() {
        FragmentTransaction ft = getFragmentManager().beginTransaction();
        Fragment prev = getFragmentManager().findFragmentByTag("dialog");
        if (prev != null) {
            ft.remove(prev);
        }
    }

    /**
     * @brief This method is used to perform actions on back button press.
     */
    private void onBackButtonPressed() {
        TraceLog.entryLog();
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            if (mData.ismBackButtonPress()) {
                getActivity().finish();
                mData.setmBackButtonPress(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
            }
            subscribeExternalKeyListner();
            dismiss();
        }
        TraceLog.exitLog();
    }

    @Override
    public void onRootViewUpdate() {
        TraceLog.log(Log.INFO, "TrailerSurroundSettingsFragment:", "onRootViewUpdate()");
    }

    @Override
    public void updateUserInterface(int id, int value) {
        TraceLog.log(Log.INFO, "TrailerSurroundSettingsFragment:", "updateUserInterface()");
    }

    @Override
    public void onNotifyPopupClosed() {
        if (mVehicleTrailerLengthKeyPadFragment != null) {
            mVehicleTrailerLengthKeyPadFragment.dismiss();
            mVehicleTrailerLengthKeyPadFragment = null;
        } else {
            TraceLog.log(Log.INFO, "TrailerSurroundSettingsFragment:", "trailerLengthKeyPadFragment is null");
        }
        //refreshData();

    }

    /**
     * @brief Method to unsubscribe tune knob
     */
    private void unSubscribeExternalKeyListner() {
        TraceLog.entryLog();
        if (mExternalInputKeyServiceInterfaceManager != null) {
            mExternalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
            mExternalInputKeyServiceInterfaceManager.subscribeBackKeyPress();
        }
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "unsubscribed external key manager");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe tune knob
     */
    private void subscribeExternalKeyListner() {
        if (mExternalInputKeyServiceInterfaceManager != null) {
            mExternalInputKeyServiceInterfaceManager.subscribeExternalKeyPress();
            mExternalInputKeyServiceInterfaceManager.unSubScribeBackPress();
        }
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "subscribed external key manager");
        TraceLog.exitLog();
    }

}
