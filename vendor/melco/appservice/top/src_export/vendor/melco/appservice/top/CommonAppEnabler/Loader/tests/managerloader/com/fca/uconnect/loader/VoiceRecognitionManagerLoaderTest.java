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

class VoiceRecognitionManagerLoaderTest {
    @Test
    void MRL_57051_UT_001_test_createManager() {
        VoiceRecognitionManagerLoader voiceRecognitionManagerLoader =
                new VoiceRecognitionManagerLoader(SETTINGS_MANAGER_NAME,
                PKG_FCA_SETTINGS_SERVICE, CLS_FCA_SETTINGS_SERVICE);
        voiceRecognitionManagerLoader.createManager("managerName");
    }

    @Test
    void MRL_57051_UT_002_test_createServiceConnection() {
        VoiceRecognitionManagerLoader voiceRecognitionManagerLoader =
                new VoiceRecognitionManagerLoader(SETTINGS_MANAGER_NAME,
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
        voiceRecognitionManagerLoader.getManager(SETTINGS_MANAGER_NAME,
                iLoaderCallback, context);
        ServiceConnection serviceConnection = voiceRecognitionManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        serviceConnection.onServiceDisconnected(null);
        voiceRecognitionManagerLoader.getManager(SETTINGS_MANAGER_NAME, iLoaderCallback, context);
    }

    @Test
    void MRL_57051_UT_003_test_getManager() {
        VoiceRecognitionManagerLoader voiceRecognitionManagerLoader =
                new VoiceRecognitionManagerLoader(SETTINGS_MANAGER_NAME,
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
        ServiceConnection serviceConnection = voiceRecognitionManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        voiceRecognitionManagerLoader.getManager(SETTINGS_MANAGER_NAME, iLoaderCallback, context);
    }
}
