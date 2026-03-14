/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.appmanagerdrm;

import static com.fca.uconnectservice.log.Const.TAG_SIZE_128_CHARS;

import static org.json.JSONObject.NULL;

import static java.util.Objects.isNull;

import com.fca.uconnectservice.log.AppManagerDrmLog;
import com.fca.uconnectservice.log.LogUtil;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.log.json.JSONLogger;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.StringReader;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

/**
 * DRM properties parser
 */
public final class DRMProperties {
    public static final String PROPERTY_DRM_APPTYPE = "drm.appType";
    public static final String PROPERTY_DRM_APPSDRM = "drm.appsDRM";
    public static final String PROPERTY_DRM_REGISTRATION = "drm.registration";
    public static final String JSON_GRANTLIST = "grantList";
    public static final String JSON_APPIDENTIFIER = "appIdentifier";
    public static final String JSON_APPLAUNCHERMASK = "appLauncherMask";
    public static final String JSON_INSTALLERTYPE = "installerType";
    public static final String JSON_CONTENTID = "contentId";
    public static final String JSON_ACCOUNTDN = "accountDN";
    public static final String JSON_EXPIRYTS = "expiryTs";
    public static final String JSON_FILELENGTH = "fileLength";
    public static final String JSON_FILECHECKSUM = "fileChecksum";
    public static final String JSON_EMAILID = "emailID";
    public static final String JSON_FEATUREMASK = "featureMask";
    public static final String JSON_EXPIRYTIMESPAN = "expiryTimeSpan";
    public static final String JSON_EXPIRYTIMESPAN_BEGIN = "begin";
    public static final String JSON_EXPIRYTIMESPAN_END = "end";
    public static final String JSON_FILENAME = "fileName";
    public static final String JSON_VERSION = "version";
    public static final String JSON_APPSTARTSEQUENCE = "appStartSequence";
    public static final String PROPERTY_DRM_REGISTRATION_EXEMPT = "drm.registrationExempt";
    public static final String PROPERTY_DRM_RST_EXEMPT = "drm.rstExempt";
    public static final String JSON_STAGE = "stage";

    private List<GrantInfo> mAppsDRMGrantList;
    private ArrayList<String> mRegistrationExemptAppId;
    private String mRegistrationStage;
    private ArrayList<String> mRstExemptAppId;
    private static ArrayList<String> mStartSequence = new ArrayList<String>();

    /**
     * Properties from grantList
     */
    public static final class GrantInfo {
        /**
         * Attribute that indicate a unique application ID.
         */
        public final String appIdentifier;

        /**
         * Attribute that indicates if specific application should be auto-launched,
         * restarted after installation, and if the provisioning check can be skipped.
         */
        public final long appLauncherMask;

        /**
         * Attribute that indicate the program responsible for installing applications.
         *
         * value "AOTA" indicate the application download shall be initialized by the AOTA client
         *              and the app manager performs the installation.
         *
         * value "NONE" indicate no installation necessary, indicating applications that
         *              are part of the firmware.
         */
        public final String installerType;

        /**
         * Attribute indicate the ID of the application or service assigned by platform.
         */
        public final long contentID;

        /**
         * Attribute populated with the accountDN associated with the VIN.
         *
         * Contain null if VINs that are not registered.
         */
        public final String accountDN;

        /**
         * Date timestamp attribute that indicates the date and time the specific application
         * is set to be un-installed. This date will include the buffer time allowed for the
         * user to renew the subscription.
         *
         * Contain 0 if not used.
         */
        public final long expiryTS;

        /**
         * Attribute indicating the size in bytes of the corresponding application
         * installation file.
         *
         * Contain 0 if no installation file.
         */
        public final long fileLength;

        /**
         * Attribute representing the hash of file size and date to validate transmission
         * of installation file completed.
         *
         * Contain null if no installation file.
         */
        public final String fileChecksum;

        /**
         * Attribute populated with the emailID associated with the VIN.
         *
         * Contain null if VINs are not registered.
         */
        public final String emailID;

        /**
         * Attribute containing a bit mask of app features the user has rights too.
         *
         * Long.MAX_VALUE indicates that the user has rights to all features in the app.
         */
        public final long featureMask;

        /**
         * Attribute contain the begin data and time for an application or feature.
         *
         * Contain 0 if not used.
         */
        public final long expiryTimeSpanBegin;

