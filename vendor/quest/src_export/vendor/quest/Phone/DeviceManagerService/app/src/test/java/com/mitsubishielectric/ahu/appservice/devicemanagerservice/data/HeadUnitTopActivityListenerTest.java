package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.IProcessObserver;
import android.app.TaskStackListener;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.HeadUnitTopActivityListener;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.powermock.api.mockito.PowerMockito.mock;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({ActivityManager.class, LogUtility.class, BluetoothAdapter.class, GlobalConstants.class, BidiFormatter.class, ProjectionProxy.class, DeviceData.class})
public class HeadUnitTopActivityListenerTest {
    /**
     * Variable to store the object of IActivityManager.
     */
    @Mock
    private IActivityManager mIActivityManager;

    /**
     * Variable to store the object of AlexaAdapterLog.
     */
    @Mock

    /**
     * Variable to store the object of LogUtility.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store the object of IProcessObserver.
     */
    private TaskStackListener mTaskStackListener;

    /**
     * Variable to store the object of ScreenManager.
     */
    private IProcessObserver.Stub mProcessObserver;

    /**
     * Variable to store the object of Context.
     */
    private HeadUnitTopActivityListener mHeadUnitTopActivityListener;

    /**
     * Variable to store the object of ActivityManager.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store the object of ActivityManager.
     */
    private ActivityManager mActivityManager;

    /**
     * Method to setup test app.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ActivityManager.class);
        MockitoAnnotations.openMocks(this);
        mLogUtility = mock(LogUtility.class);

        mHeadUnitTopActivityListener = HeadUnitTopActivityListener.getsInstance();
        Whitebox.setInternalState(mHeadUnitTopActivityListener,
                "mIActivityManager", mIActivityManager);
        PowerMockito.when(ActivityManager.getService())
                .thenReturn(mIActivityManager);
        mTaskStackListener = Whitebox.getInternalState(mHeadUnitTopActivityListener,
                "mTaskStackListener");

        Whitebox.setInternalState(mHeadUnitTopActivityListener, "mLogUtility", mLogUtility);
    }

    /**
     * Method to test init.
     */
    @Test
    public void testInit() {
        mHeadUnitTopActivityListener.init(mContext, mock(HeadUnitTopActivityListener.ITopActivityStatusListener.class));
    }


    /**
     * Method to test isPhoneScreenCurrentlyShowing.
     */
    @Test
    public void test_isPhoneScreenCurrentlyShowing() {
        mHeadUnitTopActivityListener.isPhoneScreenCurrentlyShowing();
    }

    /**
     * Method to test isProjectionScreenShowing.
     */
    @Test
    public void test_isProjectionScreenShowing() {
        mHeadUnitTopActivityListener.isProjectionScreenShowing();
    }


}
