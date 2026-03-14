package com.fca.uconnect.loader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fca.uconnect.loader.ProfilesManagerLoader;
import android.content.Context;
import static com.fca.uconnect.loader.LoaderConstants.*;
import android.content.ServiceConnection;
import java.lang.reflect.Field;
import com.fca.uconnect.loader.BaseLoader;
import android.os.IBinder;

/**
 * Tests for ProfilesManagerLoader class The name of the function is defined as
 * MRL_17095_UT_YYY_NNN 17095 - The unit number (Tests for ProfilesManagerLoader
 * class) YYY - The index number NNN - The original name of function
 *
 * @author Oleksandr Nikitin
 * @created 12.23.2019
 */
class ProfilesManagerLoaderTest {
    @Test
    void MRL_17095_UT_001_test_createManager() {
        ProfilesManagerLoader profilesManagerLoader = new ProfilesManagerLoader(PROFILES_MANAGER_NAME,
        PKG_FCA_PROFILE_SERVICE,
        CLS_FCA_PROFILE_SERVICE);
        profilesManagerLoader.createManager("managerName");
    }

    @Test
    void MRL_17095_UT_002_test_createServiceConnection() {
        ProfilesManagerLoader profilesManagerLoader = new ProfilesManagerLoader(PROFILES_MANAGER_NAME,
        PKG_FCA_PROFILE_SERVICE,
        CLS_FCA_PROFILE_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        profilesManagerLoader.getManager(VARIANT_INFO_NAME, iLoaderCallback, context);
        ServiceConnection serviceConnection = profilesManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        serviceConnection.onServiceDisconnected(null);
        profilesManagerLoader.getManager(LOCKOUT_MANAGER_NAME, iLoaderCallback, context);
    }

    @Test
    void MRL_17095_UT_003_test_getManager() {
        ProfilesManagerLoader profilesManagerLoader = new ProfilesManagerLoader(PROFILES_MANAGER_NAME,
        PKG_FCA_PROFILE_SERVICE,
        CLS_FCA_PROFILE_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        ServiceConnection serviceConnection = profilesManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        profilesManagerLoader.getManager(PROFILES_MANAGER_NAME, iLoaderCallback, context);
    }
}
