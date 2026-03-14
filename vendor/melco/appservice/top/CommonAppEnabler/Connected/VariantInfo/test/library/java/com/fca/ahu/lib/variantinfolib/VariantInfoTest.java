/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.variantinfolib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Binder;
import android.os.RemoteException;

import com.fca.ahu.lib.variantinfolib.VariantInfo;
import com.fca.uconnect.managers.IVariantInfo;
import com.fca.uconnect.managers.IVariantInfo.FcaFOTAStateChange;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaFOTAStateChange;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaVariantInfoService;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Set;
import java.util.HashSet;

@RunWith(PowerMockRunner.class)
@PrepareForTest(Binder.class)
public class VariantInfoTest {

    // 2 = EBOM (PNET)
    private final int EBOM = 2;
    private final int RETURN_ZERO = 0;

    private final String BASE_DISPLAY = "Base Display";
    private final String EMPTY_STRING = "";
    private final String SOME_STRING = "string";
    private final String CALLBACK_LIST_FIELD_NAME = "mFcaFOTACallbackList";

    @Mock private IFcaVariantInfoService mIFcaVariantInfoServiceMock;
    @Mock private FcaFOTAStateChange mFcaFOTAStateChangeMock;

    @Captor ArgumentCaptor<IFcaFOTAStateChange> mIFcaFOTAStateChangeCaptor;

    private VariantInfo mVariantInfo;

