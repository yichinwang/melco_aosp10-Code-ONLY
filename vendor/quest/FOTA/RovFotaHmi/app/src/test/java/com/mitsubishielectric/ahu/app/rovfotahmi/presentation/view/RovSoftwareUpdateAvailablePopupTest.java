/**
 * @file RovSoftwareUpdateAvailablePopupTest.java
 * @brief Test class for RovSoftwareUpdateAvailablePopup
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.DriverDistractionModel;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.SoftwareUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.IDriverDistractionPresenter;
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

public class RovSoftwareUpdateAvailablePopupTest {

    RovSoftwareUpdateAvailablePopup mRovSoftwareUpdateAvailablePopup;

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
    IDriverDistractionPresenter sDriverDistractionPresenter;

    @Mock
    AudioModeManager audioModeManager;

    @Mock
    DriverDistractionModel mDriverDistractionModel;

    @Before
    public void setUp() throws Exception {
        suppress(methodsDeclaredIn(DriverDistractionPresenter.class));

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

        mDriverDistractionModel = new DriverDistractionModel(mock(IDriverDistractionPresenter.class));

        mRovSoftwareUpdateAvailablePopup = new RovSoftwareUpdateAvailablePopup(mContext);

        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mRovSoftwareUpdateAvailablePopup, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mRovSoftwareUpdateAvailablePopup, sDriverDistractionPresenter);
    }

    @Test
    public void test_unRegisterReceiver() throws Exception {
        Whitebox.invokeMethod(mRovSoftwareUpdateAvailablePopup, "unRegisterReceiver");
    }

    @Test
    public void test_show() {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mRovSoftwareUpdateAvailablePopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_showPopup() {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(AudioModeManager.getInstance()).thenReturn(mock(AudioModeManager.class));
        mRovSoftwareUpdateAvailablePopup.showPopup(new SoftwareUpdateData());
    }

    @Test
    public void test_setDisplayPosition_if() {
        Whitebox.setInternalState(mRovSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        mRovSoftwareUpdateAvailablePopup.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_else() {
        mRovSoftwareUpdateAvailablePopup.setDisplayPosition();
    }

    @Test
    public void test_dismissPopup() {
        mRovSoftwareUpdateAvailablePopup.dismissPopup();
    }

    @Test
    public void test_onVehicleMotionStateChanged() {
        Whitebox.setInternalState(mRovSoftwareUpdateAvailablePopup, "mDisplayStatus", PopupConstants.DISPLAY_STATUS_SHOW);

        mRovSoftwareUpdateAvailablePopup.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    @Test(expected = NullPointerException.class)
    public void test_onReceive_if() throws Exception {
        RovSoftwareUpdateAvailablePopup.RovSoftwareUpdateAvailablePopupReceiver rovSoftwareUpdateAvailablePopupReceiver = new RovSoftwareUpdateAvailablePopup.RovSoftwareUpdateAvailablePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.UPDATE_NOW");
        rovSoftwareUpdateAvailablePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test(expected = NullPointerException.class)
    public void test_onReceive_else() throws Exception {
        RovSoftwareUpdateAvailablePopup.RovSoftwareUpdateAvailablePopupReceiver rovSoftwareUpdateAvailablePopupReceiver = new RovSoftwareUpdateAvailablePopup.RovSoftwareUpdateAvailablePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.SCHEDULE_UPDATE");
        rovSoftwareUpdateAvailablePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_intentNull() throws Exception {
        RovSoftwareUpdateAvailablePopup.RovSoftwareUpdateAvailablePopupReceiver rovSoftwareUpdateAvailablePopupReceiver = new RovSoftwareUpdateAvailablePopup.RovSoftwareUpdateAvailablePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.SCHEDULE_UPDATE");
        rovSoftwareUpdateAvailablePopupReceiver.onReceive(mContext, null);
    }

    @Test(expected = NullPointerException.class)
    public void test_onStateChanged_if() throws Exception {
        Bundle bundle = mock(Bundle.class);
        Field field = mRovSoftwareUpdateAvailablePopup.getClass().getDeclaredField("sButtonActionStatus");
        field.setAccessible(true);
        field.set(mRovSoftwareUpdateAvailablePopup, false);
        RovSoftwareUpdateAvailablePopup.RovSoftwareUpdateUpdateAvailablePopupListener rovSoftwareUpdateUpdateAvailablePopupListener = mRovSoftwareUpdateAvailablePopup.new RovSoftwareUpdateUpdateAvailablePopupListener();
        rovSoftwareUpdateUpdateAvailablePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        Field field = mRovSoftwareUpdateAvailablePopup.getClass().getDeclaredField("sButtonActionStatus");
        field.setAccessible(true);
        field.set(mRovSoftwareUpdateAvailablePopup, false);
        RovSoftwareUpdateAvailablePopup.RovSoftwareUpdateUpdateAvailablePopupListener rovSoftwareUpdateUpdateAvailablePopupListener = mRovSoftwareUpdateAvailablePopup.new RovSoftwareUpdateUpdateAvailablePopupListener();
        rovSoftwareUpdateUpdateAvailablePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW, 1, 1);
    }

    @Test
    public void test_connectToAudioModeBinder() throws Exception {
        when(mExtSrvManager.getService(Const.AUDIO_MODE_SERVICE)).thenReturn(mock(IBinder.class));
        Whitebox.invokeMethod(mRovSoftwareUpdateAvailablePopup, "connectToAudioModeBinder");
    }
}