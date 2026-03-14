/**
 * @file       PopupControlManagerTest.java
 * @brief      This file contains the Junit test cases for PopupControlManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.popup;

import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;

/** 
 * @brief Class contains the JUnit test cases for PopupControlManager class.
 * All the test cases for methods in the PopupControlManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PopupManager.class, PopupControlManager.class, LogUtility.class})
@PowerMockIgnore("org.mockito.*")
public class PopupControlManagerTest {

    /**
     * Variable to store mocked object of PopupControlManager.
     */
    @InjectMocks
    private PopupControlManager popupControlManager;

    /**
     * Variable to store mocked object of PopupManager.
     */
    @Mock
    private PopupManager popupManager;

    /**
     * Variable to store mocked object of ExtPopupReqInfo.
     */
    @Mock
    private ExtPopupReqInfo extPopupReqInfo;

    /**
     * Variable to store mocked object of IPopupObserver.
     */
    @Mock
    private IPopupObserver popupObserver;

    /**
     * Variable to store mocked object of Intent.
     */
    @Mock
    private Intent mIntent;

    /**
     * Variable to store mocked object of IBinder.
     */
    @Mock
    private IBinder mBinder;

    /**
     * Variable to store mocked object of ExtPopupNotificationListener.
     */
    @Mock
    private ExtPopupNotificationListener extPopupNotificationListener;

    /**
     * Variable to store mocked object of ExtPopupUpdateInfo.
     */
    @Mock
    private ExtPopupUpdateInfo extPopupUpdateInfo;

    /**
     * Method to be called before a test case
     */

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        popupControlManager = PopupControlManager.getInstance();
    }

    /**
     * Method to test getInstance.
     */
    @Test
    public void testGetInstance() {
        PopupControlManager result = PopupControlManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * Method to test show & cancel.
     */
    @Test
    public void testCancel() throws RemoteException {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().cancel(0, true)).thenReturn(true);
        int receiptNumber = popupControlManager.show(0, extPopupReqInfo, extPopupNotificationListener);
        boolean result = popupControlManager.cancel(receiptNumber, true);
        Assert.assertEquals(true, result);
    }

    /**
     * Method to test show & cancel in invalid case.
     */
    @Test
    public void testCancelInvalid() throws RemoteException {
        mockStatic(PopupManager.class);
        int receiptNumber = popupControlManager.show(0, extPopupReqInfo, null);
        boolean result = popupControlManager.cancel(receiptNumber, true);
    }

    /**
     * Method to test update.
     */
    @Test
    public void testUpdate() throws RemoteException {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().update(0, extPopupUpdateInfo)).thenReturn(true);
        boolean result = popupControlManager.update(0, extPopupUpdateInfo);
        Assert.assertEquals(true, result);
    }

    /**
     * Method to test update in invalid case.
     */
    @Test
    public void testUpdateInvalid() throws RemoteException {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        boolean result = popupControlManager.update(0, extPopupUpdateInfo);
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test update in invalid case.
     */
    @Test
    public void testUpdateInvalid1() throws RemoteException {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().update(0, extPopupUpdateInfo)).thenThrow(RemoteException.class);
        boolean result = popupControlManager.update(0, extPopupUpdateInfo);
        Assert.assertEquals(false, result);
    }



    /**
     * Method to test addObserver.
     */
    @Test
    public void testAddObserver() throws RemoteException {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().addObserver(popupObserver)).thenReturn(true);
        boolean result = popupControlManager.addObserver(popupObserver);
        Assert.assertEquals(true, result);
    }

    /**
     * Method to test addObserver null data.
     */
    @Test
    public void testAddObserverNull() {
        boolean result = popupControlManager.addObserver(null);
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test addObserver invalid case.
     */
    @Test
    public void testAddObserverInvalid() throws RemoteException {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().addObserver(popupObserver)).thenThrow(RemoteException.class);
        boolean result = popupControlManager.addObserver(popupObserver);
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test removeObserver.
     */
    @Test
    public void testRemoveObserver() throws RemoteException {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().removeObserver(popupObserver)).thenReturn(true);
        boolean result = popupControlManager.removeObserver(popupObserver);
        Assert.assertEquals(true, result);
    }

    /**
     * Method to test removeObserver null data.
     */
    @Test
    public void testRemoveObserverNull() {
        boolean result = popupControlManager.removeObserver(null);
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test removeObserver invalid case.
     */
    @Test
    public void testRemoveObserverInvalid() throws RemoteException {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().addObserver(popupObserver)).thenThrow(RemoteException.class);
        boolean result = popupControlManager.removeObserver(popupObserver);
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test getReceiptNumber.
     */
    @Test
    public void testGetReceiptNumber() {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().getReceiptNumber(mIntent)).thenReturn(0);
        int result = popupControlManager.getReceiptNumber(mIntent);

    }

    /**
     * Method to test getReceiptNumber null data.
     */
    @Test
    public void testGetReceiptNumberNull() {
        int result = popupControlManager.getReceiptNumber(null);
        Assert.assertEquals(0, result);
    }

    /**
     * Method to test setPopupBinder.
     */
    @Test
    public void testSetPopupBinder() {
        mockStatic(PopupManager.class);
        popupControlManager.setPopupBinder(mBinder);
    }

    /**
     * Method to test setPopupBinder null data.
     */
    @Test
    public void testSetPopupBinderNull() {
        popupControlManager.setPopupBinder(null);
    }

    /**
     * Method to test createIntent.
     */
    @Test
    public void testCreateIntent() {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().createIntent()).thenReturn(mIntent);
        Intent result = popupControlManager.createIntent();
        Assert.assertEquals(mIntent, result);
    }

    /**
     * Method to test registerIntent.
     */
    @Test
    public void testRegisterIntent() {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().registerIntent(mIntent, 0)).thenReturn(true);
        boolean result = popupControlManager.registerIntent(mIntent, 0);
        Assert.assertEquals(true, result);
    }

    /**
     * Method to test registerIntent for null.
     */
    @Test
    public void testRegisterIntentNull() {
        Intent mIntent = null;
        boolean result = popupControlManager.registerIntent(mIntent, 0);
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test registerIntent.
     */
    @Test
    public void testRegisterIntentException() {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().registerIntent(mIntent, 0)).thenThrow(RuntimeException.class);
        boolean result = popupControlManager.registerIntent(mIntent, 0);
    }

    /**
     * Method to test registerIntent for list.
     */
    @Test
    public void testRegisterIntentList() {
        ArrayList<Intent> list = new ArrayList<>();
        list.add(mIntent);
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().registerIntent(list, 0)).thenReturn(true);
        boolean result = popupControlManager.registerIntent(list, 0);
        Assert.assertEquals(true, result);

    }

    /**
     * Method to test registerIntent null list.
     */
    @Test
    public void testRegisterIntentListInvalid() {
        ArrayList<Intent> list = null;
        boolean result = popupControlManager.registerIntent(list, 0);
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test updatePopUpStatus.
     */
    @Test
    public void testUpdatePopUpStatus() throws RemoteException {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        popupControlManager.update(0, extPopupUpdateInfo);
    }

    /**
     * Method to test dismissPopup.
     */
    @Test
    public void testDismissPopup() throws RemoteException {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().cancel(0, true)).thenReturn(true);
        popupControlManager.dismissResetPopup();
    }

    /**
     * Method to test dismissPopup.
     */
    @Test
    public void testDismissPopupInvalid() throws RemoteException {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().cancel(0, true)).thenThrow(RemoteException.class);
        popupControlManager.dismissResetPopup();
    }

    /**
     * Method to test dismiss all Popup.
     */
    @Test
    public void testDismissAllPopup() throws RemoteException {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().cancel(0, true)).thenReturn(true);
        popupControlManager.dismissResetPopup();
    }

    /**
     * Method to test dismiss all Popup with Invalid .
     */
    @Test
    public void testDismissAllPopupInvalid() throws RemoteException {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().cancel(0, true)).thenThrow(RemoteException.class);
        popupControlManager.dismissResetPopup();
    }

    /**
     * Method to test Get Receipt Number.
     */
    @Test
    public void testGetmReceiptNumber() throws RemoteException {
        int popUpId = SystemSettingServiceConstant.INITIAL_VALUE;
        popupControlManager.getmReceiptNumber(popUpId);
    }

    /**
     * Method to test Set Popup Position.
     */
    @Test
    public void testSetPopupPosition() throws RemoteException {
        int x = SystemSettingServiceConstant.INITIAL_VALUE, y = SystemSettingServiceConstant.INITIAL_VALUE;
        popupControlManager.setPopupPosition(x,y);
    }

    /**
     * Method to test Set Popup Position.
     */
    @Test
    public void testRemoveIdFromMap() throws RemoteException {
        int receiptNumber = SystemSettingServiceConstant.INITIAL_VALUE;
        popupControlManager.removeIdFromMap(receiptNumber);
    }

    /**
     * Method to test Cancel Active Popup.
     */
    @Test
    public void testCancelActivePopup() throws RemoteException {
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(PopupManager.getInstance().cancel(0, true)).thenReturn(true);
        popupControlManager.cancelActivePopup();
    }

}
