/**
 * @file      SoftwareUpdateReceiverTest.java
 * @brief     Test class for RovSoftwareUpdateReceiver
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Krishnendhu
 */
package com.mitsubishielectric.ahu.app.rovfotahmi;

import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaUtilities;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.DdServiceInterface;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.DriverDistractionModel;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.RovSoftwareUpdateAvailablePopup;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.RovSoftwareUpdateErrorPopupPU0969;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.RovSoftwareUpdateErrorPopupPU0970;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.exceptions.misusing.InvalidUseOfMatchersException;
import org.mockito.internal.matchers.Null;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import java.lang.reflect.Field;

/**
 * @brief test class for RovSoftwareUpdateReceiver.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,SoftwareUpdatePopupPresenter.class,DriverDistractionModel.class, DdServiceInterface.class, RovSoftwareUpdateReceiver.class, RovFotaUtilities.class, ExtSrvManager.class})
public class SoftwareUpdateReceiverTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    @Mock
    Context mContext;

    @Mock
    Intent intent;
    @Mock
    ExtSrvManager mExtSrvManager;
    /**
     * Instance of RovSoftwareUpdateReceiver.
     */
//    @InjectMocks
    RovSoftwareUpdateReceiver softwareUpdateReceiver;
    @Mock
     DdServiceInterface mDdServiceInterface;
    ERestrictionState restrictionState;
    @Mock
    DriverDistractionModel driverDistractionModel;

    @Mock
    IDriverDistractionPresenter iDriverDistractionPresenter;

    @Mock
    SoftwareUpdatePopupPresenter softwareUpdatePopupPresenter;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(DdServiceInterface.class);
        PowerMockito.mockStatic(DriverDistractionModel.class);
        PowerMockito.mockStatic(SoftwareUpdatePopupPresenter.class);

        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        PowerMockito.when(SoftwareUpdatePopupPresenter.getInstance()).thenReturn(softwareUpdatePopupPresenter);
        softwareUpdateReceiver = new RovSoftwareUpdateReceiver();
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        restrictionState = ERestrictionState.RESTRICTED;
        when(mDdServiceInterface.getVehicleJudgmentState()).thenReturn(restrictionState);
    }

    /**
     * Test method called when the BroadcastReceiver is receiving an Intent
     * broadcast.  During this time you can use the other methods on
     * BroadcastReceiver to view/modify the current result values.
     */
    /**
     * @brief Method for testing onReceive
     *      * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_NOTIFICATION
     * data - POPUP_ROV_UPDATE_AVAILABLE
     */
    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_NOTIFICATION_POPUP_ROV_UPDATE_AVAILABLE() throws Exception {
//        when(mLogUtility.getLogUtilityInstance(anyInt())).thenReturn(null);
        RovSoftwareUpdateAvailablePopup rovSoftwareUpdateAvailablePopup = mock(RovSoftwareUpdateAvailablePopup.class);
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_NOTIFICATION);
        when(intent.getExtras()).thenReturn(new Bundle());
        when(intent.getIntExtra(RovFotaHmiConstants.ROV_UPDATE_STATUS_CODE, 0)).thenReturn(RovFotaHmiConstants.POPUP_ROV_UPDATE_AVAILABLE);
        whenNew(RovSoftwareUpdateAvailablePopup.class).withAnyArguments().thenReturn(rovSoftwareUpdateAvailablePopup);
        doNothing().when(rovSoftwareUpdateAvailablePopup).show(new SoftwareUpdateData());
        softwareUpdateReceiver.onReceive(mContext, intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_NOTIFICATION
     * data - POPUP_ROV_FORCED_UPDATE
     */
    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_NOTIFICATION_POPUP_ROV_FORCED_UPDATE() throws Exception {
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_NOTIFICATION);
        when(intent.getExtras()).thenReturn(new Bundle());
        when(intent.getIntExtra(RovFotaHmiConstants.ROV_UPDATE_STATUS_CODE, 0)).thenReturn(RovFotaHmiConstants.POPUP_ROV_FORCED_UPDATE);
        softwareUpdateReceiver.onReceive(mContext, intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_PROGRESS_MSG
     * extras - not null
     * progress - 7
     */
    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_PROGRESS_MSG_ifIf() throws Exception {
        Bundle bundle = mock(Bundle.class);
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_PROGRESS_MSG);
        when(intent.getIntExtra(RovFotaHmiConstants.ROV_UPDATE_STATUS_CODE, 0)).thenReturn(RovFotaHmiConstants.POPUP_ROV_UPDATE_AVAILABLE);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getInt(RovFotaHmiConstants.EXTRA_OTA_PROGRESS_INT)).thenReturn(-1);
        softwareUpdateReceiver.onReceive(mContext, intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_PROGRESS_MSG
     * extras - not null
     * progress - 0
     */
    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_PROGRESS_MSG_ifElse() throws Exception {
        Bundle bundle = mock(Bundle.class);
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_PROGRESS_MSG);
        when(intent.getIntExtra(RovFotaHmiConstants.ROV_UPDATE_STATUS_CODE, 0)).thenReturn(RovFotaHmiConstants.POPUP_ROV_UPDATE_AVAILABLE);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getInt(RovFotaHmiConstants.EXTRA_OTA_PROGRESS_INT)).thenReturn(RovFotaHmiConstants.SOFTWARE_UPDATE_WAITING_PROGRESS_NUMBER);
        softwareUpdateReceiver.onReceive(mContext, intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_PROGRESS_MSG
     * extras -  null
     */
    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_PROGRESS_MSG_else() throws Exception {
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_PROGRESS_MSG);
        when(intent.getIntExtra(RovFotaHmiConstants.ROV_UPDATE_STATUS_CODE, 0)).thenReturn(RovFotaHmiConstants.POPUP_ROV_UPDATE_AVAILABLE);
        when(intent.getExtras()).thenReturn(null);
        softwareUpdateReceiver.onReceive(mContext, intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_COMPLETE
     * extras -  not null
     */

    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_COMPLETE_if() throws Exception {
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_COMPLETE);
        when(intent.getExtras()).thenReturn(PowerMockito.mock(Bundle.class));
        softwareUpdateReceiver.onReceive(mContext, intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_COMPLETE
     * extras -   null
     */
    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_COMPLETE_else() throws Exception {
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_COMPLETE);
        softwareUpdateReceiver.onReceive(mContext, intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_ERROR_MSG
     * extras -  not null
     * errorCode - ERROR_UPDATE_FAILED
     */
    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_ERROR_MSG__ERROR_UPDATE_FAILED() throws Exception {
        RovSoftwareUpdateErrorPopupPU0969 rovSoftwareUpdateErrorPopupPU0969 = mock(RovSoftwareUpdateErrorPopupPU0969.class);
        whenNew(RovSoftwareUpdateErrorPopupPU0969.class).withAnyArguments().thenReturn(rovSoftwareUpdateErrorPopupPU0969);
        doNothing().when(rovSoftwareUpdateErrorPopupPU0969).show(new SoftwareUpdateData());
        Bundle bundle = mock(Bundle.class);
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_ERROR_MSG);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getInt(RovFotaHmiConstants.EXTRA_OTA_ERROR_INT)).thenReturn(RovFotaHmiConstants.ERROR_UPDATE_FAILED);
        softwareUpdateReceiver.onReceive(mContext, intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_ERROR_MSG
     * extras -  not null
     * errorCode - ERROR_UPDATE_FAILED_REVERTED
     */
    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_ERROR_MSG__ERROR_UPDATE_FAILED_REVERTED() throws Exception {
        RovSoftwareUpdateErrorPopupPU0970 rovSoftwareUpdateErrorPopupPU0970 = mock(RovSoftwareUpdateErrorPopupPU0970.class);
        whenNew(RovSoftwareUpdateErrorPopupPU0970.class).withAnyArguments().thenReturn(rovSoftwareUpdateErrorPopupPU0970);
        doNothing().when(rovSoftwareUpdateErrorPopupPU0970).show(new SoftwareUpdateData());
        Bundle bundle = mock(Bundle.class);
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_ERROR_MSG);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getInt(RovFotaHmiConstants.EXTRA_OTA_ERROR_INT)).thenReturn(RovFotaHmiConstants.ERROR_UPDATE_FAILED_REVERTED);
        softwareUpdateReceiver.onReceive(mContext, intent);
    }


    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_REBOOT_REQUEST
     * if
     */
    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_REBOOT_REQUEST_if() throws Exception {
        when(softwareUpdatePopupPresenter.isShowing(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_PROGRESS)).thenReturn(true);
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_REBOOT_REQUEST);
        when(intent.getExtras()).thenReturn(new Bundle());
        softwareUpdateReceiver.onReceive(mContext, intent);

    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_REBOOT_REQUEST
     * else
     */
    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_REBOOT_REQUEST_else() throws Exception {
        when(softwareUpdatePopupPresenter.isShowing(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_PROGRESS)).thenReturn(false);
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_REBOOT_REQUEST);
        when(intent.getExtras()).thenReturn(new Bundle());
        softwareUpdateReceiver.onReceive(mContext, intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_CLOSE
     * else
     */
    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_CLOSE_if_if_if() throws Exception {
        when(softwareUpdatePopupPresenter.isShowing(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE)).thenReturn(true);
        when(softwareUpdatePopupPresenter.isShowing(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE_SECOND)).thenReturn(true);
        when(softwareUpdatePopupPresenter.isShowing(RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0968)).thenReturn(true);
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_CLOSE);
        when(intent.getExtras()).thenReturn(new Bundle());
        softwareUpdateReceiver.onReceive(mContext, intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_CLOSE
     * else
     */
    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_CLOSE_else_else_else() throws Exception {
        when(softwareUpdatePopupPresenter.isShowing(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE)).thenReturn(false);
        when(softwareUpdatePopupPresenter.isShowing(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE_SECOND)).thenReturn(false);
        when(softwareUpdatePopupPresenter.isShowing(RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0968)).thenReturn(false);
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_CLOSE);
        when(intent.getExtras()).thenReturn(new Bundle());
        softwareUpdateReceiver.onReceive(mContext, intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_CONNECTIVITY
     */
    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_CONNECTIVITY() throws Exception {
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_CONNECTIVITY);
        when(intent.getExtras()).thenReturn(new Bundle());
        softwareUpdateReceiver.onReceive(mContext, intent);

    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_ESTIMATED_TIME
     */
    @Test
    public void testOnReceive_ACTION_ROV_ESTIMATED_TIME() throws Exception {
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_ESTIMATED_TIME);
        when(intent.getExtras()).thenReturn(new Bundle());
        softwareUpdateReceiver.onReceive(mContext, intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_ROV_UPDATE_NOTIFICATION
     * intent.getAction - ACTION_ROV_UPDATE_VEHICLE_LINE_MSG
     */
    @Test
    public void testOnReceive_ACTION_ROV_UPDATE_VEHICLE_LINE_MSG() throws Exception {
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_ROV_UPDATE_VEHICLE_LINE_MSG);
        when(intent.getExtras()).thenReturn(new Bundle());
        softwareUpdateReceiver.onReceive(mContext, intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - CATEGORY_CONFIRMATION_POPUP
     * intent.getAction - ACTION_TYPE_CONFIRMATION_POPUP
     */
    @Test
    public void testOnReceiver_CATEGORY_CONFIRMATION_POPUP__ACTION_TYPE_CONFIRMATION_POPUP() throws Exception{
        when(intent.hasCategory(RovFotaHmiConstants.CATEGORY_CONFIRMATION_POPUP)).thenReturn(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_TYPE_CONFIRMATION_POPUP);
        softwareUpdateReceiver.onReceive(mContext,intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - HU_ROV_DISABLED_ITEM_FOTA_ACTION
     * if
     */
    @Test
    public void testOnReceive_HU_ROV_DISABLED_ITEM_FOTA_ACTION_if()throws Exception{
        SoftwareUpdateData.setRovFotaLockStatus(true);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.HU_ROV_DISABLED_ITEM_FOTA_ACTION);
        softwareUpdateReceiver.onReceive(mContext,intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - HU_ROV_DISABLED_ITEM_FOTA_ACTION
     * else
     */
    @Test
    public void testOnReceive_HU_ROV_DISABLED_ITEM_FOTA_ACTION_else()throws Exception{
        SoftwareUpdateData.setRovFotaLockStatus(false);
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.HU_ROV_DISABLED_ITEM_FOTA_ACTION);
        softwareUpdateReceiver.onReceive(mContext,intent);
    }
    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - ACTION_USER_INTERACTION_FROM_POPUP
     */
    @Test
    public void testOnReceive_ACTION_USER_INTERACTION_FROM_POPUP()throws Exception{
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_USER_INTERACTION_FROM_POPUP);
        softwareUpdateReceiver.onReceive(mContext,intent);
    }

    /**
     * @brief Method for testing onReceive
     * intent.hasCategory - ACTION_USER_INTERACTION_FROM_POPUP
     */
    @Test
    public void testOnReceive_else()throws Exception{
        when(intent.getAction()).thenReturn(RovFotaHmiConstants.ACTION_FINISH);
        softwareUpdateReceiver.onReceive(mContext,intent);
    }


}