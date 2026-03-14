/**
 * @file        CameraConstants.java
 * @brief       This file contains the constants used for normal rvc overlay hmi
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Elakiya R
 */

package com.mitsubishielectric.ahu.app.engmode.common.constants;

/**
 * @brief  This class defines the constants used in UI.
 */

public final class CameraConstants {
    /**
     * Normal rvc HMI trace log tag.
     */
    public static final String TAG = "NormalRvcOverlayHmi";
    /**
     * Integer value for bind success.
     */
    public static final int BIND_SUCCESS = 1;

    /**
     * constant value for number picker drawable buttons.
     */
    public static final int NUMBERPICKER_DRAWABLES = 1;

    /**
     * constant value for number picker value.
     */
    public static final int NUMBERPICKER_VALUE = 2;

    /**
     * constant value for number picker value constant.
     */
    public static final int RADIOBUTTON_LABELS = 3;

    /**
     * constant value for Toggle drawable Button .
     */
    public static final int TOGGLEBUTTON_DRAWABLES = 4;

    /**
     * Constant to denote Popup export message
     */
    public static final int POPUP_EXPORTMESSAGE = 5;

    /**
     * Constant to denote Popup export result
     */
    public static final int POPUP_EXPORTRESULT = 6;

    /**
     * constant value for Resolution value .
     */
    public static final int RESOLUTION_VALUE = 7;

    /**
     * constant value for Camera parameters Buttons value .
     */
    public static final int BUTTONS = 8;

    /**
     * constant value for Main Labels .
     */
    public static final int MAINLABELS = 0;

    /**
     * constant value for Checked state.
     */
    public static final int CHECKED = 1;

    /**
     * constant value for UnChecked state.
     */
    public static final int UNCHECKED = 0;

    /**
     * constant value for UpScale.
     */
    public static final String UPSCALE = "2";

    /**
     * constant value for DownScale.
     */
    public static final String DOWNSCALE = "1";

    /**
     * constant value for NoScale.
     */
    public static final String NOSCALE = "0";

    /**
     * constant value for Default Aspect.
     */
    public static final String DEFAULT_ASPECT = "0";

    /**
     * constant value for FullScreen Aspect.
     */
    public static final String FULLSCREEN_ASPECT = "1";

    /**
     * constant value for Delay in OnResume method.
     */
    public static final long DELAY_ONRESUME = 2000;

    /**
     * constant value for Delay in On redraw method.
     */
    public static final long DELAY_ONREDRAW = 100;

    /**
     * Text size value for overlay text on surface.
     */
    public static final float OVERLAY_TEXT_SIZE = 35.0F;
    /**
     * Color for surface canvas.
     */
    public static final String CANVAS_COLOR = "#50000000";
    /**
     * String for zero constant.
     */
    public static final int CONST_ZERO = 0;
    /**
     * Constant string to store name not found exception.
     */
    public static final String NAME_NOT_FOUND_EXCEPTION = "Name not found exception";
    /**
     * Constant string to store camera available text
     */
    public static final String CAMERA_AVAILABLE_TEXT = "canvas_text_available";
    /**
     * Constant string to store camera unavailable text
     */
    public static final String CAMERA_UNAVAILABLE_TEXT = "canvas_text_unavailable";
    /**
     * Constant string to store camera not in position text
     */
    public static final String CAMERA_NOT_IN_POSITION_TEXT = "canvas_text_not_in_position";
    /**
     * Constant to denote Increment drawable resource
     */
    public static final String IC_INCREMENT = "increment_btn";

    /**
     * Constant to denote Decrement drawable resource
     */
    public static final String IC_DECREMENT = "decrement_btn";

    /**
     * Constant to denote radio unchecked drawable resource
     */
    public static final String IC_RADIO_UNCHECKED = "radio_unchecked";

    /**
     * Constant to denote radio checked drawable resource
     */
    public static final String IC_RADIO_CHECKED = "radio_checked";

    /**
     * Constant to denote delay for Popup export result
     */
    public static final long DELAY_EXPORTRESULT = 3000;

    /**
     * Constant to denote delay for Popup export message
     */
    public static final long DELAY_EXPORTPOPUP = 2000;

    /**
     * Constant to denote delay for MAINLABELS_TEXTSIZE
     */
    public static final int MAINLABELS_TEXTSIZE = 30;

