package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.normalrvc;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({NormalRvcServiceManager.class, ComponentName.class})
public class NormalRvcServiceManagerTest {

    NormalRvcServiceManager mNormalRvcServiceManager;

    @Mock
    ComponentName mComponentName;

    @Mock
    IBinder mIBinder;

    @Mock
    Context mContext;

    @Mock
    NormalRvcServiceInterface mNormalRvcServiceInterface;

    @Mock
    LogUtility mLogUtility;


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mNormalRvcServiceManager = NormalRvcServiceManager.getInstance();
        Whitebox.setInternalState(mNormalRvcServiceManager, "mNormalRvcServiceInterface", mNormalRvcServiceInterface);
        Whitebox.setInternalState(mNormalRvcServiceManager, "mLoggerInstance", mLogUtility);

    }

    @Test
    public  void test_onServiceDisconnected() {
     mNormalRvcServiceManager.onServiceDisconnected(mComponentName);
    }

    @Test
    public  void test_onServiceConnected() {
        mNormalRvcServiceManager.onServiceConnected(mComponentName, mIBinder);
    }
    @Test
    public  void test_onServiceConnected_else() {
        Whitebox.setInternalState(mNormalRvcServiceManager, "mNormalRvcServiceInterface", (Object[]) null);

        mNormalRvcServiceManager.onServiceConnected(mComponentName, mIBinder);
    }


    @Test
    public  void test_notifyDelayStatus() throws Exception {
        mNormalRvcServiceManager.notifyDelayStatus(true);
    }

    @Test
    public  void test_notifyGuidelineStatus() throws Exception {
        mNormalRvcServiceManager.notifyGuidelineStatus(true);
    }

    @Test
    public  void test_notifySwingDoorStatus() throws Exception {
        mNormalRvcServiceManager.notifySwingDoorStatus(true);
    }

    @Test
    public  void test_getGuidelineStatus() {
        Whitebox.setInternalState(mNormalRvcServiceManager, "mNormalRvcServiceInterface", mNormalRvcServiceInterface);

        mNormalRvcServiceManager.getGuidelineStatus();
    }


    @Test
    public  void test_getGuidelineStatus_null() {
        Whitebox.setInternalState(mNormalRvcServiceManager, "mNormalRvcServiceInterface", (Object[]) null);
        mNormalRvcServiceManager.getGuidelineStatus();
    }

    @Test
    public  void test_bindNormalRvcService() {
        mNormalRvcServiceManager.bindNormalRvcService(mContext);
    }

}