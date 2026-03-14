/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerdrm;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.stream.Collectors;

public class DrmPropertiesBuilder {

    static abstract class DrmPropertiesEntry {

        private Map<String, Object> mData = new HashMap<>();

        protected void add(String key, Object value) {
            mData.put(key, value);
        }

        protected Object get(String key) {
            return mData.get(key);
        }

        protected void remove(String key) {
            mData.remove(key);
        }

        public void clear() {
            mData.clear();
        }

        public abstract String propertyName();

        public String value() {
            return new JSONObject(mData).toString();
        }

    }

    static abstract class DrmPropertiesAppIdListEntry extends DrmPropertiesEntry {

        public DrmPropertiesAppIdListEntry addAppIdentifier(Object identifier) {
            List<Object> list = (List) get(DRMProperties.JSON_APPIDENTIFIER);

            if (list == null) {
                list = new ArrayList<>();
                add(DRMProperties.JSON_APPIDENTIFIER, list);
            }
            list.add(identifier);

            return this;
        }

        public DrmPropertiesAppIdListEntry setAppIdentifierList(Object list) {
            add(DRMProperties.JSON_APPIDENTIFIER, list);

            return this;
        }

        public DrmPropertiesAppIdListEntry emptyList() {
            List<Object> list = (List) get(DRMProperties.JSON_APPIDENTIFIER);

            if (list == null) {
                list = new ArrayList<>();
                add(DRMProperties.JSON_APPIDENTIFIER, list);
            } else {
                list.clear();
            }

            return this;
        }

    }

    /** drm.registration */
    static class Registration extends DrmPropertiesEntry {
        private static final String JSON_BASIC_REG_EXPIRY_TS = "basicRegExpiryTs";

        public Object getStage() {
            return get(DRMProperties.JSON_STAGE);
        }

        public Object getBasicRegExpiryTs() {
            return get(JSON_BASIC_REG_EXPIRY_TS);
        }

        public Registration setStage(Object stage) {
            add(DRMProperties.JSON_STAGE, stage);
            return this;
        }

        public Registration setBasicRegExpiryTs(Object basicRegExpiryTs) {
            add(JSON_BASIC_REG_EXPIRY_TS, basicRegExpiryTs);
            return this;
        }

        @Override
        public String propertyName() {
            return DRMProperties.PROPERTY_DRM_REGISTRATION;
        }

    }

    /** drm.firmwareversion */
    public static class FirmwareVersion extends DrmPropertiesEntry {

        private static final String PROPERTY_FIRMWAREVERSION = "drm.firmwareversion";

        private Object mFirmwareVersion;

        public Object getFirmwareVersion() {
            return mFirmwareVersion;
        }

        public FirmwareVersion setFirmwareVersion(Object firmwareVersion) {
            mFirmwareVersion = firmwareVersion;
            return this;
        }

        @Override
        public String propertyName() {
            return PROPERTY_FIRMWAREVERSION;
        }

        @Override
        public String value() {
            return mFirmwareVersion == null ? "" : mFirmwareVersion.toString();
        }

    }

    /** grantList[i] */
    public static class GrantListEntry {
        private Map<String, Object> mData = new HashMap<>();

        Map<String, Object> getData() {
            return mData;
        }

        public Object getFileName() {
            return mData.get(DRMProperties.JSON_FILENAME);
        }

        public GrantListEntry setFileName(Object fileName) {
            mData.put(DRMProperties.JSON_FILENAME, fileName);
            return this;
        }

        public GrantListEntry removeFileName() {
            mData.remove(DRMProperties.JSON_FILENAME);
            return this;
        }

        public Object getContentId() {
            return mData.get(DRMProperties.JSON_CONTENTID);
        }

        public GrantListEntry setContentId(Object contentId) {
            mData.put(DRMProperties.JSON_CONTENTID, contentId);
            return this;
        }

        public GrantListEntry removeContentId() {
            mData.remove(DRMProperties.JSON_CONTENTID);
            return this;
        }

        public Object getVersion() {
            return mData.get(DRMProperties.JSON_VERSION);
        }

        public GrantListEntry setVersion(Object version) {
            mData.put(DRMProperties.JSON_VERSION, version);
            return this;
        }

        public GrantListEntry removeVersion() {
            mData.remove(DRMProperties.JSON_VERSION);
            return this;
        }

        public Object getAppIdentifier() {
            return mData.get(DRMProperties.JSON_APPIDENTIFIER);
        }

        public GrantListEntry setAppIdentifier(Object appIdentifier) {
            mData.put(DRMProperties.JSON_APPIDENTIFIER, appIdentifier);
            return this;
        }

        public GrantListEntry removeAppIdentifier() {
            mData.remove(DRMProperties.JSON_APPIDENTIFIER);
            return this;
        }

        public Object getFileLength() {
            return mData.get(DRMProperties.JSON_FILELENGTH);
        }

        public GrantListEntry setFileLength(Object fileLength) {
            mData.put(DRMProperties.JSON_FILELENGTH, fileLength);
            return this;
        }

