package com.fca.uconnect.loader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fca.uconnect.loader.PersistFileManagerLoader;
import android.content.Context;
import static com.fca.uconnect.loader.LoaderConstants.*;
import android.content.ServiceConnection;
import java.lang.reflect.Field;
import com.fca.uconnect.loader.BaseLoader;
import android.os.IBinder;

/**
 * Tests for PersistFileManagerLoader class The name of the function is
 * defined as MRL-12933_UT_YYY_NNN 12933 - The unit number (Tests for
 * PersistFileManagerLoader class) YYY - The index number NNN - The original
 * name of function
 *
 * @author Oleksandr Nikitin
 * @created 09.25.2019
 */
class PersistFileManagerLoaderTest {
    @Test
    void MRL_12933_UT_001_test_createManager() {
        PersistFileManagerLoader persistFileManagerLoader = new PersistFileManagerLoader(
            PERSIST_FILE_MANAGER_NAME,
            PKG_FCA_PERSIST_FILE_SERVICE,
            CLS_FCA_PERSIST_FILE_SERVICE);
        persistFileManagerLoader.createManager("managerName");
    }

    @Test
    void MRL_12933_UT_001_test_createServiceConnection() {
        PersistFileManagerLoader persistFileManagerLoader = new PersistFileManagerLoader(
            PERSIST_FILE_MANAGER_NAME,
            PKG_FCA_PERSIST_FILE_SERVICE,
            CLS_FCA_PERSIST_FILE_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        persistFileManagerLoader.getManager(PERSIST_FILE_MANAGER_NAME, iLoaderCallback, context);
        ServiceConnection serviceConnection = persistFileManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        serviceConnection.onServiceDisconnected(null);
        persistFileManagerLoader.getManager(PERSIST_FILE_MANAGER_NAME, iLoaderCallback, context);
    }

}