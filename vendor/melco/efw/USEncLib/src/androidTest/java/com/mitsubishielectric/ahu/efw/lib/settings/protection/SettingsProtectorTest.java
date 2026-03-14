/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.settings.protection.test;

import static android.content.Context.BIND_AUTO_CREATE;
import static org.junit.Assert.*;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.support.test.InstrumentationRegistry;
import android.support.test.runner.AndroidJUnit4;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.settings.protection.SettingsProtector;
import junit.framework.Assert;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SettingsProtectorTest {
    private static String TAG = "SettingsProtectorTest";
    private static final Context mContext = InstrumentationRegistry.getTargetContext();

    private static SettingsProtector mProtector;

    @BeforeClass
    public static void setup() {
        connectToEsm();
    }

    @AfterClass
    public static void tearDown() {}

    @Test
    public void wrapUnwrapNormalFlow() throws Exception {
        String data = "Secret config";
        byte[] protectedData = mProtector.wrap(data.getBytes());
        byte[] decryptedData = mProtector.unwrap(protectedData);
        assertEquals(data, new String(decryptedData));
    }

    @Test
    public void wrapUnwrapCorruptProtected() throws Exception {
        String data = "Secret config";
        byte[] protectedData = mProtector.wrap(data.getBytes());
        for (int i = 0; i < protectedData.length; i++) {
            try {
                byte[] corrupt = new byte[protectedData.length];
                System.arraycopy(protectedData, 0, corrupt, 0, protectedData.length);
                corrupt[i] = ((protectedData[i] == 0) ? (byte) 1 : 0);
                mProtector.unwrap(corrupt);
                Assert.fail("Exception should be thrown");
            } catch (SettingsProtector.UserSettingsProtectorException ignored) {
            }
        }
    }

    private static void connectToEsm() {
        ServiceConnection serviceConnection;
        Intent intent = new Intent();
        intent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);

        serviceConnection =
                new ServiceConnection() {
                    public void onServiceConnected(ComponentName name, IBinder binder) {
                        if (binder == null) {
                            return;
                        }
                        ExtSrvManager.setBinder(binder);
                        Log.i(TAG, "Connected to ESM");
                        connectToKeyMasterWrapperService();
                    }

                    public void onServiceDisconnected(ComponentName name) {}
                };
        mContext.bindService(intent, serviceConnection, BIND_AUTO_CREATE);
    }

    private static void connectToKeyMasterWrapperService() {
        IBinder binder = ExtSrvManager.getInstance().getService(Const.KEYMASTERWRAPPER_SERVICE);
        if (binder != null) {
            mProtector = new SettingsProtector(binder);
            Log.i(TAG, "Connected to KeyMasterWrapper Service");
        } else {
            Log.e(TAG, "Could not connect to KeyMasterWrapper Service");
        }
    }
}
