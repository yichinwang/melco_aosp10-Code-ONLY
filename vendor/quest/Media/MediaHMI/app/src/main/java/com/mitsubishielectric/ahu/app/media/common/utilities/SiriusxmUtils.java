/**
 * @file        SiriusxmUtils.java.
 * @brief       This file contains the common utility functions for SiriusXm screens.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Abhijith.
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

/**
 * @brief  Implementation for SiriusxmUtils class.
 *         SiriusxmUtils class contains the common utility functions applicable for all
 *         SiriusXm screens.
 */
public class SiriusxmUtils {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * @brief SiriusxmUtils Constructor.
     */
    private SiriusxmUtils(){

    }

    /**
     * @brief  Method is used to wrap text at according to character limit.
     * @param  inputString : Input string for wrapping.
     * @param  charLimit   : Character limit.
     * @return String : Wrapped text.
     */
    public static String textWrapper(String inputString, int charLimit) {
        TraceLog.entryLog();
        String wrapText = MediaConstants.EMPTY_STRING;
        if (inputString != null && !inputString.isEmpty()) {
            if (inputString.length() > charLimit) {
                wrapText = String.format("%s...",
                        inputString.substring(MediaConstants.DIGIT_ZERO,
                                charLimit));
            } else {
                wrapText = inputString;
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "inputString is null");
        }
        TraceLog.exitLog();
        return wrapText;
    }

    /**
     * @brief  Method is used to find whether the uri file exists or not.
     * @param  context : Instance of context.
     * @param  uri     : Uri string.
     * @return boolean : Exists or not.
     */
    public static boolean checkUriExists(Context context, Uri uri) {
        Drawable drawable = null;
        boolean isExists = false;
        if (uri != null) {
            if ("content".equals(uri.getScheme())) {
                InputStream stream = null;
                try {
                    stream = context.getContentResolver().openInputStream(uri);
                    drawable = Drawable.createFromStream(stream, null);
                } catch (FileNotFoundException | SecurityException exception) {
                    TraceLog.log(Log.WARN, TAG, "checkUriExists: Unable to open content " + exception);
                } finally {
                    if (stream != null) {
                        try {
                            stream.close();
                        } catch (IOException e) {
                            TraceLog.log(Log.WARN, TAG, "checkUriExists: InputStream close: " + e);
                        }
                    }
                }
            } else {
                drawable = Drawable.createFromPath(uri.toString());
            }
            isExists = drawable != null;
        }
        return isExists;
    }

    /**
     * @brief  Method is used to find whether the uri file exists or not.
     * @param  uri     : Uri string.
     * @return boolean : Exists or not.
     */
    public static boolean checkUriExists(String uri) {
        boolean isExists = false;
        if (uri != null && new File(uri).exists()) {
            isExists = true;
        }
        TraceLog.log(Log.INFO, TAG, "checkUriExists() called with: uri = [" + uri + "]" + isExists);
        return isExists;
    }

