/**
 * @file       EngModeListPresenterTest.java
 * @brief      This file contains test implementation of EngModeListPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.presenter;

import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeDataSource;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListModel;
import com.mitsubishielectric.ahu.app.engmode.presentation.view.IEngModeListView;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for EngModeListPresenter class.
 */
@RunWith(RobolectricTestRunner.class)
@PrepareForTest({EngModeListPresenter.class,IEngModeListView.class})
public class EngModeListPresenterTest {
    
    /**
     * variable to store mock object of EngModeListPresenter.
     */
    EngModeListPresenter mEngModeListPresenter;

    /**
     * variable to store mock object of EngModeListModel.
     */
    EngModeListModel mEngModeListModel;

    /**
     * variable to store mock object of EngModeListView.
     */
    @Mock
    IEngModeListView mEngModeListView;

    /**
     * Variable to hod EngMode list.
     */
    @Mock
    ArrayList<EngModeListItem> mEngModeList;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to be called after a test case to release the resources
     */
    @After
    public void tearDown(){
        mEngModeList = null;
    }
    
    /**
     * Method to load EngMode list data
     */
    public void initEngModeListData() {
        EngModeListItem engModeListItems;
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.USB_INFORMATION,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.BT_DEVICES,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.WIFI_ANTENNA_STATUS,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.MICROPHONE_STATUS,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SPEAKER_STATUS,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.PROJECTION_MODE_STATUS,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.RESTORE_USER_DATA,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.DOWNLOAD_USER_DATA,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.CAMERA_MODE,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        engModeListItems = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SETTINGS,
                0, "1", 0);
        mEngModeList.add(engModeListItems);
        //mEngModeListItems.addAll(mEngModeList);

    }

    /**
     * Method to test loadEngModeList.
     */
    @Test
    public void test_loadEngModeList() throws IllegalAccessException, NoSuchFieldException {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        when(mEngModeListModel.getEngModeMainList()).thenReturn(mEngModeList);
        mEngModeListPresenter.loadEngModeList();
        verify(mEngModeListView, times(1)).updateEngModeList(mEngModeList);
    }

    /**
     * Method to test loadEngModeList.
     */
    @Test
    public void test_loadEngModeList_invalid() throws IllegalAccessException, NoSuchFieldException {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        when(mEngModeListModel.getEngModeMainList()).thenReturn(null);
        mEngModeListPresenter.loadEngModeList();
        verify(mEngModeListView, times(0)).
                updateEngModeList(mEngModeListModel.getEngModeMainList());
    }

    /**
     * Method to test loadEngModeDetails for system info.
     */
    @Test
    public void test_loadEngModeDetails_system_info() throws NoSuchFieldException, IllegalAccessException {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        int index = EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION;
        mEngModeListPresenter.loadEngModeDetails(index);
        verify(mEngModeListModel, times(1)).
                updateEngModeDetails(index);
    }

    /**
     * Method to test loadEngModeDetails for system status.
     */
    @Test
    public void test_loadEngModeDetails_system_status() throws NoSuchFieldException, IllegalAccessException {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        int index = EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS;
        mEngModeListPresenter.loadEngModeDetails(index);
        verify(mEngModeListModel, times(1)).
                updateEngModeDetails(index);
    }

    /**
     * Method to test loadEngModeDetails for settings.
     */
    @Test
    public void test_loadEngModeDetails_system_settings() throws NoSuchFieldException, IllegalAccessException {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        int index = EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS;
        mEngModeListPresenter.loadEngModeDetails(index);
        verify(mEngModeListModel, times(1)).
                updateEngModeDetails(index);
    }

    /**
     * Method to test loadEngModeDetails for camera mode.
     */
    @Test
    public void test_loadEngModeDetails_camera_Screen() throws NoSuchFieldException, IllegalAccessException {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        int index = EngModeHmiConstants.EngModeMainList.CAMERA_MODE;
        mEngModeListPresenter.loadEngModeDetails(index);
        verify(mEngModeListView, times(1)).
                loadCameraScreen(index);
    }

    /**
     * Method to test loadEngModeDetails for radio status.
     */
    @Test
    public void test_loadEngModeDetails_radio_status() throws NoSuchFieldException, IllegalAccessException {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        int index = EngModeHmiConstants.EngModeMainList.RADIO_STATUS;
        mEngModeListPresenter.loadEngModeDetails(index);
        verify(mEngModeListModel, times(1)).
                updateEngModeDetails(index);
    }

    /**
     * Method to test startObserver.
     */
    @Test
    public void test_startObserver() throws Exception {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        mEngModeListPresenter.startObserver();
        verify(mEngModeListModel, times(1)).startObserving();
    }

    /**
     * Method to test stopObserver.
     */
    @Test
    public void test_stopObserver() throws Exception {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        mEngModeListPresenter.stopObserver();
        verify(mEngModeListModel, times(1)).stopObserving();
    }

    /**
     * Method to test registerUsbReciever.
     */
    @Test
    public void test_registerUsbReciever() throws Exception {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        mEngModeListPresenter.registerUsbReciever();
        verify(mEngModeListModel, times(1)).registerUsbreceiver();
    }

    /**
     * Method to test unregisterUsbReciever.
     */
    @Test
    public void test_unregisterUsbReciever() throws Exception {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        mEngModeListPresenter.unregisterUsbReciever();
    }

    /**
     * Method to test downloadOrRestoreData.
     */
    @Test
    public void test_downloadOrRestoreData() throws Exception {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        when(mEngModeListModel.isUsbAvailable()).thenReturn(true);
        when(mEngModeListModel.getEngModeMainList()).thenReturn(mEngModeList);
        mEngModeListPresenter.loadEngModeList();
        mEngModeListPresenter.downloadOrRestoreData(EngModeHmiConstants.EngModeMainList.RESTORE_USER_DATA);
        verify(mEngModeListView, times(1)).showProgressBar();
        verify(mEngModeListModel, times(1))
                .downloadOrRestoreDataToUsb(mEngModeList.get(13).getPropertyId(),
                        mEngModeList.get(13).getPropertyValue());
    }

    /**
     * Method to test downloadOrRestoreData.
     */
    @Test
    public void test_downloadOrRestoreData_false() throws Exception {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        when(mEngModeListModel.isUsbAvailable()).thenReturn(false);
        mEngModeListPresenter.downloadOrRestoreData(EngModeHmiConstants.EngModeMainList.DOWNLOAD_USER_DATA);
        verify(mEngModeListView, times(1))
                .displayToast("No USB Device connected");
    }

    /**
     * Method to test dismissDialog.
     */
    @Test
    public void test_dismissDialog() throws Exception {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        mEngModeListPresenter.dismissDialog();
        verify(mEngModeListView, times(1)).dismissProgressBar();
    }

    /**
     * Method to test displayToast.
     */
    @Test
    public void test_displayToast() throws Exception {
        FragmentActivity context = new FragmentActivity();
        mEngModeListPresenter = new EngModeListPresenter(mEngModeListView, context);
        mEngModeListModel = Mockito.mock(EngModeListModel.class);
        Field field3 = mEngModeListPresenter.getClass().getDeclaredField("mEngModeListModel");
        field3.setAccessible(true);
        field3.set(mEngModeListPresenter, mEngModeListModel);
        String displaymessage = "displaymessage";
        mEngModeListPresenter.displayToast(displaymessage);
        verify(mEngModeListView, times(1)).displayToast(displaymessage);
    }

}