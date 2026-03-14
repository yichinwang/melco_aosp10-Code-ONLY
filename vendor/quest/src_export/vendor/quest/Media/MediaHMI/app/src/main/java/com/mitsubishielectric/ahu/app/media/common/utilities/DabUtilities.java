/**
 * @file        DabUtilities.java
 * @brief       A Generic View Holder class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rajan Peter
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

import android.content.Context;
import android.graphics.Bitmap;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * @brief  Implementation of DabUtilities class.
 *         Contains generic factory methods for Dab module.
 */
public class DabUtilities {

    /**
     * Variable to store EPG list visibility status
     */
    private static boolean sIsEpgListShown = MediaConstants.CONST_FALSE;

    /**
     * String array contains special chars.
     */
    private static String[] sSpecialCharArr = new String[]{"Æ", "æ", "Đ", "đ", "Ð", "ð", "ſ", "Ħ", "ħ",
        "Ĳ", "ĳ", "ĸ", "Ŀ", "ŀ", "Ŋ", "ŋ", "ŉ", "Ø", "Œ", "œ", "ø", "Þ", "þ", "ß", "ẞ", "Ŧ", "ŧ",
        "Ł", "ł", "ﾞ", "ﾟ", " ", "　", "Й", "й", "Ñ", "ñ", "ı"};
    /**
     * String array to contains equivalent char of special char.
     */
    private static String[] sNormalCharArr = new String[]{"A", "a", "D", "d", "D", "d", "f", "H", "h",
        "i", "i", "k", "L", "l", "N", "n", "n", "O", "O",
        "o", "o", "P", "p", "ss", "SS", "T", "t",
        "L", "l", "", "", " ", "　", "Й", "й", "N", "n", "i"};

    /**
     * Empty constructor, no initialization is allowed.
     */
    private DabUtilities() {

    }



    /**
     * @brief  Method to enable status of announcement
     * @return boolean : enable status of announcement.
     */
    public static boolean getAnnouncementTypeEnableStatus() {
        return true;
    }

