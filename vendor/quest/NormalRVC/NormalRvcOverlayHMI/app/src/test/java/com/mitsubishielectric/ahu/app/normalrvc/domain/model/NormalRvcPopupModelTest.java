package com.mitsubishielectric.ahu.app.normalrvc.domain.model;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.longThat;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;


/**
 * @brief Test for CameraRvcModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PopupManager.class,ExtSrvManager.class, LogUtility.class})
public class NormalRvcPopupModelTest {
    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;
    /**
     * Instance of PopupServiceConnection.
     */
    @Mock
    NormalRvcPopupModel.PopupServiceConnection mPopupServiceConnection;
    /**
     *List of Popups Status.
     */
    @Mock
    HashMap<Integer, Integer> mPopupStatusList;
    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;
    /**
     * Instance of ExtServiceManager.
     */
    @Mock
    ExtSrvManager mExtSrvManager;
    /**
     * Instance of softwareUpdatePopupModel.
     */
    @Mock
    NormalRvcPopupModel mNormalRvcPopupPresenter;
    /**
     * Instance of ExtPopupReqInfo.
     */
    @Mock
    private ExtPopupReqInfo mReqInfo;
    /**
     * Instance of Intent.
     */
    @Mock
    private Intent mIntent;
    /**
     * Instance of ExtPopupNotificationListener.
     */
    @Mock
    private ExtPopupNotificationListener mPopupNotificationListener;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        MockitoAnnotations.openMocks(this);
        when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(mLogUtility);
        when(ExtSrvManager.getInstance())
                .thenReturn(mExtSrvManager);
        mContext = mock(Context.class);
        mNormalRvcPopupPresenter = (NormalRvcPopupModel) NormalRvcPopupModel.getInstance(mContext);
        Whitebox.setInternalState(NormalRvcPopupModel.class, "sLogUtility", mLogUtility);
        when(PopupManager.getInstance())
                .thenReturn(mock(PopupManager.class));
    }

    /**
     * @brief Test Method used to initialize the services.
     */
    @Test
    public void test_Initialize() throws Exception {
        Field fieldContext = mNormalRvcPopupPresenter.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mNormalRvcPopupPresenter,mLogUtility);
    }

    @Test
    public void test_getInstance() {
        NormalRvcPopupModel.getInstance(mContext);
    }

    /**
     * @brief Test Method used to show popup.
     */
    @Test
    public void test_ShowPopup() throws Exception {
        int result = mNormalRvcPopupPresenter.showPopup(mReqInfo, mPopupNotificationListener);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Test Method used to show popup.
     */
    @Test
    public void test_Show() throws Exception {
        int result = mNormalRvcPopupPresenter.show(mReqInfo, mPopupNotificationListener);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test Method used to update popup.
     */
    @Test
    public void test_UpdatePopup() throws Exception {
        int result = mNormalRvcPopupPresenter.showPopup(mReqInfo, mPopupNotificationListener);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Test Method used to dismiss current showing popup.
     */
    @Test
    public void test_DismissPopup() throws Exception {
        mIntent = mock(Intent.class);
        when(mIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE)).thenReturn(mIntent);
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        boolean result = mNormalRvcPopupPresenter.dismissPopup(0);
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test Method used ti register intents for receiver.
     */
    @Test
    public void test_RegisterIntent() throws Exception {
        mNormalRvcPopupPresenter.registerIntent(Arrays.asList(mock(Intent.class)),
                0);
    }

    /**
     * @brief Test Method used ti register intents for receiver.
     */
    @Test
    public void test_RegisterFwService() throws Exception {
        mNormalRvcPopupPresenter.registerFwServiceReceiver();
    }

    /**
     * @brief Test Method used ti register intents for receiver.
     */
    @Test
    public void test_rebindRestartService() throws Exception {
        Intent intent = PowerMockito.mock(Intent.class);
        mNormalRvcPopupPresenter.rebindRestartedFwService(intent);
    }

    /**
     * @brief Testcase for test onServiceConnect  method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        NormalRvcPopupModel.PopupServiceConnection popupServiceConnection= mNormalRvcPopupPresenter.new PopupServiceConnection();
        IBinder binder=mock(IBinder.class);
        ComponentName componentName=mock(ComponentName.class);
        popupServiceConnection.onServiceConnected(componentName, binder) ;
    }

    /**
     * @brief Testcase for test onServiceConnect  method
     */
    @Test
    public void test_OnServiceDisConnected() throws Exception {
        NormalRvcPopupModel.PopupServiceConnection popupServiceConnection= mNormalRvcPopupPresenter.new PopupServiceConnection();
        IBinder binder=mock(IBinder.class);
        ComponentName componentName=mock(ComponentName.class);
        popupServiceConnection.onServiceDisconnected(componentName);

    }
}
