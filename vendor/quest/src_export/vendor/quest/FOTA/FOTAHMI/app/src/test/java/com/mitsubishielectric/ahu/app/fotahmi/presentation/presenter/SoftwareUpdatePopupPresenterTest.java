/**
 * @file      SoftwareUpdatePopupPresenterTest.java
 * @brief     Test class for SoftwareUpdatePopupPresenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roney Joseph
 */
package com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter;

import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdatePopupModel;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.ism.IsmManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief test class for SoftwareUpdatePopupPresenter.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, SoftwareUpdatePopupModel.class, PopupManager.class,IsmManager.class, ExtSrvManager.class})
public class SoftwareUpdatePopupPresenterTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of ISoftwareUpdatePopupPresenter.
     */
    @Mock
    ISoftwareUpdatePopupPresenter sInstance;

    /**
     * Instance of SoftwareUpdatePopupModel.
     */
    @Mock
    SoftwareUpdatePopupModel mSoftwareUpdatePopupModel;

    /**
     * Instance of SoftwareUpdatePopupPresenter.
     */
    @Mock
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

    @Mock
    IsmManager ismManager;

    @Mock
    ExtSrvManager extSrvManager;

    @Mock
    PopupManager popupManager;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(SoftwareUpdatePopupModel.class);
        PowerMockito.mockStatic(IsmManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(PopupManager.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        when(IsmManager.getInstance()).thenReturn(ismManager);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        mSoftwareUpdatePopupModel = new SoftwareUpdatePopupModel();
        sInstance = SoftwareUpdatePopupPresenter.getInstance();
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
    public void testSetPopupBinder() throws Exception{
        sInstance.setPopUpBinder(mock(IBinder.class));
    }

    /**
     * @brief Test method used to show popup.
     */
    @Test
    public void testShowPopup() throws Exception {
        Whitebox.setInternalState(sInstance,"mSoftwareUpdatePopupModel", (Object[]) null);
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
        intentList.add(Intent.getIntent(Intent.ACTION_AIRPLANE_MODE_CHANGED));
        sInstance.registerIntent(intentList, 0);
    }

    /**
     * @brief Test method used to find popup is showing.
     */
    @Test
    public void testIsShowing() throws Exception {
        Whitebox.setInternalState(sInstance,"mSoftwareUpdatePopupModel",mSoftwareUpdatePopupModel);
        boolean result = sInstance.isShowing(0);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test method used to get receipt number.
     */
    @Test
    public void testGetReceiptNumber() throws Exception {
        Whitebox.setInternalState(sInstance,"mSoftwareUpdatePopupModel",mSoftwareUpdatePopupModel);
        int result = sInstance.getReceiptNumber(0);
        Assert.assertEquals(-1, result);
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