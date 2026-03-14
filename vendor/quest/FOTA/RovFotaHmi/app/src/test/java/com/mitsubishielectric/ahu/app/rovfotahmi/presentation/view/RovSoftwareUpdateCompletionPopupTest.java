/**
 * @file RovSoftwareUpdateCompletionPopupTest.java
 * @brief Test class for RovSoftwareUpdateCompletionPopup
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

import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.DriverDistractionModel;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.SoftwareUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.ISoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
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

public class RovSoftwareUpdateCompletionPopupTest {

    RovSoftwareUpdateCompletionPopup rovSoftwareUpdateCompletionPopup;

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

        rovSoftwareUpdateCompletionPopup = new RovSoftwareUpdateCompletionPopup(mContext);


        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(rovSoftwareUpdateCompletionPopup, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(rovSoftwareUpdateCompletionPopup, sDriverDistractionPresenter);
    }

    @Test
    public void test_setDisplayPosition_if() {
        Whitebox.setInternalState(rovSoftwareUpdateCompletionPopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        rovSoftwareUpdateCompletionPopup.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_else() {
        rovSoftwareUpdateCompletionPopup.setDisplayPosition();
    }

    @Test
    public void test_dismissPopup_if() {
        Whitebox.setInternalState(rovSoftwareUpdateCompletionPopup, "mPopupServicePresenter", mock(ISoftwareUpdatePopupPresenter.class));
        rovSoftwareUpdateCompletionPopup.dismissPopup();
    }

    @Test
    public void test_dismissPopup_else() {
        Whitebox.setInternalState(rovSoftwareUpdateCompletionPopup, "mPopupServicePresenter", (Object[]) null);
        rovSoftwareUpdateCompletionPopup.dismissPopup();
    }

    @Test
    public void test_onStateChanged() throws Exception {
        RovSoftwareUpdateCompletionPopup.RovSoftwareUpdateAvailablePopupListener rovSoftwareUpdateAvailablePopupListener = rovSoftwareUpdateCompletionPopup.new RovSoftwareUpdateAvailablePopupListener();
        rovSoftwareUpdateAvailablePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_show() {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        rovSoftwareUpdateCompletionPopup.show(new SoftwareUpdateData());
    }

}