/**
 * @file      SoftwareUpdatePopupPresenterTest.java
 * @brief     Test class for SoftwareUpdatePopupPresenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Krishnendhu
 */
package com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter;

import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.IRoVServiceCallback;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.RovSoftwareUpdatePopupModel;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief test class for SoftwareUpdatePopupPresenter.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class SoftwareUpdatePopupPresenterTest {

    @Mock
    LogUtility mLogUtility;

    @Mock
    Context mContext;

    /**
     * Instance of ISoftwareUpdatePopupPresenter.
     */
    @Mock
    ISoftwareUpdatePopupPresenter sInstance;

    /**
     * Instance of RovSoftwareUpdatePopupModel.
     */
    @Mock
    RovSoftwareUpdatePopupModel mSoftwareUpdatePopupModel;

    /**
     * Instance of SoftwareUpdatePopupPresenter.
     */
//    @InjectMocks
    SoftwareUpdatePopupPresenter softwareUpdatePopupPresenter;

    /**
     * Instance of ExtPopupReqInfo.
     */
    @Mock
    ExtPopupReqInfo extPopupReqInfo;

    /**
     * Instance of ExtPopupNotificationListener.
     */
    @Mock
    ExtPopupNotificationListener extPopupNotificationListener;

    /**
     * Instance of ExtPopupUpdateInfo.
     */
    @Mock
    ExtPopupUpdateInfo extPopupUpdateInfo;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID)).thenReturn(mLogUtility);

        sInstance = SoftwareUpdatePopupPresenter.getInstance();

        Field field = sInstance.getClass().getDeclaredField("mSoftwareUpdatePopupModel");
        field.setAccessible(true);
        field.set(sInstance,mSoftwareUpdatePopupModel);

    }

    /**
     * @brief TEst method to get the instance of SoftwareUpdatePopupPresenter
     */
    @Test
    public void testGetInstance() throws Exception {
        ISoftwareUpdatePopupPresenter result = SoftwareUpdatePopupPresenter.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Test method used to initialize the services.
     */
    @Test
    public void testInitialize() throws Exception {
        sInstance.initialize(null);
    }

    @Test
    public void testSetupPopupBinder() throws Exception{
        IBinder binder = mock(IBinder.class);
        sInstance.setPopUpBinder(binder);
    }

    /**
     * @brief Test method used to show popup.
     */
    @Test
    public void testShowPopup() throws Exception {
        //when(mSoftwareUpdatePopupModel.showPopup(anyInt(), extPopupReqInfo, extPopupNotificationListener)).thenReturn(0);
        int result = sInstance.showPopup(0, null, null);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method used to update popup.
     */
    @Test
    public void testUpdatePopup() throws Exception {
        //when(mSoftwareUpdatePopupModel.updatePopup(anyInt(), extPopupUpdateInfo)).thenReturn(true);

        boolean result = sInstance.updatePopup(0, null);
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test method used to dismiss popup.
     */
    @Test
    public void testDismissPopup() throws Exception {
//        when(mSoftwareUpdatePopupModel.dismissPopup(anyInt())).thenReturn(true);

        boolean result = sInstance.dismissPopup(0);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test method used to dismiss all popup.
     */
    @Test
    public void testDismissAllPopup() throws Exception {
        sInstance.dismissAllPopup();
    }

    /**
     * @brief Test method used to register intent for popup.
     */
    @Test
    public void testRegisterIntent() throws Exception {
        List<Intent> intentList = new ArrayList<>();
        intentList.add(Intent.getIntent(Intent.ACTION_DEFINE));
        sInstance.registerIntent(intentList, 0);
    }

    /**
     * @brief Test method used to find popup is showing.
     */
    @Test
    public void testIsShowing() throws Exception {
        when(mSoftwareUpdatePopupModel.isShowing(anyInt())).thenReturn(true);

        boolean result = sInstance.isShowing(0);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test method used to get receipt number.
     */
    @Test
    public void testGetReceiptNumber() throws Exception {
        when(mSoftwareUpdatePopupModel.isShowing(anyInt())).thenReturn(true);
        when(mSoftwareUpdatePopupModel.getReceiptNumber(anyInt())).thenReturn(0);

        int result = sInstance.getReceiptNumber(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSetServiceCallback() throws Exception{
        IRoVServiceCallback iRoVServiceCallback = mock(IRoVServiceCallback.class);
        sInstance.setServiceCallback(iRoVServiceCallback);
    }

    @Test
    public void testSystemState() throws Exception{
        sInstance.setSystemState(true);
    }

    @Test
    public void testStartUserInteractionThread() throws Exception{
        sInstance.startUserInteractionThread();
    }

    @Test
    public void testRescheduleUserInteractionThread() throws Exception{
        sInstance.rescheduleUserInteractionThread();
    }

    @Test
    public void testCancelUserInteractionThread() throws Exception{
        sInstance.cancelUserInteractionThread();
    }
}