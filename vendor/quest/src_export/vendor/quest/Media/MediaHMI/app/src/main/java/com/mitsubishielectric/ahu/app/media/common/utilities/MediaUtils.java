/**
 * @file        MediaUtils.java
 * @brief       This file contains the common utility functions for Media screens
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.text.BidiFormatter;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief   Implementation for MediaUtils class.
 *          MediaUtils class contains the common utility functions applicable for all
 *          media screens.
 */
public final class MediaUtils {

    /**
     * String constant hmi resources project.
     */
    public static final String PACKAGE_NAME = "hmi.common.resources";
    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * String to store the log Screen resolution null.
     */
    private static final String SCREEN_RESOLUTION_NULL = "Screen Resolution object is null";

    /**
     * String to store the log Screen resolution.
     */
    private static final String SCREEN_RESOLUTION = "MediaUtils ScreenResolution";

    /**
     * Instance of ScreenResolution.
     */
    private static ScreenResolution sScreenResolution;

    /**
     * Constant to store message for currentSourceStatus is null
     */
    private static final String LOG_CONTEXT_STATUS_NULL = "context is null ";

    /**
     * Variable to store AM sort mode
     */
    private static int sAmSortMode  = RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY;

    /**
     * Variable to store FM sort mode
     */
    private static int sFmSortMode  = RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY;

    /**
     * Variable to store integer screen size.
     */
    private static int sScreenSize = MediaConstants.CONST_ZERO;

    /**
     * Variable to store visibility of home preset bar.
     */
    private static boolean sPresetVisibility = true;

    /**
     * @brief MediaUtils Constructor
     */
    private MediaUtils() {
    }

    /**
     * @brief Method to get the source name.
     * @param sourceType : source type.
     * @param context : context.
     * @return String : source Name text.
     */
    public static String getSourceNameUpdate(Context context, int sourceType, int deviceType) {
        TraceLog.entryLog();
        String sourceName = MediaConstants.EMPTY_STRING;
        switch (sourceType) {
            case Constants.SourceType.USB1:
                if (getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                    if (deviceType == Constants.DeviceType.IPOD) {
                        sourceName = getStringResource(context,
                                hmi.common.resources.R.string.media_ipod_textview_metadata_source_name);
                    } else {
                        sourceName = getStringResource(context,
                                hmi.common.resources.R.string.media_usb_textview_metadata_source_name);
                    }
                } else {
                    if (deviceType == Constants.DeviceType.IPOD) {
                        sourceName = getStringResource(context,
                                hmi.common.resources.R.string.media_ipod_textview_metadata_source_name_one);
                    } else {
                        sourceName = getStringResource(context,
                                hmi.common.resources.R.string.media_usb_textview_metadata_source_name_one);
                    }
                }
                break;
            case Constants.SourceType.USB2:
                if (deviceType == Constants.DeviceType.IPOD) {
                    sourceName = getStringResource(context,
                            hmi.common.resources.R.string.media_ipod_textview_metadata_source_name_two);
                } else {
                    sourceName = getStringResource(context,
                            hmi.common.resources.R.string.media_usb_textview_metadata_source_name_two);
                }
                break;
            case Constants.SourceType.BTA:
                sourceName = getStringResource(context,
                        hmi.common.resources.R.string.media_bt_textview_metadata_source_name);
                break;

            case Constants.SourceType.AUX:
                sourceName = getStringResource(context,
                        hmi.common.resources.R.string.media_aux_textview_metadata_source_name);
                break;
            case  Constants.SourceType.CP_PROJECTION:
                sourceName = getStringResource(context,
                        hmi.common.resources.R.string.media_projection_button_carplay);
                break;
            case  Constants.SourceType.AA_PROJECTION:
                sourceName = getStringResource(context,
                        hmi.common.resources.R.string.media_projection_button_androidauto);
                break;
            case  Constants.SourceType.CL_PROJECTION:
                sourceName = getStringResource(context,
                        hmi.common.resources.R.string.media_projection_button_carlife);
                break;
            case  Constants.SourceType.ALEXA:
                sourceName = getStringResource(context,
                        hmi.common.resources.R.string.app_drawer_content_alexa_short_name);
                break;
            default:
                TraceLog.log(TAG, "getSourceNameUpdate source not handled");
                break;
        }
        TraceLog.log(Log.INFO, TAG, "sourceName : " + sourceName);

        TraceLog.exitLog();
        return sourceName;
    }

