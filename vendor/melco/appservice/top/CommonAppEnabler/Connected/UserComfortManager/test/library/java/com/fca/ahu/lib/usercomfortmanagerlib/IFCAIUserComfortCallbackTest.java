/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.usercomfortmanagerlib;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;

import android.os.Binder;

import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.IFcaUserComfortService;
import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.IFCAIUserComfortCallback;
import com.fca.ahu.lib.usercomfortmanagerlib.UserComfortManager;
import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IUserComfortManager.FCAIUserComfortCallback;
import com.fca.uconnect.managers.IUserComfortManager.LumbarInOutStatus;
import com.fca.uconnect.managers.IUserComfortManager.LumbarUpDownStatus;
import com.fca.uconnect.managers.IUserComfortManager.BolsterBackStatus;
import com.fca.uconnect.managers.IUserComfortManager.BolsterThighStatus;
import com.fca.uconnect.managers.IUserComfortManager.MassageControlStatus;
import com.fca.uconnect.managers.IUserComfortManager.MassageType;
import com.fca.uconnect.managers.IUserComfortManager.MassageIntensity;
import com.fca.uconnect.managers.IUserComfortManager.MassageControl;

import org.junit.Test;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;

// This test is a part of the UserComfortManager unit because it is an anonymous class declared
// inside UserComfortManager. As a result, we do not mock UserComfortManager unit.
@RunWith(PowerMockRunner.class)
@PrepareForTest ({Binder.class})
public class IFCAIUserComfortCallbackTest {

    private class FCACallbackMock implements FCAIUserComfortCallback {
        public void onLumbarInOutRequestChange(boolean isDriver,
                LumbarInOutStatus lumbarInOutStatus) {}

        public void onLumbarUpDownRequestChange(boolean isDriver,
                LumbarUpDownStatus lumbarUpDownStatus) {}

        public void onBolsterBackRequestChange(boolean isDriver,
                BolsterBackStatus bolsterBackStatus) {}

        public void onBolsterThighRequestChange(boolean isDriver,
                BolsterThighStatus bolsterThighStatus) {}

        public void onMassageRequestChange(boolean isDriver,
                MassageControlStatus massageControlStatus, MassageType massageType,
                MassageIntensity massageIntensity, MassageControl massageControl) {}
    };

    @Mock
    private IFcaUserComfortService mServiceMock;
    @Mock
    private FCACallbackMock mFcaCallbackMock;

    private UserComfortManager mManager = null;
    private IFCAIUserComfortCallback.Stub mAidlCallback = null;

    // Captor for acquiring an instance of inner callback that is represented as anonymous class
    @Captor
    private ArgumentCaptor<IFCAIUserComfortCallback.Stub> mCallbackCaptor;

    @Before
    public void createManagerInstanceAndRegisterFcaCallback() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        when(mServiceMock.registerUserComfortCallback(any())).thenReturn(true);

        // instantiate an object of the unit that is being tested
        mManager = new UserComfortManager(mServiceMock);

        // acquire access to the inner callback to aidl (which is private)
        // by registering a fca callback
        try {
            mManager.registerUserComfortCallback(mFcaCallbackMock);
        } catch (PropertyNotSupported e) {
            // not needed handle
        }
        verify(mServiceMock).registerUserComfortCallback(mCallbackCaptor.capture());

