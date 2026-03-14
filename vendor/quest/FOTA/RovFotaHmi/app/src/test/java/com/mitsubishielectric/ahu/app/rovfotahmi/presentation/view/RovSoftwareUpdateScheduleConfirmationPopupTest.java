/**
 * @file RovSoftwareUpdateScheduleConfirmationPopupTest.java
 * @brief Test class for RovSoftwareUpdateScheduleConfirmationPopup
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

import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.SoftwareUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.ISoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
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
public class RovSoftwareUpdateScheduleConfirmationPopupTest {

    RovSoftwareUpdateScheduleConfirmationPopup mRovSoftwareUpdateScheduleConfirmationPopup;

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

        mRovSoftwareUpdateScheduleConfirmationPopup = new RovSoftwareUpdateScheduleConfirmationPopup(mContext);

        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mRovSoftwareUpdateScheduleConfirmationPopup, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mRovSoftwareUpdateScheduleConfirmationPopup, sDriverDistractionPresenter);
    }

    @Test
    public void test_show() throws Exception {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mRovSoftwareUpdateScheduleConfirmationPopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_showPopup() throws Exception {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
        softwareUpdateData.setUpdateDetails(null);
        mRovSoftwareUpdateScheduleConfirmationPopup.showPopup(softwareUpdateData);
    }


    @Test
    public void test_setDisplayPosition_if() {
        Whitebox.setInternalState(mRovSoftwareUpdateScheduleConfirmationPopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        mRovSoftwareUpdateScheduleConfirmationPopup.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_else() {
        mRovSoftwareUpdateScheduleConfirmationPopup.setDisplayPosition();
    }

    @Test
    public void test_dismissPopup_if() {
        Whitebox.setInternalState(mRovSoftwareUpdateScheduleConfirmationPopup, "mPopupServicePresenter", mock(ISoftwareUpdatePopupPresenter.class));
        mRovSoftwareUpdateScheduleConfirmationPopup.dismissPopup();
    }

    @Test(expected = NullPointerException.class)
    public void test_sendBroadCastToSystemService() throws Exception {
        Field field = mRovSoftwareUpdateScheduleConfirmationPopup.getClass().getDeclaredField("sTimeSelected");
        field.setAccessible(true);
        field.set(mRovSoftwareUpdateScheduleConfirmationPopup, "10:20 am");
        RovSoftwareUpdateScheduleConfirmationPopup.sendBroadCastToSystemService(mContext);
    }

    @Test(expected = NullPointerException.class)
    public void test_sendBroadcast() throws Exception {
        RovSoftwareUpdateScheduleConfirmationPopup.sendBroadcast(mContext);
    }

    @Test
    public void test_onVehicleMotionStateChanged_if() throws Exception {
        Whitebox.setInternalState(mRovSoftwareUpdateScheduleConfirmationPopup, "mDisplayStatus", PopupConstants.DISPLAY_STATUS_SHOW);

        mRovSoftwareUpdateScheduleConfirmationPopup.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    @Test
    public void test_onReceive_ifIf() throws Exception {
        RovSoftwareUpdateScheduleConfirmationPopup.WifiSoftwareUpdateConfirmationPopupReceiver wifiSoftwareUpdateConfirmationPopupReceiver = new RovSoftwareUpdateScheduleConfirmationPopup.WifiSoftwareUpdateConfirmationPopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.CONFIRMATION_OK");
        wifiSoftwareUpdateConfirmationPopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_ifElse() throws Exception {
        RovSoftwareUpdateScheduleConfirmationPopup.WifiSoftwareUpdateConfirmationPopupReceiver wifiSoftwareUpdateConfirmationPopupReceiver = new RovSoftwareUpdateScheduleConfirmationPopup.WifiSoftwareUpdateConfirmationPopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.CLOSE_BUTTON");
        wifiSoftwareUpdateConfirmationPopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_else() throws Exception {
        RovSoftwareUpdateScheduleConfirmationPopup.WifiSoftwareUpdateConfirmationPopupReceiver wifiSoftwareUpdateConfirmationPopupReceiver = new RovSoftwareUpdateScheduleConfirmationPopup.WifiSoftwareUpdateConfirmationPopupReceiver();

        wifiSoftwareUpdateConfirmationPopupReceiver.onReceive(mContext, null);
    }

    @Test(expected = NullPointerException.class)
    public void test_onStateChanged_if() throws Exception {
        Whitebox.setInternalState(mRovSoftwareUpdateScheduleConfirmationPopup, "mPopupReceiptNumber", 1);
        Field field = mRovSoftwareUpdateScheduleConfirmationPopup.getClass().getDeclaredField("sButtonActionStatus");
        field.setAccessible(true);
        field.set(mRovSoftwareUpdateScheduleConfirmationPopup, false);
        RovSoftwareUpdateScheduleConfirmationPopup.WifiSoftwareUpdateConfirmationPopupListener wifiSoftwareUpdateConfirmationPopupListener = mRovSoftwareUpdateScheduleConfirmationPopup.new WifiSoftwareUpdateConfirmationPopupListener();
        wifiSoftwareUpdateConfirmationPopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        RovSoftwareUpdateScheduleConfirmationPopup.WifiSoftwareUpdateConfirmationPopupListener wifiSoftwareUpdateConfirmationPopupListener = mRovSoftwareUpdateScheduleConfirmationPopup.new WifiSoftwareUpdateConfirmationPopupListener();
        wifiSoftwareUpdateConfirmationPopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW, 1, 1);
    }

    @Test
    public void test_unRegisterReceiver_else() throws Exception {
        Whitebox.setInternalState(mRovSoftwareUpdateScheduleConfirmationPopup, "mContext", (Object[]) null);
        Whitebox.invokeMethod(mRovSoftwareUpdateScheduleConfirmationPopup, "unRegisterReceiver");
    }


}