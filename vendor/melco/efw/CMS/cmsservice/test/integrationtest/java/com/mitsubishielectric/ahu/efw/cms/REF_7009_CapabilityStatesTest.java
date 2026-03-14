/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.NOTIFY_CHANGED_CAPABILITY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISPOSING;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.STANDBY;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

public class REF_7009_CapabilityStatesTest extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl mCmsBinder;
    private IConnectionManagementServiceListener mListener;

    @Override
    protected void setUp() {
        super.setUp();
        mCmsBinder = getCmsBinder();
        mListener = Mockito.mock(IConnectionManagementServiceListener.class);
        mCmsBinder.registerListener(mListener);
    }

    public void testCheckCapabilityStateActive() throws RemoteException {
        DeviceInformation dev = mCmsBinder.createDevice();

        setCapabilityState(dev, CAP_WIFI_CARPLAY, ACTIVE);
        assertEquals(ACTIVE, dev.getCapabilityState(CAP_WIFI_CARPLAY));
    }

    public void testCheckCapabilityStateStandby() throws RemoteException {
        DeviceInformation dev = mCmsBinder.createDevice();

        setCapabilityState(dev, CAP_WIFI_CARPLAY, STANDBY);
        assertEquals(STANDBY, dev.getCapabilityState(CAP_WIFI_CARPLAY));
    }

    public void testCheckCapabilityStateDisposing() throws RemoteException {
        DeviceInformation dev = mCmsBinder.createDevice();

        setCapabilityState(dev, CAP_WIFI_CARPLAY, DISPOSING);
        assertEquals(DISPOSING, dev.getCapabilityState(CAP_WIFI_CARPLAY));
    }

    public void testCheckCapabilityStateDisactive() throws RemoteException {
        DeviceInformation dev = mCmsBinder.createDevice();

        setCapabilityState(dev, CAP_WIFI_CARPLAY, DISACTIVE);
        assertEquals(DISACTIVE, dev.getCapabilityState(CAP_WIFI_CARPLAY));
    }

    public void testCheckAllCapStatesForOneDevice() throws RemoteException {
        DeviceInformation dev = mCmsBinder.createDevice();

        setCapabilityState(dev, CAP_WIFI_ANDROIDAUTO, ACTIVE);
        assertEquals(ACTIVE, dev.getCapabilityState(CAP_WIFI_ANDROIDAUTO));

        setCapabilityState(dev, CAP_WIFI_ANDROIDAUTO, STANDBY);
        assertEquals(STANDBY, dev.getCapabilityState(CAP_WIFI_ANDROIDAUTO));

        setCapabilityState(dev, CAP_WIFI_ANDROIDAUTO, DISPOSING);
        assertEquals(DISPOSING, dev.getCapabilityState(CAP_WIFI_ANDROIDAUTO));

        setCapabilityState(dev, CAP_WIFI_ANDROIDAUTO, DISACTIVE);
        assertEquals(DISACTIVE, dev.getCapabilityState(CAP_WIFI_ANDROIDAUTO));
    }

    private void setCapabilityState(DeviceInformation dev, String cap, int state)
            throws RemoteException {

        mCmsBinder.setCapability(dev.getId(), cap);
        mCmsBinder.setCapabilityState(dev.getId(), cap, state);

        Mockito.verify(mListener, Mockito.timeout(100))
                .changedDeviceStatus(dev.getId(), NOTIFY_CHANGED_CAPABILITY, dev);
    }
}