        /**
         * Attribute contain the end data and time for an application or feature.
         *
         * Contain 0 if not used.
         */
        public final long expiryTimeSpanEnd;

        /**
         * Attribute showing the specific installation file name associated with the application.
         *
         * Contain null if no installation file.
         */
        public final String fileName;

        /**
         * Attribute showing the specific version of the application.
         */
        public final String version;

        /**
         * Attribute indicating the apps position in the app start sequence.
         *
         * Contain 0 if the app does not have a preference in app start sequence.
         */
        public final int appStartSequence;

        /**
         * Generate string with json object
         *
         * @return string with json object
         */
        public String toJsonString() {
            try {
                return new JSONObject()
                        .put(JSON_APPIDENTIFIER, appIdentifier)
                        .put(JSON_APPLAUNCHERMASK, appLauncherMask)
                        .put(JSON_INSTALLERTYPE, isNull(installerType) ? NULL : installerType)
                        .put(JSON_CONTENTID, contentID)
                        .put(JSON_ACCOUNTDN, isNull(accountDN) ? NULL : accountDN)
                        .put(JSON_EXPIRYTS, expiryTS == 0 ? NULL : expiryTS)
                        .put(JSON_FILELENGTH, fileLength == 0 ? NULL : fileLength)
                        .put(JSON_FILECHECKSUM, isNull(fileChecksum) ? NULL : fileChecksum)
                        .put(JSON_EMAILID, isNull(emailID) ? NULL : emailID)
                        .put(JSON_FEATUREMASK, featureMask == Long.MAX_VALUE ? NULL : featureMask)
                        .put(JSON_EXPIRYTIMESPAN, new JSONObject()
                                .put(JSON_EXPIRYTIMESPAN_BEGIN,
                                        expiryTimeSpanBegin == 0 ? NULL : expiryTimeSpanBegin)
                                .put(JSON_EXPIRYTIMESPAN_END,
                                        expiryTimeSpanEnd == 0 ? NULL : expiryTimeSpanEnd))
                        .put(JSON_FILENAME, isNull(fileName) ? NULL : fileName)
                        .put(JSON_VERSION, isNull(version) ? NULL : version)
                        .put(JSON_APPSTARTSEQUENCE, Integer.toString(appStartSequence))
                        .toString();
            } catch (JSONException e) {
                MLog.w(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_EXCEPTION_JSON, Objects.toString(e.getMessage()));
            }
            return null;
        }

        /**
         * Constructor
         *
         * @param appDRM
         * @throws JSONException
         */
        private GrantInfo(JSONObject appDRM) throws JSONException {
            appIdentifier = appDRM.getString(JSON_APPIDENTIFIER);
            appLauncherMask = appDRM.isNull(JSON_APPLAUNCHERMASK) ? 0 : appDRM.getLong(JSON_APPLAUNCHERMASK);
            installerType = appDRM.isNull(JSON_INSTALLERTYPE) ? null : appDRM.getString(JSON_INSTALLERTYPE);
            contentID = appDRM.isNull(JSON_CONTENTID) ? 0 : appDRM.getLong(JSON_CONTENTID);
            accountDN = appDRM.isNull(JSON_ACCOUNTDN) ? null : appDRM.getString(JSON_ACCOUNTDN);
            expiryTS = appDRM.isNull(JSON_EXPIRYTS) ? 0 : appDRM.getLong(JSON_EXPIRYTS);
            fileLength = appDRM.isNull(JSON_FILELENGTH) ? 0 : appDRM.getLong(JSON_FILELENGTH);
            fileChecksum = appDRM.isNull(JSON_FILECHECKSUM) ? null : appDRM.getString(JSON_FILECHECKSUM);
            emailID = appDRM.isNull(JSON_EMAILID) ? null : appDRM.getString(JSON_EMAILID);
            featureMask = appDRM.isNull(JSON_FEATUREMASK) ? Long.MAX_VALUE : appDRM.getLong(JSON_FEATUREMASK);
            if (appDRM.isNull(JSON_EXPIRYTIMESPAN)) {
                expiryTimeSpanBegin = expiryTimeSpanEnd = 0;
            } else {
                final JSONObject expiryTimeSpan = appDRM.getJSONObject(JSON_EXPIRYTIMESPAN);
                expiryTimeSpanBegin = expiryTimeSpan.isNull(JSON_EXPIRYTIMESPAN_BEGIN) ?
                        0 : expiryTimeSpan.getLong(JSON_EXPIRYTIMESPAN_BEGIN);
                expiryTimeSpanEnd = expiryTimeSpan.isNull(JSON_EXPIRYTIMESPAN_END) ?
                        0 : expiryTimeSpan.getLong(JSON_EXPIRYTIMESPAN_END);
            }
            fileName = appDRM.isNull(JSON_FILENAME) ? null : appDRM.getString(JSON_FILENAME);
            version = appDRM.isNull(JSON_VERSION) ? null : appDRM.getString(JSON_VERSION);
            appStartSequence = appDRM.isNull(JSON_APPSTARTSEQUENCE) ? 0 : appDRM.getInt(JSON_APPSTARTSEQUENCE);

            if (appStartSequence == 1) {
                if (!mStartSequence.contains(appIdentifier)) {
                    mStartSequence.add(0, appIdentifier);
                }
            }
            else if (appStartSequence == 0) {
                if (!mStartSequence.contains(appIdentifier)) {
                    mStartSequence.add(appIdentifier);
                }
            }
        }
    }

