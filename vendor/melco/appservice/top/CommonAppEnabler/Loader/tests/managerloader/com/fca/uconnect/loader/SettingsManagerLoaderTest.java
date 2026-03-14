/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.loader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import android.content.Context;
import static com.fca.uconnect.loader.LoaderConstants.*;
import android.content.ServiceConnection;
import java.lang.reflect.Field;
import com.fca.uconnect.loader.BaseLoader;
import android.os.IBinder;

class SettingsManagerLoaderTest {
    @Test
    void MRL_57051_UT_001_test_createManager() {
        SettingsManagerLoader settingsManagerLoader =
                new SettingsManagerLoader(SETTINGS_MANAGER_NAME,
                PKG_FCA_SETTINGS_SERVICE, CLS_FCA_SETTINGS_SERVICE);
        settingsManagerLoader.createManager("managerName");
    }

    @Test
    void MRL_57051_UT_002_test_createServiceConnection() {
        SettingsManagerLoader settingsManagerLoader =
                new SettingsManagerLoader(SETTINGS_MANAGER_NAME,
                PKG_FCA_SETTINGS_SERVICE, CLS_FCA_SETTINGS_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        settingsManagerLoader.getManager(SETTINGS_MANAGER_NAME,
                iLoaderCallback, context);
        ServiceConnection serviceConnection = settingsManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        serviceConnection.onServiceDisconnected(null);
        settingsManagerLoader.getManager(SETTINGS_MANAGER_NAME, iLoaderCallback, context);
    }

    @Test
    void MRL_57051_UT_003_test_getManager() {
        SettingsManagerLoader settingsManagerLoader =
                new SettingsManagerLoader(SETTINGS_MANAGER_NAME,
                PKG_FCA_SETTINGS_SERVICE, CLS_FCA_SETTINGS_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        ServiceConnection serviceConnection = settingsManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        settingsManagerLoader.getManager(SETTINGS_MANAGER_NAME, iLoaderCallback, context);
    }
}
