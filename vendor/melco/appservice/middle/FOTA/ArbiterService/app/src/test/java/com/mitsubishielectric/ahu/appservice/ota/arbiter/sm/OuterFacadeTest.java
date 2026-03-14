package com.mitsubishielectric.ahu.appservice.ota.arbiter.sm;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.install.InstallationController;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.ism.ISMController;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertNotNull;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.verifyNew;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
        "android.hardware.boot.V1_0.IBootControl",
        "android.os.Binder"
})
@PrepareForTest({
        OuterFacade.class
})
public class OuterFacadeTest {
    @Mock ArbiterAbstractSM mockAbstractSM;

    private OuterFacade mOuterFacade;

    @Before
    public void setUp() {
        mOuterFacade = new OuterFacade(mock(Context.class), mockAbstractSM);
    }

    @Test
    public void getIsmController() throws Exception {
        whenNew(ISMController.class).withAnyArguments().thenReturn(mock(ISMController.class));
        assertNotNull(mOuterFacade.getIsmController());
        verifyNew(ISMController.class);
    }

    @Test
    public void getIsmController_existing() throws Exception {
        whenNew(ISMController.class).withAnyArguments().thenReturn(mock(ISMController.class));
        assertNotNull(mOuterFacade.getInitializer().initIsmControllerIfNeeded());
        assertNotNull(mOuterFacade.getIsmController());
        verifyNew(ISMController.class);
    }

    @Test
    public void getUSBController() throws Exception {
        whenNew(USBController.class).withAnyArguments().thenReturn(mock(USBController.class));
        assertNotNull(mOuterFacade.getUSBontroller());
        verifyNew(USBController.class);
    }

    @Test
    public void getUSBController_existing() throws Exception {
        whenNew(USBController.class).withAnyArguments().thenReturn(mock(USBController.class));
        assertNotNull(mOuterFacade.getInitializer().initUSBListenersControllerIfNeeded());
        assertNotNull(mOuterFacade.getUSBontroller());
        verifyNew(USBController.class);
    }

    @Test
    public void getInstallationController() throws Exception {
        whenNew(InstallationController.class).withAnyArguments().thenReturn(mock(InstallationController.class));
        assertNotNull(mOuterFacade.getInstallationController());
        verifyNew(InstallationController.class);
    }

    @Test
    public void getInstallationController_existing() throws Exception {
        whenNew(InstallationController.class).withAnyArguments().thenReturn(mock(InstallationController.class));
        assertNotNull(mOuterFacade.getInitializer().initInstallationControllerIfNeeded());
        assertNotNull(mOuterFacade.getInstallationController());
        verifyNew(InstallationController.class);
    }

}
