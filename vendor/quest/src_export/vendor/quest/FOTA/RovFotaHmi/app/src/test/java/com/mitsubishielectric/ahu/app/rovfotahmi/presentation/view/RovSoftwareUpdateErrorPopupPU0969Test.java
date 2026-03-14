/**
 * @file RovSoftwareUpdateErrorPopupPU0969Test.java
 * @brief Test class for RovSoftwareUpdateErrorPopupPU0969
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Resources;

import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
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
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;


@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, AudioModeManager.class, ScreenResolution.class, PopupManager.class, ExtSrvManager.class})

public class RovSoftwareUpdateErrorPopupPU0969Test {

    RovSoftwareUpdateErrorPopupPU0969 mRovSoftwareUpdateErrorPopupPU0969;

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

    @Mock
    DriverDistractionModel mDriverDistractionModel;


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


        mRovSoftwareUpdateErrorPopupPU0969 = new RovSoftwareUpdateErrorPopupPU0969(mContext);


        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mRovSoftwareUpdateErrorPopupPU0969, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mRovSoftwareUpdateErrorPopupPU0969, sDriverDistractionPresenter);
    }

    @Test
    public void test_show() {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mRovSoftwareUpdateErrorPopupPU0969.show(new SoftwareUpdateData());
    }

    @Test
    public void test_unRegisterReceiver() throws Exception {
        Whitebox.setInternalState(mRovSoftwareUpdateErrorPopupPU0969, "mContext", (Object[]) null);
        Whitebox.invokeMethod(mRovSoftwareUpdateErrorPopupPU0969, "unRegisterReceiver");
    }

    @Test
    public void test_setDisplayPosition_if() {
        Whitebox.setInternalState(mRovSoftwareUpdateErrorPopupPU0969, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        mRovSoftwareUpdateErrorPopupPU0969.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_else() {
        mRovSoftwareUpdateErrorPopupPU0969.setDisplayPosition();
    }

    @Test
    public void test_dismissPopup_if() {
        Whitebox.setInternalState(mRovSoftwareUpdateErrorPopupPU0969, "mPopupServicePresenter", mock(ISoftwareUpdatePopupPresenter.class));
        mRovSoftwareUpdateErrorPopupPU0969.dismissPopup();
    }

    @Test
    public void test_dismissPopup_else() {
        Whitebox.setInternalState(mRovSoftwareUpdateErrorPopupPU0969, "mPopupServicePresenter", (Object[]) null);
        mRovSoftwareUpdateErrorPopupPU0969.dismissPopup();
    }

    @Test
    public void test_onVehicleMotionStateChanged() throws Exception {
        mRovSoftwareUpdateErrorPopupPU0969.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void test_onReceive() throws Exception {
        PackageManager packageManager = mock(PackageManager.class);
        RovSoftwareUpdateErrorPopupPU0969.RovSoftwareUpdateErrorPopupPU0969Receiver rovSoftwareUpdateErrorPopupPU0969Receiver = new RovSoftwareUpdateErrorPopupPU0969.RovSoftwareUpdateErrorPopupPU0969Receiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.ASSIST_CALL");
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getLaunchIntentForPackage(RovFotaHmiConstants.PACKAGE_ROV_ASSIST_CALL)).thenReturn(mock(Intent.class));
        rovSoftwareUpdateErrorPopupPU0969Receiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onStateChanged_if() throws Exception {
        RovSoftwareUpdateErrorPopupPU0969.RovSoftwareUpdateErrorPopupPU0969Listener rovSoftwareUpdateErrorPopupPU0969Listener = mRovSoftwareUpdateErrorPopupPU0969.new RovSoftwareUpdateErrorPopupPU0969Listener();
        rovSoftwareUpdateErrorPopupPU0969Listener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        RovSoftwareUpdateErrorPopupPU0969.RovSoftwareUpdateErrorPopupPU0969Listener rovSoftwareUpdateErrorPopupPU0969Listener = mRovSoftwareUpdateErrorPopupPU0969.new RovSoftwareUpdateErrorPopupPU0969Listener();
        rovSoftwareUpdateErrorPopupPU0969Listener.onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW, 1, 1);
    }

}