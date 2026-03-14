package com.fca.uconnect.loader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fca.uconnect.loader.VariantInfoLoader;
import android.content.Context;
import static com.fca.uconnect.loader.LoaderConstants.*;
import android.content.ServiceConnection;
import java.lang.reflect.Field;
import com.fca.uconnect.loader.BaseLoader;
import android.os.IBinder;

/**
 * Tests for StatusBarManagerLoader class The name of the function is
 * defined as MRL_14396_UT_YYY_NNN 14396 - The unit number (Tests for
 * StatusBarManagerLoader class) YYY - The index number NNN - The original
 * name of function
 *
 * @author Oleksandr Nikitin
 * @created 09.25.2019
 */
class VariantInfoLoaderTest {
    @Test
    void MRL_14396_UT_001_test_createManager() {
        VariantInfoLoader variantInfoLoader = new VariantInfoLoader(VARIANT_INFO_NAME,
        PKG_FCA_VARIANT_INFO_SERVICE,
        CLS_FCA_VARIANT_INFO_SERVICE);
        variantInfoLoader.createManager("managerName");
    }

    @Test
    void MRL_14396_UT_002_test_createServiceConnection() {
        VariantInfoLoader variantInfoLoader = new VariantInfoLoader(VARIANT_INFO_NAME,
        PKG_FCA_VARIANT_INFO_SERVICE,
        CLS_FCA_VARIANT_INFO_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        variantInfoLoader.getManager(VARIANT_INFO_NAME, iLoaderCallback, context);
        ServiceConnection serviceConnection = variantInfoLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        serviceConnection.onServiceDisconnected(null);
        variantInfoLoader.getManager(VARIANT_INFO_NAME, iLoaderCallback, context);
    }

    @Test
    void MRL_14396_UT_003_test_getManager() {
        VariantInfoLoader variantInfoLoader = new VariantInfoLoader(VARIANT_INFO_NAME,
        PKG_FCA_VARIANT_INFO_SERVICE,
        CLS_FCA_VARIANT_INFO_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        ServiceConnection serviceConnection = variantInfoLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        variantInfoLoader.getManager(VARIANT_INFO_NAME, iLoaderCallback, context);
    }
}
