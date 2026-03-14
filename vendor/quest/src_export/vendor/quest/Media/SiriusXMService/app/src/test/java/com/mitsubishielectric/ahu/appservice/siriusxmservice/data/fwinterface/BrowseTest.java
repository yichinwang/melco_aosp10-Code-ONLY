/*
 * @file      BrowseTest.java
 * @brief     SiriusXM testing class file for Browse.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.SiriusxmFactoryResetManagerTest;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.Counter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.BrowseChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.Recommendations;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceStatus;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SportsEventState;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.SuperCategory;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emma.generated.VectorSportsEvent;
import com.siriusxm.emma.generated.VectorSuperCategory;

import org.junit.Assert;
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
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.WeakHashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.os.AsyncTask;

/**
 * @brief SiriusXM testing class file for Browse.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        SiriusxmServiceManager.class,SiriusxmCommonInfo.class,
        Browse.class,ServiceUtil.class})
@PowerMockListener(AnnotationEnabler.class)
public class BrowseTest {

    /**
     * Member variable for keeping the ServiceManager instance
     */
    @Mock
    ServiceManager mServiceManager;
    @Mock
    IUserDataService userDataService;

    /**
     * Member variable for keeping the Recommendations instance
     */
    @Mock
    Recommendations mRecommendations;

    /**
     * Member variable for keeping the CategoryInfoList instance
     */
    @Mock
    CategoryInfoList mSuperCategoryList;

    /**
     * Member variable for keeping the CategoryInfoList instance
     */
    @Mock
    CategoryInfoList mCategoryList;

    @Mock
    IUserDataService iUserDataService;

    @Mock
    SuperCategory superCategoryThread;

    /**
     * Member variable for keeping the BrowseChannelInfo instance
     */
    @Mock
    BrowseChannelInfo mBrowseChannelInfo;

    /**
     * Member variable for keeping the List<MetadataInfo/> instance
     */
    @Mock
    List<MetadataInfo> mSportsEventInfoList;

    /**
     * Member variable for keeping the List<ForYouInfo/> instance
     */
    @Mock
    List<ForYouInfo> mForYouInfoList;

    /**
     * Member variable for keeping the AsyncResult<String> instance
     */
    @Mock
    AsyncResult<String> forYouSportsResult;

    @Mock
    AsyncTask<VectorLiveChannel, Void, Void> mAsyncTask;

    /**
     * Member variable for keeping the Counter instance
     */
    @Mock
    Counter counter;

    /**
     * Member variable for keeping the Browse instance
     */
    @InjectMocks
    Browse browse;

    @Mock
    VectorSportsEvent vectorSportsEvent;

    @Mock
    SportsEvent sportsEvent;

    @Mock
    SportsEventState sportsEventState;

    @Mock
    List<MetadataInfo> sportsEventInfoList;
    @Mock
    AsyncResult<String> asyncResult;

    /**
     * Member variable for keeping the SiriusxmServiceManager instance
     */
    @Mock
    SiriusxmServiceManager siriusxmServiceManager;

    @Mock
    SiriusxmCommonInfo siriusxmCommonInfo;

    @Mock
    StatusCode statusCode;

    @Mock
    Recommendations recommendations;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
        PowerMockito.when(SiriusxmServiceManager.getInstance()).thenReturn(siriusxmServiceManager);
        PowerMockito.when(SiriusxmCommonInfo.getInstance()).thenReturn(siriusxmCommonInfo);
    }

    /**
     * @brief Method to test getSuperCategoryList.
     */
    @Test
    public void testGetSuperCategoryList() throws Exception {
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = PowerMockito.mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getSuperCategories(any())).thenReturn(mock(StatusCode.class));
        VectorSuperCategory vectorSuperCategory = PowerMockito.mock(VectorSuperCategory.class);
        when(userDataService.getSuperCategories(any()).isSuccessful()).thenReturn(true);
        when(vectorSuperCategory.isNull()).thenReturn(true);
        browse.getSuperCategoryList();
    }

    /**
     * @brief Method to test getFilteredCategoryList.
     */
    @Test
    public void testGetFilteredCategoryList() throws Exception {
        when(mSuperCategoryList.getCategoryList()).thenReturn(Arrays.<CategoryInfo>asList(new CategoryInfo()));
        when(mCategoryList.getCategoryList()).thenReturn(Arrays.<CategoryInfo>asList(new CategoryInfo()));
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = browse.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(browse,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getSuperCategories(any())).thenReturn(mock(StatusCode.class));
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getChannels(any())).thenReturn(mock(StatusCode.class));
        when(SiriusxmCommonInfo.getInstance().getThemeModeValue()).thenReturn(1);
        browse.getFilteredCategoryList("superCategoryName");
        when(SiriusxmCommonInfo.getInstance().getThemeModeValue()).thenReturn(2);
        browse.getFilteredCategoryList("superCategoryName");
        when(userDataService.getSuperCategories(any()).isSuccessful()).thenReturn(true);
        VectorSuperCategory vectorSuperCategory = mock(VectorSuperCategory.class);
        when(vectorSuperCategory.size()).thenReturn(10L);
        browse.getFilteredCategoryList("superCategoryName");
    }

    /**
     * @brief Method to test getFilteredChannelList.
     */
    @Test
    public void testGetFilteredChannelList() throws Exception {
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getChannels(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getSuperCategories(any())).thenReturn(mock(StatusCode.class));
        when(SiriusxmServiceManager.getInstance().getSiriusxmNotifications()).thenReturn(mock(SiriusxmNotifications.class));
        browse.getFilteredChannelList("superCategoryName", "categoryName");
    }

    /**
     * @brief Method to test getChannelList.
     */
    @Test
    public void testGetChannelList() throws Exception {
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getChannels(any())).thenReturn(mock(StatusCode.class));
        browse.getChannelList(true);
        when(userDataService.getChannels(any()).isSuccessful()).thenReturn(true);
        Whitebox.setInternalState(browse,"mAsyncTask",mAsyncTask);
        when(mAsyncTask.getStatus()).thenReturn(AsyncTask.Status.FINISHED);
        browse.getChannelList(true);
        browse.getChannelList(false);
        Whitebox.setInternalState(browse,"mAsyncTask", (Object[]) null);
        browse.getChannelList(true);
        browse.getChannelList(false);
    }

    /**
     * @brief Method to test getCategoryLogoListForLeague.
     */
    @Test
    public void testGetCategoryLogoListForLeague() throws Exception {
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getChannels(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getSuperCategories(any())).thenReturn(mock(StatusCode.class));
        browse.getCategoryLogoListForLeague();
    }

    /**
     * @brief Method to test getMetaDataByChannelNumber.
     */
    @Test
    public void testGetMetaDataByChannelNumber() throws Exception {
//        browse = new Browse(mServiceManager);
        //MetaData result = browse.getMetaDataByChannelNumber(0L, true);
        //Assert.assertEquals(new MetaData("trackName", "artistName"), result);
        browse.getMetaDataByChannelNumber(0L,true);
    }

    /**
     * @brief Method to test processSportsEvent.
     */
    @Test
    public void testprocessSportsEvent() throws Exception {
        Whitebox.invokeMethod(browse,"processSportsEvent",vectorSportsEvent);
        when(vectorSportsEvent.isNull()).thenReturn(true);
        when(vectorSportsEvent.empty()).thenReturn(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(SiriusxmServiceManager.getInstance()).thenReturn(siriusxmServiceManager);
        when( SiriusxmServiceManager.getInstance().getSiriusxmNotifications()).thenReturn(mock(SiriusxmNotifications.class));
        Whitebox.invokeMethod(browse,"processSportsEvent",vectorSportsEvent);
    }

    /**
     * @brief Method to test getSportTeamInfo.
     */
    @Test
    public void testgetSportTeamInfo() throws Exception {
        browse.getSportTeamInfo(sportsEvent,sportsEventInfoList,1,"",asyncResult);
    }

    /**
     * Method to test getIsMatureFilter
     */
    @Test
    public void test_getIsMatureFilter() throws Exception {
        Whitebox.invokeMethod(browse, "getIsMatureFilter");
    }

    /**
     * @brief Method to test onShutdown.
     */
    @Test
    public void testonShutdown() throws Exception {
        browse.onShutdown();
    }

    /**
     * @brief Method to test getLiveSportsChannelList.
     */
    @Test
    public void testGetLiveSportsChannelList() throws Exception {
        when(mServiceManager.getSportsService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        ISportsService sportsService = mock(ISportsService.class);
        when(ServiceUtil.getSportsService(any())).thenReturn(sportsService);
        when(sportsService.getSportsLiveEventListAsync(any())).thenReturn(mock(StatusCode.class));
//        StatusCode statusCode = mock(StatusCode.class);
        when(statusCode.isSuccessful()).thenReturn(true);
        when(SiriusxmServiceManager.getInstance().getSiriusxmNotifications()).thenReturn(mock(SiriusxmNotifications.class));
        browse.getLiveSportsChannelList();
    }

    /**
     * @brief Method to test getSportsEventState.
     */
    @Test
    public void testgetSportsEventState() throws Exception {
        Whitebox.invokeMethod(browse,"getSportsEventState",sportsEventState);
    }

    /**
     * @brief Method to test getForYouList.
     */
    @Test
    public void testGetForYouList() throws Exception {
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        browse.getForYouList();
    }

    /**
     * @brief Method to test extractRecommendations.
     */
    @Test
    public void testExtractRecommendations() throws Exception {
        when(recommendations.getChannels(any())).thenReturn(mock(Status.class));
        when(recommendations.getSports(any())).thenReturn(mock(Status.class));
        when(SiriusxmServiceManager.getInstance().getSiriusxmNotifications()).thenReturn(mock(SiriusxmNotifications.class));
        when(recommendations.getChannels(any())).thenReturn(Status.OK);
        when(recommendations.getSports(any())).thenReturn(Status.OK);
        Whitebox.invokeMethod(browse,"extractRecommendations",recommendations);
        when(recommendations.getChannels(any())).thenReturn(Status.Error);
        when(recommendations.getSports(any())).thenReturn(Status.Error);
        Whitebox.invokeMethod(browse,"extractRecommendations",recommendations);

    }

    /**
     * Method to test getForYouSportTeam
     */
    @Test
    public void test_getForYouSportTeam() throws Exception {
        AsyncResult<SportsTeam> sportTeamResult = mock(AsyncResult.class);
        Whitebox.invokeMethod(browse, "getForYouSportTeam", sportsEvent,1,0,sportTeamResult);
    }

    /**
     * @brief Method to test getForYouSportsTeamName.
     */
    @Test
    public void testGetForYouSportsTeamName() throws Exception {
        Method method = Browse.class.getDeclaredMethod("getForYouSportsTeamResult",List.class, AsyncResult.class);
        method.setAccessible(true);
        method.invoke(browse,mForYouInfoList,forYouSportsResult);
    }

    /**
     * @brief Method to test getForYouSportsTeamLogo.
     */
   @Test
    public void testGetForYouSportsTeamResult() throws Exception{
       Method method = Browse.class.getDeclaredMethod("getForYouSportsLogoResult",
               List.class, AsyncResult.class, Counter.class);
       method.setAccessible(true);
       method.invoke(browse,mForYouInfoList,forYouSportsResult,counter);
    }

    /**
     * @brief Method to test sendForYouNotification.
     */
    @Test (expected = NullPointerException.class)
    public void testSendForYouNotification() throws Exception {
        Method method = Browse.class.getDeclaredMethod("sendForYouNotification", List.class);
        method.setAccessible(true);
        siriusxmServiceManager.getSiriusxmNotifications()
                .notifyForYouList(mForYouInfoList);
        method.invoke(browse, mForYouInfoList);
    }

}

