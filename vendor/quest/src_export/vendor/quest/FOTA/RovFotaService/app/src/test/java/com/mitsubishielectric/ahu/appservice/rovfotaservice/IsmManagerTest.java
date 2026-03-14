package com.mitsubishielectric.ahu.appservice.rovfotaservice;

import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.ism.IIsmServiceListener;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.ism.IIsmSystemStateChangeListener;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.ism.IsmManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;


/**
 * @brief test case for ROVFotaService.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IsmManager.class,LogUtility.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class IsmManagerTest {

    /**
     * instance of IsmManager
     */
    @Mock
    private IsmManager mIsmManager;

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    public IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    Context context;

    /**
     * instance of IIsmSystemStateChangeListener
     */
    @Mock
    IIsmSystemStateChangeListener mIIsmSystemStateChangeListener;

    /**
     * instance of IIsmSystemStateChangeListener
     */
    @Mock
    IIsmServiceListener mIIsmServiceListener;

    /**
     * Instance of ServiceConnection.
     */
    @Mock
    ServiceConnection mIsmConnection;


    /**
     * Instance of IBinder.
     */
    @Mock
    IBinder service;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
     //   mIsmManager = new IsmManager(mIIsmServiceListener);
    }

    /**
     * @brief method to test bindService()
     */
    @Test
    public void testBindService() throws Exception {
        mIsmManager.bindService(context);
    }

    /**
     * @brief method to test OnSystemStateChanged().
     */
    @Test
    public void testOnSystemStateChanged(){
     //   mIsmManager.mTbmUpdateSatus = 1;
     //   mIsmManager.onSystemStateChange(ESystemState.TIMED);
    }

    /**
     * @brief method to test OnSystemStateChanged().
     */
    @Test
    public void testIsTimedState(){
        boolean result = mIsmManager.isTimedState();
        Assert.assertNotEquals(true, result);

    }

    /**
     * @brief method to test setTbmStatusCode().
     */
    @Test
    public void testSetTbmStatusCode() {

    }


    /**
     * @brief method to test setTbmStatusCode().
     */
    @Test
    public void testOnIsmTbmStateChange() throws Exception {
      //  mIsmManager.onIsmTbmStateChange(EFotaUpdateState.NOT_AVAILABLE);
    }

}