    /**
     * @brief  Method to get getDabAnnouncementSettingsListFromResource from resource
     * @return String[] : announcement_settings_list
     */
    public static String[] getDabAnnouncementSettingsListFromResource(Context context) {
        TraceLog.entryLog();
        String[] announcementSettingsList = {
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_announcement_category_alarm),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.media_dab_event_announcement),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.media_dab_financial_report),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.media_dab_news_flash),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.media_dab_programme_information),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.media_dab_road_traffic_flash),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.media_dab_special_event),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.media_dab_sports_report),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.media_dab_transport_flash),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.media_dab_warning_announcement),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.media_dab_weather_flash),
        };
        TraceLog.exitLog();
        return announcementSettingsList;
    }

    /**
     * @brief  Method to get getDabAnnouncementSettingsListFromResource from resource
     * @return String[] : radio_settings_list
     */
    public static String[] getRadioSettingsListFromResource(Context context) {
        TraceLog.entryLog();
        String[] radioSettingsList;
        if (ServiceInterfaceManager.getInstance().getMediaHmiData().getDabPresence()) {
            radioSettingsList = new String[]{
                    MediaUtils.getStringFromResource(context,
                            hmi.common.resources.R.string.media_dab_traffic_announcement),
                    MediaUtils.getStringFromResource(context,
                            hmi.common.resources.R.string.media_dab_dab_announcement),
                    MediaUtils.getStringFromResource(context,
                            hmi.common.resources.R.string.media_dab_dab_announcement_categories),
                    MediaUtils.getStringFromResource(context,
                            hmi.common.resources.R.string.media_dab_alternative_frequencies),
                    MediaUtils.getStringFromResource(context,
                            hmi.common.resources.R.string.media_dab_regional),
            };
        } else {
            radioSettingsList = new String[]{
                    MediaUtils.getStringFromResource(context,
                            hmi.common.resources.R.string.media_dab_traffic_announcement),
                    MediaUtils.getStringFromResource(context,
                            hmi.common.resources.R.string.media_dab_alternative_frequencies),
                    MediaUtils.getStringFromResource(context,
                            hmi.common.resources.R.string.media_dab_regional),
            };
        }
        TraceLog.exitLog();
        return radioSettingsList;
    }

    /**
     * @brief  Method to get genre list from resource
     * @return String : genre list
     */
    public static String[] getGenreListFromResource(Context context) {
        TraceLog.entryLog();
        String[] genreList = {
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_none),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_news),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_affairs),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_info),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_sport),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_educate),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_drama),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_arts),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_science),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_talk),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_pop),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_rock),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_easy),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_light_classics),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_classics),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_other_m),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_weather),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_finance),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_children),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_factual),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_religion),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_phone_in),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_travel),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_leisure),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_jazz),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_country),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_nation_m),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_oldies),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_folk),
                MediaUtils.getStringFromResource(context,
                        hmi.common.resources.R.string.dab_genre_list_item_document),
        };
        TraceLog.exitLog();
        return genreList;
    }

    /**
     * @brief  Method to get Dab announcement list
     * @return List : dab announcement list.
     */
    public static List<Integer> getDabAnnouncementList() {
        TraceLog.entryLog();
        List<Integer> sAnnouncementList = new ArrayList<>();
        sAnnouncementList.add(RadioConstants.AnnouncementType.TYPE_DAB_ALARM);
        sAnnouncementList.add(RadioConstants.AnnouncementType.TYPE_DAB_EVENT_ANNOUNCEMENTS);
        sAnnouncementList.add(RadioConstants.AnnouncementType.TYPE_DAB_FIANANCIAL_REPORT);
        sAnnouncementList.add(RadioConstants.AnnouncementType.TYPE_DAB_NEWS_FLASH);
        sAnnouncementList.add(RadioConstants.AnnouncementType.TYPE_DAB_PROGRAM_INFORMATION);
        sAnnouncementList.add(RadioConstants.AnnouncementType.TYPE_DAB_ROAD_TRAFFIC_FLASH);
        sAnnouncementList.add(RadioConstants.AnnouncementType.TYPE_DAB_SPECIAL_EVENT);
        sAnnouncementList.add(RadioConstants.AnnouncementType.TYPE_DAB_SPORT_REPORT);
        sAnnouncementList.add(RadioConstants.AnnouncementType.TYPE_DAB_TRANSPORT_FLASH);
        sAnnouncementList.add(RadioConstants.AnnouncementType.TYPE_DAB_WARNING_AND_SERVICE);
        sAnnouncementList.add(RadioConstants.AnnouncementType.TYPE_DAB_AREA_WEATHER_FLASH);
        TraceLog.exitLog();
        return sAnnouncementList;
    }

    /** @brief to blur the bitmap image
     * @param image : image
     * @return Bitmap : blurred image
     */
    public static Bitmap blur(Bitmap image, Context context) {
        TraceLog.entryLog();
        Bitmap outputBitmap = null;
        Bitmap converted = image;
        if (image != null) {
            Bitmap.Config config = image.getConfig();
            if (!(config == Bitmap.Config.ALPHA_8 || config == Bitmap.Config.ARGB_4444
                    || config == Bitmap.Config.ARGB_8888 || config == Bitmap.Config.RGB_565)) {
                config = Bitmap.Config.ARGB_8888;
                converted = Bitmap.createBitmap(converted.copy(config, true));
            }
            outputBitmap = Bitmap.createBitmap(converted.copy(config, true));
            final RenderScript renderScript = RenderScript.create(context);
            Allocation tmpIn = Allocation.createFromBitmap(renderScript, converted);
            Allocation tmpOut = Allocation.createFromBitmap(renderScript, outputBitmap);

            //Intrinsic Gausian blur filter
            ScriptIntrinsicBlur theIntrinsic = ScriptIntrinsicBlur.create(renderScript, Element.U8_4(renderScript));
            theIntrinsic.setRadius(MediaConstants.ALBUM_ART_BLUR_RADIUS);
            theIntrinsic.setInput(tmpIn);
            theIntrinsic.forEach(tmpOut);
            tmpOut.copyTo(outputBitmap);
            tmpOut.destroy();
            tmpIn.destroy();
        }
        TraceLog.exitLog();
        return outputBitmap;
    }

    /**
     * @brief Method to convert custom calendar object to calendar object.
     * @param  customCalendar : custom calendar object.
     * @return Calendar : Calendar instance.
     */
    public static Calendar getCalendarInstance(com.mitsubishielectric.ahu.lib.radioserviceinterface
                                                       .RadioCalendar customCalendar) {
        TraceLog.entryLog();
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, customCalendar.getDayOfMonth());
        calendar.set(Calendar.MONTH, customCalendar.getMonth());
        calendar.set(Calendar.HOUR_OF_DAY, customCalendar.getHourOfDay());
        calendar.set(Calendar.MINUTE, customCalendar.getMinute());
        calendar.set(Calendar.SECOND, customCalendar.getSecond());
        TraceLog.exitLog();
        return calendar;
    }

    /** @brief  Function to normalise characters in DAB station name
     * @param   firstChar : Name of stations in station list
     * @return  String : First character of station name
     */
    public static String normalisedChar(char firstChar) {
        TraceLog.entryLog();
        String normalisedChar = Character.toString(firstChar);
        TraceLog.log(Log.INFO, "firstChar : ", Character.toString(firstChar));
        if (normalisedChar != null && normalisedChar.length() > RadioConstants.CONST_ZERO
                && isNormalisationRequiredString(firstChar)) {
            boolean hasValue = false;
            for (int index = RadioConstants.CONST_ZERO; index < sSpecialCharArr.length; index++) {
                if (normalisedChar.equals(sSpecialCharArr[index])) {
                    normalisedChar = sNormalCharArr[index];
                    hasValue = true;
                    break;
                }
            }
            TraceLog.log(Log.INFO, "hasValue : ", hasValue + " " + normalisedChar);
            if (!hasValue) {
                normalisedChar = java.text.Normalizer.normalize(normalisedChar, java.text.Normalizer.Form.NFKD);
                normalisedChar = normalisedChar.replaceAll(MediaConstants.DAB_SORTING_CONST,
                        RadioConstants.EMPTY_STRING);
            }
            if (normalisedChar.length() > RadioConstants.CONST_ZERO) {
                normalisedChar = Character.toString(normalisedChar.charAt(RadioConstants.CONST_ZERO));
            }
        }
        TraceLog.log(Log.INFO, "normalisedChar : ", normalisedChar);
        TraceLog.exitLog();
        return normalisedChar;
    }


    /**
     * @brief  Method to check if station name needs to be normalised or not
     * @param firstChar : First character of station name
     * @return boolean : Returns boolean to check whether normalisation is required or not
     */
    public static final boolean isNormalisationRequiredString(Character firstChar) {
        TraceLog.entryLog();
        String charList = "AaÄäĄąBbCcÇçĆćDdEeĘęFfGgĞğHhIiİĲĳıJjKkLlŁłMmNnÑñńŃOoóÓÖöPpQqRrSsŚśŞşßẞTtUuÜüVvWwXxYyZzŹźŻż";
        TraceLog.exitLog();
        return (charList.indexOf(firstChar) >= RadioConstants.CONST_ZERO);
    }

    /**
     * @brief Method used to set EPG list visibility.
     * @param  isEpgListShown : EPG list visibility.
     */
    public static void setEpgListVisibilityStatus(boolean isEpgListShown) {
        TraceLog.entryLog();
        sIsEpgListShown = isEpgListShown;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check EPG list visibility.
     * @return boolean : EPG list visibility.
     */
    public static boolean isEpgListShown() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return sIsEpgListShown;
    }

}