///**
// * @file      AnnouncementStatusBarManagerTest.java
// * @brief     This class is used for traffic announcement.
// * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
// *            ALL RIGHTS RESERVED
// * @author    Arjun M R
// */
//
//package com.mitsubishielectric.ahu.app.media.domain.popupdata;
//
//import android.app.Activity;
//import android.content.Context;
//import android.widget.RemoteViews;
//
//import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
//import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
//import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
//import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
//
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//
//import static org.mockito.Mockito.*;
//
///**
// * @brief Test for AnnouncementStatusBarManager class.
// */
//public class AnnouncementStatusBarManagerTest {
//
//    /**
//     * variable to store mock object of AnnouncementStatusBarManager
//     */
//    @Mock
//    AnnouncementStatusBarManager sAnnouncementStatusBarManager;
//
//    @Mock
//    Context mContext;
//    /**
//     * variable to store mock object of LogUtility
//     */
//    @Mock
//    LogUtility sLogUtility;
//
//    /**
//     * variable to store mock object of Activity
//     */
//    @Mock
//    Activity mActivity;
//
//    /**
//     * variable to store mock object of RemoteViews
//     */
//    @Mock
//    RemoteViews mRemoteViewForStatusBar;
//
//    /**
//     * variable to store mock object of AnnouncementInfo
//     */
//    @Mock
//    AnnouncementInfo mAnnouncementInfo;
//
//    /**
//     * variable to store mock object of AnnouncementStatusBarManager
//     */
//    @InjectMocks
//    AnnouncementStatusBarManager announcementStatusBarManager;
//
//    /**
//     * @brief Method to invoke constructor of AnnouncementStatusBarManager
//     */
//    @Before
//    public void setUp() {
//        MockitoAnnotations.initMocks(this);
//    }
//
//    /**
//     * @brief     Method to test the initializing AnnouncementStatusBarManager.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_GetInstance() throws Exception {
//        AnnouncementStatusBarManager result = AnnouncementStatusBarManager.getInstance();
//        Assert.assertEquals(new AnnouncementStatusBarManager(), result);
//    }
//
//    /**
//     * @brief     Method to test the setting context.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_SetActivity() throws Exception {
////        announcementStatusBarManager.setContext(null);
////        Assert.assertNotNull(null, mActivity);
//    }
//
//    /**
//     * @brief     Method to test the remoteview status bar.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_RemoteViewForTAstatusBar() throws Exception {
//        announcementStatusBarManager.remoteViewForTAstatusBar(mContext);
//    }
//
//    /**
//     * @brief     Method to test the add status bar default.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AddTaStatusBar_default() throws Exception {
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        announcementStatusBarManager.addTaStatusBar(mAnnouncementInfo,mContext);
//    }
//
//    /**
//     * @brief     Method to test the add status bar alarm.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AddTaStatusBar_alarm() throws Exception {
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_RDS_PTY_ALARM);
//        announcementStatusBarManager.addTaStatusBar(mAnnouncementInfo,mContext);
//    }
//
//    /**
//     * @brief     Method to test the add status bar traffic.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AddTaStatusBar_traffic() throws Exception {
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC);
//        announcementStatusBarManager.addTaStatusBar(mAnnouncementInfo,mContext);
//    }
//
//    /**
//     * @brief     Method to test the add status bar dab alarm.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AddTaStatusBar_dab_alarm() throws Exception {
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_ALARM);
//        announcementStatusBarManager.addTaStatusBar(mAnnouncementInfo,mContext);
//    }
//
//    /**
//     * @brief     Method to test the add status bar traffic flash.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AddTaStatusBar_traffic_flash() throws Exception {
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_ROAD_TRAFFIC_FLASH);
//        announcementStatusBarManager.addTaStatusBar(mAnnouncementInfo,mContext);
//    }
//
//    /**
//     * @brief     Method to test the add status bar transport flash.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AddTaStatusBar_transport_flash() throws Exception {
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_TRANSPORT_FLASH);
//        announcementStatusBarManager.addTaStatusBar(mAnnouncementInfo,mContext);
//    }
//
//    /**
//     * @brief     Method to test the add status bar dab warning.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AddTaStatusBar_dab_warning() throws Exception {
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_WARNING_AND_SERVICE);
//        announcementStatusBarManager.addTaStatusBar(mAnnouncementInfo,mContext);
//    }
//
//    /**
//     * @brief     Method to test the add status bar dab news.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AddTaStatusBar_dab_news() throws Exception {
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_NEWS_FLASH);
//        announcementStatusBarManager.addTaStatusBar(mAnnouncementInfo,mContext);
//    }
//
//    /**
//     * @brief     Method to test the add status bar dab weather.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AddTaStatusBar_dab_weather() throws Exception {
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_AREA_WEATHER_FLASH);
//        announcementStatusBarManager.addTaStatusBar(mAnnouncementInfo,mContext);
//    }
//
//    /**
//     * @brief     Method to test the add status bar dab announcement.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AddTaStatusBar_adb_announcement() throws Exception {
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_EVENT_ANNOUNCEMENTS);
//        announcementStatusBarManager.addTaStatusBar(mAnnouncementInfo,mContext);
//    }
//
//    /**
//     * @brief     Method to test the add status bar dab special events.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AddTaStatusBar_dab_events() throws Exception {
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_SPECIAL_EVENT);
//        announcementStatusBarManager.addTaStatusBar(mAnnouncementInfo,mContext);
//    }
//
//    /**
//     * @brief     Method to test the add status bar dab program information.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AddTaStatusBar_dab_info() throws Exception {
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_PROGRAM_INFORMATION);
//        announcementStatusBarManager.addTaStatusBar(mAnnouncementInfo,mContext);
//    }
//
//    /**
//     * @brief     Method to test the add status bar dab sport.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AddTaStatusBar_dab_sport() throws Exception {
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_SPORT_REPORT);
//        announcementStatusBarManager.addTaStatusBar(mAnnouncementInfo,mContext);
//    }
//
//    /**
//     * @brief     Method to test the add status bar dab financial.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AddTaStatusBar_dab_financial() throws Exception {
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_FIANANCIAL_REPORT);
//        announcementStatusBarManager.addTaStatusBar(mAnnouncementInfo,mContext);
//    }
//
//    /**
//     * @brief     Method to test the remove status bar.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_RemoveTaStatusBar() throws Exception {
//        announcementStatusBarManager.removeTaStatusBar(mContext);
//    }
//}