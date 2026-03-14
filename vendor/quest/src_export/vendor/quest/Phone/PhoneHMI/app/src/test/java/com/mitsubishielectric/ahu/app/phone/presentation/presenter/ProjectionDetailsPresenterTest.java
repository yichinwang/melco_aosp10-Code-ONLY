/**
 * @file      ProjectionDetailsPresenterTest.java
 * @brief     Test class for projection details
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.domain.model.IProjectionDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.ProjectionDetailsModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.DeviceDetailsFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProjectionDetailsView;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static junit.framework.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Class used for testing ProjectionDetailsPresenter class.
 *
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class ProjectionDetailsPresenterTest {

    /**
     * Instance of ProjectionDetailsPresenter class.
     */
    @InjectMocks
    private ProjectionDetailsPresenter mProjectionDetailsPresenter;

    /**
     * Instance of IPhoneBookPresenter interface.
     */
    @Mock
    private IProjectionDetailsPresenter mIProjectionDetailsPresenter;

    /**
     * Instance of IProjectionDetailsView class.
     */
    @Mock
    private IProjectionDetailsView mProjectionDetailsView;

    /**
     *  Instance of ProjectionDetailsModel class.
     */
    @Mock
    private IProjectionDetailsModel mProjectionDetailsModel;

    /**
     *  Instance of DeviceData class.
     */
    private DeviceData mDeviceData = new DeviceData();

    /**
     * @brief Method invoked initially for calling the constructor.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mIProjectionDetailsPresenter = ProjectionDetailsPresenter.getInstance();
        mProjectionDetailsModel= Mockito.mock(ProjectionDetailsModel.class);
        Field privateFiled = mProjectionDetailsPresenter.getClass()
                .getDeclaredField("mProjectionDetailsModel");
        privateFiled.setAccessible(true);
        privateFiled.set(mProjectionDetailsPresenter,mProjectionDetailsModel);
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = ProjectionDetailsPresenter.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mProjectionDetailsPresenter);
    }

    /**
     * @brief Test function is to add the view.
     */
    @Test
    public void test_addView_not_null(){
        mProjectionDetailsPresenter.addView(mProjectionDetailsView);
    }

    /**
     * @brief Test function is to add the view when projection details view is null.
     */
    @Test
    public  void test_addView_null(){
        mProjectionDetailsPresenter.addView(null);
    }

    /**
     * @brief Test function is to remove the view.
     */
    @Test
    public void test_removeView_not_null(){
        mProjectionDetailsPresenter.removeView(mProjectionDetailsView);
    }

    /**
     * @brief Test function is to remove the view when projection details view is null.
     */
    @Test
    public void test_removeView_null(){
        mProjectionDetailsPresenter.removeView(null);
    }

    /**
     * @brief Test function used to add listener of CallbackManager.
     */
    @Test
    public void test_addCallBackListener() {
        mProjectionDetailsPresenter.addListener();
    }

    /**
     * @brief Test function used to remove listener of CallbackManager.
     */
    @Test
    public void test_removeCallBackListener() {
        mProjectionDetailsPresenter.removeListener();
    }

    /**
     * @brief Method used to notify the service to stop the active projection for the device.
     */
    @Test
    public void test_stopProjection() {
        DeviceData deviceData = mDeviceData;
        int projectionProfileType = PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE;
        mProjectionDetailsPresenter.stopProjection(deviceData, projectionProfileType);
        verify(mProjectionDetailsModel, atLeastOnce()).stopProjection(deviceData, projectionProfileType);
    }

    /**
     * @brief Test Method used to notify the USB device inserted information.
     */
    @Test
    public void test_onUsbDeviceAttached() throws Exception {
        List<IProjectionDetailsView> projectionDetailsViewList = new ArrayList<>();
        projectionDetailsViewList.add(mProjectionDetailsView);

        Field field = mProjectionDetailsPresenter.getClass().getDeclaredField("mProjectionDetailsView");
        field.setAccessible(true);
        field.set(mProjectionDetailsPresenter, projectionDetailsViewList);

        mProjectionDetailsPresenter.onUsbDeviceAttached(mDeviceData);
        verify(mProjectionDetailsView, atLeastOnce()).onUsbDeviceAttached(mDeviceData);
    }

    /**
     * @brief Test Method used to notify the USB device inserted information when projection details view is null
     */
    @Test
    public void test_onUsbDeviceAttached_null() throws Exception {
        List<IProjectionDetailsView> projectionDetailsViewList = new ArrayList<>();
        projectionDetailsViewList.add(null);
        Field field = mProjectionDetailsPresenter.getClass().getDeclaredField("mProjectionDetailsView");
        field.setAccessible(true);
        field.set(mProjectionDetailsPresenter, projectionDetailsViewList);
        mProjectionDetailsPresenter.onUsbDeviceAttached(mDeviceData);
    }

    /**
     * @breif Test method NotifyActivePhoneChangedOnCall.
     */
    @Test
    public void test_processAppDrawerClickEvent() throws Exception {
        mProjectionDetailsPresenter.addView(mProjectionDetailsView);
        mProjectionDetailsPresenter.processAppDrawerClickEvent(null, null, null);
    }

    /**
     * @brief Test Method used to notify the USB device removed information.
     */
    @Test
    public void test_onUsbDeviceDetached() throws Exception {
        List<IProjectionDetailsView> projectionDetailsViewList = new ArrayList<>();
        projectionDetailsViewList.add(mProjectionDetailsView);

        Field field = mProjectionDetailsPresenter.getClass().getDeclaredField("mProjectionDetailsView");
        field.setAccessible(true);
        field.set(mProjectionDetailsPresenter, projectionDetailsViewList);

        mProjectionDetailsPresenter.onUsbDeviceDetached(mDeviceData);
        verify(mProjectionDetailsView, atLeastOnce()).onUsbDeviceDetached(mDeviceData);
    }

    /**
     * @brief Test Method used to notify the USB device removed information when projection details view is null
     */
    @Test
    public void test_onUsbDeviceDetached_null() throws Exception {
        List<IProjectionDetailsView> projectionDetailsViewList = new ArrayList<>();
        projectionDetailsViewList.add(null);
        Field field = mProjectionDetailsPresenter.getClass().getDeclaredField("mProjectionDetailsView");
        field.setAccessible(true);
        field.set(mProjectionDetailsPresenter, projectionDetailsViewList);
        mProjectionDetailsPresenter.onUsbDeviceDetached(mDeviceData);
    }

    /**
     * @brief Test Method used AddListener.
     */
    @Test
    public void testAddListener() throws Exception {
        mProjectionDetailsPresenter.addListener();
    }
    /**
     * @brief Test Method used RemoveListener.
     */
    @Test
    public void testRemoveListener() throws Exception {
        mProjectionDetailsPresenter.removeListener();
    }

    /**
     * @brief Test Method used StartProjection.
     */

    @Test
    public void testStartProjection_Null() throws Exception {
        mProjectionDetailsPresenter.startProjection(null, 0);
    }

    /**
     * @brief Test Method used StartProjection.
     */

    @Test
    public void testStartProjection() throws Exception {
        mProjectionDetailsPresenter.startProjection(mDeviceData,0);
    }
    /**
     * @brief Test Method used StopProjection.
     */
    @Test
    public void testStopProjection() throws Exception {
        mProjectionDetailsPresenter.stopProjection(null, 0);
    }

    /**
     * @brief Test Method used OnCallTransferPopupWaitPressed.
     */
    @Test
    public void testOnCallTransferPopupWaitPressed() throws Exception {
        mProjectionDetailsPresenter.onCallTransferPopupWaitPressed(0, 0);
    }
    /**
     * @brief Test Method used StartProjectionWithId.
     */
    @Test
    public void testStartProjectionWithId() throws Exception {
        mProjectionDetailsPresenter.startProjectionWithId(0, 0);
    }

    /**
     * @brief Test Method used closeCarLifeActivity.
     */
    @Test
    public void testCloseCarLifeActivity() throws Exception {
        mProjectionDetailsPresenter.addView(mProjectionDetailsView);
        mProjectionDetailsPresenter.closeCarLifeActivity();
    }

    /**
     * @brief Test Method used closeCarLifeActivity when projection details view is null
     */
    @Test
    public void testCloseCarLifeActivity_null() throws Exception {
        List<IProjectionDetailsView> projectionDetailsViewList = new ArrayList<>();
        projectionDetailsViewList.add(null);
        Field field = mProjectionDetailsPresenter.getClass().getDeclaredField("mProjectionDetailsView");
        field.setAccessible(true);
        field.set(mProjectionDetailsPresenter, projectionDetailsViewList);
        mProjectionDetailsPresenter.addView(null);
        mProjectionDetailsPresenter.closeCarLifeActivity();
    }

    /**
     * @brief Test Method used carLifeOnFinishStatus.
     */
    @Test
    public void test_carLifeOnFinishStatus() throws Exception {
        mProjectionDetailsPresenter.addView(mProjectionDetailsView);
        mProjectionDetailsPresenter.carLifeOnFinishStatus();
    }

    /**
     * @brief Test Method used carLifeOnFinishStatus when projection details view is null
     */
    @Test
    public void test_carLifeOnFinishStatus_null() throws Exception {
        List<IProjectionDetailsView> projectionDetailsViewList = new ArrayList<>();
        projectionDetailsViewList.add(null);
        Field fieldProjectionDetailsView = mProjectionDetailsPresenter.getClass().getDeclaredField("mProjectionDetailsView");
        fieldProjectionDetailsView.setAccessible(true);
        fieldProjectionDetailsView.set(mProjectionDetailsPresenter, projectionDetailsViewList);
        mProjectionDetailsPresenter.addView(null);
        mProjectionDetailsPresenter.carLifeOnFinishStatus();
    }

    /**
     * @brief Test Method used stopActiveProjection.
     */
    @Test
    public void testStopActiveProjection() throws Exception {
        mProjectionDetailsPresenter.stopActiveProjection();
    }

    /**
     * @brief Test Method used showProjection.
     */
    @Test
    public void testShowProjection() throws Exception {
        mProjectionDetailsPresenter.showProjection(0);
    }

    /**
     * @brief Test Method used onSwitchProjectionPopupClick.
     */
    @Test
    public void testOnSwitchProjectionPopupClick() throws Exception {
        mProjectionDetailsPresenter.onSwitchProjectionPopupClick(0, 0, 0);
    }

    /**
     * @brief Test Method invoked isCarlifeProjectionActive.
     */
    @Test
    public void testIsCarlifeProjectionActive() throws Exception {
        boolean result = mProjectionDetailsPresenter.isCarlifeProjectionActive();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test Method invoked isWirelessCpWifeModeSupportedDeviceActive.
     */
    @Test
    public void testIsWirelessCpWifeModeSupportedDeviceActive() throws Exception {
        boolean result = mProjectionDetailsPresenter.isWirelessCpWifeModeSupportedDeviceActive();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test Method invoked getActiveProjectionProfile.
     */
    @Test
    public void testGetActiveProjectionProfile() throws Exception {
        int result = mProjectionDetailsPresenter.getActiveProjectionProfile();
        Assert.assertNotEquals(1, result);
    }

    /**
     * @brief Test Method invoked getActiveProjectionDeviceId.
     */
    @Test
    public void testGetActiveProjectionDeviceId() throws Exception {
        String result = mProjectionDetailsPresenter.getActiveProjectionDeviceId();
        Assert.assertNotEquals("", result);
    }

    /**
     * @brief Test Method invoked getClScreenShowStatus.
     */
    @Test
    public void test_getClScreenShowStatus() throws Exception {
        Boolean result = mProjectionDetailsPresenter.getClScreenShowStatus();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test Method used setClScreenShowStatus.
     */
    @Test
    public void test_setClScreenShowStatus() throws Exception {
        mProjectionDetailsPresenter.setClScreenShowStatus(false);
    }

    /**
     * @brief Test Method invoked getSupportingProjection.
     */
    @Test
    public void testGetSupportingProjection() throws Exception {
        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        List<Integer> supportingProfiles = new ArrayList<>();
        supportingProfiles.add(profileType);
        Assert.assertNotEquals(supportingProfiles, mProjectionDetailsPresenter.getSupportingProjection(mDeviceData));
    }

    /**
     * @brief Test Method invoked getLastActiveProjectionScreen.
     */
    @Test
    public void test_getLastActiveProjectionScreen(){
        mProjectionDetailsPresenter.getLastActiveProjectionScreen();
    }

    /**
     * @brief Test Method invoked setLastActiveProjectionScreen.
     */
    @Test
    public void test_setLastActiveProjectionScreen(){
        mProjectionDetailsPresenter.setLastActiveProjectionScreen(true);
    }

    /**
     * @brief Test Method invoked isAaAutoConnection.
     */
    @Test
    public void test_isAaAutoConnection(){
        mProjectionDetailsPresenter.isAaAutoConnection(mDeviceData);
    }

    /**
     * @brief Test Method invoked isCpAutoConnection.
     */
    @Test
    public void test_isCpAutoConnection(){
        mProjectionDetailsPresenter.isCpAutoConnection(mDeviceData);
    }
}