    /**
     * @brief Method to check  metadata is null or not.
     * @param trackInfo : Track info object.
     * @return boolean : Metadata status.
     */
    public static boolean getMetaDataStatus(TrackInfo trackInfo) {
        TraceLog.entryLog();
        boolean metaDataStatus;
        if (trackInfo != null && trackInfo.getMediaMetaData() != null) {
            MediaMetaData mediaMetaData = trackInfo.getMediaMetaData();
            String artistName = mediaMetaData.getArtist();
            String albumName = mediaMetaData.getAlbumName();
            String albumSongName = mediaMetaData.getAlbumSongName();
            String composerName = mediaMetaData.getComposer();
            String genreName = mediaMetaData.getGenre();
            String year = mediaMetaData.getYear();
            metaDataStatus = (TextUtils.isEmpty(artistName) || artistName.equals(MediaConstants.UNKNOWN_METADATA))
                    && (TextUtils.isEmpty(albumName) || albumName.equals(MediaConstants.UNKNOWN_METADATA))
                    && (TextUtils.isEmpty(albumSongName) || albumSongName.equals(MediaConstants.UNKNOWN_METADATA))
                    && (TextUtils.isEmpty(composerName) || composerName.equals(MediaConstants.UNKNOWN_METADATA))
                    && (TextUtils.isEmpty(genreName) || genreName.equals(MediaConstants.UNKNOWN_METADATA))
                    && (TextUtils.isEmpty(year) || year.equals(MediaConstants.UNKNOWN_METADATA));
            TraceLog.log(Log.INFO, TAG, "getMetaDataStatus:" + metaDataStatus);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_GET_BT_METADATA_STATUS, metaDataStatus);
        } else {
            TraceLog.log(Log.WARN, TAG, "getMetaDataStatus track info :" + trackInfo);
            metaDataStatus = true;
        }
        TraceLog.exitLog();
        return metaDataStatus;
    }

    /**
     * @brief Method to get default album art for different sources.
     * @param context : context.
     * @param sourceType : Current source type.
     * @param deviceType : device type.
     * @return Drawable : album art.
     */
    public static Drawable getDefaultAlbumArtImage(Context context, int sourceType, int deviceType) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, TAG, "Default Cover updated for : " + sourceType);
        Drawable albumArtDrawable;
        switch (sourceType) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
                if (deviceType == Constants.DeviceType.IPOD) {
                    albumArtDrawable = getImageResource(context,
                            hmi.common.resources.R.drawable.ic_media_ipod_cover_img);
                } else {
                    albumArtDrawable = getImageResource(context,
                            hmi.common.resources.R.drawable.ic_media_usb_cover_img);
                }
                break;

            case Constants.SourceType.BTA:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_media_bluetooth_cover_img);
                break;

            case Constants.SourceType.AUX:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_media_auxiliary_cover_img);
                break;
            case Constants.SourceType.CP_PROJECTION:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_media_car_play_cover_img);
                break;
            case Constants.SourceType.AA_PROJECTION:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_media_andriod_auto_cover_img);
                break;
            case Constants.SourceType.CL_PROJECTION:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_media_carlife_cover_img);
                break;
            case Constants.SourceType.ALEXA:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.graphics_amazon_alexa_logo);
                break;
            default:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_media_usb_cover_img);
                TraceLog.log(Log.INFO, TAG, "Invalid source, Default Cover updated");
                break;

        }
        TraceLog.log(Log.INFO, TAG, "albumArtDrawable : " + albumArtDrawable);

        TraceLog.exitLog();
        return albumArtDrawable;
    }

    /**
     * @brief Method to get the current usb presence.
     */
    public static  int getCurrentUsbPresence() {
        int usbPresence = Constants.UsbPresence.ABSENT;
        VehicleConfig vehicleConfig = ServiceInterfaceManager.getInstance()
                .getMediaHmiData().getVehicleConfig();
        if (vehicleConfig != null) {
            usbPresence = vehicleConfig.getUsbPresence();
            TraceLog.log(Log.INFO, TAG, "Usb presence : " + usbPresence);
        }
        return usbPresence;
    }

    /**
     * @brief Method to get default album art for different sources for 8.4.
     * @param context : context
     * @param sourceType : Current source type
     * @param deviceType : device type.
     * @return Drawable : album art
     */
    @Nullable
    public static Drawable getWidgetSourceImageEightPointFour(Context context, int sourceType, int deviceType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default Cover updated for : " + sourceType);
        Drawable albumArtDrawable = null;
        switch (sourceType) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
                if (getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                    switch (deviceType) {
                        case Constants.DeviceType.IPOD:
                            albumArtDrawable = getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_ipod_56);
                            break;
                        default:
                            albumArtDrawable = getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_usb_56);
                            break;
                    }
                } else {
                    switch (deviceType) {
                        case Constants.DeviceType.IPOD:
                            if (sourceType == Constants.SourceType.USB1) {
                                albumArtDrawable = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_ipod_1_56);
                            } else {
                                albumArtDrawable = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_ipod_2_56);
                            }
                            break;
                        default:
                            if (sourceType == Constants.SourceType.USB1) {
                                albumArtDrawable = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_usb_1_56);
                            } else  {
                                albumArtDrawable = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_usb_2_56);
                            }
                            break;
                    }
                }
                break;
            case Constants.SourceType.BTA:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_bluetooth_56);
                break;
            case Constants.SourceType.AUX:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_auxiliary_56);
                break;
            case Constants.SourceType.CP_PROJECTION:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_carplay_56);
                break;
            case Constants.SourceType.AA_PROJECTION:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_android_auto_connected_56);
                break;
            case Constants.SourceType.CL_PROJECTION:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_carlife_56);
                break;
            case Constants.SourceType.ALEXA:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_alexa_56);
                break;
            default:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_usb_56);
                TraceLog.log(Log.INFO, TAG, "Invalid source, Default Cover updated");
                break;

        }
        TraceLog.log(Log.INFO, TAG, "albumArtDrawable : " + albumArtDrawable);
        TraceLog.exitLog();
        return albumArtDrawable;
    }

    /**
     * @brief Method to get default album art for different sources for 10.1L.
     * @param context : context
     * @param sourceType : Current source type
     * @param deviceType : device type.
     * @return Drawable : album art
     */
    @Nullable
    public static Drawable getWidgetSourceImageTenPointOneL(Context context, int sourceType, int deviceType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Default Cover updated for : " + sourceType);
        Drawable albumArtDrawable = null;
        switch (sourceType) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
                if (getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                    switch (deviceType) {
                        case Constants.DeviceType.IPOD:
                            albumArtDrawable = getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_ipod_80);
                            break;
                        default:
                            albumArtDrawable = getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_usb_80);
                            break;
                    }
                } else {
                    switch (deviceType) {
                        case Constants.DeviceType.IPOD:
                            if (sourceType == Constants.SourceType.USB1) {
                                albumArtDrawable = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_ipod_1_80);
                            } else {
                                albumArtDrawable = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_ipod_2_80);
                            }
                            break;
                        default:
                            if (sourceType == Constants.SourceType.USB1) {
                                albumArtDrawable = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_usb_1_80);
                            } else {
                                albumArtDrawable = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_usb_2_80);
                            }
                            break;
                    }
                }
                break;
            case Constants.SourceType.BTA:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_bluetooth_80);
                break;
            case Constants.SourceType.AUX:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_auxiliary_80);
                break;
            case Constants.SourceType.CP_PROJECTION:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_carplay_80);
                break;
            case Constants.SourceType.AA_PROJECTION:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_android_auto_connected_80);
                break;
            case Constants.SourceType.CL_PROJECTION:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_carlife_80);
                break;
            case Constants.SourceType.ALEXA:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_alexa_80);
                break;
            default:
                albumArtDrawable = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_usb_80);
                TraceLog.log(Log.INFO, TAG, "Invalid source, Default Cover updated");
                break;

        }
        TraceLog.log(Log.INFO, TAG, "albumArtDrawable : " + albumArtDrawable);
        TraceLog.exitLog();
        return albumArtDrawable;
    }

    /**
     * @brief Static method to get common image selector.
     * @param context : context for the application.
     * @return drawable resource for the common image selector.
     */
    public static Drawable getCommonImageSelector(Context context) {
        TraceLog.entryLog();
        Drawable drawable;
        if (context != null) {
            drawable = context.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.common_image_selector, null);
        } else {
            TraceLog.log(Log.ERROR, TAG, LOG_CONTEXT_STATUS_NULL);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "context is null");
            drawable = null;
        }
        return drawable;
    }

    /**
     * @brief Method to set source image for favourite bar.
     * @param favSourceType : source type.
     * @param connectedStatusValue : connection status.
     * @param deviceType : device type.
     * @param currentSource : current source.
     * @param context : context.
     * @param emergencyCallStatus : emergencyCallStatus.
     * @param imageFavorite : imageFavorite.
     */
    public static void setFavSourceImageIcon(int favSourceType, int connectedStatusValue, int deviceType,
                                                 int currentSource, Context context, int emergencyCallStatus,
                                                 ImageView imageFavorite) {
        TraceLog.entryLog();
        Drawable sourceImage = null;
        if (imageFavorite != null) {
            switch (favSourceType) {
                case Constants.SourceType.USB1:
                case Constants.SourceType.USB2:
                    if (getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                        if (deviceType == Constants.DeviceType.IPOD) {
                            sourceImage = MediaUtils.getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_source_shortcut_ipod_selector);
                            imageFavorite.setImageDrawable(sourceImage);
                            if (currentSource == favSourceType) {
                                imageFavorite.setSelected(true);
                                imageFavorite.setEnabled(true);
                            } else {
                                imageFavorite.setSelected(false);
                                imageFavorite.setEnabled(true);
                            }
                        } else {
                            sourceImage = MediaUtils.getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_source_shortcut_usb_selector);
                            imageFavorite.setImageDrawable(sourceImage);
                            if (currentSource == favSourceType) {
                                if (connectedStatusValue == MediaConstants.CONST_USB_CONNECTED) {
                                    imageFavorite.setSelected(true);
                                    imageFavorite.setEnabled(true);
                                } else {
                                    imageFavorite.setSelected(false);
                                    imageFavorite.setEnabled(false);
                                }
                            } else if (connectedStatusValue == MediaConstants.CONST_USB_CONNECTED) {
                                imageFavorite.setSelected(false);
                                imageFavorite.setEnabled(true);
                            } else {
                                imageFavorite.setSelected(false);
                                imageFavorite.setEnabled(false);
                            }
                        }
                    } else {
                        if (deviceType == Constants.DeviceType.IPOD) {
                            if (favSourceType == Constants.SourceType.USB1) {
                                sourceImage = MediaUtils.getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_source_shortcut_ipod_1_selector);
                            } else {
                                sourceImage = MediaUtils.getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_source_shortcut_ipod_2_selector);
                            }
                            imageFavorite.setImageDrawable(sourceImage);
                            if (currentSource == favSourceType) {
                                imageFavorite.setSelected(true);
                                imageFavorite.setEnabled(true);
                            } else {
                                imageFavorite.setSelected(false);
                                imageFavorite.setEnabled(true);
                            }
                        } else {
                            if (favSourceType == Constants.SourceType.USB1) {
                                sourceImage = MediaUtils.getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_source_shortcut_usb_1_selector);
                            } else {
                                sourceImage = MediaUtils.getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_source_shortcut_usb_2_selector);
                            }
                            imageFavorite.setImageDrawable(sourceImage);
                            if (currentSource == favSourceType) {
                                if (connectedStatusValue == MediaConstants.CONST_USB_CONNECTED) {
                                    imageFavorite.setSelected(true);
                                    imageFavorite.setEnabled(true);
                                } else {
                                    imageFavorite.setSelected(false);
                                    imageFavorite.setEnabled(false);
                                }
                            } else if (connectedStatusValue == MediaConstants.CONST_USB_CONNECTED) {
                                imageFavorite.setSelected(false);
                                imageFavorite.setEnabled(true);
                            } else {
                                imageFavorite.setSelected(false);
                                imageFavorite.setEnabled(false);
                            }
                        }
                    }
                    break;
                case Constants.SourceType.BTA:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_shortcut_bluetooth_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (emergencyCallStatus == Constants.EPhoneCallStatus.STARTED) {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(false);
                    } else if (currentSource == favSourceType) {
                        imageFavorite.setSelected(true);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    }
                    break;
                case Constants.SourceType.AUX:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_shortcut_auxiliary_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        if (connectedStatusValue == MediaConstants.CONST_AUX_CONNECTED) {
                            imageFavorite.setSelected(true);
                            imageFavorite.setEnabled(true);
                        } else {
                            imageFavorite.setSelected(false);
                            imageFavorite.setEnabled(false);
                        }
                    } else if (connectedStatusValue == MediaConstants.CONST_AUX_CONNECTED) {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setEnabled(false);
                        imageFavorite.setSelected(false);
                    }
                    break;
                case Constants.SourceType.RADIO_AM:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_shortcut_radio_am_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        imageFavorite.setSelected(true);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    }
                    break;
                case Constants.SourceType.RADIO_FM:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_shortcut_radio_fm_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        imageFavorite.setSelected(true);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    }
                    break;
                case Constants.SourceType.SIRIUS_XM:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_shortcut_sirius_xm_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        imageFavorite.setSelected(true);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    }
                    break;
                case Constants.SourceType.DAB:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_shortcut_radio_dab_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        imageFavorite.setSelected(true);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    }
                    break;
                case Constants.SourceType.CP_PROJECTION:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_shortcut_carplay_icon_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        if (connectedStatusValue == MediaConstants.CONST_PROJECTION_CONNECTED) {
                            imageFavorite.setSelected(true);
                            imageFavorite.setEnabled(true);
                        } else {
                            imageFavorite.setSelected(false);
                            imageFavorite.setEnabled(false);
                        }
                    } else if (connectedStatusValue == MediaConstants.CONST_PROJECTION_CONNECTED) {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setEnabled(false);
                        imageFavorite.setSelected(false);
                    }
                    break;
                case Constants.SourceType.AA_PROJECTION:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_shortcut_android_auto_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        if (connectedStatusValue == MediaConstants.CONST_PROJECTION_CONNECTED) {
                            imageFavorite.setSelected(true);
                            imageFavorite.setEnabled(true);
                        } else {
                            imageFavorite.setSelected(false);
                            imageFavorite.setEnabled(false);
                        }
                    } else if (connectedStatusValue == MediaConstants.CONST_PROJECTION_CONNECTED) {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setEnabled(false);
                        imageFavorite.setSelected(false);
                    }
                    break;
                case Constants.SourceType.ALEXA:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_shortcut_alexa_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        if (connectedStatusValue == MediaConstants.CONST_ALEXA_CONNECTED) {
                            imageFavorite.setSelected(true);
                            imageFavorite.setEnabled(true);
                        } else {
                            imageFavorite.setSelected(false);
                            imageFavorite.setEnabled(false);
                        }
                    } else if (connectedStatusValue == MediaConstants.CONST_ALEXA_CONNECTED) {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setEnabled(false);
                        imageFavorite.setSelected(false);
                    }
                    break;
                case Constants.SourceType.CL_PROJECTION:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_shortcut_carlife_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    imageFavorite.setSelected(false);
                    imageFavorite.setEnabled(true);
                    break;
                default:
                    TraceLog.log(Log.WARN, TAG, "setFavSourceImageIcon source not handled");
                    break;
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "imageFavorite is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set source image for favourite bar.
     * @param favSourceType : source type.
     * @param connectedStatusValue : connection status.
     * @param deviceType : device type.
     * @param currentSource : current source.
     * @param context : context.
     * @param emergencyCallStatus : emergencyCallStatus.
     * @param imageFavorite : imageFavorite.
     */
    public static void setPlayingFavSourceImageIcon(int favSourceType, int connectedStatusValue, int deviceType,
                                             int currentSource, Context context, int emergencyCallStatus,
                                             ImageView imageFavorite) {
        TraceLog.entryLog();
        Drawable sourceImage = null;
        if (imageFavorite != null) {
            switch (favSourceType) {
                case Constants.SourceType.USB1:
                case Constants.SourceType.USB2:
                    if (getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                        if (deviceType == Constants.DeviceType.IPOD) {
                            sourceImage = MediaUtils.getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_playing_shortcut_ipod_selector);
                            imageFavorite.setImageDrawable(sourceImage);
                            if (currentSource == favSourceType) {
                                imageFavorite.setSelected(true);
                                imageFavorite.setEnabled(true);
                            } else {
                                imageFavorite.setSelected(false);
                                imageFavorite.setEnabled(true);
                            }
                        } else {
                            sourceImage = MediaUtils.getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_playing_shortcut_usb_selector);
                            imageFavorite.setImageDrawable(sourceImage);
                            if (currentSource == favSourceType) {
                                if (connectedStatusValue == MediaConstants.CONST_USB_CONNECTED) {
                                    imageFavorite.setSelected(true);
                                    imageFavorite.setEnabled(true);
                                } else {
                                    imageFavorite.setSelected(false);
                                    imageFavorite.setEnabled(false);
                                }
                            } else if (connectedStatusValue == MediaConstants.CONST_USB_CONNECTED) {
                                imageFavorite.setSelected(false);
                                imageFavorite.setEnabled(true);
                            } else {
                                imageFavorite.setSelected(false);
                                imageFavorite.setEnabled(false);
                            }
                        }
                    } else {
                        if (deviceType == Constants.DeviceType.IPOD) {
                            if (favSourceType == Constants.SourceType.USB1) {
                                sourceImage = MediaUtils.getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_playing_shortcut_ipod_1_selector);
                            } else {
                                sourceImage = MediaUtils.getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_playing_shortcut_ipod_2_selector);
                            }
                            imageFavorite.setImageDrawable(sourceImage);
                            if (currentSource == favSourceType) {
                                imageFavorite.setSelected(true);
                                imageFavorite.setEnabled(true);
                            } else {
                                imageFavorite.setSelected(false);
                                imageFavorite.setEnabled(true);
                            }
                        } else {
                            if (favSourceType == Constants.SourceType.USB1) {
                                sourceImage = MediaUtils.getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_playing_shortcut_usb_1_selector);
                            } else {
                                sourceImage = MediaUtils.getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_playing_shortcut_usb_2_selector);
                            }
                            imageFavorite.setImageDrawable(sourceImage);
                            if (currentSource == favSourceType) {
                                if (connectedStatusValue == MediaConstants.CONST_USB_CONNECTED) {
                                    imageFavorite.setSelected(true);
                                    imageFavorite.setEnabled(true);
                                } else {
                                    imageFavorite.setSelected(false);
                                    imageFavorite.setEnabled(false);
                                }
                            } else if (connectedStatusValue == MediaConstants.CONST_USB_CONNECTED) {
                                imageFavorite.setSelected(false);
                                imageFavorite.setEnabled(true);
                            } else {
                                imageFavorite.setSelected(false);
                                imageFavorite.setEnabled(false);
                            }
                        }
                    }
                    break;
                case Constants.SourceType.BTA:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_playing_shortcut_bluetooth_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (emergencyCallStatus == Constants.EPhoneCallStatus.STARTED) {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(false);
                    } else if (currentSource == favSourceType) {
                        imageFavorite.setSelected(true);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    }
                    break;
                case Constants.SourceType.AUX:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_playing_shortcut_auxiliary_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        if (connectedStatusValue == MediaConstants.CONST_AUX_CONNECTED) {
                            imageFavorite.setSelected(true);
                            imageFavorite.setEnabled(true);
                        } else {
                            imageFavorite.setSelected(false);
                            imageFavorite.setEnabled(false);
                        }
                    } else if (connectedStatusValue == MediaConstants.CONST_AUX_CONNECTED) {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setEnabled(false);
                        imageFavorite.setSelected(false);
                    }
                    break;
                case Constants.SourceType.RADIO_AM:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_playing_shortcut_radio_am_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        imageFavorite.setSelected(true);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    }
                    break;
                case Constants.SourceType.RADIO_FM:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_playing_shortcut_radio_fm_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        imageFavorite.setSelected(true);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    }
                    break;
                case Constants.SourceType.SIRIUS_XM:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_playing_shortcut_sirius_xm_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        imageFavorite.setSelected(true);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    }
                    break;
                case Constants.SourceType.DAB:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_playing_shortcut_radio_dab_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        imageFavorite.setSelected(true);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    }
                    break;
                case Constants.SourceType.CP_PROJECTION:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_playing_shortcut_carplay_icon_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        if (connectedStatusValue == MediaConstants.CONST_PROJECTION_CONNECTED) {
                            imageFavorite.setSelected(true);
                            imageFavorite.setEnabled(true);
                        } else {
                            imageFavorite.setSelected(false);
                            imageFavorite.setEnabled(false);
                        }
                    } else if (connectedStatusValue == MediaConstants.CONST_PROJECTION_CONNECTED) {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setEnabled(false);
                        imageFavorite.setSelected(false);
                    }
                    break;
                case Constants.SourceType.AA_PROJECTION:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_playing_shortcut_android_auto_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        if (connectedStatusValue == MediaConstants.CONST_PROJECTION_CONNECTED) {
                            imageFavorite.setSelected(true);
                            imageFavorite.setEnabled(true);
                        } else {
                            imageFavorite.setSelected(false);
                            imageFavorite.setEnabled(false);
                        }
                    } else if (connectedStatusValue == MediaConstants.CONST_PROJECTION_CONNECTED) {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setEnabled(false);
                        imageFavorite.setSelected(false);
                    }
                    break;
                case Constants.SourceType.ALEXA:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_playing_shortcut_alexa_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    if (currentSource == favSourceType) {
                        if (connectedStatusValue == MediaConstants.CONST_ALEXA_CONNECTED) {
                            imageFavorite.setSelected(true);
                            imageFavorite.setEnabled(true);
                        } else {
                            imageFavorite.setSelected(false);
                            imageFavorite.setEnabled(false);
                        }
                    } else if (connectedStatusValue == MediaConstants.CONST_ALEXA_CONNECTED) {
                        imageFavorite.setSelected(false);
                        imageFavorite.setEnabled(true);
                    } else {
                        imageFavorite.setEnabled(false);
                        imageFavorite.setSelected(false);
                    }
                    break;
                case Constants.SourceType.CL_PROJECTION:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_playing_shortcut_carlife_selector);
                    imageFavorite.setImageDrawable(sourceImage);
                    imageFavorite.setSelected(false);
                    imageFavorite.setEnabled(true);
                    break;
                default:
                    TraceLog.log(Log.WARN, TAG, "setPlayingFavSourceImageIcon source not handled");
                    break;
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "imageFavorite is null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get source image for shortcut source selection.
     * @param sourceType : source type.
     * @param deviceType : device type.
     * @param enabledOrDisabled : boolean to check whether to choose grey icon or not
     * @param context : context.
     *@return Drawable : source image.
     */
    @Nullable
    public static Drawable geShortcutGridImageIcon(int sourceType, int deviceType,
                                                   boolean enabledOrDisabled, Context context) {
        TraceLog.entryLog();
        Drawable sourceImage = null;
        switch (sourceType) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
                if (getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                    if (deviceType == Constants.DeviceType.IPOD) {
                        if (enabledOrDisabled) {
                            sourceImage = getImageResource(context, hmi.common.resources.R.drawable.ic_ipod_64);
                        } else {
                            sourceImage = getImageResource(context, hmi.common.resources.R
                                    .drawable.ic_ipod_disabled_64);
                        }
                    } else {
                        if (enabledOrDisabled) {
                            sourceImage = getImageResource(context, hmi.common.resources.R.drawable.ic_usb_64);
                        } else {
                            sourceImage = getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_usb_disabled_64);
                        }
                    }
                } else {
                    if (sourceType == Constants.SourceType.USB1) {
                        if (deviceType == Constants.DeviceType.IPOD) {
                            if (enabledOrDisabled) {
                                sourceImage = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_ipod_1_64);
                            } else {
                                sourceImage = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_ipod_1_disabled_64);
                            }
                        } else {
                            if (enabledOrDisabled) {
                                sourceImage = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_usb_1_64);
                            } else {
                                sourceImage = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_usb_1_disabled_64);
                            }

                        }
                    } else {
                        if (deviceType == Constants.DeviceType.IPOD) {
                            if (enabledOrDisabled) {
                                sourceImage = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_ipod_2_64);
                            } else {
                                sourceImage = getImageResource(context, hmi.common.resources.R
                                        .drawable.ic_ipod_2_disabled_64);
                            }
                        } else {
                            if (enabledOrDisabled) {
                                sourceImage = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_usb_2_64);
                            } else {
                                sourceImage = getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_usb_2_disabled_64);
                            }
                        }
                    }
                }
                break;
            case Constants.SourceType.CP_PROJECTION:
                if (enabledOrDisabled) {
                    sourceImage = getImageResource(context, hmi.common.resources.R.drawable.ic_carplay_64);
                } else {
                    sourceImage = getImageResource(context, hmi.common.resources.R.drawable
                            .ic_carplay_disabled_64);
                }
                break;
            case Constants.SourceType.AA_PROJECTION:
                if (enabledOrDisabled) {
                    sourceImage = getImageResource(context,
                            hmi.common.resources.R.drawable.ic_android_auto_connected_64);
                } else {
                    sourceImage = getImageResource(context,
                            hmi.common.resources.R.drawable.ic_android_auto_disabled_64);
                }
                break;
            case Constants.SourceType.ALEXA:
                if (enabledOrDisabled) {
                    sourceImage = getImageResource(context,
                            hmi.common.resources.R.drawable.ic_alexa_64);
                } else {
                    sourceImage = getImageResource(context,
                            hmi.common.resources.R.drawable.ic_alexa_disabled_64);
                }
                break;
            case Constants.SourceType.CL_PROJECTION:
                sourceImage = getImageResource(context, hmi.common.resources.R.drawable
                        .ic_carlife_64);
                break;
            case Constants.SourceType.AUX:
                if (enabledOrDisabled) {
                    sourceImage = getImageResource(context, hmi.common.resources.R.drawable.ic_auxiliary_64);
                } else {
                    sourceImage = getImageResource(context, hmi.common.resources.R.drawable.ic_auxiliary_disabled_64);
                }
                break;
            case Constants.SourceType.BTA:
                if (enabledOrDisabled) {
                    sourceImage = getImageResource(context, hmi.common.resources.R.drawable.ic_bluetooth_64);
                } else {
                    sourceImage = getImageResource(context, hmi.common.resources.R.drawable.ic_bluetooth_disabled_64);
                }
                break;
            case Constants.SourceType.RADIO_AM:
                if (enabledOrDisabled) {
                    sourceImage = getImageResource(context, hmi.common.resources.R.drawable.ic_radio_am_64);
                } else {
                    sourceImage = getImageResource(context, hmi.common.resources.R.drawable.ic_radio_am_disabled_64);
                }
                break;
            case Constants.SourceType.RADIO_FM:
                if (enabledOrDisabled) {
                    sourceImage = getImageResource(context, hmi.common.resources.R.drawable.ic_radio_fm_64);
                } else {
                    sourceImage = getImageResource(context, hmi.common.resources.R.drawable.ic_radio_fm_disabled_64);
                }
                break;
            case Constants.SourceType.SIRIUS_XM:
                if (enabledOrDisabled) {
                    sourceImage = getImageResource(context, hmi.common.resources.R.drawable.ic_sirius_xm_64);
                } else {
                    sourceImage = getImageResource(
                            context, hmi.common.resources.R.drawable.ic_sirius_xm_disabled_64);
                }
                break;
            case Constants.SourceType.DAB:
                if (enabledOrDisabled) {
                    sourceImage = getImageResource(context, hmi.common.resources.R.drawable.ic_radio_dab_64);
                } else {
                    sourceImage = getImageResource(context, hmi.common.resources.R.drawable.ic_radio_dab_disabled_64);
                }
                break;
            default:
                TraceLog.log(Log.WARN, TAG, "geShortcutGridImageIcon source not handled");
                break;
        }
        TraceLog.exitLog();
        return sourceImage;
    }

    /**
     * @brief Method to get status bar source image.
     * @param sourceType : source type.
     * @param deviceType : device type.
     * @param context : context.
     *@return Drawable : source image.
     */
    @Nullable
    public static Drawable getSourceImage(int sourceType, int deviceType, Context context) {
        TraceLog.entryLog();
        Drawable sourceImage = null;
        switch (sourceType) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
                if (getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                    if (deviceType == Constants.DeviceType.IPOD) {
                        if (sourceType == Constants.SourceType.USB1) {
                            sourceImage = getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_ipod_statusbar_icon_56);
                        }
                    } else {
                        if (sourceType == Constants.SourceType.USB1) {
                            sourceImage = getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_usb_statusbar_icon_56);
                        }
                    }
                } else {
                    if (deviceType == Constants.DeviceType.IPOD) {
                        if (sourceType == Constants.SourceType.USB1) {
                            sourceImage = getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_ipod_1_statusbar_icon_56);
                        } else {
                            sourceImage = getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_ipod_2_statusbar_icon_56);
                        }
                    } else {
                        if (sourceType == Constants.SourceType.USB1) {
                            sourceImage = getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_usb_1_statusbar_icon_56);
                        } else {
                            sourceImage = getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_usb_2_statusbar_icon_56);
                        }
                    }
                }
                break;
            case Constants.SourceType.CP_PROJECTION:
                sourceImage = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_carplay_icon_statusbar_icon_56);
                break;
            case Constants.SourceType.AA_PROJECTION:
                sourceImage = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_android_auto_statusbar_icon_56);
                break;
            case Constants.SourceType.CL_PROJECTION:
                sourceImage = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_carlife_statusbar_icon_56);
                break;
            case Constants.SourceType.BTA:
                sourceImage = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_bluetooth_statusbar_icon_56);
                break;
            case Constants.SourceType.AUX:
                sourceImage = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_auxiliary_statusbar_icon_56);
                break;
            case Constants.SourceType.RADIO_AM:
                sourceImage = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_radio_am_statusbar_icon_56);
                break;
            case Constants.SourceType.RADIO_FM:
                sourceImage = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_radio_fm_statusbar_icon_56);
                break;
            case Constants.SourceType.SIRIUS_XM:
                sourceImage = getImageResource(context,
                        hmi.common.resources.R.drawable.ic_sirius_xm_statusbar_icon_56);
                break;
            case Constants.SourceType.DAB:
                sourceImage = MediaUtils.getImageResource(context,
                        hmi.common.resources.R.drawable.ic_radio_dab_statusbar_icon_56);
                break;
            case Constants.SourceType.ALEXA:
                sourceImage = MediaUtils.getImageResource(context,
                        hmi.common.resources.R.drawable.ic_alexa_statusbar_icon_56);
                break;
            default:
                TraceLog.log(Log.WARN, TAG, "getSourceImage source not handled");
                break;
        }
        TraceLog.log(Log.INFO, TAG, "sourceImage : " + sourceImage);
        TraceLog.exitLog();
        return sourceImage;
    }

    /**
     * @brief Method to get media source status
     * @param sourceType : source type
     * @return boolean : media source status
     */
    public static boolean isMediaSource(int sourceType) {
        TraceLog.entryLog();

        boolean isMediaSource = false;
        switch (sourceType) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
            case Constants.SourceType.BTA:
            case Constants.SourceType.AUX:
            case Constants.SourceType.CP_PROJECTION:
            case Constants.SourceType.AA_PROJECTION:
            case Constants.SourceType.CL_PROJECTION:
            case Constants.SourceType.ALEXA:
                isMediaSource = true;
                break;

            default:
                TraceLog.log(Log.INFO, TAG, "Not Media source");
                break;

        }
        TraceLog.log(Log.INFO, TAG, "isMediaSource : " + isMediaSource);

        TraceLog.exitLog();
        return isMediaSource;
    }

    /**
     * @brief Method to check projection source
     * @param sourceType : source type
     * @return boolean : projection source status
     */
    public static boolean isProjectionSource(int sourceType) {
        TraceLog.entryLog();
        boolean isProjectionSource = false;
        if (sourceType == Constants.SourceType.CP_PROJECTION
                || sourceType == Constants.SourceType.AA_PROJECTION
                || sourceType == Constants.SourceType.CL_PROJECTION) {
            isProjectionSource = true;
        } else {
            TraceLog.log(Log.WARN, TAG, "isProjectionSource not a projection source sourceType: "
                    + sourceType);
        }
        TraceLog.exitLog();
        return isProjectionSource;
    }

    /**
     * @brief Function used to check if the source is ready for playback
     * @param connStatus : current source connection status
     * @param sourceStatus : current source status
     * @param sourceType : current source type
     * @return boolean : source playback ready
     */
    public static boolean getPlaybackStatus(int connStatus, int sourceStatus, int sourceType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "connStatus" + connStatus);
        TraceLog.log(Log.INFO, TAG, "sourceType" + sourceType);
        TraceLog.log(Log.INFO, TAG, "sourceStatus:" + sourceStatus);
        boolean isPlaybackReady = false;
        switch (sourceType) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
            case Constants.SourceType.CP_PROJECTION:
            case Constants.SourceType.AA_PROJECTION:
            case Constants.SourceType.CL_PROJECTION:
                if (connStatus == Constants.ConnectionStatus.CONNECTED
                        && sourceStatus == Constants.SourceState.READY) {
                    isPlaybackReady = true;
                }
                break;
            case Constants.SourceType.BTA:
                if (connStatus == Constants.ConnectionStatus.CONNECTED
                        && sourceStatus != Constants.SourceState.A2DP_CONNECTION_ERROR
                        && sourceStatus == Constants.SourceState.READY) {
                    isPlaybackReady = true;
                }
                break;

            case Constants.SourceType.AUX:
                if (connStatus == Constants.ConnectionStatus.CONNECTED) {
                    isPlaybackReady = true;
                }
                break;

            case Constants.SourceType.RADIO_AM: //Fall through
            case Constants.SourceType.RADIO_FM:
                isPlaybackReady = true;
                break;

            case Constants.SourceType.SIRIUS_XM:
                isPlaybackReady = true;
                break;

            case Constants.SourceType.ALEXA:
                isPlaybackReady = true;
                break;

            case Constants.SourceType.DAB:
                isPlaybackReady = true;
                break;

            default:
                TraceLog.log(Log.INFO, TAG, "no source type, playback is false");
                break;

        }
        TraceLog.log(Log.INFO, TAG, "isPlaybackReady:" + isPlaybackReady);
        TraceLog.exitLog();
        return isPlaybackReady;
    }

    /**
     * @brief Function used to check if the scan2 is completed
     * @param indexingStatus : indexingStatus
     * @return boolean : scan completed status
     */
    public static boolean getScanStatus(int indexingStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "indexingStatus" + indexingStatus);
        boolean isScanCompleted = false;
        if (indexingStatus == Constants.IndexingStatus.COMPLETED) {
            isScanCompleted = true;
        }
        TraceLog.log(Log.INFO, TAG, "isScanCompleted:" + isScanCompleted);
        TraceLog.exitLog();
        return isScanCompleted;
    }

    /**
     * @brief Method to validate the value received from service
     * @param curValue : value received from service
     * @param minValue : minimum range
     * @param maxValue : maximum range
     * @return int : valid value
     */
    public static int validateRange(int curValue, int minValue, int maxValue) {
        TraceLog.entryLog();
        int validValue = curValue;
        if (curValue > maxValue) {
            validValue = maxValue;
        } else if (curValue < minValue) {
            validValue = minValue;
        } else {
            TraceLog.log(Log.INFO, TAG, "validateRange value not adjusted");
        }
        TraceLog.log(Log.INFO, TAG, "Valid Value : " + validValue);
        TraceLog.entryLog();
        return validValue;
    }

    /**
     * @brief Method to get icon from drawable.
     * @param drawable : drawable resource
     * @return Icon : for the resource.
     */
    public static Icon getIconFromDrawable(@Nullable Drawable drawable) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getIconFromDrawable drawable: " + drawable);
        Bitmap bitmap = null;
        if (drawable instanceof BitmapDrawable) {
            bitmap = ((BitmapDrawable) drawable).getBitmap();
        } else if (drawable instanceof LayerDrawable) {
            LayerDrawable layerDrawable = (LayerDrawable) drawable;
            final int width = layerDrawable.getIntrinsicWidth();
            final int height = layerDrawable.getIntrinsicHeight();
            bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            layerDrawable.setBounds(0, 0, width, height);
            layerDrawable.draw(new Canvas(bitmap));
        } else {
            if (drawable != null) {
                bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(),
                        drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
                drawable.draw(canvas);
            }
        }
        Icon icon = null;
        if (bitmap != null) {
            icon = Icon.createWithBitmap(bitmap);
        }
        TraceLog.log(Log.INFO, TAG, "getIconFromDrawable icon: " + icon);
        TraceLog.exitLog();
        return icon;
    }

    /**
     * @brief Method to get color resource.
     * @param context : context of application.
     * @param colorCont : color constant value.
     * @return int : color value of the constant.
     */
    public static int getColorResource(Context context, int colorCont) {
        TraceLog.entryLog();
        int color;
        if (context != null) {
            try {
                color = context.getResources().getColor(colorCont, null);
            } catch (NoSuchFieldError noSuchFieldError) {
                TraceLog.exceptionLog(MediaConstants.NO_SUCH_FIELD_ERROR, noSuchFieldError);
                color = Color.TRANSPARENT;
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, LOG_CONTEXT_STATUS_NULL);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "context is null");
            color = Color.TRANSPARENT;

        }
        TraceLog.exitLog();
        return color;
    }

    /**
     * @brief : method to find the string from hmi.common.resource
     * @param context : Context
     * @param stringName : string resource name
     * @return : String -string value
     */
    public static String getStringResource(Context context, String stringName) {
        TraceLog.entryLog();
        String resourceString = "";
        if (stringName != null && context != null) {
            int resourceId = context.getResources()
                    .getIdentifier(stringName, CommonControlConstants.RESOURSE_TYPE_STRING, PACKAGE_NAME);
            if (resourceId != 0) {
                resourceString = context.getString(resourceId);
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, LOG_CONTEXT_STATUS_NULL);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "context is null");
        }
        TraceLog.exitLog();
        return resourceString;
    }

    /**
     * @brief  Method to get string resource.
     * @param  context : instance of application context.
     * @param  resourceValue : value of string resource.
     * @return String: string resource from resource manager class.
     */
    @NonNull
    public static String getStringResource(Context context, int resourceValue) {
        TraceLog.entryLog();
        String stringResource = "";
        if (context != null) {
            try {
                stringResource = context.getResources().getString(resourceValue);
            } catch (NoSuchFieldError noSuchFieldError) {
                TraceLog.exceptionLog(MediaConstants.NO_SUCH_FIELD_ERROR, noSuchFieldError);
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, LOG_CONTEXT_STATUS_NULL);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "context is null");
        }
        TraceLog.exitLog();
        return stringResource;
    }

    /**
     * @brief Function to find file name from song url
     * @param url : File path of the assigning file
     * @return String : file name from url without extention
     */
    public static String getFileNameFromUrl(String url) {
        String fileName;
        String fileNameWithoutExtenton = null;
        if (url != null) {
            fileName = url.substring(url.lastIndexOf('/') + 1);
            if (fileName != null) {
                int position = fileName.lastIndexOf('.');
                if (position > 0 && position < (fileName.length() - 1)) {
                    // there is a '.' and it's not the first, or last character.
                    fileNameWithoutExtenton = fileName.substring(
                            Constants.DEFAULT_INT_VALUE_ZERO, position);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "getFileNameFromUrl file name is null ");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "getFileNameFromUrl URL is null ");
        }
        return fileNameWithoutExtenton;
    }

    /**
     * @brief Method to check the current screen size.
     * @param context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isSeven(Context context) {
        sScreenResolution = ScreenResolution.getInstance(context);
        if (sScreenResolution != null) {
            if (sScreenSize == MediaConstants.CONST_ZERO) {
                sScreenSize = sScreenResolution.getScreenSize();
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, SCREEN_RESOLUTION_NULL);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .warn(LogUtility.OBJECT_REFERENCE_IS_NULL, SCREEN_RESOLUTION);
        }
        return sScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH;
    }

    /**
     * @brief Method to check the current screen size.
     * @param context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isTenPointTwoFive(Context context) {
        sScreenResolution = ScreenResolution.getInstance(context);
        if (sScreenResolution != null) {
            if (sScreenSize == MediaConstants.CONST_ZERO) {
                sScreenSize = sScreenResolution.getScreenSize();
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, SCREEN_RESOLUTION_NULL);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .warn(LogUtility.OBJECT_REFERENCE_IS_NULL, SCREEN_RESOLUTION);
        }
        return sScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH;
    }

    /**
     * @brief Method to check the current screen size.
     * @param context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isEightPointFour(Context context) {
        sScreenResolution = ScreenResolution.getInstance(context);
        if (sScreenResolution != null) {
            if (sScreenSize == MediaConstants.CONST_ZERO) {
                sScreenSize = sScreenResolution.getScreenSize();
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, SCREEN_RESOLUTION_NULL);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .warn(LogUtility.OBJECT_REFERENCE_IS_NULL, SCREEN_RESOLUTION);
        }
        return sScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR;
    }

    /**
     * @brief Method to check the current screen size.
     * @param context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isTenPointOneP(Context context) {
        sScreenResolution = ScreenResolution.getInstance(context);
        if (sScreenResolution != null) {
            if (sScreenSize == MediaConstants.CONST_ZERO) {
                sScreenSize = sScreenResolution.getScreenSize();
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, SCREEN_RESOLUTION_NULL);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .warn(LogUtility.OBJECT_REFERENCE_IS_NULL, SCREEN_RESOLUTION);
        }
        return sScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P;
    }

    /**
     * @brief Method to check the current screen size.
     * @param context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isTenPointOneL(Context context) {
        sScreenResolution = ScreenResolution.getInstance(context);
        if (sScreenResolution != null) {
            if (sScreenSize == MediaConstants.CONST_ZERO) {
                sScreenSize = sScreenResolution.getScreenSize();
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, SCREEN_RESOLUTION_NULL);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .warn(LogUtility.OBJECT_REFERENCE_IS_NULL, SCREEN_RESOLUTION);
        }
        return sScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE;
    }

    /**
     * @brief Method to get the value.
     * @param context       : context.
     * @param resourceImage : resource image.
     * @return drawable : resource image.
     */
    @Nullable
    public static Drawable getImageResource(Context context, int resourceImage) {
        TraceLog.entryLog();
        Drawable drawable;
        if (context != null) {
            try {
                drawable = context.getResources().getDrawable(resourceImage, null);
            } catch (NoSuchFieldError noSuchFieldError) {
                TraceLog.exceptionLog(MediaConstants.NO_SUCH_FIELD_ERROR, noSuchFieldError);
                drawable = null;
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, LOG_CONTEXT_STATUS_NULL);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "context is null");
            drawable = null;
        }
        TraceLog.exitLog();
        return drawable;
    }

    /**
     * @brief Method to get the value.
     * @param context       : context.
     * @param resourceImage : resource image.
     * @return drawable : resource image.
     */
    @Nullable
    public static Drawable getImageResourceForTheme(Context context, int resourceImage) {
        TraceLog.entryLog();
        Drawable drawable;
        if (context != null) {
            try {
                drawable = context.getResources().getDrawableForDensity(resourceImage,
                        context.getResources().getConfiguration().densityDpi, context.getTheme());
            } catch (NoSuchFieldError noSuchFieldError) {
                TraceLog.exceptionLog(MediaConstants.NO_SUCH_FIELD_ERROR, noSuchFieldError);
                drawable = null;
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, LOG_CONTEXT_STATUS_NULL);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "context is null");
            drawable = null;
        }
        TraceLog.exitLog();
        return drawable;
    }

    /**
     * @brief  Method to get string resource from HMI Common Resource.
     * @param  context : instance of application context.
     * @param  resourceid : value of resource defined in common resource
     * @return String: string resource from resource manager class.
     */
    @NonNull
    public static String getStringFromResource(Context context, int resourceid) {
        TraceLog.entryLog();
        String stringResource = "";
        if (context != null) {
            try {
                stringResource = context.getResources().getString(resourceid);
            } catch (NoSuchFieldError noSuchFieldError) {
                TraceLog.exceptionLog(MediaConstants.NO_SUCH_FIELD_ERROR, noSuchFieldError);
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, LOG_CONTEXT_STATUS_NULL);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "context is null");
        }
        TraceLog.exitLog();
        return stringResource;
    }

    /**
     * @brief  Method to get the preset count.
     * @param  marketType : current market type.
     * @param  context : instance of application context.
     * @return int: preset count need to show.
     */
    public static int getMixedPresetCount(int marketType, Context context) {
        TraceLog.entryLog();
        int presetCount;
        if (isSeven(context)) {
            presetCount = (marketType == Constants.MarketArea.LATAM)
                    ? MediaConstants.CONST_FOUR : MediaConstants.CONST_FIVE;
        } else if (isTenPointOneL(context) || isTenPointTwoFive(context)) {
            presetCount = MediaConstants.CONST_SIX;
        } else if (isTenPointOneP(context)) {
            presetCount = MediaConstants.CONST_THREE;
        } else {
            presetCount = MediaConstants.CONST_FIVE;
        }
        TraceLog.log(Log.INFO, TAG, " marketType: " + marketType + " presetCount: " + presetCount);
        TraceLog.exitLog();
        return presetCount;
    }

    /**
     * @brief  Method to get the number of pages in mixed preset.
     * @param  context : instance of application context.
     * @return int: number of pages in mixed preset.
     */
    public static int getMixedPresetPageCount(Context context) {
        TraceLog.entryLog();
        int presetPageCount;
        if (isTenPointOneP(context)) {
            presetPageCount = MediaConstants.DIGIT_EIGHT;
        } else {
            presetPageCount = MediaConstants.DIGIT_SIX;
        }
        TraceLog.log(Log.INFO, TAG,  " presetPageCount: " + presetPageCount);
        TraceLog.exitLog();
        return presetPageCount;
    }

    /**
     * @brief  Method to get the preset item count.
     * @param  marketType : current market type.
     * @param  context : instance of application context.
     * @return int: preset item count need to show.
     */
    public static int getMixedPresetItemCount(int marketType, Context context) {
        TraceLog.entryLog();
        int presetItemCount = getMixedPresetCount(marketType, context) * getMixedPresetPageCount(context);
        TraceLog.log(Log.INFO, TAG,  " presetItemCount: " + presetItemCount);
        TraceLog.exitLog();
        return presetItemCount;
    }

    /**
     * @brief  Method to get the preset initial item count.
     * @param  marketType : current market type.
     * @param  context : instance of application context.
     * @return int: preset item count need to show.
     */
    public static int getMixedPresetInitialItemCount(int marketType, Context context) {
        TraceLog.entryLog();
        int presetInitialCount = getMixedPresetItemCount(marketType, context) / MediaConstants.DIGIT_TWO;
        TraceLog.log(Log.INFO, TAG,  " presetItemInitialCount: " + presetInitialCount);
        TraceLog.exitLog();
        return presetInitialCount;
    }



    /**
     * @brief Function to launch phone module.
     * @param context :application context.
     * @param popupType : popupType
     * @param isFromShortcut : Is source switch from shortcut or not
     */
    public static void launchPhoneApplication(Context context, int popupType, boolean isFromShortcut) {
        TraceLog.entryLog();
        if (context != null) {
            Bundle bundle = new Bundle();
            bundle.putInt("BUNDLE_TAB_POSITION", MediaConstants.DIGIT_THREE);
            bundle.putInt(MediaConstants.CONNECTION_POPUP_TYPE, popupType);
            bundle.putBoolean(MediaConstants.FROM_SHORTCUT, isFromShortcut);
            Intent phoneIntent = new Intent(MediaConstants.PHONE_APPLICATION_PACKAGE_NAME);
            sendBroadcastIntent(phoneIntent, bundle, context, MediaConstants.DeviceManagerScreen.DEFAULT);
            ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface().launchDeviceManager(isFromShortcut);
        } else {
            TraceLog.log(Log.WARN, TAG, "launchPhoneApplication, context is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to launch phone module for car life.
     * @param context :application context.
     */
    public static void launchPhoneApplicationToAddCarLife(Context context) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "launchPhoneApplicationToAddCarLife method invoked");
        if (context != null) {
            Intent activityIntent = new Intent();
            activityIntent.setPackage(MediaConstants.PHONE_APPLICATION_PACKAGE_NAME);
            activityIntent.setAction(MediaConstants.INTENT_ACTION_TO_ADD_CAR_LIFE);
            try {
                context.startActivity(activityIntent);
            } catch (ActivityNotFoundException exception) {
                TraceLog.exceptionLog("handleCarlifeIconPress ActivityNotFound: ", exception);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "launchPhoneApplicationToAddCarLife, context is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add and remove projection source method.
     * @param sourceType : source type.
     * @param activeSources : active source.
     * @param defaultSources : default source list.
     * @return Integer : position of the projection source needed to be added.
     */
    public static int getProjectionSourceIndex(int sourceType,
                                               List<Integer> activeSources,
                                               List<Integer> defaultSources) {
        TraceLog.entryLog();
        List<Integer> defaultSourceCopy = new ArrayList<>(defaultSources);
        TraceLog.log(TAG, "defaultSourceCopy: " + defaultSourceCopy.toString());
        for (Integer source : defaultSources) {
            if ((source == Constants.SourceType.AA_PROJECTION
                    || source == Constants.SourceType.CP_PROJECTION
                    || source == Constants.SourceType.CL_PROJECTION) && source != sourceType) {
                TraceLog.log(TAG, "addRemoveProjectionSources: source " + source);
                int removeItemIndex = defaultSourceCopy.indexOf(source);
                if (removeItemIndex < defaultSourceCopy.size()
                        && removeItemIndex != MediaConstants.INVALID_POSITION) {
                    defaultSourceCopy.remove(removeItemIndex);
                }
            }
        }
        TraceLog.log(TAG, "defaultSourceCopy: " + defaultSourceCopy.toString());
        int newProjectionIndex = MediaConstants.INVALID_POSITION;
        if (sourceType == Constants.SourceType.CP_PROJECTION
                || sourceType == Constants.SourceType.AA_PROJECTION
                || sourceType == Constants.SourceType.CL_PROJECTION) {
            newProjectionIndex = defaultSourceCopy.indexOf(sourceType);
            TraceLog.log(TAG, "newProjectionIndex:" + newProjectionIndex);
            if (newProjectionIndex > activeSources.size() || newProjectionIndex < 0) {
                newProjectionIndex = MediaConstants.INVALID_POSITION;
            }
        }
        TraceLog.log(TAG, "newProjectionIndex:" + newProjectionIndex);
        TraceLog.exitLog();
        return newProjectionIndex;
    }

    /**
     * @brief Method to get projection popup title.
     * @param context : context.
     * @param sourceType : source type.
     * @return popup message title.
     */
    public static String getProjectionPopupTitle(Context context, int sourceType) {
        TraceLog.exitLog();
        String title = MediaConstants.EMPTY_STRING;
        switch (sourceType) {
            case Constants.SourceType.AA_PROJECTION:
                title = getStringResource(context,
                        hmi.common.resources.R.string.media_aa_connection_popup_title);
                break;
            case Constants.SourceType.CL_PROJECTION:
                title = getStringResource(context,
                        hmi.common.resources.R.string.media_cl_connection_popup_title);
                break;
            case Constants.SourceType.CP_PROJECTION:
                title = getStringResource(context,
                        hmi.common.resources.R.string.media_cp_connection_popup_title);
                break;
            default:
                TraceLog.log(Log.WARN, TAG,
                        "getProjectionPopupTitle event not handled :" + sourceType);
                break;
        }
        TraceLog.log(TAG, "title : " + title);
        TraceLog.entryLog();
        return title;
    }

    /**
     * @brief Method to get projection popup title.
     * @param context : context.
     * @param sourceType : source type.
     * @return popup message title.
     */
    public static String getProjectionPopupSubTitle(Context context, int sourceType) {
        TraceLog.exitLog();
        String title = MediaConstants.EMPTY_STRING;
        switch (sourceType) {
            case Constants.SourceType.AA_PROJECTION:
                title = getStringResource(context,
                        hmi.common.resources.R.string.media_aa_connection_popup_message);
                break;
            case Constants.SourceType.CL_PROJECTION:
                title = getStringResource(context,
                        hmi.common.resources.R.string.media_cl_connection_popup_message);
                break;
            case Constants.SourceType.CP_PROJECTION:
                title = getStringResource(context,
                        hmi.common.resources.R.string.media_cp_connection_popup_message);
                break;
            default:
                TraceLog.log(Log.WARN, TAG,
                        "getProjectionPopupSubTitle event not handled :" + sourceType);
                break;
        }
        TraceLog.log(TAG, "subTitle : " + title);
        TraceLog.entryLog();
        return title;
    }

    /**
     * @brief Method to get projection popup title.
     * @param context : context.
     * @param projectionType : source type.
     * @return popup message title.
     */
    public static String getFunctionNotAvailableMessage(Context context, int projectionType) {
        TraceLog.exitLog();
        String title = MediaConstants.EMPTY_STRING;
        switch (projectionType) {
            case Constants.ProjectionType.ANDROID_AUTO:
                title = getStringResource(context,
                        hmi.common.resources.R.string.media_usb_aa_device_function_not_available);
                break;
            case Constants.ProjectionType.BAIDU_CARLIFE:
                title = getStringResource(context,
                        hmi.common.resources.R.string.media_usb_cl_device_function_not_available);
                break;
            case Constants.ProjectionType.APPLE_CARPLAY:
                title = getStringResource(context,
                        hmi.common.resources.R.string.media_usb_cp_device_function_not_available);
                break;
            default:
                TraceLog.log(Log.WARN, TAG,
                        "getFunctionNotAvailableMessage event not handled :" + projectionType);
                break;
        }
        TraceLog.log(TAG, "message : " + title);
        TraceLog.entryLog();
        return title;
    }

    /**
     * @brief Method to send projection connection popup.
     * @param context : context.
     * @param bundle : bundle.
     */
    public static void getWidgetProjectionPopup(Context context, Bundle bundle) {
        TraceLog.entryLog();
        Intent implicitIntent = new Intent();
        implicitIntent.setAction(MediaConstants.ACTION_LAUNCHER);
        implicitIntent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
        implicitIntent.putExtras(bundle);
        Intent explicitIntent;
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent, MediaConstants.CONST_ZERO);
        if (resolveInfoList == null || resolveInfoList.size() != 1) {
            TraceLog.log(Log.INFO, TAG, "No Receivers found");
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent(implicitIntent);
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                context.sendBroadcast(explicitIntent);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To send broadcast intent to phone application.
     * @param implicitIntent : Object of Intent
     * @param bundle : Object of Bundle
     * @param context : context
     * @param screenId : Id of device manager screen to be shown
     */
    private  static void sendBroadcastIntent(Intent implicitIntent, Bundle bundle, Context context, int screenId) {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent explicitIntent;
        if (context != null) {
            PackageManager pm = context.getPackageManager();
            List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent, MediaConstants.CONST_ZERO);

            if (resolveInfoList == null || resolveInfoList.size() != MediaConstants.DIGIT_ONE) {
                TraceLog.log(Log.INFO, TAG, "sendBroadcastIntent");
            } else {
                for (ResolveInfo resolveInfo : resolveInfoList) {
                    explicitIntent = new Intent();
                    ComponentName componentName = new
                            ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                            resolveInfo.activityInfo.name);
                    explicitIntent.setComponent(componentName);
                    if (screenId == MediaConstants.DeviceManagerScreen.DEFAULT) {
                        explicitIntent.putExtra(MediaConstants.EXTRA_MEDIA, bundle);
                    } else {
                        explicitIntent.putExtra(MediaConstants.EXTRA_WIDGET, bundle);
                    }
                    context.sendBroadcast(explicitIntent);
                }
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, LOG_CONTEXT_STATUS_NULL);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "context is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to convert boolean to integer.
     * @param  value : Value to convert.
     * @return int : Returns the integer value corresponding to boolean.
     */
    public static int booleanToInt(boolean value) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        // Convert true to 1 and false to 0.
        return value ? 1 : 0;
    }

    /**
     * @brief Method to update the position of album art.
     * @param  text : Value to convert.
     * @return int : Returns the string value corresponding to boolean.
     */
    public static String getTruncatedString(String text) {
        TraceLog.entryLog();
        String formattedText = text;
        if (formattedText != null && !formattedText.isEmpty()
                && formattedText.length() > MediaConstants.STRING_MAX_LEN) {
            formattedText = formattedText.substring(MediaConstants.INDEX_ZERO,
                    Math.min(formattedText.length(), MediaConstants.STRING_MAX_LEN));
        } else {
            TraceLog.log(Log.INFO, TAG, "getTruncatedString :No update");
        }
        TraceLog.log(Log.INFO, TAG, "getTruncatedString" + formattedText);
        TraceLog.entryLog();
        return formattedText;
    }

    /**
     * @return sortMode : Sort mode.
     * @brief Method to get Radio station sort type lastmode.
     */
    public static int getAmStationSortTypeLastMode() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return sAmSortMode;
    }

    /**
     * @param sortMode : Sort mode.
     * @brief Method to set Radio station sort type lastmode.
     */
    public static void setAmStationSortTypeLastMode(int sortMode) {
        TraceLog.entryLog();
        sAmSortMode = sortMode;
        TraceLog.exitLog();
    }


    /**
     * @return sortMode : Sort mode.
     * @brief Method to get Radio station sort type lastmode.
     */
    public static int getFmStationSortTypeLastMode() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return sFmSortMode;
    }

    /**
     * @param sortMode : Sort mode.
     * @brief Method to set Radio station sort type lastmode.
     */
    public static void setFmStationSortTypeLastMode(int sortMode) {
        TraceLog.entryLog();
        sFmSortMode = sortMode;
        TraceLog.exitLog();
    }

    /**
     * @brief Variable to get visibility of home preset bar.
     */
    public static boolean getHomePresetVisibility() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return sPresetVisibility;
    }

    /**
     * @brief Variable to set visibility of home preset bar.
     * @param visibility : boolean of preset visibility status
     */
    public static void setHomePresetVisibility(boolean visibility) {
        TraceLog.entryLog();
        sPresetVisibility = visibility;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find fragment by tag.
     * @param fragmentActivity : fragment activity.
     * @param fragmentTag : fragment tag.
     * @return Fragment : Returns the fragment object.
     */
    public static Fragment findFragment(FragmentActivity fragmentActivity, String fragmentTag) {
        TraceLog.entryLog();
        Fragment fragment = fragmentActivity.getSupportFragmentManager().findFragmentByTag(fragmentTag);
        TraceLog.exitLog();
        return fragment;
    }

    /**
     * @brief Method to check the market area  .
     * @param marketArea : integer value of region.
     * @return boolean : Returns the boolean value by checking the region.
     */
    public static boolean doShowFrequencyUnit(int marketArea) {
        TraceLog.entryLog();
        boolean showFrequencyUnit;
        switch (marketArea) {
            case RadioConstants.Region.REGION_VENDOR_BRAZIL:
            case RadioConstants.Region.REGION_VENDOR_EUROPE:
            case RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA:
            case RadioConstants.Region.REGION_VENDOR_ROW:
            case RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA:
            case RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA:
                showFrequencyUnit = true;
                break;
            default:
                showFrequencyUnit = false;
                break;
        }
        return showFrequencyUnit;
    }

    /**
     * @brief method to get connected status value.
     * @param favoriteSource : Source in the favorite item.
     * @param deviceType : device type.
     * @param connectionStatus : connection Status.
     * @param projectionType : projection Type.
     * @return int : Returns the connected status value.
     */
    public static int getConnectedStatusValue(int favoriteSource, int deviceType,
                                        int connectionStatus, int projectionType, boolean isAlexaLinked) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "favoriteSource: " + favoriteSource + "deviceType: " + deviceType
                + "connectionStatus: " + connectionStatus + "projectionType: " + projectionType
                + "isAlexaLinked: " + isAlexaLinked);
        int connectedStatusValue = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        if (deviceType != Constants.DeviceType.IPOD
                && (favoriteSource == Constants.SourceType.USB1 || favoriteSource == Constants.SourceType.USB2)
                && connectionStatus == Constants.ConnectionStatus.CONNECTED
                && projectionType == Constants.ProjectionType.NONE) {
            connectedStatusValue = MediaConstants.CONST_USB_CONNECTED;
        } else if (favoriteSource == Constants.SourceType.AUX
                && connectionStatus == Constants.ConnectionStatus.CONNECTED) {
            connectedStatusValue = MediaConstants.CONST_AUX_CONNECTED;
        } else if (favoriteSource == Constants.SourceType.CP_PROJECTION
                && projectionType == Constants.ProjectionType.APPLE_CARPLAY
                && connectionStatus == Constants.ConnectionStatus.CONNECTED) {
            connectedStatusValue = MediaConstants.CONST_PROJECTION_CONNECTED;
        } else if (favoriteSource == Constants.SourceType.AA_PROJECTION
                && projectionType == Constants.ProjectionType.ANDROID_AUTO
                && connectionStatus == Constants.ConnectionStatus.CONNECTED) {
            connectedStatusValue = MediaConstants.CONST_PROJECTION_CONNECTED;
        } else if (favoriteSource == Constants.SourceType.ALEXA && isAlexaLinked) {
            connectedStatusValue = MediaConstants.CONST_ALEXA_CONNECTED;
        } else {
            TraceLog.log(Log.INFO, TAG, "connectedStatusValue status have default value");
        }
        TraceLog.log(Log.INFO, TAG, " connectedStatusValue: " + connectedStatusValue);
        TraceLog.exitLog();
        return connectedStatusValue;
    }

    /**
     * @brief Method to get shortcut source image.
     * @param sourceType : source type.
     * @param deviceType : device type.
     * @param context : context.
     * @param status : enabled/disabled.
     * @param isDisabled : true : disabled icon.
     *@return Drawable : source image.
     */
    @Nullable
    public static Drawable getShortcutSourceImage(int sourceType, int deviceType, Context context,
                                                  boolean status, boolean isDisabled) {
        TraceLog.entryLog();
        Drawable sourceImage = null;
        switch (sourceType) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
                if (getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                    if (deviceType == Constants.DeviceType.IPOD) {
                        if (sourceType == Constants.SourceType.USB1) {
                            sourceImage = getImageResourceForTheme(context,
                                    hmi.common.resources.R.drawable.ic_source_shortcut_ipod_selector);
                        }
                    } else {
                        if (sourceType == Constants.SourceType.USB1) {
                            sourceImage = getImageResourceForTheme(context,
                                    hmi.common.resources.R.drawable.ic_source_shortcut_usb_selector);
                        }
                    }
                } else {
                    if (deviceType == Constants.DeviceType.IPOD) {
                        if (sourceType == Constants.SourceType.USB1) {
                            sourceImage = getImageResourceForTheme(context,
                                    hmi.common.resources.R.drawable.ic_source_shortcut_ipod_1_selector);
                        } else {
                            sourceImage = getImageResourceForTheme(context,
                                    hmi.common.resources.R.drawable.ic_source_shortcut_ipod_2_selector);
                        }
                    } else {
                        if (sourceType == Constants.SourceType.USB1) {
                            sourceImage = getImageResourceForTheme(context,
                                    hmi.common.resources.R.drawable.ic_source_shortcut_usb_1_selector);
                        } else {
                            sourceImage = getImageResourceForTheme(context,
                                    hmi.common.resources.R.drawable.ic_source_shortcut_usb_2_selector);
                        }
                    }
                }
                break;
            case Constants.SourceType.CP_PROJECTION:
                sourceImage = getImageResourceForTheme(context,
                        hmi.common.resources.R.drawable.ic_source_shortcut_carplay_selector);
                break;
            case Constants.SourceType.AA_PROJECTION:
                sourceImage = getImageResourceForTheme(context,
                        hmi.common.resources.R.drawable.ic_source_shortcut_android_auto_selector);
                break;
            case Constants.SourceType.CL_PROJECTION:
                sourceImage = getImageResourceForTheme(context,
                        hmi.common.resources.R.drawable.ic_source_shortcut_carlife_selector);
                break;
            case Constants.SourceType.ALEXA:
                sourceImage = getImageResourceForTheme(context,
                        hmi.common.resources.R.drawable.ic_source_shortcut_alexa_selector);
                break;
            case Constants.SourceType.BTA:
                sourceImage = getImageResourceForTheme(context,
                        hmi.common.resources.R.drawable.ic_source_shortcut_bluetooth_selector);
                break;
            case Constants.SourceType.AUX:
                sourceImage = getImageResourceForTheme(context,
                        hmi.common.resources.R.drawable.ic_source_shortcut_auxiliary_selector);
                break;
            case Constants.SourceType.RADIO_AM:
                sourceImage = getImageResourceForTheme(context,
                        hmi.common.resources.R.drawable.ic_source_shortcut_radio_am_selector);
                break;
            case Constants.SourceType.RADIO_FM:
                sourceImage = getImageResourceForTheme(context,
                        hmi.common.resources.R.drawable.ic_source_shortcut_radio_fm_selector);
                break;
            case Constants.SourceType.SIRIUS_XM:
                sourceImage = getImageResourceForTheme(context,
                        hmi.common.resources.R.drawable.ic_source_shortcut_sirius_xm_selector);
                break;
            case Constants.SourceType.DAB:
                sourceImage = MediaUtils.getImageResourceForTheme(context,
                        hmi.common.resources.R.drawable.ic_source_shortcut_radio_dab_selector);
                break;
            default:
                TraceLog.log(Log.WARN, TAG, "getShortcutSourceImage source not handled");
                break;
        }
        TraceLog.log(Log.INFO, TAG, "getShortcutSourceImage sourceImage : " + sourceImage);
        Drawable sourceDrawable = updateDrawableState(sourceImage, status, isDisabled);
        TraceLog.log(Log.INFO, TAG, "getShortcutSourceImage sourceDrawable : " + sourceDrawable);
        TraceLog.exitLog();
        return sourceDrawable;
    }

    /**
     * @brief Method to get shortcut source image.
     * @param sourceDrawable : device type.
     * @param status : enabled/disabled.
     * @param isDisabled : true : disabled icon.
     *@return Drawable : source image.
     */
    public static Drawable updateDrawableState(Drawable sourceDrawable, boolean status,
                                               boolean isDisabled) {
        TraceLog.entryLog();
        LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                .info(MediaHmiLogIds.MEDIA_HMI_MEDIA_UTILS_SHORTCUT_DRAWABLE, "status : " + status
                        + "isDisabled : " + isDisabled);
        StateListDrawable stateListDrawable = (StateListDrawable) sourceDrawable;
        int index = MediaConstants.INDEX_TWO;
        //Handling selector states for drawable.
        if (isDisabled || !status) {
            index = MediaConstants.INDEX_ZERO;
        }
        TraceLog.log(Log.INFO, TAG, "updateDrawableState index : " + index);
        Drawable stateDrawable = null;
        try {
            Method getStateDrawable = StateListDrawable.class.getMethod("getStateDrawable", int.class);
            stateDrawable = (Drawable) getStateDrawable.invoke(stateListDrawable, index);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, e);
        }
        TraceLog.log(Log.INFO, TAG, "getShortcutSourceImage drawable : " + stateDrawable);
        TraceLog.exitLog();
        return stateDrawable;
    }

    /**
     * @brief Method to launch device manager.
     * @param context : context
     * @param screenId : Id of device manager screen to be shown
     * @param isFromShortcut : Is source switch from shortcut or not
     */
    public static void launchBtDeviceManager(Context context, int screenId, boolean isFromShortcut) {
        TraceLog.entryLog();
        if (context != null) {
            Bundle bundle = new Bundle();
            bundle.putInt("BUNDLE_TAB_POSITION", MediaConstants.DIGIT_THREE);
            if (screenId == MediaConstants.DeviceManagerScreen.DEFAULT) {
                bundle.putInt(MediaConstants.CONNECTION_POPUP_TYPE, MediaConstants.PopupType.BTA_CONNECTION_REQUEST);
            } else {
                bundle.putInt(MediaConstants.KEY_SCREEN_ID, screenId);
            }
            bundle.putBoolean(MediaConstants.FROM_SHORTCUT, isFromShortcut);
            Intent phoneIntent = new Intent(MediaConstants.PHONE_APPLICATION_PACKAGE_NAME);
            sendBroadcastIntent(phoneIntent, bundle, context, screenId);
            ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface().launchDeviceManager(isFromShortcut);
        } else {
            TraceLog.log(Log.WARN, TAG, LOG_CONTEXT_STATUS_NULL);
            LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                    .warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "context is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get unicode wrapped string.
     * @param normalString : string to format.
     * @return String: unicode wrapped string.
     */
    public static String unicodeWrap(String normalString) {
        TraceLog.entryLog();
        String unicodeString = BidiFormatter.getInstance().unicodeWrap(normalString);
        TraceLog.log(Log.INFO, TAG, "unicodeWrap string : " + unicodeString);
        TraceLog.exitLog();
        return unicodeString;
    }

    /**
     * @brief Method to check if back button supported vehicle model
     * @return boolean : availability status
     */
    public static boolean isBackBtnSupportedVehicle() {
        boolean flag = false;
        VehicleConfig vCfg = ServiceInterfaceManager.getInstance().getMediaHmiData().getVehicleConfig();
        if (vCfg != null) {
            String model = vCfg.getVehicleModel();
            if (model != null) {
                TraceLog.log(Log.INFO, TAG, "Vehicle Model : " + model);
                if (model.equalsIgnoreCase(Constants.VehicleModelString.DS)) {
                    flag = true;
                }
            }
        }
        return flag;
    }

    /**
     * @brief Method to find center pixel position of corresponding balance value.
     * @param balanceValue : balance value
     * @return double : balance pixel position.
     */
    public static double findBalanceCenterPointFromBalanceValue(int balanceValue, Context context) {
        TraceLog.entryLog();
        double balancePoint;
        // Calculation of 7" and 8.4". Other variants calculation will consider later.
        if (MediaUtils.isSeven(context)) {
            balancePoint = (MediaConstants.BALANCE_UNIT_SEVEN * (balanceValue + MediaConstants.CONST_NINE))
                    - MediaConstants.BALANCE_FADE_PIXEL_CALC_SEVEN_POINT_FIVE;
        } else {
            balancePoint = MediaConstants.CONST_ONE
                    + (MediaConstants.BALANCE_UNIT_EIGHT_POINT_FOUR * (balanceValue + MediaConstants.CONST_NINE));
        }
        TraceLog.exitLog();
        return balancePoint;
    }

    /**
     * @brief Method to find center pixel position of corresponding fade value.
     * @param fadeValue : fade value
     * @return double : pixel position of fade value.
     */
    public static double findFadeCenterPointFromFadeValue(int fadeValue, Context context) {
        TraceLog.entryLog();
        double fadePoint;
        // Calculation of 7" and 8.4". Other variants calculation will consider later.
        if (MediaUtils.isSeven(context)) {
            if (fadeValue < MediaConstants.CONST_ZERO) {
                fadePoint = (MediaConstants.FADE_UNIT_SEVEN * ((fadeValue * MediaConstants.CONST_MINUS_ONE)
                        + MediaConstants.CONST_TEN)) - MediaConstants.BALANCE_FADE_PIXEL_CALC_SEVEN_POINT_FIVE;
            } else {
                fadePoint = (MediaConstants.FADE_UNIT_SEVEN * ((fadeValue * MediaConstants.CONST_MINUS_ONE)
                        + MediaConstants.CONST_NINE)) - MediaConstants.BALANCE_FADE_PIXEL_CALC_SEVEN_POINT_FIVE;
            }
            if (fadePoint > MediaConstants.MAX_FADE_VALUE_SEVEN) {
                fadePoint = MediaConstants.MAX_FADE_VALUE_SEVEN;
            } else if (fadePoint < MediaConstants.MIN_FADE_VALUE_SEVEN) {
                fadePoint = MediaConstants.MIN_FADE_VALUE_SEVEN;
            } else {
                TraceLog.log(Log.INFO, TAG, "FindFadePointFromFadeValue fadePoint not changed");
            }
        } else {
            if (fadeValue < MediaConstants.CONST_ZERO) {
                fadePoint = MediaConstants.CONST_ONE + (MediaConstants.FADE_UNIT_EIGHT_POINT_FOUR
                        * ((fadeValue * MediaConstants.CONST_MINUS_ONE) + MediaConstants.CONST_TEN));
            } else if (fadeValue > MediaConstants.CONST_ZERO && fadeValue < MediaConstants.CONST_NINE) {
                fadePoint = MediaConstants.CONST_ONE + (MediaConstants.FADE_UNIT_EIGHT_POINT_FOUR
                        * ((fadeValue * MediaConstants.CONST_MINUS_ONE) + MediaConstants.CONST_EIGHT));
            } else {
                fadePoint = MediaConstants.CONST_ONE + (MediaConstants.FADE_UNIT_EIGHT_POINT_FOUR
                        * ((fadeValue * MediaConstants.CONST_MINUS_ONE) + MediaConstants.CONST_NINE));
            }
            if (fadePoint > MediaConstants.MAX_FADE_VALUE_EIGHT_POINT_FOUR) {
                fadePoint = MediaConstants.MAX_FADE_VALUE_EIGHT_POINT_FOUR;
            } else if (fadePoint < MediaConstants.MIN_FADE_VALUE_EIGHT_POINT_FOUR) {
                fadePoint = MediaConstants.MIN_FADE_VALUE_EIGHT_POINT_FOUR;
            } else {
                TraceLog.log(Log.INFO, TAG, "FindFadePointFromFadeValue fadePoint not changed");
            }
        }
        TraceLog.exitLog();
        return fadePoint;
    }

    /**
     * @brief Method to get source image for sourceSelectionGrid.
     * @param sourceType : source type.
     * @param deviceType : device type.
     * @param enabledOrDisabled : boolean to check whether to choose grey icon or not.
     * @param context : context.
     * @param gridIcon : image view to set source icon.
     */
    public static void geSourceSelectionGridImageIcon(int sourceType, int deviceType,
                                                          boolean enabledOrDisabled, Context context,
                                                          ImageView gridIcon) {
        TraceLog.entryLog();
        Drawable sourceImage;
        if (gridIcon != null) {
            switch (sourceType) {
                case Constants.SourceType.USB1:
                case Constants.SourceType.USB2:
                    if (getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                        if (deviceType == Constants.DeviceType.IPOD) {
                            sourceImage = MediaUtils.getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_source_ipod_selector);
                            gridIcon.setImageDrawable(sourceImage);
                            gridIcon.setEnabled(enabledOrDisabled);
                        } else {
                            sourceImage = MediaUtils.getImageResource(context,
                                    hmi.common.resources.R.drawable.ic_source_usb_selector);
                            gridIcon.setImageDrawable(sourceImage);
                            gridIcon.setEnabled(enabledOrDisabled);
                        }
                    } else {
                        if (sourceType == Constants.SourceType.USB1) {
                            if (deviceType == Constants.DeviceType.IPOD) {
                                sourceImage = MediaUtils.getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_source_ipod_1_selector);
                                gridIcon.setImageDrawable(sourceImage);
                                gridIcon.setEnabled(enabledOrDisabled);
                            } else {
                                sourceImage = MediaUtils.getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_source_usb_1_selector);
                                gridIcon.setImageDrawable(sourceImage);
                                gridIcon.setEnabled(enabledOrDisabled);
                            }
                        } else {
                            if (deviceType == Constants.DeviceType.IPOD) {
                                sourceImage = MediaUtils.getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_source_ipod_2_selector);
                                gridIcon.setImageDrawable(sourceImage);
                                gridIcon.setEnabled(enabledOrDisabled);
                            } else {
                                sourceImage = MediaUtils.getImageResource(context,
                                        hmi.common.resources.R.drawable.ic_source_usb_2_selector);
                                gridIcon.setImageDrawable(sourceImage);
                                gridIcon.setEnabled(enabledOrDisabled);
                            }
                        }
                    }
                    break;
                case Constants.SourceType.CP_PROJECTION:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_carplay_icon_selector);
                    gridIcon.setImageDrawable(sourceImage);
                    gridIcon.setEnabled(true);
                    break;
                case Constants.SourceType.AA_PROJECTION:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_android_auto_selector);
                    gridIcon.setImageDrawable(sourceImage);
                    gridIcon.setEnabled(true);
                    break;
                case Constants.SourceType.ALEXA:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_alexa_selector);
                    gridIcon.setImageDrawable(sourceImage);
                    gridIcon.setEnabled(enabledOrDisabled);
                    break;
                case Constants.SourceType.CL_PROJECTION:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_carlife_selector);
                    gridIcon.setImageDrawable(sourceImage);
                    gridIcon.setEnabled(true);
                    break;
                case Constants.SourceType.AUX:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_auxiliary_selector);
                    gridIcon.setImageDrawable(sourceImage);
                    gridIcon.setEnabled(enabledOrDisabled);
                    break;
                case Constants.SourceType.BTA:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_bluetooth_selector);
                    gridIcon.setImageDrawable(sourceImage);
                    gridIcon.setEnabled(enabledOrDisabled);
                    break;
                case Constants.SourceType.RADIO_AM:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_radio_am_selector);
                    gridIcon.setImageDrawable(sourceImage);
                    gridIcon.setEnabled(enabledOrDisabled);
                    break;
                case Constants.SourceType.RADIO_FM:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_radio_fm_selector);
                    gridIcon.setImageDrawable(sourceImage);
                    gridIcon.setEnabled(enabledOrDisabled);
                    break;
                case Constants.SourceType.SIRIUS_XM:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_sirius_xm_selector);
                    gridIcon.setImageDrawable(sourceImage);
                    gridIcon.setEnabled(true);
                    break;
                case Constants.SourceType.DAB:
                    sourceImage = MediaUtils.getImageResource(context,
                            hmi.common.resources.R.drawable.ic_source_radio_dab_selector);
                    gridIcon.setImageDrawable(sourceImage);
                    gridIcon.setEnabled(enabledOrDisabled);
                    break;
                default:
                    TraceLog.log(Log.WARN, TAG, "geSourceSelectionGridImageIcon source not handled");
                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     *   @brief Method to Convert the Default drawable to Bitmap
     *   @param defaultAlbumArtDrawable : Drawable image to be converted.
     *   @return Bitmap: Bitmap image
     */
    public static Bitmap getDefaultImageBitmap(Drawable defaultAlbumArtDrawable) {
        TraceLog.entryLog();
        Bitmap bitmapDrawable = null;
        if (defaultAlbumArtDrawable instanceof BitmapDrawable) {
            bitmapDrawable = ((BitmapDrawable) defaultAlbumArtDrawable).getBitmap();
        } else {
            TraceLog.log(Log.WARN, TAG, "Invalid Input in getDefaultImageBitmap");
        }
        TraceLog.exitLog();
        return bitmapDrawable;
    }

    /**
     * @brief Method to set current screen .
     * @param topActivity : top screen
     */
    public static int getTopActivity(String topActivity) {
        TraceLog.entryLog();
        int topScreen;
        switch (topActivity) {
            case Constants.PROJECTION_ACTIVITY_NAME:
                topScreen = Constants.ScreenName.PROJECTION;
                break;
            case Constants.MEDIA_ACTIVITY_NAME:
                topScreen = Constants.ScreenName.MEDIA;
                break;
            case Constants.LAUNCHER_ACTIVITY_NAME:
                topScreen = Constants.ScreenName.HOME;
                break;
            default:
                topScreen = Constants.ScreenName.OTHERS;
                break;
        }
        LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)
                .info(MediaHmiLogIds.MEDIA_HMI_METADATA_GET_TOPACTIVITY, topActivity);
        TraceLog.exitLog();
        return topScreen;
    }

}