/**
 * @file RovSoftwareUpdateNoConnectivityPopupTest.java
 * @brief Test class for RovSoftwareUpdateNoConnectivityPopup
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

import junit.framework.TestCase;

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

public class RovSoftwareUpdateNoConnectivityPopupTest {

    RovSoftwareUpdateNoConnectivityPopup mRovSoftwareUpdateNoConnectivityPopup;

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

        mRovSoftwareUpdateNoConnectivityPopup = new RovSoftwareUpdateNoConnectivityPopup(mContext);

        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mRovSoftwareUpdateNoConnectivityPopup, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mRovSoftwareUpdateNoConnectivityPopup, sDriverDistractionPresenter);
    }

    @Test
    public void test_unRegisterReceiver_if() throws Exception {
        Whitebox.invokeMethod(mRovSoftwareUpdateNoConnectivityPopup, "unRegisterReceiver");
    }

    @Test
    public void test_unRegisterReceiver_else() throws Exception {
        Whitebox.setInternalState(mRovSoftwareUpdateNoConnectivityPopup, "mContext", (Object[]) null);
        Whitebox.invokeMethod(mRovSoftwareUpdateNoConnectivityPopup, "unRegisterReceiver");
    }

    @Test
    public void test_show() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mRovSoftwareUpdateNoConnectivityPopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mRovSoftwareUpdateNoConnectivityPopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_setDisplayPosition_if() {
        Whitebox.setInternalState(mRovSoftwareUpdateNoConnectivityPopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        mRovSoftwareUpdateNoConnectivityPopup.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_else() {
        mRovSoftwareUpdateNoConnectivityPopup.setDisplayPosition();
    }

    @Test
    public void test_dismissPopup_if() {
        Whitebox.setInternalState(mRovSoftwareUpdateNoConnectivityPopup, "mPopupServicePresenter", mock(ISoftwareUpdatePopupPresenter.class));
        mRovSoftwareUpdateNoConnectivityPopup.dismissPopup();
    }

    @Test
    public void test_onVehicleMotionStateChanged_if() throws Exception {
        mRovSoftwareUpdateNoConnectivityPopup.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    @Test
    public void test_onReceive() throws Exception {
        RovSoftwareUpdateNoConnectivityPopup.RovSoftwareUpdateNoConnectivityPopupReceiver rovSoftwareUpdateNoConnectivityPopupReceiver = new RovSoftwareUpdateNoConnectivityPopup.RovSoftwareUpdateNoConnectivityPopupReceiver();
        rovSoftwareUpdateNoConnectivityPopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onStateChanged_if() throws Exception {
        RovSoftwareUpdateNoConnectivityPopup.RovSoftwareUpdateNoConnectivityPopupListener rovSoftwareUpdateNoConnectivityPopupListener = mRovSoftwareUpdateNoConnectivityPopup.new RovSoftwareUpdateNoConnectivityPopupListener();
        rovSoftwareUpdateNoConnectivityPopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        RovSoftwareUpdateNoConnectivityPopup.RovSoftwareUpdateNoConnectivityPopupListener rovSoftwareUpdateNoConnectivityPopupListener = mRovSoftwareUpdateNoConnectivityPopup.new RovSoftwareUpdateNoConnectivityPopupListener();
        rovSoftwareUpdateNoConnectivityPopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW, 1, 1);
    }
}