    /**
     * Clear start sequence after the deleting of the DRM file
     */
    public static void clearStartSequence() {
        mStartSequence.clear();
    }

    /**
     * Build DRMProperties from raw data
     *
     * @param DRMPropertiesRaw
     * @return DRMProperties or null
     */
    public static DRMProperties create(String DRMPropertiesRaw) {
        DRMProperties props = new DRMProperties();
        Properties properties = new Properties();

        if (DRMPropertiesRaw == null) {
            MLog.w(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRMPROPS_INVALID_RAW_DATA);
            return null;
        }

        LogUtil.logLongString(AppManagerDrmLog.FUNC_ID, AppManagerDrmLog.LOG_ID_DRM_LOG_RAW_PROPS,
                TAG_SIZE_128_CHARS, DRMPropertiesRaw);

        try {
            properties.load(new StringReader(DRMPropertiesRaw));
            if (props.parseProperties(properties)) {
                return props;
            }
        } catch (Throwable e) {
            MLog.w(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRMPROPS_LOADING_ERROR,
                    Objects.toString(e.getMessage()));
        }

        MLog.w(AppManagerDrmLog.FUNC_ID,
                AppManagerDrmLog.LOG_ID_DRMPROPS_INVALID_RAW_DATA);
        return null;
    }

    /**
     * Parse properties
     *
     * @param properties
     * @return true if success parse.
     */
    private boolean parseProperties(Properties properties) {
        JSONLogger jsonLogger = new JSONLogger(AppManagerDrmLog.FUNC_ID,
                AppManagerDrmLog.LOG_ID_DRMPROPS_PARSED,
                AppManagerDrmLog.LOG_ID_EXCEPTION_JSON);
        try {
            // drm.appType
            String appType = properties.getProperty(PROPERTY_DRM_APPTYPE, "");
            if (!"DRM".equals(appType)) {
                MLog.i(AppManagerDrmLog.FUNC_ID, AppManagerDrmLog.LOG_ID_DRMPROPS_INVALID_APPTYPE);
                return false;
            }
            jsonLogger.logJson(PROPERTY_DRM_APPTYPE, appType);

            // drm.appsDRM
            JSONObject appsDRM = new JSONObject(properties.getProperty(PROPERTY_DRM_APPSDRM, ""));
            JSONArray grantList = appsDRM.getJSONArray(JSON_GRANTLIST);
            mAppsDRMGrantList = parseGrandList(grantList);
            jsonLogger.logJson(PROPERTY_DRM_APPSDRM, grantList);

            // drm.registration
            JSONObject registration = new JSONObject(properties.getProperty(PROPERTY_DRM_REGISTRATION, ""));
            mRegistrationStage = registration.isNull(JSON_STAGE) ? null : registration.getString(JSON_STAGE);
            jsonLogger.logJson(PROPERTY_DRM_REGISTRATION, registration);

            // drm.registrationExempt
            JSONObject registrationExempt = new JSONObject(properties.getProperty(PROPERTY_DRM_REGISTRATION_EXEMPT, ""));

            JSONArray registrationExemptAppId = registrationExempt.getJSONArray(JSON_APPIDENTIFIER);
            mRegistrationExemptAppId = parseAppIdentifierList(registrationExemptAppId);
            jsonLogger.logJson(PROPERTY_DRM_REGISTRATION_EXEMPT, registrationExempt);

            // drm.rstExempt

            String rstExemptProp = properties.getProperty(PROPERTY_DRM_RST_EXEMPT);
            if (rstExemptProp != null) {
                JSONObject rstExempt = new JSONObject(rstExemptProp);
                if (!rstExempt.isNull(JSON_APPIDENTIFIER)) {
                    JSONArray rstExemptAppId = rstExempt.getJSONArray(JSON_APPIDENTIFIER);
                    mRstExemptAppId = parseAppIdentifierList(rstExemptAppId);
                } else {
                    mRstExemptAppId = new ArrayList<>();
                }
                jsonLogger.logJson(PROPERTY_DRM_RST_EXEMPT, rstExempt);
            }
            else {
                mRstExemptAppId = new ArrayList<>();
            }

            return true;
        }
        catch (Throwable e) {
            MLog.w(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRMPROPS_PARSE_PROPERTIES_ERROR,
                    Objects.toString(e.getMessage()));
        }

        return false;
    }

