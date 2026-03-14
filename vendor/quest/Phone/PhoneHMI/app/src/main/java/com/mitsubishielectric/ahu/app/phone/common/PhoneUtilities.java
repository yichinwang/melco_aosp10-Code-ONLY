/**
 * @file      PhoneUtilities.java
 * @brief     Class for storing common functions
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.common;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.database.Cursor;
import android.database.SQLException;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.provider.ContactsContract;
import android.text.BidiFormatter;
import android.util.Log;
import android.util.TypedValue;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.ContactListAdapter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.ContactListAdapterPortrait;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.ContactListAdapterWithConstantSearch;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.google.i18n.phonenumbers.AsYouTypeFormatter;
import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;

import java.text.DateFormatSymbols;
import java.text.Normalizer;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Class for storing common functions
 */
public class PhoneUtilities {

    /**
     * Float constant zero.
     */
    public static final float DEFAULT_OFFSET = 0.0F;

    /**
     * Integer constant zero.
     */
    public static final int DEFAULT_VALUE = 0;

    /**
     * String constant hmi resources project.
     */
    public static final String STRING_HMI_COMMON_RESOURCE = "hmi.common.resources";

    /**
     * String constant for string.
     */
    public static final String DEFAULT_STRING = "string";

    /**
     * String constant for drawable.
     */
    public static final String DEFAULT_DRAWABLE = "drawable";

    /**
     * String constant for attribute.
     */
    public static final String DEFAULT_ATTRIBUTE = "attr";
    /**
     * String constant for color.
     */
    public static final String DEFAULT_COLOR = "color";

    /**
     * String constant for dimen.
     */
    public static final String DEFAULT_DIMEN = "dimen";

    /**
     * String constant for font.
     */
    public static final String DEFAULT_FONT = "font";

    /**
     * String constant to show the regex format for a number having more than ten digits.
     */
    public static final String REGEX_FORMAT_FOR_NUMBER_GT_TEN_DIGIT =
            "(\\d{3})(\\d{3})(\\d+)";

    /**
     * String constant to show the regex format for contact name not matching.
     */
    public static final String REGEX_FORMAT_FOR_CONTACT_NAME_NOT_MATCHING = "[0-9 !@#$%&*()_+=|<>?{}\\[\\]~-]+";

    /**
     * String constant to show the regex format for a ten digit number.
     */
    public static final String REGEX_FORMAT_FOR_TEN_DIGIT_NUMBER = "(\\d{3})(\\d{3})(\\d+)";

    /**
     * String constant to show the regex format for a number less than 10 digits.
     */
    public static final String REGEX_FORMAT_FOR_LT_TEN_DIGIT_NUMBER = "(\\d{3})(\\d+)";

    /**
     * String constant to show the regex format for whitespace between strings.
     */
    public static final String REGEX_FORMAT_FOR_WHITESPACE = "\\s+";

    /**
     * String constant to show the replacement format for corresponding
     * regex of a number having more than ten digits.
     */
    public static final String REPLACEMENT_FORMAT_FOR_NUMBER_GT_TEN_DIGIT = "$1-$2-$3";

    /**
     * String constant to show the replacement format for corresponding regex of a ten digit number.
     */
    public static final String REPLACEMENT_FORMAT_FOR_TEN_DIGIT_NUMBER = "$1-$2-$3";

    /**
     * String constant to show the replacement format for corresponding regex less than ten digit number.
     */
    public static final String REPLACEMENT_FORMAT_FOR_LT_TEN_DIGIT_NUMBER = "$1-$2";

    /**
     * String constant to show the replacement format for whitespace between strings.
     */
    public static final String REPLACEMENT_FORMAT_FOR_WHITESPACE = "";

    /**
     * Regx for replacing hyphen in strings.
     */
    public static final String REGX_TO_REPLACE_HYPHEN = "[^-]";

    /**
     * Regx for replacing space brackets and hyphen in strings.
     */
    public static final String REGX_TO_REPLACE_SPECIAL_CHARACTERS = "[^()\\s\\-+*#]";

    /**
     * String constant query for fetching contact image.
     */
    public static final String CONTACT_IMAGE_FETCH_QUERY = "%s = '%s' AND %s IS NOT NULL";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Constant value for Tracelog message.
     */
    private static final String VEHICLE_VARIANT_NOT_SUPPORTED = "Vehicle variant not supported";

    /**
     * Constant value for Log.
     */
    private static final String DRAWABLE_HMI_RESOURCE = "Drawable from hmi common resource is null";

    /*
     * Constant value for Tracelog message.
     */
    private static final String DEFAULT_CASE_HANDLED = "Default case handled";

    /**
     * Constant value for Tracelog message.
     */
    private static final String DEFAULT_DISPLAY_SIGNAL_STRENGTH = "displaySignalStrength : default";

    /**
     * Constant value for Log.
     */
    private static final String PAIRED_DEVICE_LIST_SIZE = "Paired device list size";

    /**
     * Constant value for Log.
     */
    private static final String IS_PROJECTION_SUPPORTED_DEVICE = "is projection supported device";

