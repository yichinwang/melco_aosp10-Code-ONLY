/**
 * @file        RadioAnnouncementListenerTest.java
 * @brief       This file contains test implementation of RadioAnnouncementListener class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aysha Thasneem G
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.radio;

import android.os.IBinder;
import android.os.Message;
import android.os.SystemClock;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventHandler;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioAnnouncementCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.powermock.api.mockito.PowerMockito.doNothing;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Test for RadioAnnouncementListener class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioAnnouncementListener.class,LogUtility.class, SystemClock.class,AnnouncementInfo.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioAnnouncementListenerTest {

    /**
     * variable to store mock object of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * variable to store mock object of LogUtility.
     */
    @Mock
    ServiceEventHandler mServiceEventHandler;

    /**
     * variable to store mock object of RadioAnnouncementListener.
     */
    @InjectMocks
    RadioAnnouncementListener mRadioAnnouncementListener;

    /**
     * variable to store AnnouncementInfo.
     */
    AnnouncementInfo mAnnouncementInfo;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        PowerMockito.mockStatic(SystemClock.class);
        PowerMockito.when(SystemClock.uptimeMillis()).thenReturn(30L);
        mAnnouncementInfo = mock(AnnouncementInfo.class);
        Message msg = new Message();
        // when(mServiceEventHandler.obtainMessage(MediaConstants.ServiceEvent.AIDL_NOTIFY_START_ANNOUNCEMENT,anyObject())).thenReturn(msg);
    }

    /**
     * @brief Method to test getRadioAnnouncementListener().
     */
    @Test
    public void testGetRadioAnnouncementListener() throws Exception {
        IRadioAnnouncementCallback result = mRadioAnnouncementListener.getRadioAnnouncementListener();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test onAnnouncement().
     */
    @Test
    public void testOnAnnouncement() throws Exception {
        mRadioAnnouncementListener.onAnnouncement(mAnnouncementInfo);

    }

    /**
     * @brief Method to test onMultiAnnouncement().
     */
    @Test
    public void testOnMultiAnnouncement() throws Exception {
        mRadioAnnouncementListener.onMultiAnnouncement(null);
        mRadioAnnouncementListener.onMultiAnnouncement(Arrays.<AnnouncementInfo>asList(mAnnouncementInfo));
    }

    /**
     * @brief Method to test onAnnouncementComplete().
     */
    @Test
    public void testOnAnnouncementComplete() throws Exception {
        mRadioAnnouncementListener.onAnnouncementComplete();
    }

    /**
     * @brief Method to test showAnnouncementStatusBar().
     */
    @Test
    public void testshowAnnouncementStatusBar() throws Exception {
       PowerMockito.mockStatic(AnnouncementInfo.class);
       PowerMockito.whenNew(AnnouncementInfo.class).withAnyArguments().thenReturn(mAnnouncementInfo);
        mRadioAnnouncementListener.showAnnouncementStatusBar(mAnnouncementInfo);
    }

    /**
     * @brief Method to test onAnnouncementComplete().
     */
    @Test
    public void testonAnnouncementSettingChanged() throws Exception {
        List<AnnouncementSettingInfo> announcementSettingInfoList =new ArrayList<>();
        AnnouncementSettingInfo announcementSettingInfo=mock(AnnouncementSettingInfo.class);
        announcementSettingInfoList.add(announcementSettingInfo);
        mRadioAnnouncementListener.onAnnouncementSettingChanged(announcementSettingInfoList);
    }
}