        public GrantListEntry removeFileLength() {
            mData.remove(DRMProperties.JSON_FILELENGTH);
            return this;
        }

        public Object getFileChecksum() {
            return mData.get(DRMProperties.JSON_FILECHECKSUM);
        }

        public GrantListEntry setFileChecksum(Object fileChecksum) {
            mData.put(DRMProperties.JSON_FILECHECKSUM, fileChecksum);
            return this;
        }

        public GrantListEntry removeFileChecksum() {
            mData.remove(DRMProperties.JSON_FILECHECKSUM);
            return this;
        }

        public Object getAppLauncherMask() {
            return mData.get(DRMProperties.JSON_APPLAUNCHERMASK);
        }

        public GrantListEntry setAppLauncherMask(Object appLauncherMask) {
            mData.put(DRMProperties.JSON_APPLAUNCHERMASK, appLauncherMask);
            return this;
        }

        public GrantListEntry removeAppLauncherMask() {
            mData.remove(DRMProperties.JSON_APPLAUNCHERMASK);
            return this;
        }

        public Object getInstallerType() {
            return mData.get(DRMProperties.JSON_INSTALLERTYPE);
        }

        public GrantListEntry setInstallerType(Object installerType) {
            mData.put(DRMProperties.JSON_INSTALLERTYPE, installerType);
            return this;
        }

        public GrantListEntry removeInstallerType() {
            mData.remove(DRMProperties.JSON_INSTALLERTYPE);
            return this;
        }

        public Object getAccountDN() {
            return mData.containsKey(DRMProperties.JSON_ACCOUNTDN) ?
                    mData.get(DRMProperties.JSON_ACCOUNTDN) : (String) null;
        }

        public GrantListEntry setAccountDN(Object accountDN) {
            mData.put(DRMProperties.JSON_ACCOUNTDN, accountDN);
            return this;
        }

        public GrantListEntry removeAccountDn() {
            mData.remove(DRMProperties.JSON_ACCOUNTDN);
            return this;
        }

        public Object getExpiryTs() {
            return mData.get(DRMProperties.JSON_EXPIRYTS);
        }

        public GrantListEntry setExpiryTs(Object expiryTs) {
            mData.put(DRMProperties.JSON_EXPIRYTS, expiryTs);
            return this;
        }

        public GrantListEntry removeExpiryTs() {
            mData.remove(DRMProperties.JSON_EXPIRYTS);
            return this;
        }

        public Object getFeatureMask() {
            return mData.get(DRMProperties.JSON_FEATUREMASK);
        }

        public GrantListEntry setFeatureMask(Object featureMask) {
            mData.put(DRMProperties.JSON_FEATUREMASK, featureMask);
            return this;
        }

        public GrantListEntry removeFeatureMask() {
            mData.remove(DRMProperties.JSON_FEATUREMASK);
            return this;
        }

        public GrantListEntry setEmptyExpiryTimeSpan() {
            mData.put(DRMProperties.JSON_EXPIRYTIMESPAN, new ArrayList<Object>());
            return this;
        }

        public GrantListEntry removeExpiryTimeSpan() {
            mData.remove(DRMProperties.JSON_EXPIRYTIMESPAN);
            return this;
        }

        public Object getExpiryTimeSpanBegin() {
            Map<String, Object> expiryTimeSpan =
                    (HashMap) mData.get(DRMProperties.JSON_EXPIRYTIMESPAN);

            if (expiryTimeSpan == null) {
                return null;
            }

            return expiryTimeSpan.get(DRMProperties.JSON_EXPIRYTIMESPAN_BEGIN);
        }

        public GrantListEntry setExpiryTimeSpanBegin(Object expiryTimeSpanBegin) {
            Map<String, Object> expiryTimeSpan =
                    (HashMap) mData.get(DRMProperties.JSON_EXPIRYTIMESPAN);

            if (expiryTimeSpan == null) {
                expiryTimeSpan = new HashMap<>();
                mData.put(DRMProperties.JSON_EXPIRYTIMESPAN, expiryTimeSpan);
            }
            expiryTimeSpan.put(DRMProperties.JSON_EXPIRYTIMESPAN_BEGIN, expiryTimeSpanBegin);

            return this;
        }

        public GrantListEntry removeExpiryTimeSpanBegin() {
            Map<String, Object> expiryTimeSpan =
                    (HashMap) mData.get(DRMProperties.JSON_EXPIRYTIMESPAN);

            if (expiryTimeSpan != null) {
                expiryTimeSpan.remove(DRMProperties.JSON_EXPIRYTIMESPAN_BEGIN);
            }

            return this;
        }

        public Object getExpiryTimeSpanEnd() {
            Map<String, Object> expiryTimeSpan =
                    (HashMap) mData.get(DRMProperties.JSON_EXPIRYTIMESPAN);

            if (expiryTimeSpan == null) {
                return null;
            }

            return expiryTimeSpan.get(DRMProperties.JSON_EXPIRYTIMESPAN_END);
        }

