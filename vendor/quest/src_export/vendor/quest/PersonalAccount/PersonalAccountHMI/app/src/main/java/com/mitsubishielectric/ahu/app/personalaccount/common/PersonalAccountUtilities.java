/**
 * @file       PersonalAccountUtilities.java
 * @brief      Class for storing common functions.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.common;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.BidiFormatter;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.IPersonalAccountChangeNamePresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountChangeNamePresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.ChangeAvatarAdapter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


/**
 * @brief Class for storing common functions
 */
public class PersonalAccountUtilities {
    /**
     * Variable to store Common Resource Path
     */
    public static final String COMMON_RESOURCES = "hmi.common.resources";

    /**
     * Constant to denote normal rvc package name
     */
    public static final String NORMAL_RVC_PACKAGE = "com.mitsubishielectric.ahu.app.normalrvc";

    /**
     * Variable to store letter size
     */
    private static final int LETTER_SIZE = 100;

    /**
     * Variable to store height of color bitmap
     */
    private static final int COLOR_BITMAP_HEIGHT = 200;

    /**
     * Variable to store width of color bitmap
     */
    private static final int COLOR_BITMAP_WIDTH = 200;

    /**
     * Variable to store height of avatar bitmap
     */
    private static final int BITMAP_HEIGHT = 100;

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);


    /**
     * Variable to store width of avatar bitmap
     */
    private static final int BITMAP_WIDTH = 100;

    /**
     * Constant to hold value two
     */
    private static final int CONSTANT_TWO = 2;

    /**
     * Constant to set left bound
     */
    private static final int LEFT_BOUND = 0;

    /**
     * Constant to set right bound
     */
    private static final int RIGHT_BOUND = 100;

    /**
     * Constant to set top bound
     */
    private static final int TOP_BOUND = 0;

    /**
     * Constant to set bottom bound
     */
    private static final int BOTTOM_BOUND = 100;

    /**
     * Flag for Welcome popup showing
     */
    private static boolean sPopupLoadingFlag = false;

    /**
     * valet mode flag for activity restart during theme change
     */
    private static boolean sValetThemeChangeFlag = false;

    /**
     * module switch status
     */
    private static boolean sModuleSwitchStatus = false;

    /**
     * variable for keep avatar id
     */
    private static int sAvatarIdPosition = 0;

    /**
     * variable for keep loading popup
     */
    private static boolean isOnConfigChanges = false;

    /**
     * variable for keep welcome popup display status
     */
    private static boolean isWelcomePopupDisplayed = true;

    /**
     * variable for keep account switch  status
     */
    private static boolean isAccountSwitchInitiated = false;


    /**
     * variable for keep avatar id
     */
    private static ArrayList<ChangeAvatarAdapter> sAvatarAdapter = new ArrayList<>();

    /**
     * flag for AddNameKeyboardShowing
     */
    private static boolean sAddNameKeyboardShowing = false;

    /**
     * flag for NormalRvcDisplayedOverAddNameFragment
     */
    private static boolean sIsNormalRvcDisplayedOverAddNameFragment = false;

    /**
     * flag for AddNameKeyboardShowing
     */
    private static String sAvatarPageMode;

    /**
     * flag for AddNameKeyboardShowing
     */
    private static String sAvatarCategory;

    /**
     * flag for ChangeNameKeyboardShowing
     */
    private static boolean sChangeNameKeyboardShowing = false;

    /**
     * flag for EditAvatar
     */
    private static boolean sIssEditAvatar = true;

    /**
     * flag for TuneKnobSelection
     */
    private static boolean sIsTuneKnobSelection = false;

    /**
     * temp add user
     */
    private static String sAddUser = null;

    /**
     * temp edit user
     */
    private static String sEditUser = null;

    /**
     * flag for ChangeNameKeyboardShowing
     */
    private static int sNewProfileSetupValue = 0;

    /**
     * flag for KeyboardVisibility
     */
    private static boolean sKeyBoardVisible = true;

    /**
     * Default private constructor.
     */
    private PersonalAccountUtilities() {
        // Private constructor added for PersonalAccountUtilities class.
    }

    /**
     * @param context       : instance of application context.
     * @param resourceValue : value of string resource.
     * @return String: string resource from resource manager class.
     * @brief Method to get string resource.
     */
    @NonNull
    public static String getStringResource(Context context, int resourceValue) {
        String stringResource = "";
        try {
            stringResource =  context.getResources().getString(resourceValue);
        } catch (NoSuchFieldError noSuchFieldError) {
            sLogUtility.warn(LogUtilityConstants.PA_UTILITIES_GET_STRING_RESOURCE_NO_SUCH_FIELD_ERROR);

        }
        return stringResource;
    }

    /**
     * @brief Method which used to get the drawable values using ResourceHandler.
     * @param context : Instance of Context.
     * @param resourceName : Drawable value to be obtain through the ResourceHandler.
     * @return Drawable : Processed drawable if not null.
     */
    public static Drawable getDrawableResource(final Context context, final String resourceName) {
        sLogUtility.info(LogUtilityConstants.PA_UTILITIES_GET_DRAWABLE_RESOURCE_NAME, resourceName);
        int resId = context.getResources().getIdentifier(resourceName, "drawable", COMMON_RESOURCES);
        return context.getDrawable(resId);
    }

    /**
     * @brief Method which used to get the string values using ResourceHandler.
     * @param context : Instance of Context.
     * @param resourceName : String value to be obtain through the ResourceHandler.
     * @return String : Processed string if not null.
     */
    @NonNull
    public static String getResourceString(final Context context, final String resourceName) {
        int resId = context.getResources().getIdentifier(resourceName, "string", COMMON_RESOURCES);
        return context.getString(resId);
    }

    /**
     * @brief Method which used to get the flag value for Popup Loading.
     * @return boolean : boolean value for Popup Loading.
     */
    public static boolean isPopupLoadingFlag() {
        return sPopupLoadingFlag;
    }

    /**
     * @brief Method which used to set the flag value for Popup Loading.
     */
    public static void setPopupLoadingFlag(final boolean popupLoadingFlag) {
        if (!popupLoadingFlag) {
            final Handler handler = new Handler();
            handler.postDelayed(() -> {
                sPopupLoadingFlag = popupLoadingFlag;
                sLogUtility.info(LogUtilityConstants.PA_UTILITIES_FLAG_CHNGD_AFTR_6_SEC);
            }, 6000);
        } else {
            sPopupLoadingFlag = popupLoadingFlag;
        }
    }

    /**
     * @brief Method which used to set immediately the flag value for Popup Loading.
     */
    public static void setImmediatePopupLoadingFlag(boolean popupLoadingFlag) {
        sPopupLoadingFlag = popupLoadingFlag;
    }

    /**
     * @brief Function used to convert value into float from dimension.
     * @param context : Instance of Context.
     * @param id : Resource id contains the dimension value.
     * @return float : This method return the dimension value in float
     */
    public static float getFloatFromId(final Context context, final int id) {
        TypedValue typedValue = new TypedValue();
        if (context != null) {
            context.getResources().getValue(id, typedValue, true);
        } else {
            sLogUtility.info(LogUtilityConstants.PA_UTILITIES_GET_FLOAT_FORM_ID_NULL_CONTEXT);
        }
        return typedValue.getFloat();
    }

    /**
     * @brief Method to get bitmap of color based avatar
     * @param text : first letter of account name
     * @param colorText : color of text
     * @param background : background color of text
     * @return Bitmap : bitmap of color based avatar
     */
    @NonNull
    public static Bitmap getColorBasedBitmap(String text, String colorText, String background) {
        Bitmap colorBitmap = Bitmap.createBitmap(COLOR_BITMAP_WIDTH, COLOR_BITMAP_HEIGHT, Bitmap.Config.ARGB_8888);
        Paint textPaint = new Paint();
        textPaint.setAntiAlias(true);
        textPaint.setTextSize(LETTER_SIZE);
        textPaint.setTypeface(Typeface.defaultFromStyle(Typeface.NORMAL));
        textPaint.setColor(Color.parseColor(colorText));
        Canvas canvas = new Canvas(colorBitmap);
        Paint backgroundPaint = new Paint();
        if (background != null && !background.trim().isEmpty()) {
            sLogUtility.warn(LogUtilityConstants.PA_UTILITIES_GET_COLOR_BASE_BITMAP_AVATAR_BG, background);
            backgroundPaint.setColor(Color.parseColor(background));
        } else {
            sLogUtility.warn(LogUtilityConstants.PA_UTILITIES_GET_COLOR_BASE_BITMAP_AVATAR_BG_NULL);
        }
        Rect rect = new Rect();
        rect.inset(canvas.getWidth(), canvas.getHeight());
        canvas.drawRect(rect, backgroundPaint);
        float measuredTextWidth = textPaint.measureText(text);
        double xOffset = (((double) canvas.getWidth() - measuredTextWidth) / CONSTANT_TWO);
        double yOffset = (((double) canvas.getHeight() / CONSTANT_TWO) - (((double) textPaint.descent()
                + (double) textPaint.ascent()) / CONSTANT_TWO));
        canvas.drawText(text, (float) xOffset, (float) yOffset, textPaint);
        return colorBitmap;
    }

    /**
     * @brief Method to get bitmap of avatar from drawable
     * @param drawable : Instance of drawable
     * @return Bitmap : bitmap of avatar
     */
    public static Bitmap getAvatarBitmap(Drawable drawable) {
        Bitmap avatarBitmap = Bitmap.createBitmap(BITMAP_WIDTH, BITMAP_HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(avatarBitmap);
        drawable.setBounds(LEFT_BOUND, TOP_BOUND, RIGHT_BOUND, BOTTOM_BOUND);
        drawable.draw(canvas);
        return avatarBitmap;
    }

    /**
     * Dismiss all DialogFragments added to given FragmentManager and child fragments
     */
    public static int dismissAllDialogs(FragmentManager manager) {
        int numberOfFragment = 0;
        if (manager != null) {
            List<Fragment> fragments = manager.getFragments();
            if (fragments != null) {
                Fragment prev = manager.findFragmentByTag(UiConstants.PA_POPUP_SIZE_FRAGMENT);
                if (prev == null) {
                    clearAllFragment(fragments);
                    numberOfFragment = fragments.size();
                } else {
                    sLogUtility.info(LogUtilityConstants
                            .PA_UTILITIES_GET_DISMISS_ALL_DIALOG_WITHOUT_AFFECT_DISTRACTION);

                }
            } else {
                sLogUtility.info(LogUtilityConstants.PA_UTILITIES_GET_DISMISS_ALL_DIALOG_EMPTY_FRGMNT_LIST);

            }
        } else {
            sLogUtility.info(LogUtilityConstants.PA_UTILITIES_GET_DISMISS_ALL_DIALOG_NULL_FRAGMNT_MANAGR);

        }
        return numberOfFragment;
    }

    /**
     * Dismiss all DialogFragments added to given FragmentManager and child fragments
     */
    public static void dismissAllDialogsOnThemeChange(FragmentManager manager) {
        if (manager != null) {
            List<Fragment> fragments = manager.getFragments();
            for (Fragment fragment : fragments) {
                if (fragment != null) {
                    if (fragment instanceof DialogFragment) {
                        DialogFragment dialogFragment = (DialogFragment) fragment;
                        dialogFragment.dismiss();
                    }
                    FragmentManager childFragmentManager = fragment
                            .getChildFragmentManager();
                    dismissAllDialogsOnThemeChange(childFragmentManager);
                }
            }
        } else {
            sLogUtility.info(LogUtilityConstants.PA_UTILITIES_GET_DISMISS_ALL_DIALOG_NULL_FRAGMNT_MANAGR);
        }
    }

    /**
     * @brief Method to clear all fragments
     * @param fragments : List of fragments
     */
    private static void clearAllFragment(List<Fragment> fragments) {
        for (Fragment fragment : fragments) {
            if (fragment == null) {
                continue;
            }
            if (fragment instanceof DialogFragment) {
                DialogFragment dialogFragment = (DialogFragment) fragment;
                dialogFragment.dismiss();
            }
            FragmentManager childFragmentManager = fragment
                    .getChildFragmentManager();
            dismissAllDialogs(childFragmentManager);
        }
    }



    /**
     * @brief Method to send broad cast messages
     * @param bundle : Instance of Bundle
     * @param mHandler : Instance of Handler
     */
    public static void sendBroadCastMessage(Bundle bundle, Handler mHandler) {
        Message msg = new Message();
        msg.setData(bundle);
        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            sLogUtility.info(LogUtilityConstants.PA_UTILITIES_SND_BROADCAST_MSG_NULL_ALL_TAB_HNDLR);

        }
    }

    /**
     * @brief Method using to check the given resource is default image or not.
     * @param image instance of image resource name
     * @return return true if the resource reference is default image
     */
    public static boolean isDefaultIcon(String image) {
        boolean isDefaultImage = false;
        if (image != null && image.length() > 0 && image.equals(UiConstants.PA_DEFAULT_PROFILE_1)) {
            isDefaultImage = true;
        }
        return isDefaultImage;
    }

    /**
     * Function to create rounded bitmap
     * @param resources resource
     * @param bitmap bitmap to be processed
     * @return rounded bitmap
     */
    public static RoundedBitmapDrawable createRoundedBitmapDrawable(Resources resources,
                                                                    Bitmap bitmap) {
        final double bitmapWidth = bitmap.getWidth();
        final double bitmapHeight = bitmap.getHeight();

        // Calculate the bitmap radius
        final double bitmapRadius = Math.min(bitmapWidth, bitmapHeight) / 2F;
        final double bitmapSquareWidth = Math.min(bitmapWidth, bitmapHeight);

        /*
            Initializing a new empty bitmap.
            Set the bitmap size from source bitmap
        */
        final Bitmap roundedBitmap = Bitmap.createBitmap((int) bitmapSquareWidth,
                (int) bitmapSquareWidth, Bitmap.Config.ARGB_8888);

        // Initialize a new Canvas to draw empty bitmap
        final Canvas canvas = new Canvas(roundedBitmap);

        // Calculation to draw bitmap at the circular bitmap center position
        double x = (bitmapSquareWidth - (int) bitmapWidth) / 2F;
        double y = (bitmapSquareWidth - (int) bitmapHeight) / 2F;

        canvas.drawBitmap(bitmap, (int) x, (int) y, null);

        final RoundedBitmapDrawable roundedBitmapDrawable =
                RoundedBitmapDrawableFactory.create(resources, roundedBitmap);
        roundedBitmapDrawable.setCornerRadius((int) bitmapRadius);
        roundedBitmapDrawable.setAntiAlias(true);

        return roundedBitmapDrawable;
    }

    /**
     * Function to create bitmap
     * @param drawable drawable to be converted
     * @param defaultH height
     * @param defaultW width
     * @return generated bitmap
     */
    public static Bitmap createBitmapFromDrawable(Drawable drawable, int defaultH, int defaultW) {
        int h = drawable.getIntrinsicHeight();
        int w = drawable.getIntrinsicWidth();

        if (h == -1) {
            h = defaultH;
        }

        if (w == -1) {
            w = defaultW;
        }

        final Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        final Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, w, h);
        drawable.draw(canvas);

        return bitmap;
    }

    /**
     * @brief Class to handle text changes in user name keyboard
     */
    public static class PersonalAccountTextWatcher implements TextWatcher {

        /**
         * Constant to represent starting index
         */
        private static final int STARTING_INDEX = 0;

        /**
         * Constant to represent space in keyboard
         */
        private static final String TEXT_SPACE = "";

        /**
         * Instance of IPersonalAccountChangeNamePresenter
         */
        private IPersonalAccountChangeNamePresenter mChangeNamePresenter;

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        /**
         * @brief Method to handle space in keyboard
         * @param editable : Instance of Editable
         */
        @Override
        public void afterTextChanged(Editable editable) {
            int i = STARTING_INDEX;
            //remove at start
            while (i < editable.length() && Character.isWhitespace(editable.charAt(i))) {
                i++;
            }
            editable.replace(STARTING_INDEX, i, TEXT_SPACE);
        }

        /**
         * @brief Method to set the presenter of the associated view
         * @param presenter : Instance of PersonalAccountChangeNamePresenter
         */
        public void setChangeNamePresenter(PersonalAccountChangeNamePresenter presenter) {
            this.mChangeNamePresenter = presenter;
        }
    }


    /**
     * @param languageId : Language Id.
     * @brief Method to set language changes in locale
     */

    public static Locale changeLocale(@LanguageId int languageId) {
        Locale locale;
        switch (languageId) {
            case LanguageId.ITALIAN:
                locale = LanguageLocale.ITALIAN.getLocale();
                break;
            case LanguageId.ENGLISH:
                locale = LanguageLocale.ENGLISH.getLocale();
                break;
            case LanguageId.ESPANOL:
                locale = LanguageLocale.ESPANOL.getLocale();
                break;
            case LanguageId.FRANCAIS:
                locale = LanguageLocale.FRANCAIS.getLocale();
                break;
            case LanguageId.PORTUGUES:
                locale = LanguageLocale.PORTUGUES.getLocale();
                break;
            case LanguageId.POLISH:
                locale = LanguageLocale.POLISH.getLocale();
                break;
            case LanguageId.DUTCH:
                locale = LanguageLocale.DUTCH.getLocale();
                break;
            case LanguageId.DEUTSCH:
                locale = LanguageLocale.DEUTSCH.getLocale();
                break;
            case LanguageId.BRAZILIAN:
                locale = LanguageLocale.BRAZILIAN.getLocale();
                break;
            case LanguageId.TURKISH:
                locale = LanguageLocale.TURKISH.getLocale();
                break;
            case LanguageId.MEXICAN:
                locale = LanguageLocale.MEXICAN.getLocale();
                break;
            case LanguageId.ENGLISH_US:
                locale = LanguageLocale.ENGLISH_US.getLocale();
                break;
            case LanguageId.CANADIAN:
                locale = LanguageLocale.CANADIAN.getLocale();
                break;
            case LanguageId.RUSSIAN:
                locale = LanguageLocale.RUSSIAN.getLocale();
                break;
            case LanguageId.CHINESE:
                locale = LanguageLocale.CHINESE.getLocale();
                break;
            case LanguageId.JAPANESE:
                locale = LanguageLocale.JAPANESE.getLocale();
                break;
            case LanguageId.KOREAN:
                locale = LanguageLocale.KOREAN.getLocale();
                break;
            case LanguageId.ARABIC:
                locale = LanguageLocale.ARABIC.getLocale();
                break;
            case LanguageId.CZECH:
                locale = LanguageLocale.CZECH.getLocale();
                break;
            case LanguageId.SLOVAK:
                locale = LanguageLocale.SLOVAK.getLocale();
                break;
            case LanguageId.HUNGARIAN:
                locale = LanguageLocale.HUNGARIAN.getLocale();
                break;
            default:
                locale = LanguageLocale.ENGLISH.getLocale();
                break;
        }
        return locale;
    }

    /**
     * Constant defined for language locale.
     */
    public enum LanguageLocale {
        ITALIAN("it", "IT"),
        DEUTSCH("de", "DE"),
        ENGLISH("en", "GB"),
        ESPANOL("es", "ES"),
        FRANCAIS("fr", "FR"),
        PORTUGUES("pt", "PT"),
        POLISH("pl", "PL"),
        DUTCH("nl", "NL"),
        BRAZILIAN("pt", "BR"),
        TURKISH("tr", "TR"),
        MEXICAN("es", "MX"),
        ENGLISH_US("en", "US"),
        CANADIAN("en", "CA"),
        RUSSIAN("ru", "RU"),
        CHINESE("zh", "CN"),
        JAPANESE("ja", "JP"),
        KOREAN("ko", "KR"),
        ARABIC("ar", "EG"),
        CZECH("cs", "CZ"),
        SLOVAK("sk", "SK"),
        HUNGARIAN("hu", "HU");
        private String mLanguageCode;
        private String mCountryCode;

        LanguageLocale(String languageCode, String countryCode) {
            this.mLanguageCode = languageCode;
            this.mCountryCode = countryCode;
        }

        public Locale getLocale() {
            return new Locale(mLanguageCode, mCountryCode);
        }
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({
            LanguageId.ITALIAN,
            LanguageId.DEUTSCH,
            LanguageId.ENGLISH,
            LanguageId.ESPANOL,
            LanguageId.FRANCAIS,
            LanguageId.PORTUGUES,
            LanguageId.POLISH,
            LanguageId.DUTCH,
            LanguageId.BRAZILIAN,
            LanguageId.TURKISH,
            LanguageId.MEXICAN,
            LanguageId.ENGLISH_US,
            LanguageId.CANADIAN,
            LanguageId.RUSSIAN,
            LanguageId.CHINESE,
            LanguageId.JAPANESE,
            LanguageId.KOREAN,
            LanguageId.ARABIC,
            LanguageId.CZECH,
            LanguageId.SLOVAK,
            LanguageId.HUNGARIAN
    })
    public @interface LanguageId {
        int ITALIAN = 1500;
        int DEUTSCH = 1501;
        int ENGLISH = 1502;
        int ESPANOL = 1503;
        int FRANCAIS = 1504;
        int PORTUGUES = 1505;
        int POLISH = 1506;
        int DUTCH = 1507;
        int BRAZILIAN = 1508;
        int TURKISH = 1509;
        int MEXICAN = 1510;
        int ENGLISH_US = 1511;
        int CANADIAN = 1512;
        int RUSSIAN = 1513;
        int CHINESE = 1514;
        int JAPANESE = 1515;
        int KOREAN = 1516;
        int ARABIC = 1517;
        int CZECH = 1518;
        int SLOVAK = 1519;
        int HUNGARIAN = 1520;
    }

    /**
     * @brief fetch module switch status
     * @return mModuleSwitchStatus
     */
    public static boolean ismModuleSwitchStatus() {
        return sModuleSwitchStatus;
    }

    /**
     * @brief set module switch status
     * @param moduleSwitchStatus : value to set module switch status
     */
    public static void setmModuleSwitchStatus(boolean moduleSwitchStatus) {
        sModuleSwitchStatus = moduleSwitchStatus;
    }


    /**
     * @brief fetch the avatarId
     * @return avatarId
     */
    public static int getAvatarIdPosition() {
        return sAvatarIdPosition;
    }

    /**
     * @brief set module switch status
     * @param avatarPosition : value to set avatarId
     */
    public static void setAvatarIdPosition(int avatarPosition) {
        sAvatarIdPosition = avatarPosition;
    }

    /**
     * @brief fetch the isOnConfigChanges
     * @return isOnConfigChanges
     */
    public static boolean isOnConfigChanges() {
        return isOnConfigChanges;
    }

    /**
     * @brief set OnConfigChangeStatus
     * @param status : value to set isOnConfigChanges
     */
    public static void setOnConfigChangeStatus(boolean status) {
        isOnConfigChanges = status;
    }

    /**
     * @brief fetch the isWelcomePopupDisplayed
     * @return isWelcomePopupDisplayed
     */
    public static boolean isWelComePopupDisplayed() {
        return isWelcomePopupDisplayed;
    }

    /**
     * @brief set setWelComePopupDisplayed
     * @param status : value to set isWelcomePopupDisplayed
     */
    public static void setWelComePopupDisplayed(boolean status) {
        isWelcomePopupDisplayed = status;
    }

    /**
     * @return isAccountSwitchInitiated
     * @brief fetch the isAccountSwitchInitiated
     */
    public static boolean isAccountSwitchInitiated() {
        return isAccountSwitchInitiated;
    }

    /**
     * @param status : value to set isAccountSwitchInitiated
     * @brief set setAccountSwitchInitiated
     */
    public static void setAccountSwitchInitiated(boolean status) {
        isAccountSwitchInitiated = status;
    }

    /**
     * Method to get ChangeNameKeyboardShowing flag
     * @return ChangeNameKeyboardShowing flag
     */
    public static boolean isChangeNameKeyboardShowing() {
        return sChangeNameKeyboardShowing;
    }

    /**
     * Method to set ChangeNameKeyboardShowing flag
     * @param changeNameKeyboardShowing  ChangeNameKeyboardShowing flag
     */
    public static void setChangeNameKeyboardShowing(boolean changeNameKeyboardShowing) {
        sChangeNameKeyboardShowing = changeNameKeyboardShowing;
        sAddNameKeyboardShowing = false;
    }

    /**
     * Method to get AddNameKeyboardShowing flag
     * @return AddNameKeyboardShowing flag
     */
    public static boolean isAddNameKeyboardShowing() {
        return sAddNameKeyboardShowing;
    }


    /**
     * Method to set sIsNormalRvcShowing flag
     * @param isNormalRvcShowing  NormalRvcDisplayingStatus flag
     */
    public static void setNormalRvcDisplayingStatusOverAddNameFragment(boolean isNormalRvcShowing) {
        sIsNormalRvcDisplayedOverAddNameFragment = isNormalRvcShowing;
    }

    /**
     * Method to get sIsNormalRvcDisplayedOverAddNameFragment flag
     * @return sIsNormalRvcDisplayedOverAddNameFragment flag
     */
    public static boolean isNormalRvcDisplayedOverAddNameFragment() {
        return sIsNormalRvcDisplayedOverAddNameFragment;
    }


    /**
     * Method to set AddNameKeyboardShowing flag
     * @param addNameKeyboardShowing  AddNameKeyboardShowing flag
     */
    public static void setAddNameKeyboardShowing(boolean addNameKeyboardShowing) {
        sAddNameKeyboardShowing = addNameKeyboardShowing;
        sChangeNameKeyboardShowing = false;
        sLogUtility.info(LogUtilityConstants.PA_UTILITIES_SET_ADDNME_KEYBOARD_SHOWNG_ADDNME, addNameKeyboardShowing);
    }

    /**
     * @brief method to get the Edit Avatar or Choose avatar is clicked
     * @return isEditAvatar
     */
    public static boolean isEditAvatar() {
        return sIssEditAvatar;
    }

    /**
     * @brief method to set  EditAvatar or Choose avatar
     */
    public static void setEditAvatar(boolean iEditAvatar) {
        sIssEditAvatar = iEditAvatar;
    }

    /**
     * @brief method to get the TuneKnob selection status
     * @return sIsTuneKnobSelection
     */
    public static boolean isTuneKnobSelection() {
        return sIsTuneKnobSelection;
    }

    /**
     * @brief method to set  TuneKnob selection status
     */
    public static void setTuneKnobSelection(boolean isTuneKnobSelection) {
        sIsTuneKnobSelection = isTuneKnobSelection;
    }

    /**
     * @brief method to get the NewProfileSetupValue
     * @return NewProfileSetupValue
     */
    public static int isNewProfileSetupValue() {
        return sNewProfileSetupValue;
    }

    /**
     * @brief method to set the NewProfileSetupValue
     */
    public static void setNewProfileSetupValue(int sNewProfileSetupValues) {
        sNewProfileSetupValue = sNewProfileSetupValues;
    }

    /**
     * @brief method to get the NewProfileSetupValue
     * @return NewProfileSetupValue
     */
    public static boolean isKeyBoardVisible() {
        return sKeyBoardVisible;
    }

    /**
     * @brief method to set the NewProfileSetupValue
     */
    public static void setKeyBoardVisiblility(boolean sKeyBoardVisibles) {
        sKeyBoardVisible = sKeyBoardVisibles;
    }

    public static String getAvatarPageMode() {
        return sAvatarPageMode;
    }

    public static void setAvatarPageMode(String mAvatarPageModes) {
        sAvatarPageMode = mAvatarPageModes;
    }

    public static String getSelectedCategory() {
        return sAvatarCategory;
    }

    public static void setSelectedCategory(String sAvatarCategorys) {
        sAvatarCategory = sAvatarCategorys;
    }

    public static ArrayList<ChangeAvatarAdapter> getAvatarAdapter() {
        return (ArrayList<ChangeAvatarAdapter>) sAvatarAdapter.clone();
    }

    public static ArrayList<ChangeAvatarAdapter> avatarAdapternotifyDatasetCHanged() {
        return (ArrayList<ChangeAvatarAdapter>) sAvatarAdapter.clone();
    }

    public static void addAvatarAdapter(ChangeAvatarAdapter sAvatarAdapters) {
        sAvatarAdapter.add(sAvatarAdapters);
    }

    /**
     * @brief : Method to clear All dynamically added adapter
     */
    public static void clearAvatarAdapter() {
        if (sAvatarAdapter != null) {
            sAvatarAdapter.clear();
        }
    }

    /**
     * @brief Method to get unicode wrapped string.
     * @param normalString : string to format.
     * @return String: unicode wrapped string.
     */
    public static String unicodeWrap(String normalString) {
        String unicodeString = BidiFormatter.getInstance().unicodeWrap(normalString);
        return unicodeString;
    }

    /**
     * @brief Method to get valet mode popup based on CACDF-155825,CACDF-128614.
     * @return boolean flag
     */
    public static boolean getValetModePopup() {
        return sValetThemeChangeFlag;
    }

    /**
     * @brief Method to set valet mode popup based on CACDF-155825,CACDF-128614.
     */
    public static void setValetModePopup(boolean valetModeFlag) {
        sValetThemeChangeFlag = valetModeFlag;
    }

    /**
     * @brief Method to get temp username added.
     */
    public static String getAddUserTempName() {
        return sAddUser;
    }

    /**
     * @brief Method to set temp username added.
     */
    public static void setAddUserTempName(String name) {
        sAddUser = name;
    }


    /**
     * @brief Method to get temp changed username.
     */
    public static String getChangeUserTempName() {
        return sEditUser;
    }


    /**
     * @brief Method to set temp changed username.
     */
    public static void setChangeUserTempName(String name) {
        sEditUser = name;
    }

    /**
     * @brief Method to reset welcome popup  show status
     */
    public static void resetWelcomePopupFlags() {
        if (!PersonalAccountUtilities.isAccountSwitchInitiated() &&
                !PersonalAccountUtilities.isWelComePopupDisplayed()) {
            setWelComePopupDisplayed(true);
            setOnConfigChangeStatus(false);
            setAccountSwitchInitiated(false);
        }
    }

}