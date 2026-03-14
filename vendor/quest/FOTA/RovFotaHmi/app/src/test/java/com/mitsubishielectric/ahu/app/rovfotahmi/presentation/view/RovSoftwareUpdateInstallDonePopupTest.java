/**
 * @file RovSoftwareUpdateInstallDonePopupTest.java
 * @brief Test class for RovSoftwareUpdateInstallDonePopup
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.SoftwareUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.ISoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, AudioModeManager.class, ScreenResolution.class, PopupManager.class, ExtSrvManager.class})
public class RovSoftwareUpdateInstallDonePopupTest {

    RovSoftwareUpdateInstallDonePopup mRovSoftwareUpdateInstallDonePopup;

    @Mock
    Context mContext;

    @Mock
    LogUtility mLogUtility;

    @Mock
    ScreenResolution mScreenResolution;

    @Mock
    PopupManager mPopupManager;

    @Mock
    Intent mIntent;

    @Mock
    ExtSrvManager mExtSrvManager;

    @Mock
    ISoftwareUpdatePopupPresenter IDriverDistractionPresenter;

    @Mock
    com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.IDriverDistractionPresenter sDriverDistractionPresenter;


    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(AudioModeManager.class);


        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mContext.getResources()).thenReturn(mock(Resources.class));

        mRovSoftwareUpdateInstallDonePopup = new RovSoftwareUpdateInstallDonePopup(mContext);

        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mRovSoftwareUpdateInstallDonePopup, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mRovSoftwareUpdateInstallDonePopup, sDriverDistractionPresenter);
    }

    @Test
    public void test_show() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mRovSoftwareUpdateInstallDonePopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mRovSoftwareUpdateInstallDonePopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_unRegisterReceiver_if() throws Exception {
        Whitebox.invokeMethod(mRovSoftwareUpdateInstallDonePopup, "unRegisterReceiver");
    }

    @Test
    public void test_unRegisterReceiver_else() throws Exception {
        Whitebox.setInternalState(mRovSoftwareUpdateInstallDonePopup, "mContext", (Object[]) null);
        Whitebox.invokeMethod(mRovSoftwareUpdateInstallDonePopup, "unRegisterReceiver");
    }

    @Test
    public void test_setDisplayPosition_if() {
        Whitebox.setInternalState(mRovSoftwareUpdateInstallDonePopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        mRovSoftwareUpdateInstallDonePopup.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_else() {
        mRovSoftwareUpdateInstallDonePopup.setDisplayPosition();
    }

    @Test
    public void test_dismissPopup_if() {
        Whitebox.setInternalState(mRovSoftwareUpdateInstallDonePopup, "mPopupServicePresenter", mock(ISoftwareUpdatePopupPresenter.class));
        mRovSoftwareUpdateInstallDonePopup.dismissPopup();
    }

    @Test
    public void test_onVehicleMotionStateChanged_if() throws Exception {
        Whitebox.setInternalState(mRovSoftwareUpdateInstallDonePopup, "mDisplayStatus", PopupConstants.DISPLAY_STATUS_SHOW);
        mRovSoftwareUpdateInstallDonePopup.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    @Test
    public void test_onVehicleMotionStateChanged_else() throws Exception {
        Whitebox.setInternalState(mRovSoftwareUpdateInstallDonePopup, "mDisplayStatus", PopupConstants.DISPLAY_STATUS_SHOW);
        mRovSoftwareUpdateInstallDonePopup.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void test_connectToAudioModeBinder() throws Exception {
        when(mExtSrvManager.getService(Const.AUDIO_MODE_SERVICE)).thenReturn(mock(IBinder.class));
        Whitebox.invokeMethod(mRovSoftwareUpdateInstallDonePopup, "connectToAudioModeBinder");
    }

    @Test(expected = NullPointerException.class)
    public void test_onReceive_if() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        when(AudioModeManager.getInstance()).thenReturn(mock(AudioModeManager.class));
        RovSoftwareUpdateInstallDonePopup.SoftwareUpdateInstallDonePopupReceiver softwareUpdateInstallDonePopupReceiver = new RovSoftwareUpdateInstallDonePopup.SoftwareUpdateInstallDonePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.UPDATE_WHATS_NEW");
        softwareUpdateInstallDonePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test(expected = NullPointerException.class)
    public void test_onReceive_else() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        when(AudioModeManager.getInstance()).thenReturn(mock(AudioModeManager.class));
        RovSoftwareUpdateInstallDonePopup.SoftwareUpdateInstallDonePopupReceiver softwareUpdateInstallDonePopupReceiver = new RovSoftwareUpdateInstallDonePopup.SoftwareUpdateInstallDonePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.UPDATE_WHATS_NEW");
        softwareUpdateInstallDonePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_outerElse() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        when(AudioModeManager.getInstance()).thenReturn(mock(AudioModeManager.class));
        RovSoftwareUpdateInstallDonePopup.SoftwareUpdateInstallDonePopupReceiver softwareUpdateInstallDonePopupReceiver = new RovSoftwareUpdateInstallDonePopup.SoftwareUpdateInstallDonePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.ACTION_CLOSE");
        softwareUpdateInstallDonePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onStateChanged() throws Exception {
        Field field = mRovSoftwareUpdateInstallDonePopup.getClass().getDeclaredField("sButtonActionStatus");
        field.setAccessible(true);
        field.set(mRovSoftwareUpdateInstallDonePopup, false);

        RovSoftwareUpdateInstallDonePopup.SoftwareUpdateInstallDonePopupListener softwareUpdateInstallDonePopupListener = mRovSoftwareUpdateInstallDonePopup.new SoftwareUpdateInstallDonePopupListener();
        softwareUpdateInstallDonePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

}