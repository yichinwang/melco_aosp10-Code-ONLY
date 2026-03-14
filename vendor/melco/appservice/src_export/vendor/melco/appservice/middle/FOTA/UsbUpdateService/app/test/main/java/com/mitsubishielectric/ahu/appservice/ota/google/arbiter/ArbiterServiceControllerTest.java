package com.mitsubishielectric.ahu.appservice.ota.google.arbiter;

import android.content.ComponentName;
import android.content.ContentInsertHandler;
import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.IInstallationRequestApprovalListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.IUSBListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.google.sm.USBAbstractSM;

import static org.mockito.Mockito.*;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({
        MelcoPL.class,
        Binder.class,
        IUSBListener.class,
        IInstallationRequestApprovalListener.class,
        ArbiterServiceController.class
})
public class ArbiterServiceControllerTest {

    @Mock private USBAbstractSM mockUsbAbstractSM;
    @Mock private ArbiterServiceController.OTAInstallationRequestApprovalListener mockOtaInstallationRequestApprovalListener;
    @Mock private ArbiterServiceController.USBAttachListener mockUsbAttachListener;
    @Mock private IBinder mockIBinder;

    private ArbiterServiceController arbiterServiceController;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Binder.class);
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.mockStatic(IUSBListener.class);
        PowerMockito.mockStatic(IInstallationRequestApprovalListener.class);
        arbiterServiceController = new ArbiterServiceController(mockUsbAbstractSM);
    }

    @Test
    public void installationRequest() throws Exception {
        PowerMockito.whenNew(ArbiterServiceController.OTAInstallationRequestApprovalListener.class).withAnyArguments().thenReturn(mockOtaInstallationRequestApprovalListener);
        PowerMockito.when(MelcoPL.installationRequest(UPDATE_TYPE.USB_SYSTEM, mockOtaInstallationRequestApprovalListener)).thenReturn(true);
        arbiterServiceController.installationRequest();
    }

    @Test
    public void installationRequest_falseCondition() throws Exception {
        PowerMockito.whenNew(ArbiterServiceController.OTAInstallationRequestApprovalListener.class).withAnyArguments().thenReturn(mockOtaInstallationRequestApprovalListener);
        PowerMockito.when(MelcoPL.installationRequest(UPDATE_TYPE.USB_SYSTEM, mockOtaInstallationRequestApprovalListener)).thenReturn(false);
        arbiterServiceController.installationRequest();
    }

    @Test
    public void onServiceConnected() throws Exception {
        PowerMockito.whenNew(ArbiterServiceController.USBAttachListener.class).withAnyArguments().thenReturn(mockUsbAttachListener);
        arbiterServiceController.onServiceConnected(new ComponentName("test", "test"), mockIBinder);
    }

    @Test
    public void installationFinished() {
        arbiterServiceController.installationFinished();
    }

    @Test
    public void onServiceDisconnected() {
        arbiterServiceController.onServiceDisconnected(new ComponentName(anyString(), anyString()));
    }

    @RunWith(PowerMockRunner.class)
    @SuppressStaticInitializationFor({
            "com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
    @PrepareForTest({
            ArbiterServiceController.class,
            ArbiterServiceController.OTAInstallationRequestApprovalListener.class,
            MelcoPL.class,
            Binder.class
    })
    public static class OTAInstallationRequestApprovalListenerTest{

        private ArbiterServiceController arbiterServiceController;
        private ArbiterServiceController.OTAInstallationRequestApprovalListener otaInstallationRequestApprovalListener;
        @Mock private USBAbstractSM mockUsbAbstractSM;

        @Before
        public void setUp() throws Exception {
            MockitoAnnotations.initMocks(this);
            PowerMockito.mockStatic(Binder.class);
            PowerMockito.mockStatic(MelcoPL.class);
            arbiterServiceController = new ArbiterServiceController(mockUsbAbstractSM);
            PowerMockito.whenNew(ArbiterServiceController.OTAInstallationRequestApprovalListener.class).withAnyArguments().thenReturn(otaInstallationRequestApprovalListener);
            otaInstallationRequestApprovalListener = new ArbiterServiceController.OTAInstallationRequestApprovalListener(arbiterServiceController);
        }

        @Test
        public void onRequestGranted() throws RemoteException {
            otaInstallationRequestApprovalListener.onRequestGranted();
        }
    }
}