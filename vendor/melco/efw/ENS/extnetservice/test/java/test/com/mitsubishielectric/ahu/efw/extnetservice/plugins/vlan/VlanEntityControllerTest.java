package com.mitsubishielectric.ahu.efw.extnetservice.plugins.vlan;

import android.os.ParcelUuid;
import android.os.RemoteException;
import java.util.UUID;
import junit.framework.TestCase;

public class VlanEntityControllerTest extends TestCase {
    private final String TEST_STR = "test";
    private final String TEST_VALUE = "value";
    private final ParcelUuid TEST_PUUID = new ParcelUuid(UUID.randomUUID());
    private VlanEntityController mController;

    public void testRequestSetAvailable() throws RemoteException {
        assertTrue(mController.requestSetAvailable(TEST_PUUID, true));
    }

    public void testRequestSetExtraDataKeyNull() throws RemoteException {
        assertFalse(mController.requestSetExtraData(TEST_PUUID, null, TEST_VALUE));
    }

    public void testRequestSetExtraData() throws RemoteException {
        assertTrue(mController.requestSetExtraData(TEST_PUUID, TEST_STR, TEST_VALUE));
    }

    public void testRequestSetFlagNull() throws RemoteException {
        assertFalse(mController.requestSetFlag(TEST_PUUID, null, true));
    }

    public void testRequestSetFlag() throws RemoteException {
        assertTrue(mController.requestSetFlag(TEST_PUUID, TEST_STR, true));
    }

    public void testRequestRemove() throws RemoteException {
        assertTrue(mController.requestRemove(TEST_PUUID));
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mController = new VlanEntityController();
    }
}