    /**
     * @brief Constructor for PhoneUtilities.
     */
    private PhoneUtilities() {
        // Empty constructor to hide the implicit public one(SonarQube).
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
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mContext is null!");
        }
        return typedValue.getFloat();
    }

    /**
     * @brief Method which used to get the string values using HMICommonResources.
     * @param context : Instance of Context.
     * @param resourceName : String value to be obtain through the HMICommonResources.
     * @return String : Processed string if not null.
     */
    @NonNull
    public static String getResourceString(final Context context, final String resourceName) {
        String output = PhoneHmiConstants.EMPTY_SPACE;
        if (resourceName != null && context != null) {
            int resourceId =  context.getResources().getIdentifier(resourceName, DEFAULT_STRING,
                    STRING_HMI_COMMON_RESOURCE);
            if (resourceId != DEFAULT_VALUE) {
                output = context.getString(resourceId);
            }
        }
        return output;
    }

    /**
     * @brief Method which used to get the string values using HMICommonResources.
     * @param context : Instance of Context.
     * @param resourceId : String value to be obtain through the HMICommonResources.
     * @return String : Processed string if not null.
     */
    @NonNull
    public static String getResourceString(final Context context, final int resourceId) {
        TraceLog.entryLog();
        String output = PhoneHmiConstants.EMPTY_SPACE;
        if (context != null) {
            try {
                output = context.getString(resourceId);
            } catch (Resources.NotFoundException exception) {
                TraceLog.exceptionLog("ResourceNotFound : " + resourceId, exception);
            }
        }
        TraceLog.exitLog();
        return output;
    }

    /**
     * @brief This method creates the instance for screen resolution
     * @param context : Instance of Context.
     * @return int: Returns the screen size
     */
    public static int getScreenSize(Context context) {
        TraceLog.entryLog();
        ScreenResolution screenResolution = ScreenResolution.getInstance(context);
        int screenSize = CommonControlConstants.ScreenSize.SEVEN_INCH;
        if (screenResolution != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen Resolution is not null");
            screenSize = screenResolution.getScreenSize();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen Resolution is null");
        }
        TraceLog.exitLog();
        return screenSize;
    }

    /**
     * @brief Method which used to format the contact number according to the market area by asyoutype format.
     * @param countryCode : country code.
     * @param contactNumber : contact number to be formatted according to the market area.
     * @return String : contact number after formatting in asyoutype format.
     */
    public static String getAsYouTypeNumberFormatForRegion(int countryCode, String contactNumber) {
        String countryIsoCode = getIsoCodeFromCountryCode(countryCode);
        PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();
        AsYouTypeFormatter formatter = phoneUtil.getAsYouTypeFormatter(countryIsoCode);
        String asYouTypeformattedNumber = PhoneHmiConstants.STRING_EMPTY;
        if (contactNumber != null && contactNumber.length() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            try {
                for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < contactNumber.length(); i++) {
                    asYouTypeformattedNumber = formatter.inputDigit(contactNumber.charAt(i));
                }
                formatter.clear();
            } catch (Exception e) {
                asYouTypeformattedNumber = contactNumber;
                TraceLog.exceptionLog("NumberParseException ", e);
                sLogUtility.warn(PhoneHmiLogIds.PHONE_UTILITY_AS_YOU_TYPE_EXCEPTION);
            }
        }
        logPrivateData(PhoneHmiLogIds.PHONE_HMI_PHN_UTIL_CONTACT_NUMBER_ASYOUTYPE,
                "contactNumber = " + contactNumber + "asYouTypeformattedNumber "
                        + asYouTypeformattedNumber, Log.INFO);
        return asYouTypeformattedNumber;
    }

    /**
     * @brief Method which used to format the contact number according to the market area.
     * @param countryCode : country code.
     * @param contactNumber : contact number to be formatted according to the market area.
     * @return String : contact number after formatting.
     */
    public static String getPhoneNumberDisplayFormatForRegion(int countryCode, String contactNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactNumber: "
                + contactNumber + "countryCode: " + countryCode);
        String formattedNumber;
        if (contactNumber != null) {
            formattedNumber = getFormattedContactNumber(contactNumber, countryCode);
        } else {
            formattedNumber = PhoneHmiConstants.STRING_EMPTY;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contact number is null");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getPhoneNumberDisplayFormatForRegion "
                + "formattedNumber : " + formattedNumber + "countryCode: " + countryCode);
        logPrivateData(PhoneHmiLogIds.PHONE_HMI_PHN_UTIL_CONTACT_NUMBER_FROM_REGION,
                "formattedNumber = " + formattedNumber + "ContacNumber " + contactNumber, Log.INFO);
        TraceLog.exitLog();
        return formattedNumber != null ? formattedNumber : contactNumber;
    }

    /**
     * @brief Method to format the contact number based on country code.
     * @param contactNumber : represents the contact number
     * @param countryCode :respresents the country code
     * @return String : returns formatted contact based on the country code
     */
    private static String getFormattedContactNumber(String contactNumber, int countryCode) {
        TraceLog.entryLog();
        String formattedNumber = null;
        String countryIsoCode = getIsoCodeFromCountryCode(countryCode);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getFormattedContactNumber"
                + "contactNumber : " + contactNumber + " countryISOCode : " + countryIsoCode
                + " countryCode : " + countryCode);
        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHN_UTIL_ISO_CODE,
                "countryISOCode = " + countryIsoCode + "countryCode = " + countryCode);
        PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();
        Phonenumber.PhoneNumber parsedNumber;
        try {
            parsedNumber = phoneUtil.parseAndKeepRawInput(contactNumber, countryIsoCode);
            if (parsedNumber != null) {
                // To check whether country code is present in the phone number or not
                // CountryCodeSource.FROM_NUMBER_WITH_PLUS_SIGN - Indicate country code is present
                // CountryCodeSource.FROM_DEFAULT_COUNTRY - Indicate HU country code is considered
                Phonenumber.PhoneNumber.CountryCodeSource countryCodeSource = parsedNumber.getCountryCodeSource();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "countryCodeSource : "
                        + countryCodeSource.toString());
                String countryCodeParser = Integer.toString(parsedNumber.getCountryCode());
                String nationalNumber = Long.toString(parsedNumber.getNationalNumber());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " country code : "
                        + countryCodeParser + " national num :" + nationalNumber);
                logPrivateData(PhoneHmiLogIds.PHONE_HMI_PHN_UTIL_GET_FORMATTED_COUNTRY_CODE,
                        "countryCodeParser = " + countryCodeParser
                                + "nationalNumber = " + nationalNumber, Log.INFO);
                //CACDF-34432 : check if it comes with a + sign then format the number in international
                if (PhoneHmiConstants.FROM_NUMBER_WITH_PLUS_SIGN.equals(countryCodeSource.toString())) {
                    formattedNumber = phoneUtil.format(parsedNumber,
                            PhoneNumberUtil.PhoneNumberFormat.INTERNATIONAL);
                } else {
                    //CACDF-34432 : check if it doesn't has a + sign then format the number in national
                    formattedNumber = phoneUtil.format(parsedNumber, PhoneNumberUtil.PhoneNumberFormat.NATIONAL);
                }
            }
        } catch (NumberParseException exception) {
            TraceLog.exceptionLog("NumberParseException ", exception);
            sLogUtility.warn(PhoneHmiLogIds.PHONE_UTILITY_NUM_PARSE_EXCEPTION);
        }
        TraceLog.exitLog();
        return formattedNumber != null ? formattedNumber : contactNumber;
    }

    /**
     * @brief Method to get ISO code from country code.
     * @param countryCode :respresents the country code
     * @return String : returns iso based on the country code
     */
    private static String getIsoCodeFromCountryCode(int countryCode) {
        TraceLog.entryLog();
        String countryIsoCode = PhoneHmiConstants.STRING_EMPTY;
        HashMap<Integer, String> countryIsoCodesMap = PhoneHmiConstants.HASHMAP_COUNTRY_ISO_CODES;
        if (countryCode != PhoneHmiConstants.CUSTOM_VARIANT_COUNTRY_CODE) {
            for (Map.Entry<Integer, String> entry : countryIsoCodesMap.entrySet()) {
                if (countryCode == entry.getKey()) {
                    countryIsoCode = entry.getValue();
                    break;
                }
            }
        } else {
            countryIsoCode = countryIsoCodesMap.get(PhoneHmiConstants.DEFAULT_COUNTRY_CODE);
        }
        /*assigning default iso code*/
        if (countryIsoCode == null || countryIsoCode.isEmpty()) {
            countryIsoCode = PhoneHmiConstants.DEFAULT_COUNTRY_ISO_CODE;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Empty countryISOCode");
        }
        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHN_UTIL_ISO_CODE_FROM_COUNTRY,
                "countryISOCode = " + countryIsoCode);
        TraceLog.exitLog();
        return countryIsoCode;
    }

    /**
     * @brief Method to count number of special characters
     * @param input : input string
     * @return int : count of special characters()
     */
    public static int countOfAllSpecialCharacters(String input) {
        TraceLog.entryLog();
        int count = 0;
        if (input != null && !input.isEmpty()) {
            count = input.replaceAll(REGX_TO_REPLACE_SPECIAL_CHARACTERS, REPLACEMENT_FORMAT_FOR_WHITESPACE).length();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "input:" + input + " count:" + count);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "input is null or empty");
        }
        TraceLog.exitLog();
        return count;
    }

    /**
     * @brief Method for handling phone number rule
     * @param contactNumber : Contact number passed
     * @return String : Hyphenated phone number
     */
    public static String applyPhoneNumberRuleForRegion(String contactNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Inside getPhoneNumberForsRegion");
        sLogUtility.info(PhoneHmiLogIds.PHONE_UTILITIES_PHONE_NUMBER_FOR_REGION,
                "Inside getPhoneNumberForsRegion");
        String number = contactNumber;
        if (contactNumber != null && !contactNumber.isEmpty()) {
            int region = PhoneBaseModel.getInstance().getRegion();
            if (region == PhoneHmiConstants.MARKET_TYPE_APAC) {
                int vehicleVariant = PhoneBaseModel.getInstance().getVehicleVariant();
                int variantCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
                if (vehicleVariant == PhoneHmiConstants.VehicleLineConfiguration.WL
                        || vehicleVariant == PhoneHmiConstants.VehicleLineConfiguration.COMPASS
                        || vehicleVariant == PhoneHmiConstants.VehicleLineConfiguration.RENEGADE) {
                    switch (variantCountryCode) {
                        case PhoneHmiConstants.CountryCode.CHINA:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "China Number");
                            number = PhoneNumberRuleUtilities.getChinaNumberFormatDialpad(contactNumber,
                                    true);
                            break;
                        case PhoneHmiConstants.CountryCode.KOREA:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Korea Number");
                            number = PhoneNumberRuleUtilities.getKoreanNumberFormatDialpad(contactNumber);
                            break;
                        case PhoneHmiConstants.CountryCode.JAPAN:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Japan Number");
                            number = PhoneNumberRuleUtilities.getJapanNumberFormatDialpad(contactNumber);
                            break;

                        default:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Country code Invalid in APAC");
                            break;
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Vehicle variant supported");
                } else {
                    number = contactNumber.replaceAll(REGEX_FORMAT_FOR_WHITESPACE,
                            REPLACEMENT_FORMAT_FOR_WHITESPACE);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, VEHICLE_VARIANT_NOT_SUPPORTED);
                    sLogUtility.warn(PhoneHmiLogIds.PHONE_UTILITIES_INVALID_VEHICLE_VARIANT,
                            VEHICLE_VARIANT_NOT_SUPPORTED);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Region not APAC");
                sLogUtility.warn(PhoneHmiLogIds.PHONE_UTILITIES_PHONE_NUMBER_FOR_REGION,
                        "Region not APAC");
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getPhoneNumberForsRegion region : " + region);
            sLogUtility.info(PhoneHmiLogIds.PHONE_UTILITIES_PHONE_NUMBER_FOR_REGION,
                    "getPhoneNumberForsRegion region : " + region);
        } else {
            number = "";
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactNumber is null or empty");
            sLogUtility.warn(PhoneHmiLogIds.PHONE_UTILITIES_PHONE_NUMBER_FOR_REGION,
                    "contactNumber is null or empty");
        }
        TraceLog.exitLog();
        return number;
    }

    /**
     * @brief Method which used to format the contact name according to the market area.
     * @param region : market type.
     * @param contactName : contact name to be formatted according to the market area.
     * @return String : contact name after formatting.
     */
    public static String getContactNameFromRegion(int region, String contactName) {
        TraceLog.entryLog();
        String name = PhoneHmiConstants.EMPTY_CONTACT_NAME;
        if (contactName != null) {
            //if the  market is apac & contactname is in japaneese/chineese/korean then
            //contact name should show with lastname+firstname without space
            if (region == PhoneHmiConstants.MARKET_TYPE_APAC
                    && (hasKoreanSubString(contactName) || hasJapaneseSubString(contactName)
                    || hasChineseSubString(contactName))) {
                name = contactName.replaceAll(REGEX_FORMAT_FOR_WHITESPACE,
                        REPLACEMENT_FORMAT_FOR_WHITESPACE);
            } else {
                name = contactName;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contact name is null");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "region:" + region
                + " contactName:" + contactName + " name:" + name);
        TraceLog.exitLog();
        return name;
    }

    /**
     * @brief Method which used to format the contact display name according to the market area.
     * @param region : Market area
     * @param firstName : First name of contact
     * @param lastName : Last name of contact
     * @return String : contact name after formatting.
     */
    public static String getDisplayNameFromRegion(int region, String firstName, String lastName) {
        String name = PhoneHmiConstants.EMPTY_CONTACT_NAME;
        if (firstName != null || lastName != null) {
            switch (region) {
                case PhoneHmiConstants.MARKET_TYPE_NAFTA:
                case PhoneHmiConstants.MARKET_TYPE_LATAM:
                case PhoneHmiConstants.MARKET_TYPE_EMEA:
                    name = ((firstName != null ? firstName : PhoneHmiConstants.STRING_EMPTY) + PhoneHmiConstants.SPACE
                            + (lastName != null ? lastName : PhoneHmiConstants.STRING_EMPTY)).trim();
                    break;
                case PhoneHmiConstants.MARKET_TYPE_APAC:
                    name = ((lastName != null ? lastName : PhoneHmiConstants.STRING_EMPTY) + PhoneHmiConstants.SPACE
                            + (firstName != null ? firstName : PhoneHmiConstants.STRING_EMPTY)).trim();
                    break;
                default:
                    name = ((firstName != null ? firstName : PhoneHmiConstants.STRING_EMPTY) + PhoneHmiConstants.SPACE
                            + (lastName != null ? lastName : PhoneHmiConstants.STRING_EMPTY)).trim();
                    break;
            }
            name = getContactNameFromRegion(region, name);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_PHN_UTIL_GET_DISP_NAME_FROM_REGION_NULL,
                    "first name or last name is null");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "first name or last name is null");
        }
        logPrivateData(PhoneHmiLogIds.PHONE_HMI_PHN_UTIL_GET_DISP_NAME_FROM_REGION_PARAMS,
                "firstName = " + firstName + ", lastname = " + lastName + ", region = "
                        + region + ", final name = " + name, Log.INFO);
        return name;
    }

    /**
     * @brief Method which used to get the drawable values using HMICommonResources.
     * @param context : Instance of Context.
     * @param resourceName : Drawable value to be obtain through the HMICommonResources.
     * @return Drawable : Processed drawable if not null.
     */
    @Nullable
    public static Drawable getDrawableResource(final Context context, final String resourceName) {
        Drawable drawable = null;
        if (resourceName != null && context != null) {
            int resourceId = context.getResources().getIdentifier(resourceName, DEFAULT_DRAWABLE,
                    STRING_HMI_COMMON_RESOURCE);
            if (resourceId != DEFAULT_VALUE) {
                drawable = ContextCompat.getDrawable(context, resourceId);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_PHN_UTIL_GET_DRAWABLE_HMI_RESOURCE_NULL,
                    DRAWABLE_HMI_RESOURCE);
        }
        return drawable;
    }

    /**
     * @brief Method which used to get the drawable values using PhoneHMI.
     * @param context : Instance of Context.
     * @param resourceName : Drawable value to be obtain through the PhoneHMI.
     * @return Drawable : Processed drawable if not null.
     */
    @Nullable
    public static Drawable getDrawableLocalResource(final Context context, final String resourceName) {
        Drawable drawable = null;
        if (resourceName != null && context != null) {
            int resourceId = context.getResources().getIdentifier(resourceName, DEFAULT_DRAWABLE,
                    context.getPackageName());
            if (resourceId != DEFAULT_VALUE) {
                drawable = ContextCompat.getDrawable(context, resourceId);
            }
        } else {
            sLogUtility.error(PhoneHmiLogIds.PHONE_HMI_PHN_UTIL_GET_DRAWABLE_NULL,
                    "Drawable from phonehmi is null");
        }
        TraceLog.exitLog();
        return drawable;
    }


    /**
     * @brief Method which used to get the drawable values using HMICommonResources.
     * @param context : Instance of Context.
     * @param resourceName : Drawable value to be obtain through the HMICommonResources.
     * @return int : return attrId.
     */
    @Nullable
    public static int getAttributeId(final Context context, final String resourceName) {
        int attrId = DEFAULT_VALUE;
        if (resourceName != null && context != null) {
            attrId =  context.getResources().getIdentifier(resourceName, DEFAULT_ATTRIBUTE,
                    context.getPackageName());
        } else {
            sLogUtility.error(PhoneHmiLogIds.PHONE_HMI_PHN_UTIL_GET_DRAWABLE_HMI_RESOURCE_NULL,
                    "Drawable from hmi common resource is null");
        }
        TraceLog.exitLog();
        return attrId;
    }


    /**
     * @brief Method which used to get the color values using HMICommonResources.
     * @param context : Instance of Context.
     * @param resourceName : color value to be obtain through the HMICommonResources.
     * @return int : Processed color if not null.
     */

    @NonNull
    public static int getResourceColor(final Context context, final String resourceName) {
        TraceLog.entryLog();
        int resourceId = DEFAULT_VALUE;
        if (resourceName != null && context != null) {
            resourceId =  context.getResources().getIdentifier(resourceName, DEFAULT_COLOR, STRING_HMI_COMMON_RESOURCE);
        }
        TraceLog.exitLog();
        return resourceId;
    }

    /**
     * @brief Method to get color resource.
     * @param context : context of application.
     * @param colorCont : color constant value.
     * @return int : color value of the constant.
     */
    public static int getResourceColor(Context context, final int colorCont) {
        TraceLog.entryLog();
        int color = DEFAULT_VALUE;
        try {
            if (context != null && context.getResources() != null) {
                color = context.getResources().getColor(colorCont, null);
            }
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog("noSuchFieldError", noSuchFieldError);
            sLogUtility.error(PhoneHmiLogIds.PHONE_HMI_PHN_UTIL_GET_COLOR_NULL,
                    "getResourceColor color null");
        }
        TraceLog.exitLog();
        return color;
    }


    /**
     * @brief Method which used to get the dimen values using HMICommonResources.
     * @param context : Instance of Context.
     * @param resourceName : dimen value to be obtain through the HMICommonResources.
     * @return int : Processed dimen if not null.
     */
    @NonNull
    public static float getResourceDimen(final Context context, final String resourceName) {
        TraceLog.entryLog();
        int resourceId;
        float result = DEFAULT_OFFSET;
        if (resourceName != null && context != null) {
            resourceId =  context.getResources().getIdentifier(resourceName, DEFAULT_DIMEN, STRING_HMI_COMMON_RESOURCE);
            if (resourceId != DEFAULT_VALUE) {
                result =  context.getResources().getDimension(resourceId);
            }
        }
        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHN_UTIL_GET_DIMEN_RESULT,
                "dimension is " + result);
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Method which used to get the font using HMICommonResources.
     * @param context : Instance of Context.
     * @param resourceName : font to be obtain through the HMICommonResources.
     * @return int : Processed font if not null.
     */
    @Nullable
    public static Typeface getResourceFont(final Context context, final String resourceName) {
        TraceLog.entryLog();
        int resourceId;
        Typeface font = null;
        if (resourceName != null && context != null) {
            resourceId =  context.getResources().getIdentifier(resourceName, DEFAULT_FONT, STRING_HMI_COMMON_RESOURCE);
            if (resourceId != DEFAULT_VALUE) {
                font = context.getResources().getFont(resourceId);
            }
        }
        TraceLog.exitLog();
        return font;
    }

    /**
     * @brief Method which used to get the drawable values using ResourceHandler.
     * @param context : Instance of Context.
     * @param resourceName : Drawable value to be obtain through the ResourceHandler.
     * @return Drawable : Processed drawable if not null.
     */
    public static Drawable getDrawableFromResourceHandler(final Context context, final String resourceName) {
        Drawable drawable = null;
        try {
            drawable = ResourceHandler.getDrawableImage(context, resourceName);
        } catch (PackageManager.NameNotFoundException nameException) {
            TraceLog.exceptionLog(PhoneHmiConstants.NAME_NOT_FOUND_EXCEPTION, nameException);
        }
        return drawable;
    }

    /**
     * @brief Method to determine logging by fetching product enabled status via system properties.
     * @param logid : represents the id of log.
     * @param message : message
     * @param logLevel : log type
     */
    public static void logPrivateData(int logid, String message, int logLevel) {
        TraceLog.entryLog();
        boolean isProductEnabled = PhoneBaseModel.getInstance().getProductEnabledStatus();
        if (!isProductEnabled) {
            switch (logLevel) {
                case Log.INFO:
                    sLogUtility.info(logid, message);
                    break;
                case Log.WARN:
                    sLogUtility.warn(logid, message);
                    break;
                default:
                    sLogUtility.warn(PhoneHmiLogIds.PH_PU_LOG_PRVT_DATA_LOG_NOT_FOUND);
                    break;
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method which used to get resourceId from drawable.
     * @param context : Instance of Context.
     * @param resourceName : Drawable value to be obtain through the ResourceHandler.
     */
    public static int getResourceId(final Context context, final String resourceName) {
        return context.getApplicationContext().getResources().getIdentifier(resourceName,
                        PhoneStringConstants.DRAWABLE, context.getApplicationContext().getPackageName());
    }

    /**
     * @brief Returns type of contact category of each number.
     * @param context : Context of using class.
     * @param phoneType : Type of the contact.
     * @return String : returns  contact type.
     */
    public static String getNumberCategoryType(Context context, int phoneType) {
        String categoryType;
        switch (phoneType) {
            case ContactsContract.CommonDataKinds.Phone.TYPE_HOME:
                categoryType = PhoneUtilities.getResourceString(context,
                        PhoneStringConstants.CategoryType.TYPE_HOME);
                break;

            case ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE:
                categoryType = PhoneUtilities.getResourceString(context,
                        PhoneStringConstants.CategoryType.TYPE_MOBILE);
                break;

            case ContactsContract.CommonDataKinds.Phone.TYPE_WORK:
                categoryType = PhoneUtilities.getResourceString(context,
                        PhoneStringConstants.CategoryType.TYPE_WORK);
                break;

            case ContactsContract.CommonDataKinds.Phone.TYPE_OTHER:
            default:
                categoryType = PhoneUtilities.getResourceString(context,
                        PhoneStringConstants.CategoryType.TYPE_OTHER);
                break;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Category Type " + categoryType);
        return categoryType;
    }

    /**
     * @brief Method used to get Roaming status.
     * @param marketType : market type.
     * @return boolean : roaming status available or not.
     */
    public static boolean getRoamingStatus(int marketType) {
        TraceLog.entryLog();
        boolean roamingStatus;
        if (marketType == PhoneHmiConstants.MARKET_TYPE_EMEA) {
            roamingStatus = true;
        } else {
            roamingStatus = false;
        }
        TraceLog.exitLog();
        return roamingStatus;
    }

    /**
     * @brief To get time or date for recent data based on the call time.
     * @param context : Context of the using class.
     * @param callDateTime : Represents recent call log date and time.
     * @param callDate : Represents recent call log date.
     * @return String : Returns the call time or date.
     */
    public static String getFormattedCallTime(Context context, String callDateTime, String callDate) {
        TraceLog.entryLog();
        Date currentDate = new Date(System.currentTimeMillis());
        String formattedTime = "";
        final Locale locale = Locale.getDefault();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Default Locale:" + locale.toString());
        SimpleDateFormat currentDateFormatter = new SimpleDateFormat(PhoneHmiConstants.DATE_PATTERN,
                locale);
        String currentFormattedDate = currentDateFormatter.format(currentDate.getTime());
        if (callDate != null && callDateTime != null && !callDateTime.isEmpty()) {
            int result = currentFormattedDate.compareTo(callDate);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "result: " + result);

            SimpleDateFormat recentDateFormat = new SimpleDateFormat(
                    PhoneHmiConstants.DATE_TIME_PATTERN, locale);
            Date date = null;

            try {
                date = recentDateFormat.parse(callDateTime);
            } catch (ParseException parseException) {
                TraceLog.exceptionLog("getCallDateTime exception :", parseException);
            }
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);

            int recentHours = calendar.get(Calendar.HOUR_OF_DAY);
            int recentMinutes = calendar.get(Calendar.MINUTE);
            int recentSeconds = calendar.get(Calendar.SECOND);
            int recentYear = calendar.get(Calendar.YEAR);
            int recentDate = calendar.get(Calendar.DATE);

            calendar.setTime(currentDate);
            int currentYear = calendar.get(Calendar.YEAR);
            int currentHours = calendar.get(Calendar.HOUR_OF_DAY);
            int currentMinutes = calendar.get(Calendar.MINUTE);
            int currentSeconds = calendar.get(Calendar.SECOND);

            // checking call date difference in order to update time or date.
            if (result == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                if (recentHours == currentHours) {
                    int minuteDiff = currentMinutes - recentMinutes;
                    int secondDiff = recentSeconds - currentSeconds;
                    if (currentMinutes == recentMinutes) {
                        //Set time as “Just Now” if received time is within 1 min.
                        formattedTime = PhoneUtilities.getResourceString(context,
                                PhoneStringConstants.RecentScreen.RECENT_CALL_TIME_JUST_NOW);
                    } else if ((minuteDiff == PhoneHmiConstants.ONE_MINUTE)) {
                        //Set time as “Just Now” if received time is within 60 sec of the second minute.
                        if (secondDiff > PhoneHmiConstants.DEFAULT_INDEX_ZERO
                                && secondDiff < PhoneHmiConstants.SIXTY_MINUTE) {
                            formattedTime = PhoneUtilities.getResourceString(context,
                                    PhoneStringConstants.RecentScreen.RECENT_CALL_TIME_JUST_NOW);
                        } else {
                            formattedTime = String.format(PhoneUtilities.getResourceString(context,
                                    PhoneStringConstants.RecentScreen.RECENT_CALL_TIME_MIN_AGO),
                                    String.valueOf(minuteDiff));
                        }
                    } else if ((minuteDiff > PhoneHmiConstants.ONE_MINUTE) && (minuteDiff
                            < PhoneHmiConstants.SIXTY_MINUTE)) {
                        //Set time as "[X]min ago” if received time is between 1 min and less than 1 hr ago.
                        formattedTime = String.format(PhoneUtilities.getResourceString(context,
                                PhoneStringConstants.RecentScreen.RECENT_CALL_TIME_MIN_AGO),
                                String.valueOf(minuteDiff));
                    } else {
                        //Do nothing
                    }
                } else {
                    int timeDiff;
                    String hours;
                    String minutes;
                    //Set time as “XX:YY AM/PM" format if received time is after 1 hr on same day.
                    if (recentHours > PhoneHmiConstants.TWELVE_HOURS) {
                        timeDiff = recentHours - PhoneHmiConstants.TWELVE_HOURS;
                        hours = String.valueOf(timeDiff);
                        minutes = recentMinutes >= PhoneHmiConstants.TIME_DIFF_TEN
                                ? String.valueOf(recentMinutes) : (PhoneHmiConstants.PRECEDING_ZERO + recentMinutes);

                        formattedTime = String.format(PhoneUtilities.getResourceString(context,
                                PhoneStringConstants.RecentScreen.RECENT_CALL_TIME_PM), hours, minutes);
                    } else {
                        hours = String.valueOf(recentHours);
                        minutes = recentMinutes >= PhoneHmiConstants.TIME_DIFF_TEN
                                ? String.valueOf(recentMinutes) : (PhoneHmiConstants.PRECEDING_ZERO + recentMinutes);

                        formattedTime = String.format(PhoneUtilities.getResourceString(context,
                                PhoneStringConstants.RecentScreen.RECENT_CALL_TIME_AM), hours, minutes);
                    }
                }
            } else if ((currentYear == recentYear)
                    && checkDateBelongsToLastWeek(date, currentDate)) { // Fix for CACDF-103115
                //CACDF-139040: Fix to correct the date format
                DateFormatSymbols dateFormatSymbols = new DateFormatSymbols(locale);
                String[] newShortWeekDays = {"", "Sun", "Mon", "Tues", "Weds", "Thurs", "Fri", "Sat"};
                dateFormatSymbols.setShortWeekdays(newShortWeekDays);
                SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", dateFormatSymbols);
                //Set time as For yesterday to previous week,display the abbreviated name of the day in order received.
                // ie.(Sun,Sat,Fri,Thurs,Weds,Tues,Mon).
                formattedTime = dayFormat.format(date);
            } else if ((currentYear == recentYear)) {
                //After one week or further in the same year,display the date in words for the month as
                // “[Month][Date]”.
                SimpleDateFormat monthFormat;
                if (locale.getLanguage().equalsIgnoreCase(PhoneHmiConstants.LANGUAGE_CHINESE)) {
                    monthFormat = new SimpleDateFormat(PhoneHmiConstants.CHINESE_DATE_PATTERN, locale);
                    formattedTime = monthFormat.format(date);
                } else if (locale.getLanguage().equalsIgnoreCase(PhoneHmiConstants.LANGUAGE_KOREAN)) {
                    // CACDF-106045
                    // After one week or further in the same year,display the date in words for the month as
                    // “[Month][Date]”.
                    monthFormat = new SimpleDateFormat(PhoneHmiConstants.KOREAN_DATE_PATTERN, locale);
                    formattedTime = monthFormat.format(date);
                } else {
                    monthFormat = new SimpleDateFormat(PhoneHmiConstants.MONTH_PATTERN, locale);
                    String month = monthFormat.format(date);
                    formattedTime = month + PhoneHmiConstants.SINGLE_SPACE + recentDate;
                }
            } else {
                //For previous year, display the year “[Month][Date],[Year]”.
                SimpleDateFormat monthFormat;
                if (locale.getLanguage().equalsIgnoreCase(PhoneHmiConstants.LANGUAGE_CHINESE)) {
                    monthFormat = new SimpleDateFormat(PhoneHmiConstants.CHINESE_DATE_WITH_YEAR_PATTERN, locale);
                    formattedTime = monthFormat.format(date);
                } else if (locale.getLanguage().equalsIgnoreCase(PhoneHmiConstants.LANGUAGE_KOREAN)) {
                    // CACDF-106045
                    // For previous year, display the year as
                    // “[Year],[Month][Date]”.
                    monthFormat = new SimpleDateFormat(PhoneHmiConstants.KOREAN_DATE_WITH_YEAR_PATTERN, locale);
                    formattedTime = monthFormat.format(date);
                } else {
                    monthFormat = new SimpleDateFormat(PhoneHmiConstants.MONTH_PATTERN, locale);
                    String month = monthFormat.format(date);
                    formattedTime = month + PhoneHmiConstants.SINGLE_SPACE + recentDate
                            + PhoneHmiConstants.COMMA + recentYear;
                }
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "formattedTime: " + formattedTime);
        TraceLog.exitLog();
        return formattedTime;
    }

    /**
     * @brief Method used to check logDate belongs to lastweek
     * @param logDate : Represents the recent log date.
     * @param toDate : Represents the current date.
     * @return boolean : Return whether logDate belongs to lastweek or not
     */
    private static boolean checkDateBelongsToLastWeek(Date logDate, Date toDate) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "checkDateBelongsToLastWeek LogDate: " + logDate
                        + " and Currentdatetime" + toDate);
        Calendar c = Calendar.getInstance();
        c.setTime(logDate); // Set log-date to calendar
        c.add(Calendar.DATE, PhoneHmiConstants.DEFAULT_DAYS_SEVEN); // Add 7 days to it
        // Check result date to current date
        if (c.getTime().compareTo(toDate) > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            // result 1 : logDate belongs to lastweek
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "checkDateBelongsToLastWeek : LogDate belongs to lastweek");
            return true;
        } else {
            // result 0 : same dates
            // result -1 : logDate older than a week
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "checkDateBelongsToLastWeek : LogDate not belongs to lastweek");
            return false;
        }
    }

    /**
     * @brief Method used for getting contact image.
     * @param context : Context of using class.
     * @param contactId : Represents the contact id.
     * @return Bitmap : Returns the contact bitmap image.
     */
    public static Bitmap getContactImage(Context context, int contactId) {
        String url = PhoneHmiConstants.CONTACT_IMAGE_URL_PATH + PhoneConstants.CONTACTS_IMAGE_PROVIDER_AUTHORITY
                + PhoneHmiConstants.SLASH_SYMBOL + PhoneConstants.CONTACTS_IMAGE_PROVIDER_CONTENT_PATH;
        Uri contactImage = Uri.parse(url);
        String selection = String.format(CONTACT_IMAGE_FETCH_QUERY, PhoneConstants.DataColumn.RAW_CONTACT_ID,
                contactId, PhoneConstants.DataColumn.DATA15);
        String[] projection = {PhoneConstants.DataColumn.DATA15};
        Bitmap bitmap = null;
        if (context != null) {
            Cursor cursor = context.getContentResolver().query(contactImage, projection, selection, null,
                    null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if ((cursor.getCount() > PhoneHmiConstants.LIST_SIZE_ZERO) && (cursor.moveToFirst())) {
                        do {
                            byte[] image = cursor.getBlob(cursor.getColumnIndex(PhoneConstants.DataColumn.DATA15));
                            if (image != null) {
                                bitmap = BitmapFactory.decodeByteArray(image,
                                        PhoneHmiConstants.DEFAULT_INDEX_ZERO, image.length);
                                break;
                            }
                        } while (cursor.moveToNext());
                    }
                }
            } catch (SQLException exception) {
                TraceLog.exceptionLog("SQLException :  ", exception);
                sLogUtility.error(PhoneHmiLogIds.PHONE_UTILITIES_GET_CONTACT_IMAGE_CURSOR_EXCEPTION,
                        exception.getMessage());
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
        }
        return bitmap;
    }

    /**
     * @brief Function used to get the call count based on the call data list.
     * @param callDataList : Contains the call detail list
     * @return int : Return the call count details
     */
    public static int getCallCount(List<CallData> callDataList) {
        TraceLog.entryLog();
        CallData callData;
        int callCount = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        String deviceId = PhoneHmiConstants.STRING_EMPTY;
        ICallDetailsPresenter callDetailsPresenter = CallDetailsPresenter.getInstance();

        if (callDataList != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callDataList.size() " + callDataList.size());
            boolean isCallAvailableOnTwoPhones = callDetailsPresenter
                    .isCallAvailableOnTwoPhones(callDataList);
            if (isCallAvailableOnTwoPhones) {
                for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < callDataList.size(); i++) {
                    callData = callDataList.get(i);
                    if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            || callData.getCallStatus() == CallData.CALL_STATE_HOLD
                            || callData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                        deviceId = callData.getDeviceId();
                        break;
                    }
                }
            }

            for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < callDataList.size(); i++) {
                callData = callDataList.get(i);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "callData.getCallStatus() " + callData.getCallStatus());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "callData.getCallNumber() " + callData.getCallNumber());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "callData.getCallId() " + callData.getCallId());
                if (((callData.getCallStatus() == CallData.CALL_STATE_TERMINATED)
                        || (callData.getCallStatus() == CallData.CALL_STATE_DIALING)
                        || (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE)
                        || (callData.getCallStatus() == CallData.CALL_STATE_HOLD))
                        && ((deviceId == PhoneHmiConstants.STRING_EMPTY) || (isCallAvailableOnTwoPhones
                            && deviceId.equals(callData.getDeviceId())))) {
                    callCount++;
                }
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "callDataList value is null");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callCount " + callCount);
        TraceLog.exitLog();
        return callCount;
    }

    /**
     * @brief Function used to format the call duration. Duration will be MM:SS until an hour and
     *        HH:MM:SS after an hour. No leading zeroes will be shown after the first minute.
     * @param duration : Contains the call duration in milli second.
     * @return String : The formatted duration.
     */
    public static String formatCallDuration(long duration) {
        TraceLog.entryLog();
        String formatterString;
        String formattedDuration;
        int hours = (int) TimeUnit.MILLISECONDS.toHours(duration) % PhoneHmiConstants.CALL_TIME_HOUR;
        int minutes
                = (int) TimeUnit.MILLISECONDS.toMinutes(duration) % PhoneHmiConstants.CALL_TIME_MINUTE;
        int seconds
                = (int) TimeUnit.MILLISECONDS.toSeconds(duration) % PhoneHmiConstants.CALL_TIME_SECOND;

        if (minutes <= PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            formatterString = PhoneHmiConstants.CALL_DURATION_FIRST_MINUTE_FORMATTER;
        } else {
            formatterString = PhoneHmiConstants.CALL_DURATION_NORMAL_MINUTE_FORMATTER;
        }

        if (hours <= PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            formattedDuration = String.format(Locale.US, formatterString, minutes, seconds);
        } else {
            formatterString = PhoneHmiConstants.CALL_DURATION_HOUR_FORMATTER;
            formattedDuration = String.format(formatterString, hours, minutes, seconds);
        }
        TraceLog.exitLog();

        return formattedDuration;
    }

    /**
     * @brief This function is used to update call status message in call screen.
     * @param callStatus : Status of the particular call.
     * @return String : Represents message based on call status
     */
    public static String callStateMsgDisplay(int callStatus, Context context, String deviceInfo) {
        TraceLog.entryLog();

        String callStatusMessage = PhoneHmiConstants.CALL_INFO_EMPTY_SPACE;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callStatus: " + callStatus);

        switch (callStatus) {
            case CallData.CALL_STATE_TERMINATED:
                callStatusMessage = String.format(PhoneUtilities.getResourceString(context,
                        PhoneStringConstants.MultiCallScreen.CALL_ENDED_STATUS), deviceInfo);
                break;

            case CallData.CALL_STATE_DIALING:
                if (deviceInfo != null && deviceInfo.length() > PhoneHmiConstants
                        .DEVICE_NAME_CALL_SCREEN_MAX_LENGTH) {
                    callStatusMessage = String.format(PhoneUtilities.getResourceString(context,
                            PhoneStringConstants.MultiCallScreen.CALLING_SPACE),
                            deviceInfo, PhoneHmiConstants.STRING_CONCAT_SYMBOL);
                } else {
                    callStatusMessage = String.format(PhoneUtilities.getResourceString(context,
                            PhoneStringConstants.MultiCallScreen.CALLING_SPACE),
                            deviceInfo, PhoneHmiConstants.EMPTY_SPACE);
                }
                break;

            case CallData.CALL_STATE_ACTIVE:
                callStatusMessage = String.format(PhoneUtilities.getResourceString(context,
                        PhoneStringConstants.MultiCallScreen.CONNECTED_CALL_STATUS), deviceInfo);
                break;

            case CallData.CALL_STATE_HOLD:
                callStatusMessage = String.format(PhoneUtilities.getResourceString(context,
                        PhoneStringConstants.MultiCallScreen.CONNECTED_CALL_STATUS), deviceInfo);
                break;

            default:
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "callData : " + callStatus);
                break;
        }

        TraceLog.exitLog();
        return callStatusMessage;
    }

    /**
     * @brief Function used to format the phone number.
     * @param number : Represents phone number
     * @return String : Formatted number
     */
    public static String formatPhoneNumber(String number) {
        TraceLog.entryLog();
        String digitsOnly = PhoneHmiConstants.EMPTY_SPACE;
        if (number != null && !number.isEmpty()) {
            digitsOnly = number.replaceAll(PhoneHmiConstants.REGEX_STRING, PhoneHmiConstants.EMPTY_SPACE);
        }
        String formattedNumber;
        // CACDF-85271 formatted number set
        if (digitsOnly.length() > PhoneHmiConstants.DEFAULT_SIZE_EIGHT) {
            formattedNumber = digitsOnly.substring(digitsOnly.length() - PhoneHmiConstants.DEFAULT_SIZE_EIGHT);
        } else {
            formattedNumber = digitsOnly;
        }
        logPrivateData(PhoneHmiLogIds.PU_FORMATTED_NUM, formattedNumber, Log.INFO);
        TraceLog.exitLog();
        return formattedNumber;
    }

    /**
     * @brief Method to check if device name is null or not
     * @param context : represents the context.
     * @param deviceName : represents the device name from service.
     * @return String : returns the device name as String.
     */
    public static String checkDeviceName(Context context, String deviceName) {
        if (deviceName == null || deviceName.isEmpty()) {
            deviceName = PhoneUtilities.getResourceString(context,
                    PhoneStringConstants.DeviceList.DEFAULT_BLUETOOTH_DEVICE_NAME);
        }
        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_UTILITIES_DISPLAY_DEVICE_NAME, deviceName);
        return deviceName;
    }

    /**
     * @brief : Method to check the display is Eight point four variant or 10.1 variant,
     *          (8.4 Variant includes 8.4 and 10.1)
     * @param context : Application context.
     * @return Boolean : true if display is Eight point four or 10.1 else false.
     */
    public static boolean isEightPointFourOrTenPointOneVariant(Context context) {
        ScreenResolution mScreenResolution = ScreenResolution.getInstance(context);
        boolean isEightPointFourOrTenPointOne = false;
        if (mScreenResolution != null) {
            int mScreenSize = mScreenResolution.getScreenSize();
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                isEightPointFourOrTenPointOne = true;
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMEMNT_SCREEN_RESOLUTION_NULL);
        }
        return isEightPointFourOrTenPointOne;
    }

    /**
     * @brief : Method to check the display is 7 or 10.25 varient
     * @param context : Application context.
     * @return Boolean : true if display is 7" or 10.25" else false.
     */
    public static boolean isTenPointTwoFiveOrSevenVariant(Context context) {
        TraceLog.entryLog();
        ScreenResolution screenResolution = ScreenResolution.getInstance(context);
        boolean isTenPointTwoFiveOrSevenVariant = false;
        if (screenResolution != null) {
            int mScreenSize = screenResolution.getScreenSize();
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                isTenPointTwoFiveOrSevenVariant = true;
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMEMNT_SCREEN_RESOLUTION_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.IS_TEN_POINT_TWO_FIVE_OR_SEVEN_VARIANT, isTenPointTwoFiveOrSevenVariant);
        TraceLog.exitLog();
        return isTenPointTwoFiveOrSevenVariant;
    }

    /**
     * @brief : Method to check the display is 10.25 variant,
     * @param context : Application context.
     * @return Boolean : true if display is 10.25 variant else false.
     */
    public static boolean isTenPointTwoFiveVariant(Context context) {
        ScreenResolution screenResolution = ScreenResolution.getInstance(context);
        boolean isTenPointTwoFive = false;
        if (screenResolution != null) {
            int mScreenSize = screenResolution.getScreenSize();
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                isTenPointTwoFive = true;
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMEMNT_SCREEN_RESOLUTION_NULL);
        }
        return isTenPointTwoFive;
    }

    /**
     * @brief : Method to check the display is 10.1 variant
     * @return Boolean : true if display is 10.1 else false.
     */
    public static boolean isTenPointOnePortraitVariant(Context context) {
        ScreenResolution mScreenResolution = ScreenResolution.getInstance(context);
        boolean isTenPointOnePortraitVariant = false;
        if (mScreenResolution != null) {
            int mScreenSize = mScreenResolution.getScreenSize();
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                isTenPointOnePortraitVariant = true;
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMEMNT_SCREEN_RESOLUTION_NULL);
        }
        return isTenPointOnePortraitVariant;
    }

    /**
     * @brief Method which used to find the initials of the contact name .
     * @param firstName : Represent the first name of the contact.
     * @param lastName : Represent the last name of the contact.
     * @return String : Initials of the given name.
     */
    public static String getContactInitialName(String firstName, String lastName, int marketType) {
        String initialName = CommonControlConstants.EMPTY_STRING;
        String firstNameInitial = CommonControlConstants.EMPTY_STRING;
        String lastNameInitial = CommonControlConstants.EMPTY_STRING;
        if (firstName != null && firstName.trim().length() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            firstNameInitial = String.valueOf(firstName
                    .charAt(PhoneHmiConstants.DEFAULT_INDEX_ZERO)).toUpperCase(Locale.getDefault());
        }
        if (lastName != null && lastName.trim().length() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            lastNameInitial = String.valueOf(lastName
                    .charAt(PhoneHmiConstants.DEFAULT_INDEX_ZERO)).toUpperCase(Locale.getDefault());
        }
        if (firstNameInitial.length() > PhoneHmiConstants.DEFAULT_INDEX_ZERO
                && !firstNameInitial.matches(REGEX_FORMAT_FOR_CONTACT_NAME_NOT_MATCHING)) {
            initialName = firstNameInitial;
        }
        if (lastNameInitial.length() > PhoneHmiConstants.DEFAULT_INDEX_ZERO
                && !lastNameInitial.matches(REGEX_FORMAT_FOR_CONTACT_NAME_NOT_MATCHING)) {
            if (initialName.length() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                if (marketType == PhoneHmiConstants.MARKET_TYPE_APAC) {
                    initialName = lastNameInitial + initialName;
                } else {
                    initialName = initialName + lastNameInitial;
                }
            } else {
                initialName = lastNameInitial;
            }
        }
        return initialName;
    }

    /**
     * @brief method used to get show status of no phone connected screen
     * @return boolean : show status of "No phone connected " screen.
     *                  If it return true this screen was already displayed in the boot cycle
     *                  otherwise it will return false.
     */
    public static boolean getShowStatusOfNoPhoneConnectedScreen() {
        TraceLog.entryLog();
        boolean status = false;
        Map<String, Object> historicalDataMap = HistoricalData.getHistoricalDataMap();
        if (historicalDataMap != null && historicalDataMap.containsKey(PhoneHmiConstants
                .KEY_SHOW_STATUS_OF_NO_PHONE_CONNECTED_SCREEN)) {
            status = (boolean) historicalDataMap.get(PhoneHmiConstants
                    .KEY_SHOW_STATUS_OF_NO_PHONE_CONNECTED_SCREEN);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "HistoricalDataMap is null or it "
                    + "does not contain status of no phone connected screen");
        }
        TraceLog.exitLog();
        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_IS_PHONE_ALRAEDY_SHOWN, status);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Display status of No phone connected screen "
                + status);
        return status;
    }


    /**
     * @brief To display battery level
     * @param batteryLevel : The value of battery level
     * @param ivBatteryLevel : Instance of battery level ImageView
     * @param context : Instance of context
     */
    public static void displayBatteryCharge(int batteryLevel, ImageView ivBatteryLevel, Context context) {
        TraceLog.entryLog();
        TraceLog.log(String.valueOf(Log.INFO), "displayBatteryCharge : batteryLevel " + batteryLevel);
        sLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_BATTERY_CHARGE,
                batteryLevel, "displayBatteryCharge : batteryLevel ");
        switch (batteryLevel) {
            case PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_ZERO:
                displayBatteryIcon(ivBatteryLevel, context,
                        PhoneDrawableConstants.BatteryLevelDrawableRef.IC_LOW_BATTERY_40);
                break;
            case PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_ONE:
                displayBatteryIcon(ivBatteryLevel, context,
                        PhoneDrawableConstants.BatteryLevelDrawableRef.IC_ABOVE_TWENTY_BATTERY_40);
                break;
            case PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_TWO:
                displayBatteryIcon(ivBatteryLevel, context,
                        PhoneDrawableConstants.BatteryLevelDrawableRef.IC_ABOVE_FIFTY_BATTERY_40);
                break;
            case PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_THREE:
                displayBatteryIcon(ivBatteryLevel, context,
                        PhoneDrawableConstants.BatteryLevelDrawableRef.IC_ABOVE_SEVENTY_BATTERY_40);
                break;
            case PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_FOUR:
            case PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_FIVE:
                displayBatteryIcon(ivBatteryLevel, context,
                        PhoneDrawableConstants.BatteryLevelDrawableRef.IC_FULL_BATTERY_40);
                break;
            default:
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, DEFAULT_CASE_HANDLED);
                sLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_BATTERY_CHARGE_INVALID,
                        batteryLevel, DEFAULT_CASE_HANDLED);
                displayBatteryIcon(ivBatteryLevel, context,
                        PhoneDrawableConstants.BatteryLevelDrawableRef.IC_LOW_BATTERY_40);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To display battery level(Icon)
     * @param batteryIcon : Drawable value to be obtain to show Battery Icon through the HMICommonResources
     * @param ivBatteryLevel : Instance of battery level ImageView
     * @param context : Instance of context
     */
    private static void displayBatteryIcon(ImageView ivBatteryLevel, Context context, String batteryIcon) {
        TraceLog.entryLog();
        if (ivBatteryLevel != null) {
            ivBatteryLevel.setImageDrawable(PhoneUtilities.getDrawableResource(context,
                    batteryIcon));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To display battery level(Icon)
     * @param batteryDrawable : Drawable value to be obtain to show Battery Icon through the HMICommonResources
     * @param ivBatteryLevel : Instance of battery level ImageView
     * @param context : Instance of context
     */
    private static void displayBatteryIcon(ImageView ivBatteryLevel, Context context, int batteryDrawable) {
        TraceLog.entryLog();
        if (ivBatteryLevel != null && context != null) {
            try {
                ivBatteryLevel.setImageDrawable(ContextCompat.getDrawable(context, batteryDrawable));
            } catch (Resources.NotFoundException exception) {
                TraceLog.exceptionLog(exception.getMessage(), exception);
                sLogUtility.error(PhoneHmiLogIds.PHONE_UTILITIES_DISPLAY_BATTERY_ICON_EXCEPTION,
                        exception.getMessage());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide missed call text if text is ellipzed
     * @param tvDeviceName :id of textview device name
     * @param deviceNameWithMissedCall :string of device name with missed call text
     * @param actualTextViewWidth :actual device name textview width from dimens
     * @return boolean :returns truncatedStatus true if text is truncated else false
     */
    public static boolean isdeviceNameTruncated(TextView tvDeviceName, String deviceNameWithMissedCall,
                                                int  actualTextViewWidth) {
        TraceLog.entryLog();
        boolean truncatedStatus;
        Paint paint = new Paint();
        Rect bounds = new Rect();
        paint.setTypeface(tvDeviceName.getTypeface());
        paint.setTextSize(tvDeviceName.getTextSize());
        paint.getTextBounds(deviceNameWithMissedCall, PhoneHmiConstants.CONSTANT_ZERO,
                deviceNameWithMissedCall.length(), bounds);
        int calculatedTextWidth = bounds.width();
        if (calculatedTextWidth > actualTextViewWidth) {
            truncatedStatus = true;
        } else {
            truncatedStatus = false;
        }
        sLogUtility.info(PhoneHmiLogIds.PHONE_UTILITY_DEVICENAME_TEXTVIEW_WIDTH,
                new Integer[]{actualTextViewWidth, calculatedTextWidth});
        sLogUtility.info(PhoneHmiLogIds.PHONE_UTILITY_DEVICENAME_TRUNCATED_STATUS, truncatedStatus);
        TraceLog.exitLog();
        return truncatedStatus;
    }

    /**
     * @brief To retrieve device name width stored in dimen for selected state in device tab.This device
     *        width is to be compared with device name text.Only needed in 8.4/10.1L
     * @param connectedTabselectedStatus : Status of current tabselected state,True selected,False unselected
     * @param context : Instance of context
     * @return int : Returns device name width from dimens
     */
    public static int getDeviceNameWidth(boolean connectedTabselectedStatus, Context context,
                                         boolean mIsMultiPhoneConnected, boolean isLatam) {
        TraceLog.entryLog();
        int deviceNameTextWidth = PhoneHmiConstants.CONSTANT_ZERO;
        if (context != null) {
            /*Actual device name width stored in dimens for LATAM and NON-LATAM in different variants
             * These dimens are used to compare the device name + missed call text approximate width */
            if (isEightPointFourOrTenPointOneVariant(context)) {
                if (mIsMultiPhoneConnected) {
                    if (connectedTabselectedStatus) {
                        if (isLatam) {
                            deviceNameTextWidth = context.getResources()
                                    .getDimensionPixelSize(R.dimen.connected_device_details_max_txt_width);
                        } else {
                            deviceNameTextWidth = context.getResources()
                                    .getDimensionPixelSize(R.dimen
                                            .connected_device_details_device_name_multi_not_latam_width);
                        }
                    } else {
                        deviceNameTextWidth = context.getResources()
                                .getDimensionPixelSize(R.dimen.connected_device_details_max_txt_width_unselected);
                    }
                } else {
                    /* Single phone connected*/
                    if (isLatam) {
                        deviceNameTextWidth = context.getResources()
                                .getDimensionPixelSize(
                                        R.dimen.connected_device_details_single_device_name_latam_width);
                    } else {
                        deviceNameTextWidth = context.getResources()
                                .getDimensionPixelSize(
                                        R.dimen.connected_device_details_device_name_single_not_latam_width);
                    }
                }
            }
        }
        sLogUtility.info(PhoneHmiLogIds.PHONE_UTILITY_DEVICENAME_WIDTH, deviceNameTextWidth
                + " selectedStatus:" + connectedTabselectedStatus);
        TraceLog.exitLog();
        return deviceNameTextWidth;
    }

    /**
     * @brief To retrieve device name width for selected and not selected state in device tab
     * @param deviceName :Device name text of selected phone.
     * @param context : Instance of context
     * @param isMultiPhoneConnected : Multiphone connected status
     * @param missedCallText : Missed call text with count.
     * @return String : Returns device and missed call text from translation.
     */
    public static String getDeviceNameTranslationText(String deviceName, Context context,
                                                      boolean isMultiPhoneConnected,
                                                      String missedCallText) {
        TraceLog.entryLog();
        String deviceNameWithMissedcall = deviceName;
        if (context != null) {
            if (deviceName.length() > getMaxDeviceNameSizeLimit(context,
                    true)) {
                deviceNameWithMissedcall = String.format(PhoneUtilities.getResourceString(context,
                        PhoneUtilities.getDeviceNameTranslationId(context,
                                isMultiPhoneConnected)), deviceName,
                        PhoneHmiConstants.STRING_CONCAT_SYMBOL, missedCallText);
            } else {
                deviceNameWithMissedcall = String.format(PhoneUtilities.getResourceString(context,
                        PhoneUtilities.getDeviceNameTranslationId(context,
                                isMultiPhoneConnected)),
                        deviceName, PhoneHmiConstants.EMPTY_SPACE, missedCallText);
            }
        }
        return deviceNameWithMissedcall;
    }

    /**
     * @brief To display signal Strength
     * @param signalStrength : The value of signal strength
     * @param ivSignalStrength : Instance of ImageView signal strength
     * @param context : Instance of context
     */
    public static void displaySignalStrength(int signalStrength, ImageView ivSignalStrength, Context context) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "displaySignalStrength : signalStrength " + signalStrength);
        sLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_DISPLAY_STRENGTH,
                signalStrength, "displaySignalStrength : signalStrength " + signalStrength);

        switch (signalStrength) {
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_ONE:
                displaySignalStrengthIcon(ivSignalStrength, context,
                        PhoneDrawableConstants.SignalStrengthConnectedDevice.IC_SIGNAL_1_SELECTED);
                break;
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_TWO:
                displaySignalStrengthIcon(ivSignalStrength, context,
                        PhoneDrawableConstants.SignalStrengthConnectedDevice.IC_SIGNAL_2_SELECTED);
                break;
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_THREE:
                displaySignalStrengthIcon(ivSignalStrength, context,
                        PhoneDrawableConstants.SignalStrengthConnectedDevice.IC_SIGNAL_3_SELECTED);
                break;
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_FOUR:
                displaySignalStrengthIcon(ivSignalStrength, context,
                        PhoneDrawableConstants.SignalStrengthConnectedDevice.IC_SIGNAL_4_SELECTED);
                break;
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_FIVE:
                displaySignalStrengthIcon(ivSignalStrength, context,
                        PhoneDrawableConstants.SignalStrengthConnectedDevice.IC_SIGNAL_5_SELECTED);
                break;
            default:
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, DEFAULT_DISPLAY_SIGNAL_STRENGTH);
                sLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_DISPLAY_STRENGTH_DEFAULT,
                        signalStrength, DEFAULT_DISPLAY_SIGNAL_STRENGTH);
                displaySignalStrengthIcon(ivSignalStrength, context,
                        PhoneDrawableConstants.SignalStrengthConnectedDevice.IC_SIGNAL_0_SELECTED);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To display signal Strength
     * @param ivSignalStrength : Instance of ImageView signal strength
     * @param context : Instance of context
     * @param signalStrengthDrawable : Drawable value to be obtain to show Battery Icon through the HMICommonResources
     */
    private static void displaySignalStrengthIcon(ImageView ivSignalStrength, Context context,
                                                  int signalStrengthDrawable) {
        TraceLog.entryLog();
        if (ivSignalStrength != null && context != null) {
            try {
                ivSignalStrength.setImageDrawable(ContextCompat.getDrawable(context, signalStrengthDrawable));
            } catch (Resources.NotFoundException exception) {
                TraceLog.exceptionLog(exception.getMessage(), exception);
                sLogUtility.error(PhoneHmiLogIds.PHONE_UTILITIES_DISPLAY_BATTERY_ICON_EXCEPTION,
                        exception.getMessage());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check whether variant need carplay recents/favorite widgets.
     * @return boolean : True if Carplay recents/favorite widgets required
     */
    public static boolean isCarPlayRecentAndFavoriteRequired() {
        TraceLog.entryLog();
        boolean isCarPlayRecentAndFavoriteRequired = true;
        int vehicleModel = PhoneBaseModel.getInstance().getVehicleVariant();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "vehicleModel - " + vehicleModel);
        // Carplay recent/favorite widget is not needed if vehicle is 500 BEV
        if (vehicleModel == PhoneHmiConstants.VehicleLineConfiguration.BEV) {
            isCarPlayRecentAndFavoriteRequired = false;
        }
        sLogUtility.info(PhoneHmiLogIds.PHU_IS_CP_WIDGET_NEEDED,
                isCarPlayRecentAndFavoriteRequired);
        TraceLog.exitLog();
        return isCarPlayRecentAndFavoriteRequired;
    }

    /**
     * @brief Method to get normalised text for a given text.
     * @param text : represents the text to normalise
     * @return String : returns normalised text.
     */
    public static String getNormalisedText(String text) {
        TraceLog.entryLog();
        // Normalization is done to support phonebook search using special characters in
        // other languages like Portuguese, Brazilian. Refer CACDF-32030
        String normalisedName = null;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "text to normalise : " + text);
        if (text != null) {
            normalisedName = Normalizer.normalize(text, Normalizer.Form.NFD);
            normalisedName = normalisedName.replaceAll(PhoneStringConstants.NORMALIZED_TEXT_REPLACE,
                    PhoneHmiConstants.EMPTY_SPACE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "normalised value : " + normalisedName);
            logPrivateData(PhoneHmiLogIds.PHONE_HMI_UTILITIES_NORMALIZED_TEXT, normalisedName, Log.INFO);
        } else  {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "text to normalise is null");
            sLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_UTILITIES_NULL_TEXT);
        }
        TraceLog.exitLog();
        return normalisedName;
    }

    /**
     * @brief Method to get variant specific keypad tab id.
     * @param context : represents the current context.
     */
    public static int getVariantSpecificKeypadTabId(Context context) {
        TraceLog.entryLog();
        int keypadTabId = PhoneHmiConstants.TAB_ID_KEYPAD;
        if (isEightPointFourOrTenPointOneVariant(context)) {
            keypadTabId = PhoneHmiConstants.TAB_ID_KEYPAD_EPF;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getVariantSpecificKeypadTabId: "
                + keypadTabId);
        sLogUtility.info(PhoneHmiLogIds.PHONE_UTILITIES_KEYPAD_ID_ACCORDING_TO_VARIANT, keypadTabId);
        TraceLog.exitLog();
        return keypadTabId;
    }

    /**
     * @brief : Method to check the display is 10.1L variant,
     *          (10.1L)
     * @return Boolean : true if display is 10.1 else false.
     */
    public static boolean isTenPointOneLVariant(Context context) {
        ScreenResolution mScreenResolution = ScreenResolution.getInstance(context);
        boolean isTenPointOneL = false;
        if (mScreenResolution != null) {
            int mScreenSize = mScreenResolution.getScreenSize();
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                isTenPointOneL = true;
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMEMNT_SCREEN_RESOLUTION_NULL_TENPOINT_ONE_VARIENT);
        }
        return isTenPointOneL;
    }

    /**
     * @brief : Method to check the display is 8.4 variant,
     *          (10.1L)
     * @return Boolean : true if display is 8.4 else false.
     */
    public static boolean isEightPointFour(Context context) {
        TraceLog.entryLog();
        ScreenResolution mScreenResolution = ScreenResolution.getInstance(context);
        boolean isEightPointFour = false;
        if (mScreenResolution != null) {
            int mScreenSize = mScreenResolution.getScreenSize();
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                isEightPointFour = true;
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_FRAGMEMNT_SCREEN_RESOLUTION_NULL_TENPOINT_ONE_VARIENT);
        }
        TraceLog.exitLog();
        return isEightPointFour;
    }


    /**
     * @brief Method used to get show status of Go To Device Manager Fragment
     * @return boolean : show status of Go To Device Manager Fragment.
     *                  It return true if the Go To Device Manager Fragment is already displayed
     *                  otherwise it will return false.
     */
    public static boolean getShowStatusOfGoToDeviceManagerFragment() {
        TraceLog.entryLog();
        boolean showStatus = false;
        Map<String, Object> historicalDataMap = HistoricalData.getHistoricalDataMap();
        if (historicalDataMap != null && historicalDataMap.containsKey(PhoneHmiConstants
                .KEY_SHOW_STATUS_OF_GO_TO_DEVICE_MANAGER_FRAGMENT)) {
            showStatus = (boolean) historicalDataMap.get(PhoneHmiConstants
                    .KEY_SHOW_STATUS_OF_GO_TO_DEVICE_MANAGER_FRAGMENT);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "HistoricalDataMap is null or it "
                    + "does not contain status of Go To Device Manager Fragment");
        }

        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_IS_GO_TO_DEVICE_MANAGER_SCREEN_ALREADY_DISPLAYED, showStatus);
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Display status of Go To Device Manager Fragment "
                + showStatus);
        TraceLog.exitLog();
        return showStatus;
    }

    /**
     * @brief Method used to normalise the character.
     * @param text : reperesent the input character text for normalization.
     * @return String : return normalized text.
     */
    public static String normaliseText(String text) {
        TraceLog.entryLog();
        String normalisedTxt = PhoneHmiConstants.STRING_EMPTY;
        if (text != null && !text.isEmpty()) {
            normalisedTxt = PhoneUtilities.getNormalisedText(text);
            if (normalisedTxt == null || normalisedTxt.isEmpty()) {
                normalisedTxt = text;
            }
            normalisedTxt = normalisedTxt.toUpperCase(Locale.getDefault());
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Input text : " + text
                + " Normalized text : " + normalisedTxt);
        logPrivateData(PhoneHmiLogIds.NORMALISED_TEXT, normalisedTxt, Log.INFO);
        return normalisedTxt;
    }

    /**
     * @brief Method used to find the section name of specific contact list item.
     * @param position : corresponding position of contact list item.
     * @param adapter : Adapter instance of contact listview.
     * @return String : return section name of specific contact item.
     */
    public static String getSectionName(int position, RecyclerView.Adapter adapter) {
        TraceLog.entryLog();
        String sectionName = PhoneHmiConstants.STRING_EMPTY;
        if (adapter != null) {
            if (adapter instanceof ContactListAdapter) {
                sectionName = ((ContactListAdapter) adapter).getSectionName(position);
            } else if (adapter instanceof ContactListAdapterWithConstantSearch) {
                sectionName = ((ContactListAdapterWithConstantSearch) adapter).getSectionName(position);
            } else {
                sectionName = ((ContactListAdapterPortrait) adapter).getSectionName(position);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "adapter instance is null ");
            sLogUtility.warn(PhoneHmiLogIds.ADAPTER_INSTANCE_NULL);
        }
        TraceLog.exitLog();
        return normaliseText(sectionName);
    }

    /**
     * @brief Method used to find typed number index from formatted number in keypad to calculate cursor position
     * @param searchNum : keypad left number to search in formatted number.
     * @param formattedNumber : corresponding position of contact list item.
     * @return int : return an index of the number with special character count.
     */
    public static int findSearchTextLengthFromFormattedResult(String searchNum, String formattedNumber) {
        TraceLog.entryLog();
        int endIndex = PhoneHmiConstants.CONSTANT_ZERO;
        int searchTextArrayIndex = PhoneHmiConstants.CONSTANT_ZERO;
        if (searchNum != null && formattedNumber != null && (searchNum.length() > PhoneHmiConstants.CONSTANT_ZERO)) {
            char[] searchTextArray = searchNum.toCharArray();
            char[] formattedTextArray = formattedNumber.toCharArray();
            for (char singleformattedNumber : formattedTextArray) {
                if (searchTextArray[searchTextArrayIndex] == singleformattedNumber) {
                    searchTextArrayIndex += PhoneHmiConstants.CONSTANT_ONE;
                }
                endIndex += PhoneHmiConstants.CONSTANT_ONE;
                /*breaks when the last number character is reached*/
                if (searchTextArrayIndex >= searchTextArray.length) {
                    break;
                }
            }

            if (!((formattedTextArray.length - PhoneHmiConstants.CONSTANT_ONE) <= endIndex)) {
                Character extra = formattedTextArray[endIndex];
                if (isSpecialCharacterPresent(Character.toString(extra))) {
                    endIndex += PhoneHmiConstants.CONSTANT_ONE;
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "searchNum " + searchNum
                    + " formattedNumber " + formattedNumber + "endIndex " + endIndex);
            sLogUtility.info(PhoneHmiLogIds.PHONE_UTILITIES_END_NUMBER_INDEX, endIndex);
            logPrivateData(PhoneHmiLogIds.PHONE_UTILITIES_SEARCH_NUMBER, searchNum, Log.INFO);
            logPrivateData(PhoneHmiLogIds.PHONE_UTILITIES_SEARCH_RESULT_FORMATTED, formattedNumber, Log.INFO);
        }
        TraceLog.exitLog();
        return endIndex;
    }

    /**
     * @brief Method used to find any special present in the phone number.
     * @param number : phone number to check for special characters.
     * @return boolean : reutrn true if special character is present and false if not.
     */
    public static boolean isSpecialCharacterPresent(String number) {
        TraceLog.entryLog();
        boolean isPresent = false;
        Pattern pattern = Pattern.compile(PhoneHmiConstants.REGX_TO_REPLACE_SPECIAL_CHARACTERS);
        if (number != null) {
            Matcher match = pattern.matcher(number);
            isPresent = match.find();
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isPresent " + isPresent);
        sLogUtility.info(PhoneHmiLogIds.PHONE_UTILITIES_IS_SPECIAL_CHARACTER_PRESENT, isPresent);
        TraceLog.exitLog();
        return isPresent;
    }

    /**
     * @brief Method used to get CarLifeNoPhoneConnectedPopup Timer status
     * @return boolean : Timer status of CarLifeNoPhoneConnectedPopup.
     *     It return true if the CarLifeNoPhoneConnectedPopup timer is
     *     already started otherwise it will return false.
     */
    public static boolean getTimerStatusOfCarLifeNoPhoneConnectedPopup() {
        TraceLog.entryLog();
        boolean timerStatus = false;
        Map<String, Object> historicalDataMap = HistoricalData.getHistoricalDataMap();
        if (historicalDataMap != null && historicalDataMap.containsKey(PhoneHmiConstants
                .KEY_CL_NO_PHONE_CONNECTED_TIMER_STATUS)) {
            timerStatus = (boolean) historicalDataMap.get(PhoneHmiConstants
                    .KEY_CL_NO_PHONE_CONNECTED_TIMER_STATUS);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "HistoricalDataMap is null or it "
                    + "does not contain timer status of CarLife No Phone Connected Popup");
        }

        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_IS_CL_NO_PHONE_CONNECTED_POPUP_TIMER_ALREADY_STARTED, timerStatus);
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Timer status of CarLife No Phone Connected Popup "
                + timerStatus);
        TraceLog.exitLog();
        return timerStatus;
    }

    /**
     * @brief Method used to check max size of device name when there is a missed call
     * @param context : context of the activity
     * @param isMultiPhoneEnabled : booelan value for the multiphone enabled status
     * @return int : return the size of max size limit of device name
     */
    public static int getMaxDeviceNameSizeLimit(Context context, boolean isMultiPhoneEnabled) {
        TraceLog.entryLog();
        int maxDeviceLength = PhoneHmiConstants.CONST_NUMBER_ZERO;
        //Char length is based on the multi device
        if (isMultiPhoneEnabled) {
            if (isTenPointOneLVariant(context)) {
                maxDeviceLength = PhoneHmiConstants.MULTI_CONNECTED_DEVICE_NAME_MAX_LENGTH_TEN_POINT_ONE;
            } else if (isEightPointFour(context)) {
                maxDeviceLength = PhoneHmiConstants.MULTI_CONNECTED_DEVICE_NAME_MAX_LENGTH_EIGHT_POINT_FOUR;
            } else {
                // Do nothing
            }
        } else {
            if (isTenPointOneLVariant(context)) {
                maxDeviceLength = PhoneHmiConstants.SINGLE_CONNECTED_DEVICE_NAME_MAX_LENGTH_TEN_POINT_ONE;
            } else if (isEightPointFour(context)) {
                maxDeviceLength = PhoneHmiConstants.SINGLE_CONNECTED_DEVICE_NAME_MAX_LENGTH_EIGHT_POINT_FOUR;
            } else {
                // Do nothing
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "maxDeviceLength : " + maxDeviceLength);
        TraceLog.exitLog();
        return maxDeviceLength;
    }

    /**
     * @brief Method used to get device name  with missed call from translation.
     * @param context : context of the activity
     * @param isMultiPhoneConnected : booelan value for the multiphone enabled status
     * @return int : return translation id of device name
     */
    public static String getDeviceNameTranslationId(Context context, boolean isMultiPhoneConnected) {
        TraceLog.entryLog();
        String deviceNameWithMissedCallText = PhoneHmiConstants.STRING_EMPTY;
        if (isMultiPhoneConnected) {
            if (isTenPointOneLVariant(context)) {
                deviceNameWithMissedCallText = PhoneStringConstants
                        .MULTI_CONNECTED_DEVICE_NAME_AND_MISSED_CALL_TEXT_10_1;
            } else if (isEightPointFour(context)) {
                deviceNameWithMissedCallText = PhoneStringConstants
                        .MULTI_CONNECTED_DEVICE_NAME_AND_MISSED_CALL_TEXT_8_4;
            } else {
                // Do nothing
            }
        } else {
            if (isTenPointOneLVariant(context)) {
                deviceNameWithMissedCallText = PhoneStringConstants
                        .SINGLE_CONNECTED_DEVICE_NAME_AND_MISSED_CALL_TEXT_10_1;
            } else if (isEightPointFour(context)) {
                deviceNameWithMissedCallText = PhoneStringConstants
                        .SINGLE_CONNECTED_DEVICE_NAME_AND_MISSED_CALL_TEXT_8_4;
            } else {
                // Do nothing
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceNameId : " + deviceNameWithMissedCallText);
        TraceLog.exitLog();
        return deviceNameWithMissedCallText;
    }

    /**
     * @brief Method used to get CarLifeActivity already closed status
     * @return boolean : Closed status of CarLifeActivity.
     *     It return true if the CarLifeActivity is
     *     already closed otherwise it will return false.
     */
    public static boolean getCarLifeActivityClosedStatus() {
        TraceLog.entryLog();
        boolean closedStatus = false;
        Map<String, Object> historicalDataMap = HistoricalData.getHistoricalDataMap();
        if (historicalDataMap != null && historicalDataMap.containsKey(PhoneHmiConstants
                .KEY_CL_ACTIVITY_CLOSED_STATUS)) {
            closedStatus = (boolean) historicalDataMap.get(PhoneHmiConstants
                    .KEY_CL_ACTIVITY_CLOSED_STATUS);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "HistoricalDataMap is null or it "
                    + "does not contain closed status of CarLife Activity");
        }

        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_IS_CL_ACTIVITY_ALREADY_CLOSED, closedStatus);
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Closed status of CarLife Activity "
                + closedStatus);
        TraceLog.exitLog();
        return closedStatus;
    }


    /**
     * @brief This method checks whether the given string contains Korean characters..
     * @param inputString : input string to parse
     * @return boolean: true if Korean character present else false.
     */
    private static boolean hasKoreanSubString(String inputString) {
        TraceLog.entryLog();
        boolean hasKorean = false;
        if (inputString != null && !inputString.isEmpty()) {
            hasKorean = Pattern.compile("\\p{InHANGUL_JAMO}").matcher(inputString).find()
                    || Pattern.compile("\\p{InHANGUL_COMPATIBILITY_JAMO}").matcher(inputString).find()
                    || Pattern.compile("\\p{InHANGUL_JAMO_EXTENDED_A}").matcher(inputString).find()
                    || Pattern.compile("\\p{InHANGUL_JAMO_EXTENDED_B}").matcher(inputString).find()
                    || Pattern.compile("\\p{InHANGUL_SYLLABLES}").matcher(inputString).find();
        }
        TraceLog.exitLog();
        return hasKorean;
    }

    /**
     * @brief This method checks whether the given string contains Japanese characters.
     * @param inputString : input string to parse
     * @return boolean: true if Japanese character present else false.
     */
    private static boolean hasJapaneseSubString(String inputString) {
        TraceLog.entryLog();
        boolean hasJapanese = false;
        if (inputString != null && !inputString.isEmpty()) {
            hasJapanese = Pattern.compile("\\p{InCJK_UNIFIED_IDEOGRAPHS}").matcher(inputString).find()
                    || Pattern.compile("\\p{InHIRAGANA}").matcher(inputString).find()
                    || Pattern.compile("\\p{InKATAKANA}").matcher(inputString).find()
                    || Pattern.compile("\\p{InCJK_UNIFIED_IDEOGRAPHS_EXTENSION_A}").matcher(inputString).find()
                    || Pattern.compile("\\p{InHALFWIDTH_AND_FULLWIDTH_FORMS}").matcher(inputString).find()
                    || Pattern.compile("\\p{InCJK_SYMBOLS_AND_PUNCTUATION}").matcher(inputString).find();
        }
        TraceLog.exitLog();
        return hasJapanese;
    }

    /**
     * @brief This method checks whether the given string contains Chinese characters.
     * @param inputString : input string to parse
     * @return boolean: true if Chinese character present else false.
     */
    private static boolean hasChineseSubString(String inputString) {
        TraceLog.entryLog();
        boolean hasChinese = false;
        if (inputString != null && !inputString.isEmpty()) {
            hasChinese = Pattern.compile("\\p{InCJK_UNIFIED_IDEOGRAPHS}").matcher(inputString).find()
                    || Pattern.compile("\\p{InCJK_UNIFIED_IDEOGRAPHS_EXTENSION_A}").matcher(inputString).find()
                    || Pattern.compile("\\p{InCJK_UNIFIED_IDEOGRAPHS_EXTENSION_B}").matcher(inputString).find()
                    || Pattern.compile("\\p{InCJK_UNIFIED_IDEOGRAPHS_EXTENSION_C}").matcher(inputString).find()
                    || Pattern.compile("\\p{InCJK_UNIFIED_IDEOGRAPHS_EXTENSION_D}").matcher(inputString).find()
                    || Pattern.compile("\\p{InCJK_SYMBOLS_AND_PUNCTUATION}").matcher(inputString).find();
        }
        TraceLog.exitLog();
        return hasChinese;
    }

    /**
     * @brief Method to get unicode wrapped string.
     * @param normalString : string to format.
     * @return String: unicode wrapped string.
     */
    public static String unicodeWrap(String normalString) {
        TraceLog.entryLog();
        String unicodeString = BidiFormatter.getInstance().unicodeWrap(normalString);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unicodeWrap string : " + unicodeString);
        TraceLog.exitLog();
        return unicodeString;
    }

    /**
     * @brief This method checks whether the variant is latam.
     * @param marketType : Market type of device
     * @param mContext :Context of activity
     * @return boolean:Returns true if latam else false.
     */
    public static boolean isLatamVariant(int marketType, Context mContext) {
        TraceLog.entryLog();
        boolean status = false;
        if (mContext != null) {
            status = (marketType == PhoneHmiConstants.MARKET_TYPE_LATAM);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method used to find  the widget has common size or not.
     * @param context : represents the current context.
     */
    public static boolean isWidgetHasUniqueSize(Context context) {
        TraceLog.entryLog();
        int screenSize = getScreenSize(context);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenSize : " + screenSize);
        boolean isWidgetHasUniqueSize;
        if ((screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH)
                || (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH)
                || (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR)) {
            isWidgetHasUniqueSize = true;
        } else {
            isWidgetHasUniqueSize = false;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                " mIsWidgetHasUniqueSize : " + isWidgetHasUniqueSize);
        sLogUtility.info(PhoneHmiLogIds.WIDGETS_HAVE_UNIQUE_SIZE, isWidgetHasUniqueSize);
        TraceLog.exitLog();
        return isWidgetHasUniqueSize;
    }

    /**
     * @brief Method checks whether the device is temporary device or not
     * @param deviceData : DeviceData instance for device
     * @return boolean : true if device is temporary device
     */
    public static boolean isTempDevice(@NonNull DeviceData deviceData) {
        boolean isTempDevice = false;
        boolean isWiredAaCpAvailable = false;
        String projectionCap = deviceData.getProjectionCapabilities();
        if (projectionCap != null && !projectionCap.isEmpty()) {
            isWiredAaCpAvailable = (projectionCap.contains(DeviceConstants.Capability.CARPLAY)
                    || projectionCap.contains(DeviceConstants.Capability.ANDROID_AUTO));
        }
        if ((deviceData.getBluetoothAddress() == null
                || deviceData.getBluetoothAddress().isEmpty())
                && isWiredAaCpAvailable) {
            isTempDevice = true;
        }

        String params = "ConnectionManager ID " + deviceData.getConnectionManagerDevId()
                + " isWiredAaCpAvailable " + isWiredAaCpAvailable + " isTempDevice " + isTempDevice;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                " isTempDevice : " + isTempDevice);
        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_IS_TEMP_DEVICE, params);
        return isTempDevice;
    }

    /**
     * @brief Method to check whether the device support projection or not
     * @param profileType : Profile type.
     * @return boolean : true if device support projection
     */
    public static boolean isProjectionSupportedDevice(int profileType) {
        List<DeviceData> pairedDeviceList = DeviceDetailsPresenter.getInstance().getPairedDeviceList();
        String params;
        boolean isProjectionSupported = false;
        if (pairedDeviceList != null && !pairedDeviceList.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isProjectionSupportedDevice : Paired_device_Size"
                    + pairedDeviceList.size());
            for (DeviceData deviceData : pairedDeviceList) {
                if (deviceData != null && (deviceData.getSupportingProfiles() != null
                        && deviceData.getSupportingProfiles()
                    .contains(profileType))) {
                    isProjectionSupported = true;
                    break;
                }
            }
            params = PAIRED_DEVICE_LIST_SIZE + pairedDeviceList.size()
                    + IS_PROJECTION_SUPPORTED_DEVICE + isProjectionSupported;
        } else {
            params = IS_PROJECTION_SUPPORTED_DEVICE + isProjectionSupported;
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "PairedDeviceList is null or empty");
        }

        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_IS_DEVICE_SUPPORT_PROJECTION, params);
        return isProjectionSupported;
    }
}
