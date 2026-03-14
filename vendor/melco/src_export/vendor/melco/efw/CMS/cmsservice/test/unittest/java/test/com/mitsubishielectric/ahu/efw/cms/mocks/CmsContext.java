package com.mitsubishielectric.ahu.efw.cms.mocks;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.UserHandle;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.CountryCodeRecord;
import com.mitsubishielectric.ahu.efw.cms.CountryCodeTableProvider;
import com.mitsubishielectric.ahu.efw.cms.IDeviceStorage;
import com.mitsubishielectric.ahu.efw.cms.service.EventReceiver;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;

public class CmsContext extends ConnectionManagementService {

    private final Map<String, String> mSystemProperties = new TreeMap<>();
    private final SharedPreferences mPrefs = new SharedPrefs();
    private Properties mWirelessConfigProperties;
    private final Map<String, Boolean> mPermissions = new HashMap<>();

    @Override
    public void sendBroadcastAsUser(Intent intent, UserHandle user, String receiverPermission) {
    }

    @NonNull
    public EventReceiver getEventReceiver() {
        return super.getEventReceiver();
    }

    @NonNull
    @Override
    public CountryCodeTableProvider getOriginalCountryCodeTable() {
        ArrayList<CountryCodeRecord> records = new ArrayList<>();
        records.add(new CountryCodeRecord(0, "00", 2, 1, 1, 1));
        records.add(new CountryCodeRecord(1, "ru", 5, 6, 0,0));
        records.add(new CountryCodeRecord(2, "jp", 0, 0, 0,0));
        records.add(new CountryCodeRecord(3, "en", -1, -1, -1,-1));
        return getCcFromList(records);
    }

    public CountryCodeTableProvider getCountryCodeTableProvider() {
        ArrayList<CountryCodeRecord> records = new ArrayList<>();
        records.add(new CountryCodeRecord(0, "00", 2, 1, 1 ,1));
        records.add(new CountryCodeRecord(1, "ru", 5, 6, 0,0));
        records.add(new CountryCodeRecord(2, "jp", 0, 0, 0,0));
        records.add(new CountryCodeRecord(3, "en", -1, -1, -1,-1));
        return getCcFromList(records);
    }

    private CountryCodeTableProvider getCcFromList(ArrayList<CountryCodeRecord> records) {
        CountryCodeTableProvider result = null;
        result = new CountryCodeTableProvider(null) {
            @NonNull
            @Override
            public List<CountryCodeRecord> readTable() {
                return records;
            }
            @Override
            public CountryCodeRecord readRecord(byte id) {
                return records.stream().filter(ccr -> ccr.getId() == Byte.toUnsignedInt(id))
                        .findFirst()
                        .orElse(null);
            }
        };
        return result;
    }

    @NonNull
    @Override
    protected IDeviceStorage createSqlDeviceStorage() {
        return new MockDeviceStorage();
    }

    @Override
    public void setSystemProperty(@NonNull String key, String val) {
        mSystemProperties.put(key, val);
    }

    @Override
    public String getSystemProperty(@NonNull String key) {
        return mSystemProperties.get(key);
    }

    @NonNull
    @Override
    public SharedPreferences getSharedPreferences() {
        return mPrefs;
    }

    @Override
    @NonNull
    public List<String> getWirelessConfig(@NonNull String key) {
        Objects.requireNonNull(key);
        if (mWirelessConfigProperties == null || mWirelessConfigProperties.isEmpty()) {
            mWirelessConfigProperties = CmsUtils.loadWirelessConfigProperties(this.getResources(),
                    CmsUtils.WIRELESS_MODE_CONFIG_RESOURCE,
                    "test/unittest/java/data/data/vendor/cms/wirelessmodeconfig.properties");
        }
        String propertySet = mWirelessConfigProperties.getProperty(key);
        List<String> result = new ArrayList<>();
        if (propertySet != null) {
            result = Arrays.asList(propertySet.split("\\s*,\\s*"));
        }
        return result;
    }

