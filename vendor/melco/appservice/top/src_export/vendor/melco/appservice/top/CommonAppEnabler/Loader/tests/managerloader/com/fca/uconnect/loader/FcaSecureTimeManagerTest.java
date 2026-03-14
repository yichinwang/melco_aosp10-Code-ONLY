package com.fca.uconnect.loader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fca.uconnect.loader.FcaSecureTimeManagerLoader;
import android.content.Context;
import static com.fca.uconnect.loader.LoaderConstants.*;
import android.content.ServiceConnection;
import java.lang.reflect.Field;
import com.fca.uconnect.loader.BaseLoader;
import android.os.IBinder;

/**
 * Tests for FcaSecureTimeManagerLoader class The name of the function is
 * defined as MRL-10505_UT_YYY_NNN 10505 - The unit number (Tests for
 * FcaSecureTimeManagerLoader class) YYY - The index number NNN - The original
 * name of function
 *
 * @author Oleksandr Nikitin
 * @created 08.28.2019
 */
class FcaSecureTimeManagerLoaderTest {
    @Test
    void MRL_10505_UT_001_test_createManager() {
        FcaSecureTimeManagerLoader secureService = new FcaSecureTimeManagerLoader(FCA_SECURE_TIME_MANAGER_NAME,
                PKG_FCA_SECURE_TIME_SERVICE, CLS_FCA_SECURE_TIME_SERVICE);
        secureService.createManager("managerName");
    }

    @Test
    void MRL_10505_UT_001_test_createServiceConnection() {
        FcaSecureTimeManagerLoader secureService = new FcaSecureTimeManagerLoader(FCA_SECURE_TIME_MANAGER_NAME,
                PKG_FCA_SECURE_TIME_SERVICE, CLS_FCA_SECURE_TIME_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        secureService.getManager(FCA_SECURE_TIME_MANAGER_NAME, iLoaderCallback, context);
        ServiceConnection serviceConnection = secureService.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        serviceConnection.onServiceDisconnected(null);
        secureService.getManager(FCA_SECURE_TIME_MANAGER_NAME, iLoaderCallback, context);
    }

}