        public GrantListEntry setExpiryTimeSpanEnd(Object expiryTimeSpanEnd) {
            Map<String, Object> expiryTimeSpan =
                    (HashMap) mData.get(DRMProperties.JSON_EXPIRYTIMESPAN);

            if (expiryTimeSpan == null) {
                expiryTimeSpan = new HashMap<>();
                mData.put(DRMProperties.JSON_EXPIRYTIMESPAN, expiryTimeSpan);
            }
            expiryTimeSpan.put(DRMProperties.JSON_EXPIRYTIMESPAN_END, expiryTimeSpanEnd);

            return this;
        }

        public GrantListEntry removeExpiryTimeSpanEnd() {
            Map<String, Object> expiryTimeSpan =
                    (HashMap) mData.get(DRMProperties.JSON_EXPIRYTIMESPAN);

            if (expiryTimeSpan != null) {
                expiryTimeSpan.remove(DRMProperties.JSON_EXPIRYTIMESPAN_END);
            }

            return this;
        }

        public Object getEmailID() {
            return mData.get(DRMProperties.JSON_EMAILID);
        }

        public GrantListEntry setEmailID(Object emailID) {
            mData.put(DRMProperties.JSON_EMAILID, emailID);
            return this;
        }

        public GrantListEntry removeEmailID() {
            mData.remove(DRMProperties.JSON_EMAILID);
            return this;
        }

        public Object getAppStartSequence() {
            return mData.get(DRMProperties.JSON_APPSTARTSEQUENCE);
        }

        public GrantListEntry setAppStartSequence(Object appStartSequence) {
            mData.put(DRMProperties.JSON_APPSTARTSEQUENCE, appStartSequence);
            return this;
        }

        public GrantListEntry removeAppStartSequence() {
            mData.remove(DRMProperties.JSON_APPSTARTSEQUENCE);
            return this;
        }

    }

    /** drm.appsDRM */
    public static class AppsDrm extends DrmPropertiesEntry {

        public AppsDrm addGrantListEntry(GrantListEntry entry) {
            List<Map<String, Object>> grantList = (List) get(DRMProperties.JSON_GRANTLIST);

            if (grantList == null) {
                grantList = new ArrayList<>();
                add(DRMProperties.JSON_GRANTLIST, grantList);
            }
            grantList.add(entry.getData());

            return this;
        }

        public AppsDrm emptyGrantList() {
            List<Map<String, Object>> grantList = (List) get(DRMProperties.JSON_GRANTLIST);

            if (grantList == null) {
                grantList = new ArrayList<>();
                add(DRMProperties.JSON_GRANTLIST, grantList);
            } else {
                grantList.clear();
            }

            return this;
        }

        @Override
        public String propertyName() {
            return DRMProperties.PROPERTY_DRM_APPSDRM;
        }

    }

    /** drm.registrationExempt */
    public static class RegistrationExempt extends DrmPropertiesAppIdListEntry {

        @Override
        public String propertyName() {
            return DRMProperties.PROPERTY_DRM_REGISTRATION_EXEMPT;
        }

    }

    /** drm.rstExempt */
    public static class RstExempt extends DrmPropertiesAppIdListEntry {

        @Override
        public String propertyName() {
            return DRMProperties.PROPERTY_DRM_RST_EXEMPT;
        }

    }

    /** drm.appType */
    public static class AppType extends DrmPropertiesEntry {

        private Object mAppType;

        public Object getAppType() {
            return mAppType;
        }

        public AppType setAppType(Object appType) {
            mAppType = appType;
            return this;
        }

        @Override
        public String propertyName() {
            return DRMProperties.PROPERTY_DRM_APPTYPE;
        }

        @Override
        public String value() {
            return mAppType == null ? "" : mAppType.toString();
        }

    }

    private List<DrmPropertiesEntry> mEntries = new ArrayList<>();

    public DrmPropertiesBuilder addEntry(DrmPropertiesEntry entry) {
        mEntries.add(entry);
        return this;
    }

    public <T extends DrmPropertiesEntry> List<T> getAllMatchingEntries(Class<T> cls) {
        return (List<T>) mEntries.stream()
                .filter(e -> Objects.equals(e.getClass(), cls))
                .collect(Collectors.toList());
    }

    public <T extends DrmPropertiesEntry> T getFirstMatchingEntry(Class<T> cls) {
        return (T) mEntries.stream()
                .filter(e -> Objects.equals(e.getClass(), cls))
                .findFirst().get();
    }

    public DrmPropertiesBuilder removeFirstMatchingEntry(Class<? extends DrmPropertiesEntry> cls) {
        Iterator<DrmPropertiesEntry> iter = mEntries.iterator();
        while (iter.hasNext()) {
            if (iter.next().getClass().equals(cls)) {
                iter.remove();
                break;
            }
        }
        return this;
    }

    public String build() {
        StringBuilder sb = new StringBuilder();

        for (DrmPropertiesEntry entry : mEntries) {
            Properties props = new Properties();
            props.setProperty(entry.propertyName(), entry.value());
            String propsString = props.toString();
            // Remove the first and last curly bracket from the props.toString() result.
            sb.append(propsString.substring(1, propsString.length() - 1)).append("\n");
        }

        return sb.toString();
    }

}
