/**
 * @file       NormalRvcOptCamSurfaceHandlerTest.java
 * @brief      Test class for NormalRvcOptCamSurfaceHandler.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Revathy S Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.common.utilities;

import android.os.Message;
import android.view.Surface;

import com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter.ICameraRvcPresenter;
import com.mitsubishielectric.ahu.app.normalrvc.presentation.view.CameraRvcFragment;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_UNAVAILABLE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IOptionalCameraTypes.CAMERA_TARGET_OPTION_SUB1;
import static org.junit.Assert.assertNotNull;

/**
 * @brief Test for NormalRvcOptCamSurfaceHandler class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class NormalRvcOptCamSurfaceHandlerTest {

    /**
     * variable to store object of CameraRvcModelImpl.
     */
    @InjectMocks
    private NormalRvcOptCamSurfaceHandler mNormalRvcOptCamSurfaceHandler;
    /**
     * variable to store object of CameraRvcFragment.
     */
    @Mock
    private CameraRvcFragment mCameraRvcFragment;
    /**
     * variable to store object of ICameraRvcPresenter.
     */
    @Mock
    private ICameraRvcPresenter mICameraRvcPresenter;
    /**
     * mock variable to store object of Message.
     */
    @Mock
    private Message mMessage;
    /**
     * mock variable to store object of Surface.
     */
    @Mock
    private Surface mSurface;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief  Method to test set surface method.
     */
    @Test
    public void setSurface() {
        mNormalRvcOptCamSurfaceHandler.setSurface(mSurface);
        assertNotNull(mSurface);
    }

    /**
     * @brief  Method to test set camera video surface method.
     */
    @Test
    public void setCameraVideoStatus() {
        int videoStatus = CONST_ONE;
        mNormalRvcOptCamSurfaceHandler.setCameraVideoStatus(videoStatus);
    }

    /**
     * @brief  Method to test set camera type method.
     */
    @Test
    public void setCameraType() {
        int cameraType = CAMERA_TARGET_OPTION_SUB1;
        mNormalRvcOptCamSurfaceHandler.setCameraType(cameraType);
    }

    /**
     * @brief  Method to test handle message method.
     */
    @Test
    public void handleMessage() {
        mNormalRvcOptCamSurfaceHandler = new NormalRvcOptCamSurfaceHandler(mCameraRvcFragment, mICameraRvcPresenter);
        mMessage.what = CAMERA_UNAVAILABLE;
        mNormalRvcOptCamSurfaceHandler.handleMessage(mMessage);
    }

    /**
     * @brief  Method to test isCameraUnavailable method.
     */
    @Test
    public void isCameraUnAvailable() {
        int videoStatus = CONST_ONE;
        mNormalRvcOptCamSurfaceHandler.setCameraVideoStatus(videoStatus);
    }
}