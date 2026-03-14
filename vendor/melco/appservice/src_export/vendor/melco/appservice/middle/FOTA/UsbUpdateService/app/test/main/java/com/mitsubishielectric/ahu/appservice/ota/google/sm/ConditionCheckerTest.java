package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateArbiter;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.google.usb.UpdateSettings;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.api.mockito.PowerMockito;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({
        UpdateSettings.class,
        MelcoPL.class
})
public class ConditionCheckerTest {

    @Mock private USBAbstractSM mockUSBAbstractSM;
    @Mock private Context mockContext;
    @Mock private OuterFacade mockOuterFacade;
    @Mock private UpdateArbiter mockUpdateArbiter;
    @Mock private PackageInfoHelper mockPackageInfoHelper;

    private ConditionChecker conditionChecker;

    @Before
    public void setUp(){
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.mockStatic(UpdateSettings.class);
        when(mockUSBAbstractSM.getFacade()).thenReturn(mockOuterFacade);
        when(mockOuterFacade.getPackageInfoHelper()).thenReturn(mockPackageInfoHelper);
        conditionChecker = new ConditionChecker(mockUSBAbstractSM, mockContext);
    }

    @Test
    public void preconditionCheck_isFOTAUpdateLockedTrue() {

        when(mockUSBAbstractSM.getFacade()).thenReturn(mockOuterFacade);
        when(mockOuterFacade.getUpdateArbiter()).thenReturn(mockUpdateArbiter);
        when(mockUpdateArbiter.isFOTAUpdateLocked()).thenReturn(true);
        conditionChecker.preconditionCheck();
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_PRECONDITION_CHECK_UPDATE_NOT_ALLOWED);
    }

    @Test
    public void preconditionCheck_checkSelfPermission() {
        when(mockContext.checkSelfPermission(Mockito.anyString())).thenReturn(1);
        when(mockUSBAbstractSM.getFacade()).thenReturn(mockOuterFacade);
        when(mockOuterFacade.getUpdateArbiter()).thenReturn(mockUpdateArbiter);
        when(mockUpdateArbiter.isFOTAUpdateLocked()).thenReturn(true);
        conditionChecker.preconditionCheck();
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_PRECONDITION_CHECK_UPDATE_NOT_ALLOWED);
    }

    @Test
    public void preconditionCheck_resultTrue() {
        when(mockUSBAbstractSM.getFacade()).thenReturn(mockOuterFacade);
        when(mockOuterFacade.getUpdateArbiter()).thenReturn(mockUpdateArbiter);
        when(mockUpdateArbiter.isFOTAUpdateLocked()).thenReturn(false);
        conditionChecker.preconditionCheck();
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_PRECONDITION_CHECK_UPDATE_ALLOWED);
    }

    @Test
    public void isEnoughFreeSpace_ResultFalse() {
        conditionChecker.isEnoughFreeSpace("path");
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_NOT_ENOUGH_FREE_SPACE_AVAILABLE);
    }

    @Test
    public void isEnoughFreeSpace_ResultTrue() {
        PowerMockito.when(MelcoPL.isSDWLPackageSizeAcceptable(Mockito.anyByte())).thenReturn(true);
        PowerMockito.when(MelcoPL.isEnoughFreeSpaceAvailable()).thenReturn(true);
        conditionChecker.isEnoughFreeSpace("path");
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_ENOUGH_FREE_SPACE_AVAILABLE);
    }

    @Test
    public void isMediaMounted() {
        when(mockUSBAbstractSM.getPathToUSBUpdateFile()).thenReturn("path");
        conditionChecker.isMediaMounted();
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_USB_MEDIA_IS_MOUNTED);
    }

    @Test
    public void isMediaMounted_FalseCondition() {
        conditionChecker.isMediaMounted();
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_USB_MEDIA_IS_UNMOUNTED);
    }

    @Test
    public void isAutoUpdateEnabled() {
        PowerMockito.when(MelcoPL.isAutoUpdateEnabled()).thenReturn(true);
        conditionChecker.isAutoUpdateEnabled();
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_AUTO_UPDATE_IS_ENABLED);
    }

    @Test
    public void isAutoUpdateEnabled_FalseCondition() {
        conditionChecker.isAutoUpdateEnabled();
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_AUTO_UPDATE_IS_NOT_ENABLED);
    }

    @Test
    public void isMCPUnpacked() {
        when(mockPackageInfoHelper.isMCPUunpacked()).thenReturn(true);
        conditionChecker.isMCPUunpacked();
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_MCPU_IS_UNPACKED);
    }

    @Test
    public void isMCPUnpacked_FalseCondition() {
        conditionChecker.isMCPUunpacked();
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_MCPU_IS_NOT_UNPACKED);
    }

    @Test
    public void isVCPUnpacked() {
        when(mockPackageInfoHelper.isVCPUunpacked()).thenReturn(true);
        conditionChecker.isVCPUunpacked();
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_VCPU_IS_UNPACKED);
    }

    @Test
    public void isVCPUnpacked_UseLDT_true() {
        when(mockPackageInfoHelper.isVCPUunpacked()).thenReturn(true);
        PowerMockito.when(UpdateSettings.getUseLDT()).thenReturn(true);
        conditionChecker.isVCPUunpacked();
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_VCPU_IS_UNPACKED);
    }

    @Test
    public void isVCPUnpacked_FalseCondition() {
        conditionChecker.isVCPUunpacked();
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_VCPU_IS_NOT_UNPACKED);
    }
}