/*
 * @file      SiriusxmFactoryResetManagerTest.java
 * @brief     SiriusXM factory reset manager testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rahul H.
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics;

import android.content.Context;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.preset.PresetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.EmmaHelper;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmExtendedServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.runners.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.logging.Handler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief Junit Test class for SxmFactoryResetManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmExtendedServiceManager.class, Handler.class,
        SiriusxmFactoryResetManager.class, EmmaHelper.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmFactoryResetManagerTest {

    /**
     * Member variable for keeping the instance of SiriusxmFactoryResetManager.
     */
    private SiriusxmFactoryResetManager mSxmFactoryResetManager;

    /**
     * Member variable for keeping the mock object of Context.
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the mock object of preset manager.
     */
    @Mock
    private PresetManager mPresetManager;

    /**
     * Member variable for keeping the mock object of EmmaHelper.
     */
    @Mock
    EmmaHelper mEmmaHelper;

    /**
     * Member variable for keeping the mock object of Handler.
     */
    @Mock
    Handler mHandler;

    /**
     * @brief Method to set up the handler.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SiriusxmExtendedServiceManager.class);
        PowerMockito.mockStatic(Handler.class);
        SiriusxmExtendedServiceManager siriusxmExtendedServiceManager = Mockito.mock
                (SiriusxmExtendedServiceManager.class);
        when(SiriusxmExtendedServiceManager.getInstance()).thenReturn(siriusxmExtendedServiceManager);
        mSxmFactoryResetManager = SiriusxmFactoryResetManager.getInstance();
        }

    /**
     * @brief Method to test factoryReset.
     */
    @Test
    public void test_factoryReset() {
        PowerMockito.mockStatic(EmmaHelper.class);
        when(EmmaHelper.getInstance()).thenReturn(mEmmaHelper);
        mEmmaHelper.sendMessages(EmmaHelper.Emma.SHUTDOWN);
        mSxmFactoryResetManager.baselineReset();
    }

   /**
    * @brief Method to test deleteBaselines.
    */
    @Test
    public void test_deleteBaselines() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        mSxmFactoryResetManager.baselineResetFileExchange();
        PowerMockito.mockStatic(EmmaHelper.class);
        when(EmmaHelper.getInstance()).thenReturn(mEmmaHelper);
        mEmmaHelper.sendMessages(EmmaHelper.Emma.SHUTDOWN);
        Method method=SiriusxmFactoryResetManager.class
                .getDeclaredMethod("deleteIvsmFile");
        method.setAccessible(true);
        method.invoke(mSxmFactoryResetManager);
        mSxmFactoryResetManager.resetIvsm();
    }

   /**
    * @brief Method to test deleteBaselines.
    */
    @Test
    public void test_baseline_reset() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        mSxmFactoryResetManager.baselineResetFileExchange();

        TestUtils.setFieldValue("mHandler", mSxmFactoryResetManager, mHandler);
        PowerMockito.mockStatic(EmmaHelper.class);
        when(EmmaHelper.getInstance()).thenReturn(mEmmaHelper);
        mEmmaHelper.sendMessages(EmmaHelper.Emma.SHUTDOWN);

        Method method=SiriusxmFactoryResetManager.class
                .getDeclaredMethod("baselineReset");
        method.setAccessible(true);
        method.invoke(mSxmFactoryResetManager);
        mSxmFactoryResetManager.resetIvsm();
    }
}