    /**
     * @brief  Method to get the value from ResourceHandler.
     * @param  resourceName : Resource name.
     * @param  context      : Instance of context.
     * @return String : Resource name.
     */
    @NonNull
    public static String getResourceString(Context context, String resourceName) {
        TraceLog.entryLog();
        String text = "";
        try {
            if (context != null) {
                text = ResourceHandler.getString(context, resourceName);
            }
        } catch (PackageManager.NameNotFoundException nameException) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, nameException);
        }
        TraceLog.exitLog();
        return text;
    }

    /**
     * @brief Method to check screen size and disable scroll bar.
     * @param context : Instance of fragment.
     * @param listSize : List size.
     * @param scrollLayout : Object of scroll fragment.
     * @param categoryRecycler : Object of recycler view.
     */
    public static void checkAndHideScrollBar(Context context, int listSize, View scrollLayout,
                                             FastScrollRecyclerView categoryRecycler) {
        if (context != null && scrollLayout != null && categoryRecycler != null) {
            if (ScreenResolution.getInstance(context).getScreenSize()
                    == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || ScreenResolution.getInstance(context).getScreenSize()
                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                if (listSize < MediaConstants.DIGIT_SIX) {
                    categoryRecycler.setThumbColor(
                            MediaUtils.getColorResource(context, hmi.common.resources.R.color.color_disabled));
                    scrollLayout.setVisibility(View.INVISIBLE);
                } else {
                    categoryRecycler.setThumbColor(
                            MediaUtils.getColorResource(context, hmi.common.resources.R.color.color_background_light));
                    scrollLayout.setVisibility(View.VISIBLE);
                }
            } else {
                if (listSize < MediaConstants.DIGIT_THREE) {
                    scrollLayout.setVisibility(View.INVISIBLE);
                    categoryRecycler.setThumbColor(
                            MediaUtils.getColorResource(context,
                                    hmi.common.resources.R.color.color_background_primary));
                } else {
                    categoryRecycler.setThumbColor(
                            MediaUtils.getColorResource(context,
                                    hmi.common.resources.R.color.color_background_light));
                    scrollLayout.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    /**
     * @brief : Method to update the contextual banner of the channel list.
     * @param mContextualBanner : Object of View for the contextual banner.
     * @param mContainerLayout : Container of the view.
     * @param contextualBannerText : Contextual banner text.
     * @param subscribed : Boolean value for is subscribe.
     * @param freeToAir : Boolean value for is Free to air.
     * @param context : Instance of fragment.
     * @param isLinearTuner  : Boolean for checking Linear tuner.
     */
    public static void updateCustomBanner(TextView mContextualBanner, View mContainerLayout,
                                          String contextualBannerText, boolean subscribed,
                                          boolean freeToAir, Context context, boolean isLinearTuner) {
        int status;
        String text;
        boolean isEnabled;
        Drawable drawable;
        boolean isBannerTextEmpty = TextUtils.isEmpty(contextualBannerText);
        if (!isBannerTextEmpty) {
            text = contextualBannerText;
            status = View.VISIBLE;
            if (!subscribed) {
                isEnabled = false;
                drawable = ContextCompat.getDrawable(context,
                        hmi.common.resources.R.drawable.sxm_banner_gray_bg_active);
            } else {
                isEnabled = true;
                drawable = ContextCompat.getDrawable(context,
                        hmi.common.resources.R.drawable.sxm_banner_gray_bg_active);
                if (freeToAir) {
                    drawable = ContextCompat.getDrawable(context,
                            hmi.common.resources.R.drawable.sxm_banner_darkblue_bg_active);
                }
            }
        } else {
            status = View.GONE;
            text = MediaConstants.EMPTY_STRING;
            isEnabled = true;
            drawable = ContextCompat.getDrawable(context,
                    hmi.common.resources.R.drawable.sxm_banner_gray_bg_active);
        }
        mContextualBanner.setVisibility(status);
        mContextualBanner.setText(SiriusxmUtils.textWrapper(text, SiriusXmConstants.SIRIUSXM_CONTEXTUAL_CHAR_LIMIT));
        if (mContainerLayout != null) {
            if (isEnabled) {
                mContainerLayout.setBackground(
                        ContextCompat.getDrawable(context,
                                hmi.common.resources.R.drawable.app_grp_bt_1_bg));
            } else if (!isLinearTuner) {
                mContainerLayout.setBackground(
                        ContextCompat.getDrawable(context,
                                hmi.common.resources.R.drawable.app_grp_bt_1_bg_disabled));
            } else {
                TraceLog.log(Log.WARN, TAG, "Invalid condition");
            }
        }
        mContextualBanner.setBackground(drawable);
    }

    /**
     * @brief  This method is used to handle the availability of team.
     * @param  presetInfo : Object of PresetInfo.
     * @return boolean : Status of the team availability.
     */
    public static boolean handleTeamAndChannelAvailability(PresetInfo presetInfo) {
        boolean status;
        ChannelContent channelContent = presetInfo.getChannelContent();
        if (channelContent != null && channelContent
                .getContentType() == SiriusxmConstants.ChannelType.SPORTS
                && !channelContent.getChannelAvailability()) {
            status = false;
        } else if (channelContent != null && channelContent
                .getContentType() == SiriusxmConstants.ChannelType.LIVE
                && !channelContent.getChannelAvailability()) {
            status = false;
        } else {
            status = true;
        }
        return status;
    }

    /**
     * @brief  This method is used to convert int status to boolean
     * @param  value : Integer value to be converted.
     * @return boolean : True if value is one.
     */
    public static boolean convertToBoolean(int value) {
        boolean status;
        if (value == MediaConstants.CONST_ONE) {
            status = true;
        } else {
            status = false;
        }
        return status;
    }

    /**
     * @brief Method to check the application type is hmi or not.
     * @return boolean : true if hmi is application type.
     */
    public static boolean sxmPopupApplicationType() {
        TraceLog.entryLog();
        int applicationType = ServiceInterfaceManager.getInstance().getMediaHmiData().getApplicationType();
        boolean isStatusBarSupported = (applicationType == MediaConstants.ApplicationType.MEDIA_HMI);
        TraceLog.log(TAG, "sxmPopupApplicationType applicationType [" + applicationType
                + "] sxmPopupApplicationType [" + isStatusBarSupported + " ]");
        TraceLog.exitLog();
        return isStatusBarSupported;
    }
}
