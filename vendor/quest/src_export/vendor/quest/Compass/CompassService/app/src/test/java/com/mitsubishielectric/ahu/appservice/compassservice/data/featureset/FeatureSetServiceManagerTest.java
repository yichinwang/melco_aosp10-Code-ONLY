package com.mitsubishielectric.ahu.appservice.compassservice.data.featureset;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;


import static org.powermock.api.mockito.PowerMockito.mock;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IFeatureSetService.class})
public class FeatureSetServiceManagerTest {

    FeatureSetServiceManager mFeatureSetServiceManager;

    @Mock
    Context mContext;

    @Mock
    ComponentName mComponentName;

    @Mock
    IBinder mIBinder;

    /**
     * Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test_featureSetServiceManager() {
        Constructor<FeatureSetServiceManager>  featureSetServiceManager = Whitebox.getConstructor(FeatureSetServiceManager.class);
        Assert.assertNotNull(featureSetServiceManager);
    }

    @Test
    public void test_getInstance() {
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        Assert.assertNotNull(mFeatureSetServiceManager);
    }

    @Test
    public void test_bindFeatureSetService() {
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        mFeatureSetServiceManager.bindFeatureSetService(mContext);
    }

    @Test
    public void test_onServiceConnected() throws Exception {
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        PowerMockito.mockStatic(IFeatureSetService.Stub.class);
        IFeatureSetService.Stub featureSetService = mock(IFeatureSetService.Stub.class);
        mFeatureSetServiceManager.onServiceConnected(mComponentName, mIBinder);
    }

    @Test
    public void test_onServiceDisconnected() throws Exception{
       mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
       Field context = mFeatureSetServiceManager.getClass().getDeclaredField("mContext");
       context.setAccessible(true);
       context.set(mFeatureSetServiceManager, mContext);
       mFeatureSetServiceManager.onServiceDisconnected(mComponentName);
    }

    @Test
    public void test_getLofcStatus() throws Exception {
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        Boolean mIsLofcEnabled = true;
        Field context = mFeatureSetServiceManager.getClass().getDeclaredField("mIsLofcEnabled");
        context.setAccessible(true);
        context.set(mFeatureSetServiceManager, mIsLofcEnabled);
        Assert.assertEquals(true, mFeatureSetServiceManager.getLofcStatus());

    }

    @Test
    public void test_isCompassAvailable() throws Exception {
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        Boolean mIsCompassAvailable = true;
        Field isCompassAvailable = mFeatureSetServiceManager.getClass().getDeclaredField("mIsCompassAvailable");
        isCompassAvailable.setAccessible(true);
        isCompassAvailable.set(mFeatureSetServiceManager, mIsCompassAvailable);
        Assert.assertEquals(true, mFeatureSetServiceManager.isCompassAvailable());

    }

}
