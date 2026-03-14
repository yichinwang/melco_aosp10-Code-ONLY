/**
 * @file       CameraRvcFragment.java
 * @brief      EngModeDetailPresenter This class act as a interface between
 *             EngModeDetailFragment and  EngModeDetailModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Elakiya R
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.view;

import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.CANVAS_COLOR;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.IC_DECREMENT;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.IC_INCREMENT;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.IC_RADIO_CHECKED;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.IC_RADIO_UNCHECKED;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.POPUP_EXPORTMESSAGE_BORDER;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.POPUP_EXPORTMESSAGE_POSITIONLEFT;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.POPUP_EXPORTMESSAGE_POSITIONTOP;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.POPUP_EXPORTMESSAGE_TEXTSIZE;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.POPUP_EXPORTRESULT;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.POPUP_EXPORTRESULT_POSITIONLEFT;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.RESOLUTION_VALUE_POSITIONTOP;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Surface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.ToggleButton;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.engmode.R;
import com.mitsubishielectric.ahu.app.engmode.common.components.CameraUtils;
import com.mitsubishielectric.ahu.app.engmode.common.components.INumberPicker;
import com.mitsubishielectric.ahu.app.engmode.common.components.NumberPicker;
import com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.domain.model.PositionOnScreen;
import com.mitsubishielectric.ahu.app.engmode.domain.model.ViewItemDetails;
import com.mitsubishielectric.ahu.app.engmode.presentation.presenter.CameraRvcPresenterImpl;
import com.mitsubishielectric.ahu.app.engmode.presentation.presenter.ICameraRvcPresenter;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMCameraConfigListInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class CameraRvcFragment extends Fragment implements INumberPicker, ICameraRvcView, View.OnClickListener,
        RadioGroup.OnCheckedChangeListener, CompoundButton.OnCheckedChangeListener {

    /**
     * variable to store Hash Map.
     */
    private static final Map<Integer, PositionOnScreen> VIEW_IDS = new HashMap<>();
    /**
     * variable to store the handler delay.
     */
    private static final int HANDLER_DELAY = 500;

    /**
     * variable to store brightness label.
     */
    TextView mBrightnessLabel;

    /**
     * variable to store Hue label.
     */
    TextView mHueTextLabel;

    /**
     * variable to store Hue label.
     */
    TextView mContrastTextLabel;

    /**
     * variable to store Saturation label.
     */
    TextView mSaturationLabel;

    /**
     * variable to store Scaling label.
     */
    TextView mScalingLabel;

    /**
     * variable to store Aspect label.
     */
    TextView mAspectTextLabel;

    /**
     * variable to store PositionX label.
     */
    TextView mPositionxLabel;

    /**
     * variable to store PostionY label.
     */
    TextView mPositionyLabel;

    /**
     * variable to store PixelTop label.
     */
    TextView mPixelTopLabel;

    /**
     * variable to store PixelLeft label.
     */
    TextView mPixelLeftLabel;

    /**
     * variable to store PixelRight label.
     */
    TextView mPixelRightLabel;

    /**
     * variable to store PixelBottom label.
     */
    TextView mPixelBottomLabel;

    /**
     * variable to store Camera Resolution label.
     */
    TextView mCameraResolutionLabel;

    /**
     * variable to store Display Resolution label.
     */
    TextView mDisplayResolutionLabel;

    /**
     * variable to store Enable engmode label.
     */
    TextView mEnableEngModeLabel;

    /**
     * variable to store text label for camera result.
     */
    TextView mLabel;

    /**
     * variable to store drawable of brightness increment.
     */
    ImageButton mBrightnessIncmnt;

    /**
     * variable to store drawable of Hue increment.
     */
    ImageButton mHueIncmnt;

    /**
     * variable to store drawable of Hue increment.
     */
    ImageButton mContrastIncmnt;

    /**
     * variable to store drawable of Saturation increment.
     */
    ImageButton mSaturationIncmnt;

    /**
     * variable to store drawable of PsoitionX increment.
     */
    ImageButton mPositionXIncmnt;

    /**
     * variable to store drawable of PositionY increment.
     */
    ImageButton mPositionYIncmnt;

    /**
     * variable to store drawable of PixelTop increment.
     */
    ImageButton mPixelTopIncmnt;

    /**
     * variable to store drawable of PixelLeft increment.
     */
    ImageButton mPixelLeftIncmnt;

    /**
     * variable to store drawable of PixelRight increment.
     */
    ImageButton mPixelRightIncmnt;

    /**
     * variable to store drawable of PixelBottom increment.
     */
    ImageButton mPixelBottomIncmnt;

    /**
     * variable to store drawable of Brightness decrement.
     */
    ImageButton mBrightnessDcrmnt;

    /**
     * variable to store drawable of Hue decrement.
     */
    ImageButton mHueDcrmnt;

    /**
     * variable to store drawable of Brightness decrement.
     */
    ImageButton mContrastDcrmnt;

    /**
     * variable to store drawable of Saturation decrement.
     */
    ImageButton mSaturationDcrmnt;

    /**
     * variable to store drawable of PositionX decrement.
     */
    ImageButton mPositionXDcrmnt;

    /**
     * variable to store drawable of PositionY decrement.
     */
    ImageButton mPositionYDcrmnt;

    /**
     * variable to store drawable of PixelTop decrement.
     */
    ImageButton mPixelTopDcrmnt;

    /**
     * variable to store drawable of PixelLeft decrement.
     */
    ImageButton mPixelLeftDcrmnt;

    /**
     * variable to store drawable of PixelRight decrement.
     */
    ImageButton mPixelRightDcrmnt;

    /**
     * variable to store drawable of PixelBottom decrement.
     */
    ImageButton mPixelBottomDcrmnt;

    /**
     * variable to store brightness Number picker value.
     */
    TextView mBrightnessPickerValue;

    /**
     * variable to store Hue Number picker value.
     */
    TextView mHuePickerValue;

    /**
     * variable to store Hue Number picker value.
     */
    TextView mContrastPickerValue;

    /**
     * variable to store brightness Number picker value.
     */
    TextView mSaturationPickerValue;

    /**
     * variable to store PositionX Number picker value.
     */
    TextView mPositionxPickerValue;

    /**
     * variable to store PositionY Number picker value.
     */
    TextView mPositionyPickerValue;

    /**
     * variable to store PixelTop Number picker value.
     */
    TextView mPixelTopPickerValue;

    /**
     * variable to store PixelLeft Number picker value.
     */
    TextView mPixelLeftPickerValue;

    /**
     * variable to store PixelRight Number picker value.
     */
    TextView mPixelRightPickerValue;

    /**
     * variable to store PixelBottom Number picker value.
     */
    TextView mPixelBottomPickerValue;

    /**
     * variable to store  Camera Resolution value.
     */
    TextView mCameraResolutionValue;

    /**
     * variable to store Display Resolution value.
     */
    TextView mDisplayResolutionValue;

    /**
     * variable to store Brightness Number Picker.
     */
    NumberPicker mBrightnessNumberPicker;

    /**
     * variable to store Saturation Number Picker.
     */
    NumberPicker mContrastNumberPicker;

    /**
     * variable to store Saturation Number Picker.
     */
    NumberPicker mSaturationNumberPicker;

    /**
     * variable to store PsotionX Number Picker.
     */
    NumberPicker mPositionxNumberPicker;

    /**
     * variable to store PositionY Number Picker.
     */
    NumberPicker mPositionyNumberPicker;

    /**
     * variable to store PixelTop Number Picker.
     */
    NumberPicker mPixeltopNumberPicker;

    /**
     * variable to store PixelLeft Number Picker.
     */
    NumberPicker mPixelleftNumberPicker;

    /**
     * variable to store PixelRight Number Picker.
     */
    NumberPicker mPixelrightNumberPicker;

    /**
     * variable to store Pixelbottom Number Picker.
     */
    NumberPicker mPixelbottomNumberPicker;

    /**
     * variable to store Hue Number Picker.
     */
    NumberPicker mHueNumberPicker;

    /**
     * variable to store End Camera Button.
     */
    Button mEndCamera;

    /**
     * variable to store Export Config Button.
     */
    Button mExportConfig;

    /**
     * variable to store Import Config Button.
     */
    Button mImportConfig;

    /**
     * variable to store DownScale Radio Button.
     */
    RadioButton mDownScale;

    /**
     * variable to store UpScale Radio Button.
     */
    RadioButton mUpScale;

    /**
     * variable to store NoScale Radio Button.
     */
    RadioButton mNoScale;

    /**
     * variable to store Default Aspect Radio Button.
     */
    RadioButton mDefaultAspect;

    /**
     * variable to store Full Screen Aspect Radio Button.
     */
    RadioButton mFullscreenAspect;

    /**
     * variable to store Scaling Radio Group.
     */
    RadioGroup mRadioGroupScale;

    /**
     * variable to store Aspect Radio Group.
     */
    RadioGroup mRadioGroupAspect;

    /**
     * variable to store Enable engmode Toggle Button.
     */
    ToggleButton mEnableEngModeValue;

    /**
     * variable to store object of ICameraRvcPresenter.
     */
    private ICameraRvcPresenter mCameraRvcPresenter;

    /**
     * boolean value to check whether camera start is initiated by user.
     */
    private boolean mStartByUser;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * variable to store object of Surface.
     */
    private Surface mSurface;

    /**
     * boolean variable to clear the canvas.
     */
    private boolean mClearCanvas;

    /**
     * variable to store runnable action.
     */
    private Runnable mAction;

    /**
     * variable to store handler instance.
     */
    private Handler mHandlerInstance;

    /**
     * variable to store handler instance.
     */
    private Handler mHandler;

    /**
     * integer to store recycled state.
     */
    private boolean mIsRecycled = true;

    /**
     * variable to store Hash Map of Popup Message viewId.
     */
    private HashMap<Integer, PositionOnScreen> mViewIdsPopup;

    /**
     * variable to store ViewItemDetails array list.
     */
    private ArrayList<ViewItemDetails> mViewArrayList;

    /**
     * variable to store CameraModeFragmentView.
     */
    private View mCameraModeFragmentView;

    /**
     * variable to store camera closed state.
     */
    private boolean mIsCameraClosed = false;

    /**
     * boolean to know whether import worked
     */
    private boolean mIsImportSuccessful = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mViewIdsPopup = new HashMap<>();
        mViewArrayList = new ArrayList<>();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        mCameraModeFragmentView = inflater.inflate(R.layout
                .fragment_camera_mode_1, container, false);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_HMI_FUNCTION_ID);
        mHandlerInstance = new Handler();
        mHandler = new Handler();
        mCameraRvcPresenter = new CameraRvcPresenterImpl(this);
        new Handler().postDelayed(() -> {
            initializeview(mCameraModeFragmentView);
            mCameraRvcPresenter.initialize(getContext());
        }, CameraConstants.DELAY_ONRESUME);
        mRadioGroupScale = mCameraModeFragmentView.findViewById(R.id.radio_group_scale);
        mRadioGroupAspect = mCameraModeFragmentView.findViewById(R.id.radio_group_aspect);
        mEnableEngModeValue = mCameraModeFragmentView.findViewById(R.id
                .toggle_button_enable_engmode);
        mExportConfig = mCameraModeFragmentView.findViewById(R.id.export_config);
        mImportConfig = mCameraModeFragmentView.findViewById(R.id.import_config);
        mEndCamera = mCameraModeFragmentView.findViewById(R.id.end_camera);
        mExportConfig.setOnClickListener(this);
        mImportConfig.setOnClickListener(this);
        mEndCamera.setOnClickListener(this);
        mEnableEngModeValue.setOnCheckedChangeListener(this);
        mRadioGroupAspect.setOnCheckedChangeListener(this);
        mRadioGroupScale.setOnCheckedChangeListener(this);
        return mCameraModeFragmentView;
    }

    /**
     * @brief method to on Intialize the view.
     * @param view : view
     */
    private void initializeview(View view) {

        mBrightnessIncmnt = view.findViewById(R.id.brightness_increase);
        mViewArrayList.add(new ViewItemDetails(mBrightnessIncmnt, IC_INCREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mBrightnessDcrmnt = view.findViewById(R.id.brightness_decrease);
        mViewArrayList.add(new ViewItemDetails(mBrightnessDcrmnt, IC_DECREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mBrightnessNumberPicker = view.findViewById(R.id.brightness_number_picker);
        mBrightnessNumberPicker.addPresenterListener(this);

        mBrightnessPickerValue = view.findViewById(R.id.brightness_picker_value);
        mViewArrayList.add(new ViewItemDetails(mBrightnessPickerValue, String.valueOf(EngModeHmiConstants
                .EngModeMainList.CAMERAMODE_BRIGHTNESS), CameraConstants.NUMBERPICKER_VALUE));

        mBrightnessLabel = view.findViewById(R.id.brightness_label);
        mViewArrayList.add(new ViewItemDetails(mBrightnessLabel, getResources().getString(R.string
                .camera_info_brightness), CameraConstants.MAINLABELS));

        mHueIncmnt = view.findViewById(R.id.hue_increase);
        mViewArrayList.add(new ViewItemDetails(mHueIncmnt, IC_INCREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mHueDcrmnt = view.findViewById(R.id.hue_decrease);
        mViewArrayList.add(new ViewItemDetails(mHueDcrmnt, IC_DECREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mHueNumberPicker = view.findViewById(R.id.hue_number_picker);
        mHueNumberPicker.addPresenterListener(this);

        mHuePickerValue = view.findViewById(R.id.hue_picker_value);
        mViewArrayList.add(new ViewItemDetails(mHuePickerValue, String.valueOf(EngModeHmiConstants
                .EngModeMainList.CAMERAMODE_HUE), CameraConstants.NUMBERPICKER_VALUE));

        mHueTextLabel = view.findViewById(R.id.hue_label);
        mViewArrayList.add(new ViewItemDetails(mHueTextLabel, getResources().getString(R.string
                .camera_info_hue), CameraConstants.MAINLABELS));

        mContrastIncmnt = view.findViewById(R.id.contrast_increase);
        mViewArrayList.add(new ViewItemDetails(mContrastIncmnt, IC_INCREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mContrastDcrmnt = view.findViewById(R.id.contrast_decrease);
        mViewArrayList.add(new ViewItemDetails(mContrastDcrmnt, IC_DECREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mContrastNumberPicker = view.findViewById(R.id.contrast_number_picker);
        mContrastNumberPicker.addPresenterListener(this);

        mContrastPickerValue = view.findViewById(R.id.contrast_picker_value);
        mViewArrayList.add(new ViewItemDetails(mContrastPickerValue, String.valueOf(EngModeHmiConstants
                .EngModeMainList.CAMERAMODE_CONTRAST), CameraConstants.NUMBERPICKER_VALUE));

        mContrastTextLabel = view.findViewById(R.id.contrast_label);
        mViewArrayList.add(new ViewItemDetails(mContrastTextLabel, getResources().getString(R.string
                .camera_info_contrast), CameraConstants.MAINLABELS));

        mSaturationIncmnt = view.findViewById(R.id.saturation_increase);
        mViewArrayList.add(new ViewItemDetails(mSaturationIncmnt, IC_INCREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mSaturationDcrmnt = view.findViewById(R.id.saturation_decrease);
        mViewArrayList.add(new ViewItemDetails(mSaturationDcrmnt, IC_DECREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mSaturationPickerValue = view.findViewById(R.id.saturation_picker_value);
        mViewArrayList.add(new ViewItemDetails(mSaturationPickerValue, String.valueOf(EngModeHmiConstants
                .EngModeMainList.CAMERAMODE_SATURATION), CameraConstants.NUMBERPICKER_VALUE));

        mSaturationLabel = view.findViewById(R.id.saturation_label);
        mViewArrayList.add(new ViewItemDetails(mSaturationLabel, getResources().getString(R.string
                .camera_info_saturation), CameraConstants.MAINLABELS));

        mSaturationNumberPicker = view.findViewById(R.id.saturation_number_picker);
        mSaturationNumberPicker.addPresenterListener(this);

        mPositionXIncmnt = view.findViewById(R.id.positionx_increase);
        mViewArrayList.add(new ViewItemDetails(mPositionXIncmnt, IC_INCREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mPositionXDcrmnt = view.findViewById(R.id.positionx_decrease);
        mViewArrayList.add(new ViewItemDetails(mPositionXDcrmnt, IC_DECREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mPositionxPickerValue = view.findViewById(R.id.positionx_picker_value);
        mViewArrayList.add(new ViewItemDetails(mPositionxPickerValue, String.valueOf(EngModeHmiConstants
                .EngModeMainList.CAMERAMODE_POSITION_SATRT_X), CameraConstants.NUMBERPICKER_VALUE));

        mPositionxLabel = view.findViewById(R.id.positionx_label);
        mViewArrayList.add(new ViewItemDetails(mPositionxLabel, getResources().getString(R.string
                .camera_info_positionX), CameraConstants.MAINLABELS));

        mPositionxNumberPicker = view.findViewById(R.id.positionx_number_picker);
        mPositionxNumberPicker.addPresenterListener(this);

        mPositionYIncmnt = view.findViewById(R.id.positiony_increase);
        mViewArrayList.add(new ViewItemDetails(mPositionYIncmnt, IC_INCREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mPositionYDcrmnt = view.findViewById(R.id.positiony_decrease);
        mViewArrayList.add(new ViewItemDetails(mPositionYDcrmnt, IC_DECREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mPositionyPickerValue = view.findViewById(R.id.positiony_picker_value);
        mViewArrayList.add(new ViewItemDetails(mPositionyPickerValue, String.valueOf(EngModeHmiConstants
                .EngModeMainList.CAMERAMODE_POSITION_SATRT_Y), CameraConstants.NUMBERPICKER_VALUE));

        mPositionyLabel = view.findViewById(R.id.positiony_label);
        mViewArrayList.add(new ViewItemDetails(mPositionyLabel, getResources().getString(R.string
                .camera_info_positionY), CameraConstants.MAINLABELS));

        mPositionyNumberPicker = view.findViewById(R.id.positiony_number_picker);
        mPositionyNumberPicker.addPresenterListener(this);

        mPixelBottomIncmnt = view.findViewById(R.id.pixeldown_increase);
        mViewArrayList.add(new ViewItemDetails(mPixelBottomIncmnt, IC_INCREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mPixelBottomDcrmnt = view.findViewById(R.id.pixeldown_decrease);
        mViewArrayList.add(new ViewItemDetails(mPixelBottomDcrmnt, IC_DECREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mPixelBottomPickerValue = view.findViewById(R.id.pixeldown_picker_value);
        mViewArrayList.add(new ViewItemDetails(mPixelBottomPickerValue, String.valueOf(EngModeHmiConstants
                .EngModeMainList.CAMERAMODE_PIXEL_CUT_BOTTOM), CameraConstants.NUMBERPICKER_VALUE));

        mPixelBottomLabel = view.findViewById(R.id.pixeldown_label);
        mViewArrayList.add(new ViewItemDetails(mPixelBottomLabel, getResources().getString(R.string
                .camera_info_pixelcut_bottom), CameraConstants.MAINLABELS));

        mPixelbottomNumberPicker = view.findViewById(R.id.pixeldown_number_picker);
        mPixelbottomNumberPicker.addPresenterListener(this);

        mPixelTopIncmnt = view.findViewById(R.id.pixeltop_increase);
        mViewArrayList.add(new ViewItemDetails(mPixelTopIncmnt, IC_INCREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mPixelTopDcrmnt = view.findViewById(R.id.pixeltop_decrease);
        mViewArrayList.add(new ViewItemDetails(mPixelTopDcrmnt, IC_DECREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mPixelTopPickerValue = view.findViewById(R.id.pixeltop_picker_value);
        mViewArrayList.add(new ViewItemDetails(mPixelTopPickerValue, String.valueOf(EngModeHmiConstants
                .EngModeMainList.CAMERAMODE_PIXEL_CUT_TOP), CameraConstants.NUMBERPICKER_VALUE));

        mPixeltopNumberPicker = view.findViewById(R.id.pixeltop_number_picker);
        mPixeltopNumberPicker.addPresenterListener(this);

        mPixelTopLabel = view.findViewById(R.id.pixeltop_label);
        mViewArrayList.add(new ViewItemDetails(mPixelTopLabel, getResources().getString(R.string
                .camera_info_pixelcut_top), CameraConstants.MAINLABELS));

        mPixelLeftIncmnt = view.findViewById(R.id.pixelleft_increase);
        mViewArrayList.add(new ViewItemDetails(mPixelLeftIncmnt, IC_INCREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mPixelLeftDcrmnt = view.findViewById(R.id.pixelleft_decrease);
        mViewArrayList.add(new ViewItemDetails(mPixelLeftDcrmnt, IC_DECREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mPixelLeftPickerValue = view.findViewById(R.id.pixelleft_picker_value);
        mViewArrayList.add(new ViewItemDetails(mPixelLeftPickerValue, String.valueOf(EngModeHmiConstants
                .EngModeMainList.CAMERAMODE_PIXEL_CUT_LEFT), CameraConstants.NUMBERPICKER_VALUE));

        mPixelLeftLabel = view.findViewById(R.id.pixelleft_label);
        mViewArrayList.add(new ViewItemDetails(mPixelLeftLabel, getResources().getString(R.string
                .camera_info_pixelcut_left), CameraConstants.MAINLABELS));

        mPixelleftNumberPicker = view.findViewById(R.id.pixelleft_number_picker);
        mPixelleftNumberPicker.addPresenterListener(this);

        mPixelRightIncmnt = view.findViewById(R.id.pixelright_increase);
        mViewArrayList.add(new ViewItemDetails(mPixelRightIncmnt, IC_INCREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mPixelRightDcrmnt = view.findViewById(R.id.pixelright_decrease);
        mViewArrayList.add(new ViewItemDetails(mPixelRightDcrmnt, IC_DECREMENT,
                CameraConstants.NUMBERPICKER_DRAWABLES));

        mPixelRightPickerValue = view.findViewById(R.id.pixelright_picker_value);
        mViewArrayList.add(new ViewItemDetails(mPixelRightPickerValue, String.valueOf(EngModeHmiConstants
                .EngModeMainList.CAMERAMODE_PIXEL_CUT_RIGHT), CameraConstants.NUMBERPICKER_VALUE));

        mPixelRightLabel = view.findViewById(R.id.pixelright_label);
        mViewArrayList.add(new ViewItemDetails(mPixelRightLabel, getResources().getString(R.string
                .camera_info_pixelcut_right), CameraConstants.MAINLABELS));

        mPixelrightNumberPicker = view.findViewById(R.id.pixelright_number_picker);
        mPixelrightNumberPicker.addPresenterListener(this);

        mScalingLabel = view.findViewById(R.id.scale_label);
        mViewArrayList.add(new ViewItemDetails(mScalingLabel, getResources().getString(R.string
                .camera_info_scale), CameraConstants.MAINLABELS));

        mAspectTextLabel = view.findViewById(R.id.aspect_label);
        mViewArrayList.add(new ViewItemDetails(mAspectTextLabel, getResources().getString(R.string
                .camera_info_aspect), CameraConstants.MAINLABELS));

        mCameraResolutionLabel = view.findViewById(R.id.cameraresolution_property_name);
        mViewArrayList.add(new ViewItemDetails(mCameraResolutionLabel,
                getResources().getString(R.string.camera_info_camera_resolution),
                CameraConstants.MAINLABELS));

        mDisplayResolutionLabel = view.findViewById(R.id.displayresolution_property_name);
        mViewArrayList.add(new ViewItemDetails(mDisplayResolutionLabel,
                getResources().getString(R.string.camera_info_display_resolution),
                CameraConstants.MAINLABELS));

        mEnableEngModeLabel = view.findViewById(R.id.enable_engmode_label);
        mViewArrayList.add(new ViewItemDetails(mEnableEngModeLabel,
                getResources().getString(R.string.camera_info_enable_resolution),
                CameraConstants.MAINLABELS));

        mCameraResolutionValue = view.findViewById(R.id.cameraresolution_property_value);
        mViewArrayList.add(new ViewItemDetails(mCameraResolutionValue, String.valueOf(EngModeHmiConstants
                .EngModeMainList.CAMERAMODE_CAMERA_RESOLUTION), CameraConstants.RESOLUTION_VALUE));

        mDisplayResolutionValue = view.findViewById(R.id.displayresolution_property_value);
        mViewArrayList.add(new ViewItemDetails(mDisplayResolutionValue, String.valueOf(EngModeHmiConstants
                .EngModeMainList.CAMERAMODE_DISPLAY_RESOLUTION), CameraConstants.RESOLUTION_VALUE));

        mEnableEngModeValue = view.findViewById(R.id.toggle_button_enable_engmode);
        mViewArrayList.add(new ViewItemDetails(mEnableEngModeValue, IC_RADIO_UNCHECKED,
                CameraConstants.TOGGLEBUTTON_DRAWABLES));

        mEndCamera = view.findViewById(R.id.end_camera);
        mViewArrayList.add(new ViewItemDetails(mEndCamera, getResources().getString(R.string
                .camera_info_endcamera), CameraConstants.BUTTONS));

        mExportConfig = view.findViewById(R.id.export_config);
        mViewArrayList.add(new ViewItemDetails(mExportConfig, getResources().getString(R.string
                .camera_info_export_config), CameraConstants.BUTTONS));

        mImportConfig = view.findViewById(R.id.import_config);
        mViewArrayList.add(new ViewItemDetails(mImportConfig, getResources().getString(R.string
                .camera_info_import_config), CameraConstants.BUTTONS));

        mUpScale = view.findViewById(R.id.upscale_radio_button);
        mViewArrayList.add(new ViewItemDetails(mUpScale, IC_RADIO_UNCHECKED,
                CameraConstants.TOGGLEBUTTON_DRAWABLES));

        mDownScale = view.findViewById(R.id.downscale_radio_button);
        mViewArrayList.add(new ViewItemDetails(mDownScale, IC_RADIO_UNCHECKED,
                CameraConstants.TOGGLEBUTTON_DRAWABLES));

        mNoScale = view.findViewById(R.id.noscale_radio_button);
        mViewArrayList.add(new ViewItemDetails(mNoScale, IC_RADIO_UNCHECKED,
                CameraConstants.TOGGLEBUTTON_DRAWABLES));

        mDefaultAspect = view.findViewById(R.id.default_radio_button);
        mViewArrayList.add(new ViewItemDetails(mDefaultAspect, IC_RADIO_UNCHECKED,
                CameraConstants.TOGGLEBUTTON_DRAWABLES));

        mFullscreenAspect = view.findViewById(R.id.fullscreen_radio_button);
        mViewArrayList.add(new ViewItemDetails(mFullscreenAspect,
                IC_RADIO_UNCHECKED, CameraConstants.TOGGLEBUTTON_DRAWABLES));

        TextView upscaleLabel = view.findViewById(R.id.upscale_label);
        mViewArrayList.add(new ViewItemDetails(upscaleLabel, getResources().getString(R.string
                .camera_info_upscale), CameraConstants.RADIOBUTTON_LABELS));

        mViewArrayList.add(new ViewItemDetails(view.findViewById(R.id.downscale_label),
                getResources().getString(R.string.camera_info_downscale),
                CameraConstants.RADIOBUTTON_LABELS));

        mViewArrayList.add(new ViewItemDetails(view.findViewById(R.id.noscale_label),
                getResources().getString(R.string.camera_info_noscale),
                CameraConstants.RADIOBUTTON_LABELS));

        mViewArrayList.add(new ViewItemDetails(view.findViewById(R.id.fullscreen_label),
                getResources().getString(R.string.camera_info_fullscreen_aspect),
                CameraConstants.RADIOBUTTON_LABELS));

        mViewArrayList.add(new ViewItemDetails(view.findViewById(R.id.default_label),
                getResources().getString(R.string.camera_info_default_aspect),
                CameraConstants.RADIOBUTTON_LABELS));

        mViewArrayList.add(new ViewItemDetails(view.findViewById(R.id.poplayout_id),
                getResources().getString(R.string.camera_popup), CameraConstants.POPUP_EXPORTRESULT));

        mLogUtility.info(EngModeLogIds.CAMERAMODE_FRAGMENT_INTIALIZE_IDS);
    }


    /**
     * @brief method to on update the toggle aspect status.
     * @param toggleButtonClicked : mSurface
     * @param toggleButtonOne : toggleButtonClicked
     */
    private void updateToggleAspect(RadioButton toggleButtonClicked, RadioButton toggleButtonOne) {
        synchronized (this) {
            PositionOnScreen detailsData = VIEW_IDS.get(toggleButtonClicked.getId());
            detailsData.setValue(CameraConstants.CHECKED);
            VIEW_IDS.put(toggleButtonClicked.getId(), detailsData);

            mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_UPDATETOGGLEASPECT_DETAILS,
                    "text:" + toggleButtonClicked.getText() + "id:"
                            + toggleButtonClicked.getId() + "getvalue" + detailsData.getValue());

            detailsData = VIEW_IDS.get(toggleButtonOne.getId());
            detailsData.setValue(CameraConstants.UNCHECKED);
            VIEW_IDS.put(toggleButtonOne.getId(), detailsData);
            mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_UPDATETOGGLEASPECT_DETAILS_ONE,
                    "text:" + toggleButtonOne.getText() + "id:"
                            + toggleButtonOne.getId() + "getvalue" + detailsData.getValue());
        }
    }

    /**
     * @brief method to on update the toggle scale status.
     * @param toggleButtonClicked : clicked button
     * @param toggleButtonOne : radio button adjacent
     * @param toggleButtonTwo : radio button adjacent
     */
    private void updateToggleScale(RadioButton toggleButtonClicked, RadioButton toggleButtonOne,
                                   RadioButton toggleButtonTwo) {
        synchronized (this) {
            PositionOnScreen detailsData = VIEW_IDS.get(toggleButtonClicked.getId());
            detailsData.setValue(CameraConstants.CHECKED);
            VIEW_IDS.put(toggleButtonClicked.getId(), detailsData);

            mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_UPDATETOGGLESCALE_DETAILS,
                    "text:" + toggleButtonClicked.getText() + "id:"
                            + toggleButtonClicked.getId() + "getvalue" + detailsData.getValue());

            detailsData = VIEW_IDS.get(toggleButtonOne.getId());
            detailsData.setValue(CameraConstants.UNCHECKED);
            VIEW_IDS.put(toggleButtonOne.getId(), detailsData);
            mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_UPDATETOGGLESCALE_DETAILS_ONE,
                    "text:" + toggleButtonOne.getText() + "id:"
                            + toggleButtonOne.getId() + "getvalue" + detailsData.getValue());

            detailsData = VIEW_IDS.get(toggleButtonTwo.getId());
            detailsData.setValue(CameraConstants.UNCHECKED);
            VIEW_IDS.put(toggleButtonTwo.getId(), detailsData);
            mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_UPDATETOGGLESCALE_DETAILS_TWO,
                    "text:" + toggleButtonTwo.getText() + "id:"
                            + toggleButtonTwo.getId() + "getvalue" + detailsData.getValue());

        }
    }

    /**
     * @brief method to get bind status from service.
     * @param bindStatus : bind status
     */
    @Override
    public void updateBindStatus(int bindStatus) {
        TraceLog.entryLog();
        if (bindStatus == CameraConstants.BIND_SUCCESS) {
            mLogUtility.info(EngModeLogIds.CAMERA_RVC_FRAGMENT_UPDATEBINDSTATUS, bindStatus);
            mStartByUser = true;
            mCameraRvcPresenter.setEngModeStatus(getContext(), true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to notify camera status.
     * @param status :  status of camera
     */
    @Override
    public void notifyCameraStatus(int status) {
        TraceLog.entryLog();
        mLogUtility.info(EngModeLogIds.CAMERA_RVC_FRAGMENT_NOTIFY_CAMERA_STATUS, status);

        if (status == NormalRvcAppServiceConstants.ICameraStatus.CAMERA_STARTED) {
            mSurface = mCameraRvcPresenter.getSurface();
            String surface = "surface" + mSurface;
            mLogUtility.info(EngModeLogIds.CAMERA_RVC_FRAGMENT_NOTIFY_CAMERA_SURFACE, surface);
            mHandler.post(() -> {
                if (mSurface != null) {
                    drawCanvas(mSurface);
                } else {
                    mLogUtility.info(EngModeLogIds.CAMERA_RVC_FRAGMENT_SURFACE_NULL,
                            "camera surface is null:" + mSurface);
                }
            });
        } else if (status == NormalRvcAppServiceConstants.ICameraStatus.CAMERA_STOPPED) {
            mClearCanvas = true;
            if (mSurface != null) {
                Canvas canvas = mSurface.lockHardwareCanvas();
                canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
                mSurface.unlockCanvasAndPost(canvas);
                mSurface.release();
            }
            mLogUtility.info(EngModeLogIds.CAMERA_RVC_FRAGMENT_NOTIFY_CAMERA_STATUS_CAMERA_STOPPED,
                    status);
            mLogUtility.info(EngModeLogIds.CAMERA_RVC_FRAGMENT_NOTIFY_CAMERA_STATUS_CAMERA_STOPPED_ENGMODE_STATUS,
                    mCameraRvcPresenter.getEngModeStatus());
            if (mCameraRvcPresenter.getEngModeStatus() && !mIsCameraClosed) {
                boolean engModeStatus = mCameraRvcPresenter.setEngModeStatus(getContext(), false);
                String log = "notifyCameraStatus : enable config state " + mEnableEngModeValue.isChecked()
                        + " engModeStatus : " + engModeStatus  + " isCameraClosed " + mIsCameraClosed;
                mLogUtility.info(EngModeLogIds.CAMERA_RVC_FRAGMENT_END_CAMERA_STATUS, log);
                mCameraRvcPresenter.endConfig(mEnableEngModeValue.isChecked());
            }

            if (getActivity() != null) {
                getActivity().finish();
            }

        } else if (status == NormalRvcAppServiceConstants.ICameraStatus.CAMERA_ACTIVATED) {
            if (mSurface != null) {
                Canvas canvas = mSurface.lockHardwareCanvas();
                canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
                mSurface.unlockCanvasAndPost(canvas);
            }

        } else if (status == NormalRvcAppServiceConstants.ICameraStatus.CAMERA_UNAVAILABLE) {
            mLogUtility.info(EngModeLogIds.CAMERA_RVC_FRAGMENT_NOTIFY_CAMERA_STATUS_CAMERA_UNAVAILABLE,
                    status);
        } else {
            mLogUtility.info(EngModeLogIds.CAMERA_RVC_FRAGMENT_NOTIFY_CAMERA_STATUS_CAMERA_INVALID,
                    status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to draw text and button on the canvas of the surface.
     * @param surface : surface to draw text and icon.
     */
    private void drawCanvas(final Surface surface) {
        TraceLog.entryLog();
        if (surface.isValid()) {
            final Canvas canvas = surface.lockHardwareCanvas();
            if (!mClearCanvas) {
                canvas.drawColor(Color.parseColor(CANVAS_COLOR), PorterDuff.Mode.SRC);
                mHandlerInstance.postDelayed(mAction = () -> {
                    if (surface.isValid()) {
                        Canvas canvas1 = surface.lockHardwareCanvas();
                        //Change it to not equal.
                        if (mStartByUser) {
                            mLogUtility.info(EngModeLogIds
                                            .CAMERA_RVC_FRAGMENT_DRAWCANVAS_DRAW_OVERLAY_BUTTONS);
                            redrawCanvas(canvas1);
                            drawOverlaybuttons(canvas1);
                        }
                        mStartByUser = false;
                        surface.unlockCanvasAndPost(canvas1);
                    }
                }, HANDLER_DELAY);
            } else {
                redrawCanvas(canvas);
                drawOverlaybuttons(canvas);
                mLogUtility.info(EngModeLogIds
                        .CAMERA_RVC_FRAGMENT_DRAWCANVAS_DRAW_OVERLAY_BUTTONS_CLEARCANVAS);
            }
            surface.unlockCanvasAndPost(canvas);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to update the number picker value in the canvas.
     * @param surface : surface to draw text and icon.
     */
    private void updateCanVasView(final Surface surface) {
        synchronized (this) {
            if ((surface != null) && (mIsRecycled && surface.isValid())) {
                final Canvas canvas = surface.lockHardwareCanvas();
                canvas.drawColor(Color.parseColor(CANVAS_COLOR), PorterDuff.Mode.SRC);
                mIsRecycled = false;
                mHandler.postDelayed(() -> {
                    mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_UPDATECANVAS_CANVAS_UPDATING);
                    drawOverlaybuttons(canvas);
                    surface.unlockCanvasAndPost(canvas);
                    mIsRecycled = true;
                }, CameraConstants.DELAY_ONREDRAW);
            }
        }
    }

    /**
     * @brief Method to draw the overlay buttons on Canvas.
     */
    private void drawOverlaybuttons(Canvas canvas) {

        String scale = mCameraRvcPresenter.getCameraModeInfo(EngModeHmiConstants.EngModeMainList
                .CAMERAMODE_SCALE);
        mLogUtility.info(EngModeLogIds
                .CAMERA_RVC_FRAGMENT_DRAWOVERLAYBUTTONS_SCALE_VALUE, scale);
        if (scale.equals(CameraConstants.NOSCALE)) {
            updateToggleScale(mNoScale, mDownScale, mUpScale);
        } else if (scale.equals(CameraConstants.UPSCALE)) {
            updateToggleScale(mUpScale, mDownScale, mNoScale);
        } else if (scale.equals(CameraConstants.DOWNSCALE)) {
            updateToggleScale(mDownScale, mUpScale, mNoScale);
        } else {
            mLogUtility.info(EngModeLogIds
                    .CAMERA_RVC_FRAGMENT_SCALE_VALUE_INVALID, scale);
        }

        String aspect = mCameraRvcPresenter.getCameraModeInfo(EngModeHmiConstants.EngModeMainList
                .CAMERAMODE_ASPECT);
        mLogUtility.info(EngModeLogIds
                .CAMERA_RVC_FRAGMENT_DRAWOVERLAYBUTTONS_ASPECT_VALUE, aspect);
        if (aspect.equals(CameraConstants.DEFAULT_ASPECT)) {
            updateToggleAspect(mDefaultAspect, mFullscreenAspect);
        } else if (aspect.equals(CameraConstants.FULLSCREEN_ASPECT)) {
            updateToggleAspect(mFullscreenAspect, mDefaultAspect);
        } else {
            mLogUtility.info(EngModeLogIds
                    .CAMERA_RVC_FRAGMENT_ASPECT_VALUE_INVALID, scale);
        }

        mLogUtility.info(EngModeLogIds
                .CAMERA_RVC_FRAGMENT_VIEWID, "ViewID Size:" + VIEW_IDS.size());

        for (Map.Entry<Integer, PositionOnScreen> entry : VIEW_IDS.entrySet()) {
            PositionOnScreen positions = entry.getValue();
            Integer integer = entry.getKey();
            drawViews(canvas, positions, integer);
        }

        if (mIsImportSuccessful) {
            resetDrawables();
            mIsImportSuccessful = false;
        }

    }

    /**
     * @brief Method to draw individual views on the canvas.
     */
    private void drawViews(Canvas canvas, PositionOnScreen positions, Integer viewId) {
        Drawable drawable;
        Paint paint;
        mLogUtility.info(EngModeLogIds
                .CAMERA_RVC_FRAGMENT_VIEWDETAILS, "View Type:" + positions.getmIsImageTag());
        switch (positions.getmIsImageTag()) {
            case CameraConstants.NUMBERPICKER_DRAWABLES:
                paint = new Paint();
                paint.setColor(Color.BLACK);
                int positionleft =  getResources().getInteger(R.integer.position_left);
                int positiontop =  getResources().getInteger(R.integer.position_top);
                int positionright =  getResources().getInteger(R.integer.position_right);
                int positionbottom =  getResources().getInteger(R.integer.position_bottom);
                canvas.drawRect((float) (positions.getmPositionLeft() - positionleft),
                        (float) (positions.getmPositionTop() - positiontop),
                        (float) (positions.getmPositionRight() + positionright),
                        (float) (positions.getmPositionBottom() + positionbottom), paint);
                drawable = CameraUtils.getResourceImage(getContext(), positions.getmDrawableName());
                if (drawable != null) {
                    drawable.setBounds(positions.getmPositionLeft(), positions.getmPositionTop(),
                            positions.getmPositionRight(), positions.getmPositionBottom());
                    drawable.draw(canvas);
                }
                break;

            case CameraConstants.TOGGLEBUTTON_DRAWABLES:
                RadioButton radioButton = null;
                View view = mCameraModeFragmentView.findViewById(viewId);
                if (view instanceof RadioButton) {
                    radioButton = (RadioButton) view;
                }
                mLogUtility.info(EngModeLogIds
                        .CAMERA_RVC_FRAGMENT_TOGGLEBUTTON_DRAWABLES, positions.getValue());
                if (positions.getValue() == CameraConstants.CHECKED) {
                    drawable = CameraUtils.getResourceImage(getContext(), IC_RADIO_CHECKED);
                    if (mIsImportSuccessful) {
                        if (radioButton != null) {
                            radioButton.setChecked(true);
                        }
                    }
                } else {
                    drawable = CameraUtils.getResourceImage(getContext(), IC_RADIO_UNCHECKED);
                    if (mIsImportSuccessful) {
                        if (radioButton != null) {
                            radioButton.setChecked(false);
                        }
                    }
                }
                if (drawable != null) {
                    drawable.setBounds(positions.getmPositionLeft(), positions.getmPositionTop(),
                            positions.getmPositionRight(), positions.getmPositionBottom());
                    drawable.draw(canvas);
                }
                break;

            case CameraConstants.MAINLABELS:
                paint = new Paint();
                paint.setColor(Color.WHITE);
                paint.setTextSize(getResources().getDimension(R.dimen.camera_mode_text_size));
                int topValue;
                if (positions.getmDrawableName().equals(getString(R.string.camera_info_scale))
                        || positions.getmDrawableName().equals(getString(R.string.camera_info_aspect))) {
                    topValue = (positions.getmPositionTop() + getResources().getInteger(R.integer.label_mar_top))
                            + getResources().getInteger(R.integer.radio_label_top_mar);
                } else if (positions.getmDrawableName().equals(getString(R.string.camera_info_enable_resolution))) {
                    topValue = (positions.getmPositionTop() + getResources().getInteger(R.integer.label_mar_top))
                            + getResources().getInteger(R.integer.radio_label_enable_top_mar);
                } else {
                    topValue = (positions.getmPositionTop() + getResources().getInteger(R.integer.label_mar_top));
                }
                canvas.drawText(positions.getmDrawableName(), (float) positions.getmPositionLeft(),
                        (float) topValue, paint);
                break;

            case CameraConstants.RADIOBUTTON_LABELS:
                paint = new Paint();
                paint.setColor(Color.WHITE);
                paint.setTextSize(getResources().getDimension(R.dimen.camera_mode_num_picker_text_size));
                canvas.drawText(positions.getmDrawableName(), (float) positions.getmPositionLeft(),
                        (float) (positions.getmPositionTop()
                                + getResources().getInteger(R.integer.radio_text_mar_top)), paint);
                break;

            case CameraConstants.NUMBERPICKER_VALUE:
                paint = new Paint();
                paint.setColor(Color.BLACK);

                int numpickerpositionleft =  getResources().getInteger(R.integer.number_picker_position_left);
                int numpickerpositiontop =  getResources().getInteger(R.integer.number_picker_position_top);
                int numpickerpositionright =  getResources().getInteger(R.integer.number_picker_position_right);
                int numpickerpositionbottom =  getResources().getInteger(R.integer.number_picker_position_bottom);
                canvas.drawRect((float) (positions.getmPositionLeft() - numpickerpositionleft),
                        (float) (positions.getmPositionTop() - numpickerpositiontop),
                        (float) (positions.getmPositionRight() + numpickerpositionright),
                        (float) (positions.getmPositionBottom() + numpickerpositionbottom), paint);
                paint = new Paint();
                paint.setColor(Color.WHITE);
                paint.setTextSize(getResources().getDimension(R.dimen.camera_mode_num_picker_text_size));

                TextView tv = mCameraModeFragmentView.findViewById(viewId);
                tv.setText(mCameraRvcPresenter.getCameraModeInfo(Integer
                        .valueOf(positions.getmDrawableName())));
                tv.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                int numpickertextpositionleft =  (positions.getmPositionLeft() + positions.getmPositionRight()) / 2;

                if (!TextUtils.isEmpty(tv.getText())) {
                    numpickertextpositionleft -= (tv.getText().length() * 10);
                }
                canvas.drawText(tv.getText().toString(), (float) numpickertextpositionleft,
                        (float) (positions.getmPositionTop()
                                + getResources().getInteger(R.integer.number_picker_mar_top)), paint);
                break;

            case CameraConstants.RESOLUTION_VALUE:
                paint = new Paint();
                paint.setColor(Color.WHITE);
                paint.setTextSize(getResources().getDimension(R.dimen.camera_mode_text_size));
                TextView tvresolution = mCameraModeFragmentView.findViewById(viewId);
                tvresolution.setText(mCameraRvcPresenter.getCameraModeInfo(Integer
                        .valueOf(positions.getmDrawableName())));
                canvas.drawText(tvresolution.getText().toString(), (float) positions
                        .getmPositionLeft(), (float) (positions.getmPositionTop()
                        + RESOLUTION_VALUE_POSITIONTOP), paint);
                break;

            case CameraConstants.BUTTONS:
                paint = new Paint();
                paint.setColor(Color.parseColor("#e60186"));
                canvas.drawRect((float) positions.getmPositionLeft(), (float) positions.getmPositionTop(),
                        (float) positions.getmPositionRight(), (float) positions.getmPositionBottom(), paint);
                paint = new Paint();
                paint.setColor(Color.WHITE);
                paint.setTextSize(getResources().getDimension(R.dimen.camera_mode_text_size));
                int buttonPositionleft =  getResources().getInteger(R.integer.button_position_left);
                int buttonPositiontop =  getResources().getInteger(R.integer.button_position_top);
                canvas.drawText(positions.getmDrawableName(), (float) (positions
                                .getmPositionLeft() + buttonPositionleft),
                        (float) (positions.getmPositionTop() + buttonPositiontop
                                + getResources().getInteger(R.integer.btn_mar_top)), paint);
                break;

            case CameraConstants.POPUP_EXPORTMESSAGE:
                paint = new Paint();
                paint.setColor(Color.RED);
                canvas.drawRect(positions.getmPositionLeft(), positions.getmPositionTop(),
                        positions.getmPositionRight(), positions.getmPositionBottom(), paint);
                paint = new Paint();
                paint.setColor(Color.WHITE);
                canvas.drawRect((float) (positions.getmPositionLeft() + POPUP_EXPORTMESSAGE_BORDER),
                        (float) (positions.getmPositionTop() + POPUP_EXPORTMESSAGE_BORDER),
                        (float) (positions.getmPositionRight() - POPUP_EXPORTMESSAGE_BORDER),
                        (float) (positions.getmPositionBottom() - POPUP_EXPORTMESSAGE_BORDER),
                        paint);
                paint.setColor(Color.BLACK);
                paint.setTextSize(POPUP_EXPORTMESSAGE_TEXTSIZE);
                canvas.drawText(positions.getmDrawableName(), (float) (positions.getmPositionLeft()
                        + POPUP_EXPORTMESSAGE_POSITIONLEFT), (float) (positions.getmPositionTop()
                        + POPUP_EXPORTMESSAGE_POSITIONTOP), paint);
                break;

            case CameraConstants.POPUP_EXPORTRESULT:
                paint = new Paint();
                paint.setColor(Color.RED);
                canvas.drawRect(positions.getmPositionLeft(), positions.getmPositionTop(),
                        positions.getmPositionRight(), positions.getmPositionBottom(), paint);
                paint = new Paint();
                paint.setColor(Color.WHITE);
                canvas.drawRect((float) (positions.getmPositionLeft() + POPUP_EXPORTMESSAGE_BORDER),
                        (float) (positions.getmPositionTop() + POPUP_EXPORTMESSAGE_BORDER),
                        (float) (positions.getmPositionRight() - POPUP_EXPORTMESSAGE_BORDER),
                        (float) (positions.getmPositionBottom()  - POPUP_EXPORTMESSAGE_BORDER),
                        paint);
                paint.setColor(Color.BLACK);
                paint.setTextSize(POPUP_EXPORTMESSAGE_TEXTSIZE);
                canvas.drawText(positions.getmDrawableName(), (float) (positions.getmPositionLeft()
                                + POPUP_EXPORTRESULT_POSITIONLEFT),
                        (float) (positions.getmPositionTop() + POPUP_EXPORTMESSAGE_POSITIONTOP), paint);
                break;
            default:
                break;
        }
    }

    /**
     * @brief Method to re-draw on the canvas of the surface.
     * @param canvas : canvas of surface.
     */
    private void redrawCanvas(Canvas canvas) {
        TraceLog.entryLog();
        if (canvas != null) {
            canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
            mClearCanvas = false;
            mLogUtility.info(EngModeLogIds
                    .CAMERA_RVC_FRAGMENT_REDRAWCANVAS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        new Handler().postDelayed(() -> {
            Collections.reverse(mViewArrayList);
            for (ViewItemDetails itemDetails : mViewArrayList) {
                View view = itemDetails.getmView();
                if (view != null) {
                    Rect rectf = new Rect();
                    view.getGlobalVisibleRect(rectf);
                    PositionOnScreen positions = new PositionOnScreen();
                    positions.setmPositionBottom(rectf.bottom);
                    positions.setmPositionLeft(rectf.left);
                    positions.setmPositionRight(rectf.right);
                    positions.setmPositionTop(rectf.top);
                    positions.setmIsImageTag(itemDetails.getTag());
                    positions.setmDrawableName(itemDetails.getmDrawableName());
                    VIEW_IDS.put(view.getId(), positions);
                }
            }
            mLogUtility.info(EngModeLogIds
                    .CAMERA_RVC_FRAGMENT_VIEWID, " OnResume ViewID Size:" + VIEW_IDS.size());
            PositionOnScreen newp = VIEW_IDS.get(R.id.poplayout_id);
            mViewIdsPopup.put(R.id.poplayout_id, newp);
            VIEW_IDS.remove(R.id.poplayout_id);
            mViewArrayList.clear();
        }, CameraConstants.DELAY_ONRESUME);
    }

    /**
     * @brief Method to destroy the view.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        mLogUtility.terminate();
        mCameraRvcPresenter.deInitialize();
        if (mHandlerInstance != null) {
            mHandlerInstance.removeCallbacks(mAction);
        }
        if (mHandler != null) {
            mHandler.removeCallbacksAndMessages(null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to View onClick.
     * @param view : view when clicked.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        switch (view.getId()) {
            case R.id.end_camera:
                mIsCameraClosed = true;
                boolean engModeStatus = mCameraRvcPresenter.setEngModeStatus(getContext(), false);
                String log = "enable config state " + mEnableEngModeValue.isChecked()
                        + " engModeStatus : " + engModeStatus + " isCameraClosed " + mIsCameraClosed;
                mLogUtility.info(EngModeLogIds.CAMERA_RVC_FRAGMENT_END_CAMERA_STATUS_ON_CLICK, log);
                mCameraRvcPresenter.endConfig(mEnableEngModeValue.isChecked());
                break;
            case R.id.export_config:
                mLogUtility.info(EngModeLogIds
                        .CAMERA_RVC_FRAGMENT_EXPORTING_TO_USB);
                Boolean result = mCameraRvcPresenter.exportCameraConfiguration(getContext());
                showPopup(getResources().getString(R.string.export_content),
                        CameraConstants.POPUP_EXPORTMESSAGE);
                mHandler.postDelayed(() -> {
                    if (result) {
                        mLogUtility.info(EngModeLogIds
                                .CAMERA_RVC_FRAGMENT_EXPORTING_TO_USB_SUCCESS);
                        showPopup(getResources().getString(R.string.export_title_success),
                                POPUP_EXPORTRESULT);
                    } else {
                        mLogUtility.info(EngModeLogIds
                                .CAMERA_RVC_FRAGMENT_EXPORTING_TO_USB_FAILED);
                        showPopup(getResources().getString(R.string.export_title_failed),
                                 POPUP_EXPORTRESULT);
                    }
                }, CameraConstants.DELAY_EXPORTRESULT);
                break;
            case R.id.import_config:
                IEMCameraConfigListInterface mCameraConfigListInterface = mCameraRvcPresenter
                        .getCameraConfigList(true);
                if (mCameraConfigListInterface != null) {
                    mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_IMPORTING_FROM_USB_SUCCESS);
                    mIsImportSuccessful = true;
                    showPopup(getResources().getString(R.string.import_success),
                            CameraConstants.POPUP_EXPORTMESSAGE);
                } else {
                    mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_IMPORTING_FROM_USB_FAILED);
                    mIsImportSuccessful = false;
                    showPopup(getResources().getString(R.string.import_failed),
                            CameraConstants.POPUP_EXPORTMESSAGE);
                }
                break;
            default:
                break;
        }

        TraceLog.exitLog();
    }

    private void showPopup(String message, int tagId) {
        if (mViewIdsPopup.size() > 0) {
            mLogUtility.info(EngModeLogIds.CAMERA_RVC_FRAGMENT_VIEWDETAILS, "message:"
                    + message + ",tagid: " + tagId + ",popidsize" + mViewIdsPopup.size());
            for (Map.Entry<Integer, PositionOnScreen> entry : mViewIdsPopup.entrySet()) {
                PositionOnScreen positions = entry.getValue();
                Integer integer = entry.getKey();
                positions.setmDrawableName(message);
                positions.setmIsImageTag(tagId);
                VIEW_IDS.put(integer, positions);
            }
            mLogUtility.info(EngModeLogIds.CAMERA_RVC_FRAGMENT_VIEWDETAILS,
                    "Upate Canvas called in show popup");
            updateCanVasView(mSurface);
            mHandler.postDelayed(() -> {
                for (Map.Entry<Integer, PositionOnScreen> entry : mViewIdsPopup.entrySet()) {
                    PositionOnScreen positions = entry.getValue();
                    Integer integer = entry.getKey();
                    VIEW_IDS.remove(integer, positions);
                }
                mLogUtility.info(EngModeLogIds.CAMERA_RVC_FRAGMENT_VIEWDETAILS,
                        "Upate Canvas called in show popup after delay");
                updateCanVasView(mSurface);
            }, CameraConstants.DELAY_EXPORTPOPUP);
        }

    }

    /**
     * @brief Method to change the radio button status.
     * @param group : Radio group
     * @param checkedId : Id of the clicked radio button
     */
    @Override
    public void onCheckedChanged(RadioGroup group, int checkedId) {
        RadioButton radioButtonClicked;
        mLogUtility.info(EngModeLogIds
                .CAMERA_RVC_FRAGMENT_ONCHECKEDCHANGED, "On checked " + checkedId);
        switch (checkedId) {
            case R.id.upscale_radio_button:
                radioButtonClicked = group.findViewById(checkedId);
                mLogUtility.info(EngModeLogIds
                        .CAMERA_RVC_FRAGMENT_ONCHECKEDCHANGED_UPSCALE, "upscale radio button click ");
                if (radioButtonClicked.isChecked() && !mIsImportSuccessful) {
                    mCameraRvcPresenter.setCameraModeInfo(EngModeHmiConstants
                            .EngModeMainList.CAMERAMODE_SCALE, Integer.parseInt(CameraConstants
                            .UPSCALE));
                    mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_ONCHECKEDCHANGED_UPSCALE, CameraConstants.CHECKED_STATUS);
                    updateCanVasView(mSurface);
                } else {
                    mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_NOT_ONCHECKEDCHANGED_UPSCALE, "Import Status: " + mIsImportSuccessful);
                }
                break;
            case R.id.downscale_radio_button:
                radioButtonClicked = group.findViewById(checkedId);
                if (radioButtonClicked.isChecked() && !mIsImportSuccessful) {
                    mCameraRvcPresenter.setCameraModeInfo(EngModeHmiConstants
                            .EngModeMainList.CAMERAMODE_SCALE, Integer.parseInt(CameraConstants
                            .DOWNSCALE));
                    mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_ONCHECKEDCHANGED_DOWNSCALE, CameraConstants.CHECKED_STATUS);
                    updateCanVasView(mSurface);
                } else {
                    mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_NOT_ONCHECKEDCHANGED_DOWNSCALE,
                            "Import Status: " + mIsImportSuccessful);
                }
                break;
            case R.id.noscale_radio_button:
                radioButtonClicked = group.findViewById(checkedId);
                if (radioButtonClicked.isChecked() && !mIsImportSuccessful) {
                    mCameraRvcPresenter.setCameraModeInfo(EngModeHmiConstants
                            .EngModeMainList.CAMERAMODE_SCALE, Integer.parseInt(CameraConstants
                            .NOSCALE));
                    mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_ONCHECKEDCHANGED_NOSCALE, CameraConstants.CHECKED_STATUS);
                    updateCanVasView(mSurface);
                } else {
                    mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_NOT_ONCHECKEDCHANGED_NOSCALE, "Import Status: " + mIsImportSuccessful);
                }
                break;
            case R.id.default_radio_button:
                radioButtonClicked = group.findViewById(checkedId);
                if (radioButtonClicked.isChecked() && !mIsImportSuccessful) {
                    mCameraRvcPresenter.setCameraModeInfo(EngModeHmiConstants
                            .EngModeMainList.CAMERAMODE_ASPECT, Integer.parseInt(CameraConstants
                            .DEFAULT_ASPECT));
                    mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_ONCHECKEDCHANGED_DEFAULT_ASPECT, CameraConstants.CHECKED_STATUS);
                    updateCanVasView(mSurface);
                } else {
                    mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_NOT_ONCHECKEDCHANGED_DEFAULTASPECT,
                            "Import Status: " + mIsImportSuccessful);
                }
                break;
            case R.id.fullscreen_radio_button:
                radioButtonClicked = group.findViewById(checkedId);
                if (radioButtonClicked.isChecked() && !mIsImportSuccessful) {
                    mCameraRvcPresenter.setCameraModeInfo(EngModeHmiConstants
                            .EngModeMainList.CAMERAMODE_ASPECT, Integer.parseInt(CameraConstants
                            .FULLSCREEN_ASPECT));
                    mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_ONCHECKEDCHANGED_FULLSCREEN_ASPECT, CameraConstants.CHECKED_STATUS);
                    updateCanVasView(mSurface);
                } else {
                    mLogUtility.info(EngModeLogIds
                            .CAMERA_RVC_FRAGMENT_NOT_ONCHECKEDCHANGED_FULLSCREENASPECT,
                            "Import Status: " + mIsImportSuccessful);
                }
                break;
            default:
                break;
        }
    }

    /**
     * @brief Method to destroy the view.
     * @param buttonView : view of the clicked button
     * @param isChecked : checked state of the button
     */
    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        PositionOnScreen positionOnScreen = VIEW_IDS.get(buttonView.getId());
        int value = isChecked ? 1 : 0;
        positionOnScreen.setValue(value);
        VIEW_IDS.put(buttonView.getId(), positionOnScreen);
        mLogUtility.info(EngModeLogIds
                .CAMERA_RVC_FRAGMENT_ONCHECKEDCHANGED_POSITION_BUTTONID, positionOnScreen.getValue()
                + "buttonid:" + buttonView.getId());
        updateCanVasView(mSurface);
    }

    /**
     * @brief Method to handle long click event
     * @param viewId : view Id of the Button clicked
     * @param value : number picker value to update
     */
    @Override
    public void onLongClick(int viewId, String value) {
        TraceLog.entryLog();
        setCamerModeInfo(viewId, value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Camera mode information
     * @param viewId : view Id of the Button clicked
     * @param value : number picker value to update
     */

    private void setCamerModeInfo(int viewId, String value) {
        switch (viewId) {
            case R.id.brightness_picker_value:
                mCameraRvcPresenter.setCameraModeInfo(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_BRIGHTNESS, Integer.parseInt(value));
                mLogUtility.info(EngModeLogIds.CAMERAMODE_FRAGMENT_ONCLICK_BRIGHTNESS,
                        value);
                updateCanVasView(mSurface);
                break;
            case R.id.hue_picker_value:
                mCameraRvcPresenter.setCameraModeInfo(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_HUE, Integer.parseInt(value));
                mLogUtility.info(EngModeLogIds.CAMERAMODE_FRAGMENT_ONCLICK_HUE,
                        value);
                updateCanVasView(mSurface);
                break;
            case R.id.contrast_picker_value:
                mCameraRvcPresenter.setCameraModeInfo(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_CONTRAST, Integer.parseInt(value));
                mLogUtility.info(EngModeLogIds.CAMERAMODE_FRAGMENT_ONCLICK_CONTRAST,
                        value);
                updateCanVasView(mSurface);
                break;
            case R.id.saturation_picker_value:
                mCameraRvcPresenter.setSaturation(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_SATURATION, Float.parseFloat(mSaturationPickerValue.getText()
                        .toString()));
                mLogUtility.info(EngModeLogIds.CAMERAMODE_FRAGMENT_ONCLICK_SATURATION,
                        mSaturationPickerValue.getText()
                                .toString());
                updateCanVasView(mSurface);
                break;

            case R.id.positionx_picker_value:
                mCameraRvcPresenter.setCameraModeInfo(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_POSITION_SATRT_X, Integer.parseInt(value));
                mLogUtility.info(EngModeLogIds.CAMERAMODE_FRAGMENT_ONCLICK_POSITIONX,
                        value);
                updateCanVasView(mSurface);
                break;

            case R.id.positiony_picker_value:
                mCameraRvcPresenter.setCameraModeInfo(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_POSITION_SATRT_Y, Integer.parseInt(value));
                mLogUtility.info(EngModeLogIds.CAMERAMODE_FRAGMENT_ONCLICK_POSITIONY,
                        value);
                updateCanVasView(mSurface);
                break;

            case R.id.pixeltop_picker_value:
                mCameraRvcPresenter.setCameraModeInfo(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_PIXEL_CUT_TOP, Integer.parseInt(value));
                mLogUtility.info(EngModeLogIds.CAMERAMODE_FRAGMENT_ONCLICK_PIXELTOP,
                        value);
                updateCanVasView(mSurface);
                break;

            case R.id.pixeldown_picker_value:
                mCameraRvcPresenter.setCameraModeInfo(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_PIXEL_CUT_BOTTOM, Integer.parseInt(value));
                mLogUtility.info(EngModeLogIds.CAMERAMODE_FRAGMENT_ONCLICK_PIXELDOWN,
                        value);
                updateCanVasView(mSurface);
                break;

            case R.id.pixelleft_picker_value:
                mCameraRvcPresenter.setCameraModeInfo(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_PIXEL_CUT_LEFT, Integer.parseInt(value));
                mLogUtility.info(EngModeLogIds.CAMERAMODE_FRAGMENT_ONCLICK_PIXELLEFT,
                        value);
                updateCanVasView(mSurface);
                break;

            case R.id.pixelright_picker_value:
                mCameraRvcPresenter.setCameraModeInfo(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_PIXEL_CUT_RIGHT, Integer.parseInt(value));
                mLogUtility.info(EngModeLogIds.CAMERAMODE_FRAGMENT_ONCLICK_PIXELRIGHT,
                        value);
                updateCanVasView(mSurface);
                break;
            default:
                mLogUtility.info(EngModeLogIds
                                .CAMERA_RVC_FRAGMENT_ONCLICK_NUMBERPICKER_NOSUCH_PROPERTYID, value);
                break;
        }
    }

    /**
     * @brief Method to return the view ids
     * @return : Map value with ViewIDs
     */

    public static Map<Integer, PositionOnScreen> getViewIds() {
        return VIEW_IDS;
    }

    private void resetDrawables() {
        mBrightnessNumberPicker.updateIncrementDecrementKeys(
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_SATURATION);
        mBrightnessNumberPicker.updateIncrementDecrementKeys(
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_BRIGHTNESS);
        mBrightnessNumberPicker.updateIncrementDecrementKeys(
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_CONTRAST);
        mBrightnessNumberPicker.updateIncrementDecrementKeys(
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_POSITION_SATRT_X);
        mBrightnessNumberPicker.updateIncrementDecrementKeys(
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_POSITION_SATRT_Y);
        mBrightnessNumberPicker.updateIncrementDecrementKeys(
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_TOP);
        mBrightnessNumberPicker.updateIncrementDecrementKeys(
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_BOTTOM);
        mBrightnessNumberPicker.updateIncrementDecrementKeys(
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_RIGHT);
        mBrightnessNumberPicker.updateIncrementDecrementKeys(
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_LEFT);
        mBrightnessNumberPicker.updateIncrementDecrementKeys(
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_HUE);

    }

}