    private class FcaFOTAStateChangeImpl implements IVariantInfo.FcaFOTAStateChange {
        @Override
        public void onFOTAStateChanged(int state) {}
    }

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        mVariantInfo = new VariantInfo(mIFcaVariantInfoServiceMock);
    }

    @Test
    public void REF_8409_UT_001_VariantInfoConstructor() {
        assertNotNull(new VariantInfo(mIFcaVariantInfoServiceMock));
    }

    @Test
    public void REF_8409_UT_002_getManagerVersion() {
        assertEquals(mVariantInfo.getManagerVersion(), IVariantInfo.version);
    }

    @Test
    public void REF_8409_UT_003_getCANArchitectureType() throws Exception {
        when(mIFcaVariantInfoServiceMock.getCANArchitectureType()).thenReturn(
                IVariantInfo.VALUE_CAN_TYPE_CORE_PNET);
        assertEquals(mVariantInfo.getCANArchitectureType(), IVariantInfo.VALUE_CAN_TYPE_CORE_PNET);
    }

    @Test
    public void REF_8409_UT_004_getCANArchitectureTypeThrowPropertyNotSupported()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).
                getCANArchitectureType();
        assertEquals(mVariantInfo.getCANArchitectureType(), RETURN_ZERO);
    }

    @Test
    public void REF_8409_UT_005_getAvailableECUs() throws Exception {
        String[] expectedResult = {IVariantInfo.PTS, IVariantInfo.OCM, IVariantInfo.TGWM};
        when(mIFcaVariantInfoServiceMock.getAvailableECUs()).thenReturn(expectedResult);
        assertEquals(mVariantInfo.getAvailableECUs(), expectedResult);
    }

    @Test
    public void REF_8409_UT_006_getAvailableECUsThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).getAvailableECUs();
        assertEquals(mVariantInfo.getAvailableECUs(), new String[] {});
    }

    @Test
    public void REF_8409_UT_007_getDisplayVariant() throws Exception {
        when(mIFcaVariantInfoServiceMock.getDisplayVariant()).thenReturn(BASE_DISPLAY);
        assertEquals(mVariantInfo.getDisplayVariant(), BASE_DISPLAY);
    }

    @Test
    public void REF_8409_UT_008_getDisplayVariantThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).getDisplayVariant();
        assertEquals(mVariantInfo.getDisplayVariant(), EMPTY_STRING);
    }

    @Test
    public void REF_8409_UT_009_getECallPhoneNumber() throws Exception {
        when(mIFcaVariantInfoServiceMock.getECallPhoneNumber()).thenReturn(SOME_STRING);
        assertEquals(mVariantInfo.getECallPhoneNumber(), SOME_STRING);
    }

    @Test
    public void REF_8409_UT_010_getECallPhoneNumberThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).getECallPhoneNumber();
        assertEquals(mVariantInfo.getECallPhoneNumber(), EMPTY_STRING);
    }

    @Test
    public void REF_8409_UT_011_getHUPartNumber() throws Exception {
        when(mIFcaVariantInfoServiceMock.getHUPartNumber(EBOM)).thenReturn(SOME_STRING);
        assertEquals(mVariantInfo.getHUPartNumber(EBOM), SOME_STRING);
    }

    @Test
    public void REF_8409_UT_012_getHUPartNumberThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).getHUPartNumber(EBOM);
        assertEquals(mVariantInfo.getHUPartNumber(EBOM), EMPTY_STRING);
    }

    @Test
    public void REF_8409_UT_013_getHUserialNumber() throws Exception {
        when(mIFcaVariantInfoServiceMock.getHUSerialNumber()).thenReturn(SOME_STRING);
        assertEquals(mVariantInfo.getHUserialNumber(), SOME_STRING);
    }

    @Test
    public void REF_8409_UT_014_getHUserialNumberThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).getHUSerialNumber();
        assertEquals(mVariantInfo.getHUserialNumber(), EMPTY_STRING);
    }

    @Test
    public void REF_8409_UT_015_getOSVersion() throws Exception {
        when(mIFcaVariantInfoServiceMock.getOSVersion()).thenReturn(SOME_STRING);
        assertEquals(mVariantInfo.getOSVersion(), SOME_STRING);
    }

    @Test
    public void REF_8409_UT_016_getOSVersionThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).getOSVersion();
        assertEquals(mVariantInfo.getOSVersion(), EMPTY_STRING);
    }

    @Test
    public void REF_8409_UT_017_getPlatformVariant() throws Exception {
        when(mIFcaVariantInfoServiceMock.getPlatformVariant()).thenReturn(SOME_STRING);
        assertEquals(mVariantInfo.getPlatformVariant(), SOME_STRING);
    }

    @Test
    public void REF_8409_UT_018_getPlatformVariantThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).getPlatformVariant();
        assertEquals(mVariantInfo.getPlatformVariant(), EMPTY_STRING);
    }

    @Test
    public void REF_8409_UT_019_getPlatformVersion() throws Exception {
        when(mIFcaVariantInfoServiceMock.getPlatformVersion()).thenReturn(SOME_STRING);
        assertEquals(mVariantInfo.getPlatformVersion(), SOME_STRING);
    }

    @Test
    public void REF_8409_UT_020_getPlatformVersionThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).getPlatformVersion();
        assertEquals(mVariantInfo.getPlatformVersion(), EMPTY_STRING);
    }

    @Test
    public void REF_8409_UT_021_getSWBranch() throws Exception {
        when(mIFcaVariantInfoServiceMock.getSWBranch()).thenReturn(SOME_STRING);
        assertEquals(mVariantInfo.getSWBranch(), SOME_STRING);
    }

    @Test
    public void REF_8409_UT_022_getSWBranchThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).getSWBranch();
        assertEquals(mVariantInfo.getSWBranch(), EMPTY_STRING);
    }

    @Test
    public void REF_8409_UT_023_getTBMPresent() throws Exception {
        when(mIFcaVariantInfoServiceMock.getTBMPresent()).thenReturn(IVariantInfo.VALUE_STATE_OFF);
        assertEquals(mVariantInfo.getTBMPresent(), IVariantInfo.VALUE_STATE_OFF);
    }

    @Test
    public void REF_8409_UT_024_getTBMPresentThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).getTBMPresent();
        assertEquals(mVariantInfo.getTBMPresent(), RETURN_ZERO);
    }

    @Test
    public void REF_8409_UT_025_getGPSPresent() throws Exception {
        when(mIFcaVariantInfoServiceMock.getGPSPresent()).thenReturn(IVariantInfo.VALUE_STATE_ON);
        assertEquals(mVariantInfo.getGPSPresent(), IVariantInfo.VALUE_STATE_ON);
    }

    @Test
    public void REF_8409_UT_026_getGPSPresentThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).getGPSPresent();
        assertEquals(mVariantInfo.getGPSPresent(), RETURN_ZERO);
    }

    @Test
    public void REF_8409_UT_027_getVIN() throws Exception {
        when(mIFcaVariantInfoServiceMock.getVIN()).thenReturn(SOME_STRING);
        assertEquals(mVariantInfo.getVIN(), SOME_STRING);
    }

    @Test
    public void REF_8409_UT_028_getVINThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).getVIN();
        assertEquals(mVariantInfo.getVIN(), EMPTY_STRING);
    }

    @Test
    public void REF_8409_UT_029_getFOTAUpdateState() throws Exception {
        when(mIFcaVariantInfoServiceMock.getFOTAUpdateState()).thenReturn(
                IVariantInfo.VALUE_FOTA_STATE_UPDATE_SUCCESSFUL);
        assertEquals(mVariantInfo.getFOTAUpdateState(),
                IVariantInfo.VALUE_FOTA_STATE_UPDATE_SUCCESSFUL);
    }

    @Test
    public void REF_8409_UT_030_getFOTAUpdateStateThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).getFOTAUpdateState();
        assertEquals(mVariantInfo.getFOTAUpdateState(), RETURN_ZERO);
    }

    @Test
    public void REF_8409_UT_031_isNavPresent() throws Exception {
        when(mIFcaVariantInfoServiceMock.isNavPresent()).thenReturn(true);
        assertEquals(mVariantInfo.isNavPresent(), true);
    }

    @Test
    public void REF_8409_UT_032_isNavPresentThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).isNavPresent();
        assertEquals(mVariantInfo.isNavPresent(), false);
    }

    @Test
    public void REF_8409_UT_033_playTone() throws Exception {
        when(mIFcaVariantInfoServiceMock.playTone(IVariantInfo.VALUE_TONE_SYSTEM_NORMAL)).
                thenReturn(true);
        assertEquals(mVariantInfo.playTone(IVariantInfo.VALUE_TONE_SYSTEM_NORMAL), true);
    }

    @Test
    public void REF_8409_UT_034_playToneThrowPropertyNotSupported() throws Exception {
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).
                playTone(IVariantInfo.VALUE_TONE_SYSTEM_NORMAL);
        assertEquals(mVariantInfo.playTone(IVariantInfo.VALUE_TONE_SYSTEM_NORMAL), false);
    }

    @Test
    public void REF_8409_UT_035_registerFOTAStateChange() throws Exception {
        FcaFOTAStateChangeImpl fcaFOTAStateChange = new FcaFOTAStateChangeImpl();
        when(mIFcaVariantInfoServiceMock.registerFOTAStateChange(any())).thenReturn(true);
        assertEquals(mVariantInfo.registerFOTAStateChange(fcaFOTAStateChange), true);
    }

    @Test
    public void REF_8409_UT_036_registerFOTAStateChangeCallbackNull() throws Exception {;
        assertEquals(mVariantInfo.registerFOTAStateChange(null), false);
    }

    @Test
    public void REF_8409_UT_037_registerFOTAStateChangeThrowPropertyNotSupported()
            throws Exception {
        FcaFOTAStateChangeImpl fcaFOTAStateChange = new FcaFOTAStateChangeImpl();
        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).
                registerFOTAStateChange(any());
        assertEquals(mVariantInfo.registerFOTAStateChange(fcaFOTAStateChange), false);
    }

    @Test
    public void REF_8409_UT_038_registerFOTAStateChangeListNotEmpty() throws Exception {
        FcaFOTAStateChangeImpl fcaFOTAStateChange = new FcaFOTAStateChangeImpl();

        Set<IVariantInfo.FcaFOTAStateChange> fcaFOTACallbackList = new HashSet<>();
        fcaFOTACallbackList.add(fcaFOTAStateChange);
        Whitebox.setInternalState(mVariantInfo, CALLBACK_LIST_FIELD_NAME, fcaFOTACallbackList);

        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).
                registerFOTAStateChange(any());

        assertEquals(mVariantInfo.registerFOTAStateChange(fcaFOTAStateChange), false);
    }

    @Test
    public void REF_8409_UT_039_registerFOTAStateChangeRegisterFalse() throws Exception {
        FcaFOTAStateChangeImpl fcaFOTAStateChange = new FcaFOTAStateChangeImpl();
        when(mIFcaVariantInfoServiceMock.registerFOTAStateChange(any())).thenReturn(false);
        assertEquals(mVariantInfo.registerFOTAStateChange(fcaFOTAStateChange), false);
    }

    @Test
    public void REF_8409_UT_040_unregisterFOTAStateChange() throws Exception {
        FcaFOTAStateChangeImpl fcaFOTAStateChange = new FcaFOTAStateChangeImpl();

        when(mIFcaVariantInfoServiceMock.registerFOTAStateChange(any())).thenReturn(true);
        mVariantInfo.registerFOTAStateChange(fcaFOTAStateChange);

        when(mIFcaVariantInfoServiceMock.unregisterFOTAStateChange(any())).thenReturn(true);
        assertEquals(mVariantInfo.unregisterFOTAStateChange(fcaFOTAStateChange), true);
    }

    @Test
    public void REF_8409_UT_041_unregisterFOTAStateChangeCallbackNull() throws Exception {
        assertEquals(mVariantInfo.unregisterFOTAStateChange(null), false);
    }

    @Test
    public void REF_8409_UT_042_unregisterFOTAStateChangeListEmpty() throws Exception {
        FcaFOTAStateChangeImpl fcaFOTAStateChange = new FcaFOTAStateChangeImpl();
        assertEquals(mVariantInfo.unregisterFOTAStateChange(fcaFOTAStateChange), false);
    }

    @Test
    public void REF_8409_UT_043_unregisterFOTAStateChangeThrowPropertyNotSupported()
            throws Exception {
        FcaFOTAStateChangeImpl fcaFOTAStateChange = new FcaFOTAStateChangeImpl();

        when(mIFcaVariantInfoServiceMock.registerFOTAStateChange(any())).thenReturn(true);
        mVariantInfo.registerFOTAStateChange(fcaFOTAStateChange);

        doThrow(RemoteException.class).when(mIFcaVariantInfoServiceMock).
                unregisterFOTAStateChange(any());
        assertEquals(mVariantInfo.unregisterFOTAStateChange(fcaFOTAStateChange), false);
    }

    @Test
    public void REF_8409_UT_044_unregisterFOTAStateChange_CallbackRemoveButListNotEmpty()
            throws Exception {
        FcaFOTAStateChangeImpl fcaFOTAStateChange = new FcaFOTAStateChangeImpl();
        FcaFOTAStateChangeImpl fcaFOTAStateChange2 = new FcaFOTAStateChangeImpl();

        Set<IVariantInfo.FcaFOTAStateChange> fcaFOTACallbackList = new HashSet<>();
        fcaFOTACallbackList.add(fcaFOTAStateChange);
        fcaFOTACallbackList.add(fcaFOTAStateChange2);
        Whitebox.setInternalState(mVariantInfo, CALLBACK_LIST_FIELD_NAME, fcaFOTACallbackList);

        assertEquals(mVariantInfo.unregisterFOTAStateChange(fcaFOTAStateChange), true);
    }

    @Test
    public void REF_8409_UT_045_onFOTAStateChanged() throws Exception {
        when(mIFcaVariantInfoServiceMock.registerFOTAStateChange(any())).thenReturn(true);
        mVariantInfo.registerFOTAStateChange(mFcaFOTAStateChangeMock);
        verify(mIFcaVariantInfoServiceMock).
                registerFOTAStateChange(mIFcaFOTAStateChangeCaptor.capture());
        IFcaFOTAStateChange callback = mIFcaFOTAStateChangeCaptor.getValue();

        int state = 0;

        callback.onFOTAStateChanged(state);

        verify(mFcaFOTAStateChangeMock).onFOTAStateChanged(state);
    }
}