    /**
     * Parse json and build grandList
     *
     * @param grantList in JSON format
     * @return parsed grandList object
     * @throws JSONException
     */
    private List<GrantInfo> parseGrandList(JSONArray grantList) throws JSONException {
        List<GrantInfo> list = new LinkedList<GrantInfo>();

        for (int i = 0; i < grantList.length(); ++i) {
            JSONObject appDRM = grantList.getJSONObject(i);
            GrantInfo info = new GrantInfo(appDRM);
            list.add(info);
        }

        return list;
    }

    /**
     * Parse json and build registrationExempt, rstExempt appIdentifier
     *
     * @param appIdentifier in JSON format
     * @return parsed appIdentifier object
     * @throws JSONException
     */
    private ArrayList<String> parseAppIdentifierList(JSONArray appIdentifier) throws JSONException {
        ArrayList<String> list = new ArrayList<String>();

        for (int i = 0; i < appIdentifier.length(); ++i) {
            list.add(appIdentifier.get(i).toString());
        }
        return list;
    }

    /**
     * Constructor
     *
     * Created only by static function "create"
     */
    private DRMProperties() { }

    /**
     * drm.registration.stage property
     *
     * @return drm.registration.stage
     */
    public String registrationStage() {
        return mRegistrationStage;
    }

    public String registrationToJsonString() {
        try {
            return new JSONObject().put(JSON_STAGE, mRegistrationStage).toString();
        } catch (JSONException e) {
            MLog.w(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_EXCEPTION_JSON, Objects.toString(e.getMessage()));
        }
        return null;
    }

    /**
     * drm.registrationExempt.appIdentifer property
     *
     * @return drm.registrationExempt.appIdentifer
     */
    public ArrayList<String> registrationExemptAppIdentifier() {
        return new ArrayList<String>(mRegistrationExemptAppId);
    }

    public String registrationExemptToJsonString() {
        try {
            return new JSONObject().put(JSON_APPIDENTIFIER, mRegistrationExemptAppId).toString();
        } catch (JSONException e) {
            MLog.w(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_EXCEPTION_JSON, Objects.toString(e.getMessage()));
        }
        return null;
    }

    /**
     * drm.rstExempt.appIdentifer property
     *
     * @return drm.rstExempt.appIdentifer
     */
    public ArrayList<String> rstExemptAppIdentifier() {
        return new ArrayList<String>(mRstExemptAppId);
    }

    /**
     * Return sequence of applications ordered by launching
     *
     * @return applications LinkedHashSet in order they should be launched
     */
    public LinkedHashSet<String> launchingSequence() {
        return new LinkedHashSet<String>(mStartSequence);
    }

    /**
     * Find GrandInfo by appId
     *
     * @param appIdentifier
     * @return grandInfo
     */
    public GrantInfo appsDRMGrantInfo(String appIdentifier) {
        if (appIdentifier == null || appIdentifier.isEmpty()) {
            MLog.w(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRMPROPS_GET_APPSDRM_GRANDINFO_BAD_ARG);
            return null;
        }

        for (GrantInfo info : mAppsDRMGrantList) {
            if (appIdentifier.equals(info.appIdentifier)) {
                return info;
            }
        }

        MLog.i(AppManagerDrmLog.FUNC_ID,
                AppManagerDrmLog.LOG_ID_DRMPROPS_GET_APPSDRM_GRANDINFO_NOT_FOUND,
                appIdentifier);
        return null;
    }
}