    public void setWirelessConfig(@NonNull String key, @NonNull String value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        if (mWirelessConfigProperties == null || mWirelessConfigProperties.isEmpty()) {
            mWirelessConfigProperties = CmsUtils.loadWirelessConfigProperties(this.getResources(),
                    CmsUtils.WIRELESS_MODE_CONFIG_RESOURCE,
                    "test/unittest/java/data/data/vendor/cms/wirelessmodeconfig.properties");
        }
        mWirelessConfigProperties.setProperty(key, value);
    }

    @Override
    public void enforceCallingOrSelfPermission(@NonNull String permission,
            @NonNull String message) {
        Boolean grantedPermission = mPermissions.get(permission);
        if (grantedPermission != null && !grantedPermission) {
            throw new SecurityException(message);
        }
    }

    public void setAccessPermission(String permission, boolean granted) {
        mPermissions.put(permission, granted);
    }

    public static class SharedPrefs implements SharedPreferences {

        private Map<String, Object> mPrefs = new HashMap<>();

        @Override
        public Map<String, ?> getAll() {
            return mPrefs;
        }

        public <T> T get(String key, Object defaultValue) {
            Object result = mPrefs.get(key);
            if (result == null) {
                result = defaultValue;
            }
            return (T)result;
        }

        @Override
        public String getString(String s, String s1) {
            return get(s, s1);
        }

        @Override
        public Set<String> getStringSet(String s, Set<String> set) {
            return get(s, set);
        }

        @Override
        public int getInt(String s, int i) {
            return get(s, i);
        }

        @Override
        public long getLong(String s, long l) {
            return get(s, l);
        }

        @Override
        public float getFloat(String s, float v) {
            return get(s, v);
        }

        @Override
        public boolean getBoolean(String s, boolean b) {
            return get(s, b);
        }

        @Override
        public boolean contains(String s) {
            return mPrefs.containsKey(s);
        }

        @Override
        public Editor edit() {

            return new Editor() {
                private Map<String, Object> mModified = new HashMap<>();
                private boolean mClear = false;
                @Override
                public Editor putString(String s, String s1) {
                    mModified.put(s, s1);
                    return this;
                }

                @Override
                public Editor putStringSet(String s, Set<String> set) {
                    mModified.put(s, set);
                    return this;
                }

                @Override
                public Editor putInt(String s, int i) {
                    mModified.put(s, i);
                    return this;
                }

                @Override
                public Editor putLong(String s, long l) {
                    mModified.put(s, l);
                    return this;
                }

                @Override
                public Editor putFloat(String s, float v) {
                    mModified.put(s, v);
                    return this;
                }

                @Override
                public Editor putBoolean(String s, boolean b) {
                    mModified.put(s, b);
                    return this;
                }

                @Override
                public Editor remove(String s) {
                    mModified.put(s, this);
                    return this;
                }

                @Override
                public Editor clear() {
                    mClear = true;
                    return this;
                }

                @Override
                public boolean commit() {
                    return true;
                }

                @Override
                public void apply() {
                    Map<String, Object> mapToWriteToDisk = SharedPrefs.this.mPrefs;

                    if (mClear) {
                        if (!SharedPrefs.this.mPrefs.isEmpty()) {
                            mapToWriteToDisk.clear();
                        }
                        mClear = false;
                    }

                    for (Map.Entry<String, Object> e : mModified.entrySet()) {
                        String k = e.getKey();
                        Object v = e.getValue();
                        // "this" is the magic value for a removal mutation. In addition,
                        // setting a value to "null" for a given key is specified to be
                        // equivalent to calling remove on that key.
                        if (v == this || v == null) {
                            if (!mapToWriteToDisk.containsKey(k)) {
                                continue;
                            }
                            mapToWriteToDisk.remove(k);
                        } else {
                            if (mapToWriteToDisk.containsKey(k)) {
                                Object existingValue = mapToWriteToDisk.get(k);
                                if (existingValue != null && existingValue.equals(v)) {
                                    continue;
                                }
                            }
                            mapToWriteToDisk.put(k, v);
                        }
                    }

                    mModified.clear();
                }
            };
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(
                OnSharedPreferenceChangeListener onSharedPreferenceChangeListener) {

        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(
                OnSharedPreferenceChangeListener onSharedPreferenceChangeListener) {

        }
    }
}
