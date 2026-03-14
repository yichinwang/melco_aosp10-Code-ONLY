///**
// * @file      AnnouncementHandlerTest.java
// * @brief     This class is used for traffic announcement.
// * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
// *            ALL RIGHTS RESERVED
// * @author    Arjun M R
// */
//
//package com.mitsubishielectric.ahu.app.media.domain.popupdata.popuphandlers;
//
//import android.content.Context;
//import android.content.Intent;
//import android.graphics.Point;
//import android.os.Bundle;
//import android.util.Log;
//import android.widget.RemoteViews;
//
//import com.google.common.base.Verify;
//import com.mitsubishielectric.ahu.app.media.presentation.presenter.IPopupServicePresenter;
//import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
//import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
//import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
//import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
//import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
//import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
//
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//
//import java.lang.reflect.InvocationTargetException;
//import java.lang.reflect.Method;
//
//import static org.mockito.Mockito.*;
//
///**
// * @brief Test for AnnouncementHandler class.
// */
//public class AnnouncementHandlerTest {
//
//    /**
//     * variable to store mock object of LogUtility
//     */
//    @Mock
//    LogUtility sLogUtility;
//
//    /**
//     * variable to store mock object of LogUtility
//     */
//    @Mock
//    AnnouncementHandler sTrafficAnnouncementHandler;
//
//    /**
//     * variable to store mock object of Context
//     */
//    @Mock
//    Context mContext;
//
//    /**
//     * variable to store mock object of RemoteViews
//     */
//    @Mock
//    RemoteViews mViews;
//
//    /**
//     * variable to store mock object of Intent disable
//     */
//    @Mock
//    Intent mIntentDisable;
//
//    /**
//     * variable to store mock object of Intent cancel
//     */
//    @Mock
//    Intent mIntentCancel;
//
//    /**
//     * variable to store mock object of Intent close
//     */
//    @Mock
//    Intent mIntentClose;
//
//    /**
//     * variable to store mock object of AnnouncementPopupReceiver
//     */
//    @Mock
//    AnnouncementHandler.AnnouncementPopupReceiver mAnnouncementPopupReceiver;
//
//    /**
//     * variable to store mock object of IPopupServicePresenter
//     */
//    @Mock
//    IPopupServicePresenter mPopupPresenter;
//
//    /**
//     * variable to store mock object of AnnouncementInfo
//     */
//    @Mock
//    AnnouncementInfo mAnnouncementInfo;
//
//    /**
//     * variable to store mock object of AnnouncementHandler
//     */
//    @InjectMocks
//    AnnouncementHandler announcementHandler;
//
//    /**
//     * variable to store mock object of Intent cancel
//     */
//    @Mock
//    Intent mReceiptNumber;
//
//    /**
//     * @brief Method to invoke constructor of AnnouncementHandler
//     */
//    @Before
//    public void setUp() {
//        MockitoAnnotations.initMocks(this);
//    }
//
//    /**
//     * @brief     Method to test the initializing AnnouncementHandler.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_GetInstance() throws Exception {
//        AnnouncementHandler result = AnnouncementHandler.getInstance();
//        Assert.assertEquals(null, result);
//    }
//
//    /**
//     * @brief     Method to test the setting context.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_SetContext() throws Exception {
////        announcementHandler.setContext(null);
////        Assert.assertNotNull(null, mContext);
//    }
//
//    /**
//     * @brief     Method to test the show popup default.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_showPopup_default() throws Exception {
//        Class[] classes = new Class[4];
//        classes[0] = String.class;
//        classes[1] = int.class;
//        classes[2] = String.class;
//        classes[3] = RemoteViews.class;
//
//        Object[] params = new Object[4];
//        params[0] = "";
//        params[1] = 1;
//        params[2] = "";
//        params[3] = mViews;
//        Method method = null;
//        try {
//            method = AnnouncementHandler.class.getDeclaredMethod("setRemoteViewButton", classes);
//        } catch (NoSuchMethodException e) {
//            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
//        }
//        method.setAccessible(true);
//        try {
//            method.invoke(sTrafficAnnouncementHandler, params);
//        } catch (IllegalAccessException e) {
//            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
//        } catch (InvocationTargetException e) {
//            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
//        }
//        when(mPopupPresenter.showPopup(any())).thenReturn(0);
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        int result = announcementHandler.showPopup(mAnnouncementInfo,mContext);
//        Assert.assertEquals(0, result);
//    }
//
//    /**
//     * @brief     Method to test the show popup alarm.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_showPopup_alarm() throws Exception {
//        when(mPopupPresenter.showPopup(any())).thenReturn(0);
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_RDS_PTY_ALARM);
//        Bundle bundle = new Bundle();
//        bundle.putParcelable(RadioConstants.BUNDLE_POPUP_TYPE, mAnnouncementInfo);
//
//        int result = announcementHandler.showPopup(mAnnouncementInfo,mContext);
//        Assert.assertEquals(0, result);
//    }
//
//    /**
//     * @brief     Method to test the show popup traffic.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_showPopup_traffic() throws Exception {
//        when(mPopupPresenter.showPopup(any())).thenReturn(0);
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC);
//        Bundle bundle = new Bundle();
//        bundle.putParcelable(RadioConstants.BUNDLE_POPUP_TYPE, mAnnouncementInfo);
//
//        int result = announcementHandler.showPopup(mAnnouncementInfo,mContext);
//        Assert.assertEquals(0, result);
//    }
//
//    /**
//     * @brief     Method to test the show popup dab alarm.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_showPopup_dab_alarm() throws Exception {
//        when(mPopupPresenter.showPopup(any())).thenReturn(0);
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_ALARM);
//        Bundle bundle = new Bundle();
//        bundle.putParcelable(RadioConstants.BUNDLE_POPUP_TYPE, mAnnouncementInfo);
//
//        int result = announcementHandler.showPopup(mAnnouncementInfo,mContext);
//        Assert.assertEquals(0, result);
//    }
//
//    /**
//     * @brief     Method to test the show popup traffic flash.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_showPopup_traffic_flash() throws Exception {
//        when(mPopupPresenter.showPopup(any())).thenReturn(0);
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_ROAD_TRAFFIC_FLASH);
//        Bundle bundle = new Bundle();
//        bundle.putParcelable(RadioConstants.BUNDLE_POPUP_TYPE, mAnnouncementInfo);
//
//        int result = announcementHandler.showPopup(mAnnouncementInfo,mContext);
//        Assert.assertEquals(0, result);
//    }
//
//    /**
//     * @brief     Method to test the show popup transport flash.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_showPopup_transport_flash() throws Exception {
//        when(mPopupPresenter.showPopup(any())).thenReturn(0);
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_TRANSPORT_FLASH);
//        Bundle bundle = new Bundle();
//        bundle.putParcelable(RadioConstants.BUNDLE_POPUP_TYPE, mAnnouncementInfo);
//
//        int result = announcementHandler.showPopup(mAnnouncementInfo,mContext);
//        Assert.assertEquals(0, result);
//    }
//
//    /**
//     * @brief     Method to test the show popup dab warning.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_showPopup_dab_warning() throws Exception {
//        when(mPopupPresenter.showPopup(any())).thenReturn(0);
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_WARNING_AND_SERVICE);
//        Bundle bundle = new Bundle();
//        bundle.putParcelable(RadioConstants.BUNDLE_POPUP_TYPE, mAnnouncementInfo);
//
//        int result = announcementHandler.showPopup(mAnnouncementInfo,mContext);
//        Assert.assertEquals(0, result);
//    }
//
//    /**
//     * @brief     Method to test the show popup dab news.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_showPopup_dab_news() throws Exception {
//        when(mPopupPresenter.showPopup(any())).thenReturn(0);
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_NEWS_FLASH);
//        Bundle bundle = new Bundle();
//        bundle.putParcelable(RadioConstants.BUNDLE_POPUP_TYPE, mAnnouncementInfo);
//
//        int result = announcementHandler.showPopup(mAnnouncementInfo,mContext);
//        Assert.assertEquals(0, result);
//    }
//
//    /**
//     * @brief     Method to test the show popup dab weather.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_showPopup_dab_weather() throws Exception {
//        when(mPopupPresenter.showPopup(any())).thenReturn(0);
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_AREA_WEATHER_FLASH);
//        Bundle bundle = new Bundle();
//        bundle.putParcelable(RadioConstants.BUNDLE_POPUP_TYPE, mAnnouncementInfo);
//
//        int result = announcementHandler.showPopup(mAnnouncementInfo,mContext);
//        Assert.assertEquals(0, result);
//    }
//
//    /**
//     * @brief     Method to test the show popup dab announcement.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_showPopup_adb_announcement() throws Exception {
//        when(mPopupPresenter.showPopup(any())).thenReturn(0);
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_EVENT_ANNOUNCEMENTS);
//        Bundle bundle = new Bundle();
//        bundle.putParcelable(RadioConstants.BUNDLE_POPUP_TYPE, mAnnouncementInfo);
//
//        int result = announcementHandler.showPopup(mAnnouncementInfo,mContext);
//        Assert.assertEquals(0, result);
//    }
//
//    /**
//     * @brief     Method to test the show popup dab special events.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_showPopup_dab_events() throws Exception {
//        when(mPopupPresenter.showPopup(any())).thenReturn(0);
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_SPECIAL_EVENT);
//        Bundle bundle = new Bundle();
//        bundle.putParcelable(RadioConstants.BUNDLE_POPUP_TYPE, mAnnouncementInfo);
//
//        int result = announcementHandler.showPopup(mAnnouncementInfo,mContext);
//        Assert.assertEquals(0, result);
//    }
//
//    /**
//     * @brief     Method to test the show popup dab program information.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_showPopup_dab_info() throws Exception {
//        when(mPopupPresenter.showPopup(any())).thenReturn(0);
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_PROGRAM_INFORMATION);
//        Bundle bundle = new Bundle();
//        bundle.putParcelable(RadioConstants.BUNDLE_POPUP_TYPE, mAnnouncementInfo);
//
//        int result = announcementHandler.showPopup(mAnnouncementInfo,mContext);
//        Assert.assertEquals(0, result);
//    }
//
//    /**
//     * @brief     Method to test the show popup dab sport.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_showPopup_dab_sport() throws Exception {
//        when(mPopupPresenter.showPopup(any())).thenReturn(0);
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_SPORT_REPORT);
//        Bundle bundle = new Bundle();
//        bundle.putParcelable(RadioConstants.BUNDLE_POPUP_TYPE, mAnnouncementInfo);
//
//        int result = announcementHandler.showPopup(mAnnouncementInfo,mContext);
//        Assert.assertEquals(0, result);
//    }
//
//    /**
//     * @brief     Method to test the show popup dab financial.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_showPopup_dab_financial() throws Exception {
//        when(mPopupPresenter.showPopup(any())).thenReturn(0);
//        when(mAnnouncementInfo.getStationInfo()).thenReturn(new StationInfo());
//        when(mAnnouncementInfo.getType()).thenReturn(0);
//
//        mAnnouncementInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_FIANANCIAL_REPORT);
//        Bundle bundle = new Bundle();
//        bundle.putParcelable(RadioConstants.BUNDLE_POPUP_TYPE, mAnnouncementInfo);
//
//        int result = announcementHandler.showPopup(mAnnouncementInfo,mContext);
//        Assert.assertEquals(0, result);
//    }
//
//    /**
//     * @brief     Method to test the close popup.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_AnnouncementComplete() throws Exception {
//        announcementHandler.onAnnouncementComplete();
//    }
//
//    /**
//     * @brief     Method to test the cancel popup.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_CancelPopup() throws Exception {
//        announcementHandler.cancelPopup();
//    }
//
//    /**
//     * @brief     Method to test the popup listview.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_OnListViewGetView() throws Exception {
//        PopupListItemViewInfo result = announcementHandler.onListViewGetView(0, 0, 0);
//        Assert.assertEquals(null, result);
//    }
//
//    /**
//     * @brief     Method to test the popup seek bar progress.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_OnSeekBarProgressChanged() throws Exception {
//        announcementHandler.onSeekBarProgressChanged(0, 0, 0);
//    }
//
//    /**
//     * @brief     Method to test the popup state change.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_OnStateChanged() throws Exception {
//        announcementHandler.onStateChanged(0, 0, 0);
//    }
//
//    /**
//     * @brief     Method to test the popup complete.
//     * @exception Exception: Handle unhandled exception
//     */
//    @Test
//    public void test_OnPopupShowComplete() throws Exception {
//        announcementHandler.onPopupShowComplete(0);
//        Assert.assertNotNull(mReceiptNumber);
//    }
//}