        mAidlCallback = mCallbackCaptor.getValue();
    }

    @Test
    public void REF_19459_UT_001_onLumbarInOutRequestChangePassInvalidDataAndCauseArrayIndexOutOfBoundsException() throws Exception {
        mAidlCallback.onLumbarInOutRequestChange(true, -1);
        mAidlCallback.onLumbarInOutRequestChange(true, 100);

        verifyZeroInteractions(mFcaCallbackMock);
    }

    @Test
    public void REF_19459_UT_002_onLumbarInOutRequestChange_pass_valid_data() throws Exception {
        mAidlCallback.onLumbarInOutRequestChange(true, 0);
        verify(mFcaCallbackMock, times(1)).onLumbarInOutRequestChange(
                true, LumbarInOutStatus.NO_REQUEST_IN_OUT);

        mAidlCallback.onLumbarInOutRequestChange(true, 1);
        verify(mFcaCallbackMock, times(1)).onLumbarInOutRequestChange(
                true, LumbarInOutStatus.LUMBAR_IN);

        mAidlCallback.onLumbarInOutRequestChange(true, 2);
        verify(mFcaCallbackMock, times(1)).onLumbarInOutRequestChange(
                true, LumbarInOutStatus.LUMBAR_OUT);

        mAidlCallback.onLumbarInOutRequestChange(true, 3);
        verify(mFcaCallbackMock, times(1)).onLumbarInOutRequestChange(
                true, LumbarInOutStatus.SNA_IN_OUT);
    }

    @Test
    public void REF_19459_UT_003_onLumbarUpDownRequestChangePassInvalidDataAndCauseArrayIndexOutOfBoundsException() throws Exception {
        mAidlCallback.onLumbarUpDownRequestChange(true, -1);
        mAidlCallback.onLumbarUpDownRequestChange(true, 100);

        verifyZeroInteractions(mFcaCallbackMock);
    }

    @Test
    public void REF_19459_UT_004_onLumbarUpDownRequestChangePassValidData() throws Exception {
        mAidlCallback.onLumbarUpDownRequestChange(true, 0);
        verify(mFcaCallbackMock, times(1)).onLumbarUpDownRequestChange(
                true, LumbarUpDownStatus.NO_REQUEST_UP_DOWN);

        mAidlCallback.onLumbarUpDownRequestChange(true, 1);
        verify(mFcaCallbackMock, times(1)).onLumbarUpDownRequestChange(
                true, LumbarUpDownStatus.LUMBAR_UP);

        mAidlCallback.onLumbarUpDownRequestChange(true, 2);
        verify(mFcaCallbackMock, times(1)).onLumbarUpDownRequestChange(
                true, LumbarUpDownStatus.LUMBAR_DOWN);

        mAidlCallback.onLumbarUpDownRequestChange(true, 3);
        verify(mFcaCallbackMock, times(1)).onLumbarUpDownRequestChange(
                true, LumbarUpDownStatus.SNA_UP_DOWN);
    }

    @Test
    public void REF_19459_UT_005_onBolsterBackRequestChangePassInvalidDataAndCauseArrayIndexOutOfBoundsException() throws Exception {
        mAidlCallback.onBolsterBackRequestChange(true, -1);
        mAidlCallback.onBolsterBackRequestChange(true, 100);

        verifyZeroInteractions(mFcaCallbackMock);
    }

    @Test
    public void REF_19459_UT_006_onBolsterBackRequestChangePassValidData() throws Exception {
        mAidlCallback.onBolsterBackRequestChange(true, 0);
        verify(mFcaCallbackMock, times(1)).onBolsterBackRequestChange(
                true, BolsterBackStatus.NO_REQUEST_BACK);

        mAidlCallback.onBolsterBackRequestChange(true, 1);
        verify(mFcaCallbackMock, times(1)).onBolsterBackRequestChange(
                true, BolsterBackStatus.BOLSTER_IN_BACK);

        mAidlCallback.onBolsterBackRequestChange(true, 2);
        verify(mFcaCallbackMock, times(1)).onBolsterBackRequestChange(
                true, BolsterBackStatus.BOLSTER_OUT_BACK);

        mAidlCallback.onBolsterBackRequestChange(true, 3);
        verify(mFcaCallbackMock, times(1)).onBolsterBackRequestChange(
                true, BolsterBackStatus.SNA_BACK);
    }

    @Test
    public void REF_19459_UT_007_onBolsterThighRequestChangePassInvalidDataAndCauseArrayIndexOutOfBoundsException() throws Exception {
        mAidlCallback.onBolsterThighRequestChange(true, -1);
        mAidlCallback.onBolsterThighRequestChange(true, 100);

        verifyZeroInteractions(mFcaCallbackMock);
    }

    @Test
    public void REF_19459_UT_008_onBolsterThighRequestChangePassValidData() throws Exception {
        mAidlCallback.onBolsterThighRequestChange(true, 0);
        verify(mFcaCallbackMock, times(1)).onBolsterThighRequestChange(
                true, BolsterThighStatus.NO_REQUEST_THIGH);

        mAidlCallback.onBolsterThighRequestChange(true, 1);
        verify(mFcaCallbackMock, times(1)).onBolsterThighRequestChange(
                true, BolsterThighStatus.BOLSTER_IN_THIGH);

        mAidlCallback.onBolsterThighRequestChange(true, 2);
        verify(mFcaCallbackMock, times(1)).onBolsterThighRequestChange(
                true, BolsterThighStatus.BOLSTER_OUT_THIGH);

        mAidlCallback.onBolsterThighRequestChange(true, 3);
        verify(mFcaCallbackMock, times(1)).onBolsterThighRequestChange(
                true, BolsterThighStatus.SNA_THIGH);
    }

    @Test
    public void REF_19459_UT_009_onMassageRequestChangePassInvalidDataAndCauseArrayIndexOutOfBoundsException() throws Exception {
        mAidlCallback.onMassageRequestChange(true, -1, 0, 0, 0);
        mAidlCallback.onMassageRequestChange(true, 0, -1, 0, 0);
        mAidlCallback.onMassageRequestChange(true, 0, 0, -1, 0);
        mAidlCallback.onMassageRequestChange(true, 0, 0, 0, -1);
        mAidlCallback.onMassageRequestChange(true, -1, -1, -1, -1);

        mAidlCallback.onMassageRequestChange(true, 100, 0, 0, 0);
        mAidlCallback.onMassageRequestChange(true, 0, 100, 0, 0);
        mAidlCallback.onMassageRequestChange(true, 0, 0, 100, 0);
        mAidlCallback.onMassageRequestChange(true, 0, 0, 0, 100);
        mAidlCallback.onMassageRequestChange(true, 100, 100, 100, 100);

        verifyZeroInteractions(mFcaCallbackMock);
    }

    @Test
    public void REF_19459_UT_010_onMassageRequestChangePassValidData() throws Exception {
        mAidlCallback.onMassageRequestChange(true, 0, 0, 0, 0);
        verify(mFcaCallbackMock, times(1)).onMassageRequestChange(
                true, MassageControlStatus.NOT_PRESSED, MassageType.TYPE1, MassageIntensity.TYPE1,
                MassageControl.GENERIC_REQ);

        mAidlCallback.onMassageRequestChange(true, 1, 6, 2, 2);
        verify(mFcaCallbackMock, times(1)).onMassageRequestChange(
                true, MassageControlStatus.PRESSED, MassageType.TYPE7, MassageIntensity.TYPE3,
                MassageControl.CUSHION_MASSAGE_REQ);
    }
}
