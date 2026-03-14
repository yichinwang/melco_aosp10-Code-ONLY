/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.keyinstall;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.powermock.api.mockito.PowerMockito.doReturn;
import static org.powermock.api.mockito.PowerMockito.spy;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.keyinstall.NativeKeyInstallHelper")
public class NativeKeyInstallHelperTest {
    @Before
    public void setUp() {
        spy(NativeKeyInstallHelper.class);
    }

    @Test
    public void getKeyBlob() throws Exception {
        byte[] KEY_BLOB = "blob".getBytes();

        doReturn(KEY_BLOB).when(NativeKeyInstallHelper.class, "nativeGetKeyBlob", anyString());

        assertArrayEquals(KEY_BLOB, NativeKeyInstallHelper.getKeyBlob("package-name"));
    }

    @Test
    public void getInstalledKeysStatus() throws Exception {
        long INSTALLED_KEYS_STATUS = 3;

        doReturn(INSTALLED_KEYS_STATUS)
                .when(NativeKeyInstallHelper.class, "nativeGetInstalledKeysStatus");

        assertEquals(INSTALLED_KEYS_STATUS, NativeKeyInstallHelper.getInstalledKeysStatus());
    }
}
