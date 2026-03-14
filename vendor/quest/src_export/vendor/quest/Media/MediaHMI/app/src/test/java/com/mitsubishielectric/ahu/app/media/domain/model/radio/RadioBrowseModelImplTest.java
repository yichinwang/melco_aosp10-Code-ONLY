/**
 * @file      RadioBrowseModelImpl.java
 * @brief     This file contains the radio browse model implementation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Harish Kumar K
 */
package com.mitsubishielectric.ahu.app.media.domain.model.radio;



import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowsePresenter;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static org.mockito.Mockito.*;


/**
 * @brief Test for RadioBrowseModelImpl class.
 */
@RunWith(PowerMockRunner.class)

@PrepareForTest({RadioBrowseModelImpl.class,
        LogUtility.class,

})

public class RadioBrowseModelImplTest {

    /**
     * Variable to store mock PowerMockRule.
     */
//    @Rule
//    public PowerMockRule mPowerMockRule = new PowerMockRule();

    /**
     * Variable to store mock PowerMockRule.
     */
    @Mock
    IRadioBrowsePresenter mIRadioBrowsePresenter;

    /**
     * Variable to store mock PowerMockRule.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Variable to store mock PowerMockRule.
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;

    /**
     * Variable to store mock PowerMockRule.
     */
    @Mock
    ArrayList<Integer> mEventList;

    /**
     * Variable to store mock PowerMockRule.
     */
    @InjectMocks
    RadioBrowseModelImpl mRadioBrowseModelImpl;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        try {
            Field stepExprField = mRadioBrowseModelImpl.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(mRadioBrowseModelImpl, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief method to test notify  with default value.
     */
    @Test
    public void test_notifyEventDefault() throws Exception {
        mRadioBrowseModelImpl.notifyEvent(0, "data");
    }

    /**
     * @brief method to test notify  with value AIDL_NOTIFY_CHANGE_WAVE_BAND.
     */
    @Test
    public void test_notifyEventWaveBandChange(){
        SourceStateInfo sourceState = new SourceStateInfo(5);
        try {
            Field stepExprField = mRadioBrowseModelImpl.getClass().getDeclaredField("mIRadioBrowsePresenter");
            FieldSetter.setField(mRadioBrowseModelImpl, stepExprField, mIRadioBrowsePresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        mRadioBrowseModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND,sourceState);
        verify(mIRadioBrowsePresenter,
                times(CONST_ONE)).onWaveBandChanged(sourceState);
    }

}

