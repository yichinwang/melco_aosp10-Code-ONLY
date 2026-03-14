/**
 * @file SoftwareUpdateWhatsNewPopupTest.java
 * @brief Test class for SoftwareUpdateWhatsNewPopup
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;

import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.ISoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, SoftwareUpdatePopupPresenter.class, AudioModeManager.class, ScreenResolution.class, PopupManager.class, ExtSrvManager.class})
public class SoftwareUpdateWhatsNewPopupTest {

    SoftwareUpdateWhatsNewPopup mSoftwareUpdateWhatsNewPopup;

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
    com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.IDriverDistractionPresenter sDriverDistractionPresenter;

    @Mock
    ISoftwareUpdatePopupPresenter mPopupServicePresenter;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(AudioModeManager.class);
        PowerMockito.mockStatic(SoftwareUpdatePopupPresenter.class);

        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        when(SoftwareUpdatePopupPresenter.getInstance()).thenReturn(mPopupServicePresenter);

        mSoftwareUpdateWhatsNewPopup = new SoftwareUpdateWhatsNewPopup(mContext);


        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mSoftwareUpdateWhatsNewPopup, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mSoftwareUpdateWhatsNewPopup, sDriverDistractionPresenter);
    }

    @Test
    public void test_show_if() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mSoftwareUpdateWhatsNewPopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(mPopupServicePresenter.showPopup(anyInt(), ArgumentMatchers.<ExtPopupReqInfo>any(), ArgumentMatchers.<ExtPopupNotificationListener>any())).thenReturn(1);
        mSoftwareUpdateWhatsNewPopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_show_else() throws Exception {
        Whitebox.setInternalState(mSoftwareUpdateWhatsNewPopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mSoftwareUpdateWhatsNewPopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mSoftwareUpdateWhatsNewPopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_showPopup() throws Exception {
        Whitebox.setInternalState(mSoftwareUpdateWhatsNewPopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mSoftwareUpdateWhatsNewPopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mSoftwareUpdateWhatsNewPopup.showPopup(new SoftwareUpdateData());
    }

    @Test
    public void test_dismissPopup() {
        Whitebox.setInternalState(mSoftwareUpdateWhatsNewPopup, "mPopupServicePresenter", mock(ISoftwareUpdatePopupPresenter.class));
        mSoftwareUpdateWhatsNewPopup.dismissPopup();
    }

    @Test
    public void test_onVehicleMotionStateChanged_if() throws Exception {
        Whitebox.setInternalState(mSoftwareUpdateWhatsNewPopup, "mDisplayStatus", PopupConstants.DISPLAY_STATUS_SHOW);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mSoftwareUpdateWhatsNewPopup.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    @Test
    public void test_onVehicleMotionStateChanged_else() throws Exception {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mSoftwareUpdateWhatsNewPopup.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void test_unRegisterReceiver_if() throws Exception {
        Whitebox.invokeMethod(mSoftwareUpdateWhatsNewPopup, "unRegisterReceiver");
    }


    @Test
    public void test_unRegisterReceiver_else() throws Exception {
        Whitebox.setInternalState(mSoftwareUpdateWhatsNewPopup, "mContext", (Object[]) null);
        Whitebox.invokeMethod(mSoftwareUpdateWhatsNewPopup, "unRegisterReceiver");
    }

    @Test
    public void test_onReceive() throws Exception {
        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();

        Field field = mSoftwareUpdateWhatsNewPopup.getClass().getDeclaredField("sSoftwareUpdateData");
        field.setAccessible(true);
        field.set(mSoftwareUpdateWhatsNewPopup, softwareUpdateData);

        SoftwareUpdateWhatsNewPopup.SoftwareUpdateWhatsNewReceiver softwareUpdateWhatsNewReceiver = new SoftwareUpdateWhatsNewPopup.SoftwareUpdateWhatsNewReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.UPDATE_CLOSE");
        softwareUpdateWhatsNewReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onStateChanged_if() throws Exception {
        SoftwareUpdateWhatsNewPopup.SoftwareUpdateWhatsNewPopupListener softwareUpdateWhatsNewPopupListener = mSoftwareUpdateWhatsNewPopup.new SoftwareUpdateWhatsNewPopupListener();

        Field field = mSoftwareUpdateWhatsNewPopup.getClass().getDeclaredField("sButtonActionStatus");
        field.setAccessible(true);
        field.set(mSoftwareUpdateWhatsNewPopup, false);

        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
        Field field1 = mSoftwareUpdateWhatsNewPopup.getClass().getDeclaredField("sSoftwareUpdateData");
        field1.setAccessible(true);
        field1.set(mSoftwareUpdateWhatsNewPopup, softwareUpdateData);
        softwareUpdateWhatsNewPopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        SoftwareUpdateWhatsNewPopup.SoftwareUpdateWhatsNewPopupListener softwareUpdateWhatsNewPopupListener = mSoftwareUpdateWhatsNewPopup.new SoftwareUpdateWhatsNewPopupListener();

        Field field = mSoftwareUpdateWhatsNewPopup.getClass().getDeclaredField("sButtonActionStatus");
        field.setAccessible(true);
        field.set(mSoftwareUpdateWhatsNewPopup, true);
        softwareUpdateWhatsNewPopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }
}