    /**
     * Constant to denote delay for MAINLABELS_POSITIONTOP
     */
    public static final int MAINLABELS_POSITIONTOP = 35;

    /**
     * Constant to denote delay for RADIOBUTTON_LABELS_TEXTSIZE
     */
    public static final int RADIOBUTTON_LABELS_TEXTSIZE = 23;

    /**
     * Constant to denote delay for RADIOBUTTON_LABELS_POSITIONTOP
     */
    public static final int RADIOBUTTON_LABELS_POSITIONTOP = 22;

    /**
     * Constant to denote delay for NUMBERPICKER_VALUE_TEXTSIZE
     */
    public static final int NUMBERPICKER_VALUE_TEXTSIZE = 25;

    /**
     * Constant to denote delay for NUMBERPICKER_VALUE_POSITIONTOP
     */
    public static final int NUMBERPICKER_VALUE_POSITIONTOP = 35;

    /**
     * Constant to denote delay for RESOLUTION_VALUE_TEXTSIZE
     */
    public static final int RESOLUTION_VALUE_TEXTSIZE = 30;

    /**
     * Constant to denote delay for RESOLUTION_VALUE_POSITIONTOP
     */
    public static final int RESOLUTION_VALUE_POSITIONTOP = 35;

    /**
     * Constant to denote delay for POPUP_EXPORTMESSAGE_TEXTSIZE
     */
    public static final int POPUP_EXPORTMESSAGE_TEXTSIZE = 30;

    /**
     * Constant to denote delay for POPUP_EXPORTMESSAGE_POSITIONTOP
     */
    public static final int POPUP_EXPORTMESSAGE_POSITIONTOP = 80;

    /**
     * Constant to denote delay for POPUP_EXPORTMESSAGE_POSITIONLEFT
     */
    public static final int POPUP_EXPORTMESSAGE_POSITIONLEFT = 50;

    /**
     * Constant to denote delay for POPUP_EXPORTMESSAGE_BORDER
     */
    public static final int POPUP_EXPORTMESSAGE_BORDER = 3;

    /**
     * Constant to denote delay for POPUP_EXPORTRESULT_POSITIONLEFT
     */
    public static final int POPUP_EXPORTRESULT_POSITIONLEFT = 200;
    /**
     * Constant to denote Increment drawable resource
     */
    public static final String IC_GREYOUT_INCREMENT = "increment_greyout_btn";

    /**
     * Constant to denote Decrement drawable resource
     */
    public static final String IC_GREYOUT_DECREMENT = "decrement_greyout_btn";

    /**
     * Constant to denote Max value of camerainfo common
     */
    public static final int CAMERAINFO_COMMON_MAX_VALUE = 100;

    /**
     * Constant to denote Min value of camerainfo common
     */
    public static final int CAMERAINFO_COMMON_MIN_VALUE = 0;

    /**
     * Constant to denote Min value of camerainfo Brightness
     */
    public static final int CAMERAINFO_BRIGHTNESS_MIN_VALUE = 0;

    /**
     * Constant to denote Min value of camerainfo Hue
     */
    public static final int CAMERAINFO_HUE_MIN_VALUE = -180;

    /**
     * Constant to denote Max value of Position X
     */
    public static final int CAMERAINFO_POSITIONX_MAX_VALUE = 1279;

    /**
     * Constant to denote Max value of Position Y
     */
    public static final int CAMERAINFO_POSITIONY_MAX_VALUE = 767;

    /**
     * Constant to denote Max value of Pixel Top and Pixel Down
     */
    public static final int CAMERAINFO_PIXELTOPDOWN_MAX_VALUE = 383;

    /**
     * Constant to denote Max value of Pixel Right and Pixel Left
     */
    public static final int CAMERAINFO_PIXELLEFTRIGHT_MAX_VALUE = 639;

    /**
     * Constant to denote Max value of Hue
     */
    public static final int CAMERAINFO_HUE_MAX_VALUE = 180;

    /**
     * Constant to denote boolean status of radio button checked
     */
    public static final boolean CHECKED_STATUS = true;

    /**
     * Constant to denote boolean status of radio button unchecked
     */
    public static final boolean UNCHECKED_STATUS = false;

    /**
     * @brief CameraConstants constructor.
     */
    private CameraConstants() {
    }
}
