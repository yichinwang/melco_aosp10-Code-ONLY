/**
 * @file RovSoftwareUpdateErrorPopupPU0970Test.java
 * @brief Test class for RovSoftwareUpdateErrorPopupPU0970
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
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.DriverDistractionModel;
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
import org.mockito.internal.matchers.Null;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;


@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, AudioModeManager.class, ScreenResolution.class, PopupManager.class, ExtSrvManager.class})

public class RovSoftwareUpdateErrorPopupPU0970Test {


    RovSoftwareUpdateErrorPopupPU0970 mRovSoftwareUpdateErrorPopupPU0970;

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


        mRovSoftwareUpdateErrorPopupPU0970 = new RovSoftwareUpdateErrorPopupPU0970(mContext);


        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mRovSoftwareUpdateErrorPopupPU0970, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mRovSoftwareUpdateErrorPopupPU0970, sDriverDistractionPresenter);
    }

    @Test
    public void test_show() {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mRovSoftwareUpdateErrorPopupPU0970.show(new SoftwareUpdateData());
    }

    @Test
    public void test_unRegisterReceiver() throws Exception {
        Whitebox.setInternalState(mRovSoftwareUpdateErrorPopupPU0970, "mContext", (Object[]) null);
        Whitebox.invokeMethod(mRovSoftwareUpdateErrorPopupPU0970, "unRegisterReceiver");
    }

    @Test
    public void test_setDisplayPosition_if() {
        Whitebox.setInternalState(mRovSoftwareUpdateErrorPopupPU0970, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        mRovSoftwareUpdateErrorPopupPU0970.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_else() {
        mRovSoftwareUpdateErrorPopupPU0970.setDisplayPosition();
    }

    @Test
    public void test_dismissPopup_if() {
        Whitebox.setInternalState(mRovSoftwareUpdateErrorPopupPU0970, "mPopupServicePresenter", mock(ISoftwareUpdatePopupPresenter.class));
        mRovSoftwareUpdateErrorPopupPU0970.dismissPopup();
    }

    @Test
    public void test_dismissPopup_else() {
        Whitebox.setInternalState(mRovSoftwareUpdateErrorPopupPU0970, "mPopupServicePresenter", (Object[]) null);
        mRovSoftwareUpdateErrorPopupPU0970.dismissPopup();
    }

    @Test
    public void test_onVehicleMotionStateChanged() throws Exception {
        mRovSoftwareUpdateErrorPopupPU0970.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }

    @Test(expected = NullPointerException.class)
    public void test_onReceive() throws Exception {
        RovSoftwareUpdateErrorPopupPU0970.RovSoftwareUpdateErrorPopupPU0970Receiver rovSoftwareUpdateErrorPopupPU0970Receiver = new RovSoftwareUpdateErrorPopupPU0970.RovSoftwareUpdateErrorPopupPU0970Receiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.ACTION_OK");
        rovSoftwareUpdateErrorPopupPU0970Receiver.onReceive(mContext, mIntent);
    }

    @Test(expected = NullPointerException.class)
    public void test_onStateChanged_if() throws Exception {
        RovSoftwareUpdateErrorPopupPU0970.SoftwareUpdateDriverDistractionPopupListener softwareUpdateDriverDistractionPopupListener = mRovSoftwareUpdateErrorPopupPU0970.new SoftwareUpdateDriverDistractionPopupListener();
        softwareUpdateDriverDistractionPopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        RovSoftwareUpdateErrorPopupPU0970.SoftwareUpdateDriverDistractionPopupListener softwareUpdateDriverDistractionPopupListener = mRovSoftwareUpdateErrorPopupPU0970.new SoftwareUpdateDriverDistractionPopupListener();
        softwareUpdateDriverDistractionPopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW, 1, 1);
    }

}