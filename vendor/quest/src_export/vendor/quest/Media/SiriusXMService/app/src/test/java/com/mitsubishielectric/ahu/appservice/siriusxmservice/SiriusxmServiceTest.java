/*
 * @file      SiriusxmServiceTest.java
 * @brief     SiriusXM service testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */
package com.mitsubishielectric.ahu.appservice.siriusxmservice;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.FwInitialization;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.FeatureSetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmExtendedServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        SiriusxmServiceManager.class, TraceLog.class,
        Service.class,
        SiriusxmExtendedServiceManager.class,
        LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)
/**
 * @brief Junit Test class for SiriusxmService.
 */
public class SiriusxmServiceTest {

    /**
     * Member variable for keeping the SiriusxmService instance
     */
    SiriusxmService mSiriusxmService;

    /**
     * Member variable for keeping the SiriusxmServiceManager instance
     */
    @Mock
    SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Member variable for keeping the Intent instance
     */
    @Mock
    private Intent mIntent;

    /**
     * Member variable for keeping the Intent instance
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping the instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the FwInitialization instance
     */
    @Mock
    private FwInitialization  fwInitialization;

    /**
     * @brief Method which initialize mocks
     * @exception Exception : Throws Exceptions.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        PowerMockito.when(SiriusxmServiceManager.getInstance()).thenReturn(mSiriusxmServiceManager);
        mSiriusxmService = new SiriusxmService();
    }

    /**
     * @brief Method to test onCreate.
     */
    @Test
    public void test_onCreate() {
        mSiriusxmService.onCreate();
    }

    /**
     * @brief Method to test onStartCommand.
     * @exception Exception : Throws Exceptions.
     */
    @Test
    public void test_onStartCommand() throws Exception {
        Bundle bundle = mock(Bundle.class);
        IBinder binder = mock(IBinder.class);
        mIntent.putExtras(bundle);
        when(mIntent.getExtras()).thenReturn(bundle);
        Context context = mock(Context.class);
        //when(mSiriusxmService.getApplicationContext()).thenReturn(context);
        PowerMockito.whenNew(SiriusxmServiceManager.class)
                .withNoArguments()
                .thenReturn(mSiriusxmServiceManager);
        suppress(method(SiriusxmServiceManager.class, "init", Context.class));

        PowerMockito.whenNew(SiriusxmExtendedServiceManager.class)
                .withNoArguments()
                .thenReturn(mock(SiriusxmExtendedServiceManager.class));
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(binder);

        FeatureSetManager featureSetManager = mock(FeatureSetManager.class);
        when(mContext.getApplicationContext()).thenReturn(mContext);
        when(featureSetManager.bindFeatureSetService(mContext, mIntent)).thenReturn(true);
        try {
            assertEquals(0, mSiriusxmService.onStartCommand(mIntent, 5, 6));
        } catch (Exception e) {
            TraceLog.exceptionLog("RemoteException: ", e);

        }
    }

    /**
     * @brief Method to test onBind.
     */
    @Test
    public void test_onBind() {
        try {
            mSiriusxmService.onBind(mIntent);
        } catch (Exception e) {
            TraceLog.exceptionLog("RemoteException: ", e);

        }
    }

    /**
     * @brief Method to test onBind.
     */
    @Test
    public void test_onDestroy() {
        mSiriusxmService.onDestroy();
    }

    /**
     * @brief Method to test onConfigurationChanged.
     */
    @Test
    public void test_onConfigurationChanged() {
        Configuration configuration = PowerMockito.mock(Configuration.class);
        mSiriusxmService.onConfigurationChanged(configuration);
        verify(mSiriusxmServiceManager,times(1)).onConfigurationUpdated(configuration);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mSiriusxmService = null;
    }
}

