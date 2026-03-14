package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContextIntegration;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.VpsManagerRepr;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

public abstract class BaseOnAppStartIntegrationTest extends BaseIntegrationTest {

    @Override
    protected void setUp() {
        super.setUp();
        configApp();
        callOnStartCommand();
        callOnAppStart();
    }

    protected void configApp() {

    }

    protected void callOnStartCommand() {
        CmsContextIntegration cmsContext = getCmsContext();

        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        doAnswer(i -> mock(IBinder.class)).when(bundle).getBinder(Const.ESM_SERVICE);
        doAnswer(i -> bundle).when(intent).getExtras();

        cmsContext.onStartCommand(intent, 0, 0);
    }

    protected void callOnAppStart() {
        VpsManagerRepr vps = getVpsManager();
        IVehiclePowerServiceListener listener = vps.getRegisteredService(Const.CMS_SERVICE);
        try {
            listener.onAppStart();
        } catch (RemoteException e) {
            fail("Unexpected RemoteException");
        }
    }

    protected ConnectionManagementServiceImpl getCmsBinder() {
        IBinder service = getExtSrvManager().getService(Const.CMS_SERVICE);
        assertTrue(service instanceof ConnectionManagementServiceImpl);
        return (ConnectionManagementServiceImpl)service;
    }
}
