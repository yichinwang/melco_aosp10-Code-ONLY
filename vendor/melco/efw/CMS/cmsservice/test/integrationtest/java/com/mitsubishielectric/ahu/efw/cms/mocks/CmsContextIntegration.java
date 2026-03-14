package com.mitsubishielectric.ahu.efw.cms.mocks;

import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.os.IBinder;
import android.support.annotation.NonNull;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.CountryCodeRecord;
import com.mitsubishielectric.ahu.efw.cms.CountryCodeTableProvider;
import com.mitsubishielectric.ahu.efw.cms.IDeviceStorage;
import com.mitsubishielectric.ahu.efw.cms.service.EventReceiver;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class CmsContextIntegration extends ConnectionManagementService {

    private final Map<String, String> mSystemProperties = new TreeMap<>();
    private final List<SystemPropertyListener> mSystemPropListeners = new ArrayList<>();

    private final SharedPreferences mSharedPreferences = new CmsContext.SharedPrefs();
    private final Map<String, Object> mSystemServices = new HashMap<>();
    private final Map<String, Boolean> mPermissions = new HashMap<>();
    private final Map<IntentFilter, BroadcastReceiver> mReceivers = new HashMap<>();

    private final ExecutorService mExecutorService = Executors.newSingleThreadExecutor();

    private ExtSrvManager mExtSrvManager;
    private VehiclePowerServiceManager mVpsManager;
    private VehicleConfigManager mVehicleConfigManager;
    private AssetManager mAssetManager;
    private Properties mWirelessConfigProperties;
    private boolean mFileExist = false;
    private CountryCodeTableProvider mCountryCodeTableProvider = null;

    @Override
    public Object getSystemService(String name) {
        Object result = mSystemServices.get(name);
        if (result == null) {
            throw new IllegalArgumentException("Unknown service: " + name + ", please setup mock");
        }
        return result;
    }

    public void setSystemService(String name, Object object) {
        mSystemServices.put(name, object);
    }

    @NonNull
    @Override
    protected IDeviceStorage createSqlDeviceStorage() {
        return new MockDeviceStorage();
    }

    @Override
    public void setSystemProperty(@NonNull String key, String val) {
        String prev = mSystemProperties.put(key, val);
        if (!TextUtils.equals(val, prev)) {
            mSystemPropListeners.forEach(c -> c.onChanged(key, val, prev));
        }
    }

    @Override
    public String getSystemProperty(@NonNull String key) {
        return mSystemProperties.get(key);
    }

    // only for tests
    public void subscribeSystemProperties(@NonNull SystemPropertyListener l) {
        mSystemPropListeners.add(l);
    }

    public void unsubscribeSystemProperties(@NonNull SystemPropertyListener l) {
        mSystemPropListeners.remove(l);
    }

    @NonNull
    @Override
    public SharedPreferences getSharedPreferences() {
        return mSharedPreferences;
    }

    // wrap original behavior

    public void setExtSrvManager(ExtSrvManager extSrvManager) {
        mExtSrvManager = extSrvManager;
    }

    @NonNull
    @Override
    protected ExtSrvManager getExtSrvMngFromBinder(IBinder binder) {
        if (mExtSrvManager == null) {
            throw new UnsupportedOperationException("Please init ExtSrvManager from test");
        }
        return mExtSrvManager;
    }

    public void setVpsManger(VehiclePowerServiceManager vpsManager) {
        mVpsManager = vpsManager;
    }

    @NonNull
    @Override
    protected VehiclePowerServiceManager getVpsFromBinder(IBinder binder) {
        if (mVpsManager == null) {
            throw new UnsupportedOperationException("Please init VPS manager from test");
        }
        return mVpsManager;
    }

    public void setVehicleConfigManager(VehicleConfigManager vehicleConfigManager) {
        mVehicleConfigManager = vehicleConfigManager;
    }

    @NonNull
    @Override
    protected VehicleConfigManager getVehicleConfigService() {
        if (mVehicleConfigManager == null) {
            throw new UnsupportedOperationException("Please init VCS manager from test");
        }
        return mVehicleConfigManager;
    }

    public void setOriginalCountryCodeTable(CountryCodeTableProvider provider) {
        mCountryCodeTableProvider = provider;
    }

    @NonNull
    @Override
    public CountryCodeTableProvider getOriginalCountryCodeTable() {
        return mCountryCodeTableProvider == null
                ? getCountryCodeTableProvider() : mCountryCodeTableProvider;
    }

    @NonNull
    @Override
    public CountryCodeTableProvider getCountryCodeTableProvider() {
        CountryCodeTableProvider result = null;
        ArrayList<CountryCodeRecord> records = new ArrayList<>();
        records.add(new CountryCodeRecord(0, "00", 2, 1, 0,0));
        records.add(new CountryCodeRecord(1, "ru", 5, 6, 0,0));
        records.add(new CountryCodeRecord(2, "jp", 0, 0, 0,0));
        records.add(new CountryCodeRecord(3, "en", -1, -1, -1,-1));
        try {
            result = new CountryCodeTableProviderMock(records);
        } catch (IOException e) {
            throw new IllegalStateException("Unexpected error");
        }
        return result;
    }

    public void setAssetManager(AssetManager assetManager) {
        mAssetManager = assetManager;
    }

    @Override
    public AssetManager getAssets() {
        if (mAssetManager == null) {
            throw new UnsupportedOperationException("Please init AssetManager from test");
        }
        return mAssetManager;
    }

    public Map<IntentFilter, BroadcastReceiver> getReceivers() {
        return mReceivers;
    }

    @Override
    public boolean registerReceiver(EventReceiver receiver, IntentFilter filter) {
        mReceivers.put(filter, receiver);
        return true;
    }

    @Override
    public boolean registerReceiver(BroadcastReceiver receiver,
            IntentFilter filter, String accessMelcoServices, Object o) {
        mReceivers.put(filter, receiver);
        return true;
    }

    @Override
    public boolean registerReceiverAsUser(BroadcastReceiver receiver, Object all,
            IntentFilter filter, Object o, Object o1) {
        mReceivers.put(filter, receiver);
        return true;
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

    public void notifyReceivers(Intent i) {
        mExecutorService.submit(
                () -> mReceivers.entrySet()
                        .stream()
                        .filter(e -> e.getKey().hasAction(i.getAction()))
                        .forEach(e -> e.getValue().onReceive(this, i))
        );
    }

    public void setFileExist(boolean fileExist) {
        mFileExist = fileExist;
    }

    @Override
    public boolean checkFileExists(@NonNull String path) {
        return mFileExist;
    }

    @Override
    public void enforceCallingOrSelfPermission(@NonNull String permission,
            @NonNull String message) {
        Boolean grantedPermission = mPermissions.get(permission);
        if (grantedPermission != null && !grantedPermission) {
            throw new SecurityException(message);
        }
    }

    public void setAccessPermission(@NonNull String permission, boolean granted) {
        mPermissions.put(permission, granted);
    }
}
