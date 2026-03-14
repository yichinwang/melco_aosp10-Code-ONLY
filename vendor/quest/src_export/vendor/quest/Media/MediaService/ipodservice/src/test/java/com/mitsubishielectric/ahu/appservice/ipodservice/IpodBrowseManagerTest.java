/**
 * @file      IpodBrowseManagerTest.java
 * @brief     This file contains the Junit test cases for IpodBrowseManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Kiran
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodProjectionServiceListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodJumpIndexInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodMediaInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.MusicList;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.ipod.IpodIapManagerProxy;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for IpodBrowseManager class.
 * All the test cases for methods in the IpodServiceInterface is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class IpodBrowseManagerTest {

    /**
     * Member variable for keeping the instance of IpodPlayerManager
     */
    private IpodBrowseManager mIpodBrowse;

    /**
     * Member variable for keeping the instance of BrowseFilter.
     */
    @Mock
    private BrowseFilter mBrowseFilter;

    /**
     * Member variable for keeping the instance of BrowseContext.
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Member variable for keeping the instance of IipodServiceNotification.
     */
    @Mock
    private IipodServiceNotification mIipodServiceNotification;

    /**
     * Member variable for keeping the instance of IpodIapManagerProxy.
     */
    private IpodIapManagerProxy mIpodIapManagerProxy;

    /**
     * Member variable for holding instance of IipodProjectionServiceListener.
     */
    @Mock
    private IipodProjectionServiceListener mIProjectionServiceListener;

    /**
     * Member variable for mock object of IpodJumpIndexInfo list
     */
    @Mock
    private List<IpodJumpIndexInfo> mJumpList;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mIpodIapManagerProxy = mock(IpodIapManagerProxy.class);
        mIpodBrowse = new IpodBrowseManager(mIipodServiceNotification,mIpodIapManagerProxy);
        setReflectPrivateFinalField("mIpodIapManagerProxy").set(mIpodBrowse, mIpodIapManagerProxy);
    }

    @Test
    public void test_mInitSourcesAction_run() {
        Runnable runnable = Whitebox.getInternalState(mIpodBrowse,"mTrackListRunnable");
        runnable.run();
    }

    /**
     * @brief Method to test getCategoryListSize method
     * @exception  NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @exception  IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCategoryListSize() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mIpodIapManagerProxy").set(mIpodBrowse, mIpodIapManagerProxy);

        Stack<BrowseContext> mBrowseContextLevel = new Stack<>();
        mBrowseContextLevel.push(mBrowseContext);
        setReflectPrivateFinalField("mBrowseContextLevel").set(mIpodBrowse, mBrowseContextLevel);
        when(mBrowseContext.getItemId()).thenReturn("1");


        mIpodBrowse.getCategoryListSize(mBrowseContext);

    }

    /**
     * @brief Method to test getCategoryListSize method
     * @exception  NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @exception  IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_extractBrowseData() throws Exception {

        IpodMediaInfo ipodMediaInfo=mock(IpodMediaInfo.class);
//        MusicList musicListItem=mock(MusicList.class);
//        ArrayList<MusicList> musicListList=new ArrayList<>();
//        musicListList.add(musicListItem);
//        when(ipodMediaInfo.getMusicList()).thenReturn(musicListList);
        mIpodBrowse.extractBrowseData(ipodMediaInfo,1);

    }



    /**
     * @brief Method to test searchDbRecord method
     */
    @Test
    public void test_searchDbRecord() {
        Mockito.when(mIpodIapManagerProxy.searchDbRecord("a")).thenReturn(0);
        assertEquals(mIpodBrowse.searchDbRecord("a", Constants.BrowseCategory.BROWSE_ALBUM), 0);
        assertEquals(mIpodBrowse.searchDbRecord("", Constants.BrowseCategory.BROWSE_ALBUM), 0);
    }

    /**
     * @brief Method to test playCurrentSelection method
     */
    @Test
    public void test_playCurrentSelection() {
        Mockito.when(mIpodIapManagerProxy.searchDbRecord("a")).thenReturn(0);
        mIpodBrowse.playCurrentSelection(mBrowseContext);
    }

    /**
     * @brief Method to test getCategoryList method
     */
    @Test
    public void test_getCategoryList() throws Exception {
        when(mBrowseFilter.getBrowseContext()).thenReturn(mock(BrowseContext.class));
        when(mBrowseFilter.getBrowseContext().getListType()).thenReturn(Constants.BrowseListType.BROWSE_SEARCH);
        mIpodBrowse.getCategoryList(mBrowseFilter);
        setReflectPrivateFinalField("mIpodIapManagerProxy").set(mIpodBrowse, mIpodIapManagerProxy);
        mIpodBrowse.getCategoryList(mBrowseFilter);
    }

    /**
     * @brief Method to test exitBrowse method
     */
    @Test
    public void test_exitBrowse() {
        mIpodBrowse.exitBrowse();
        Mockito.verify(mIpodIapManagerProxy, Mockito.atLeastOnce()).resetMediaList();
    }

    /**
     * @brief Method to test getSearchCharacterCandidates method
     */
    @Test
    public void test_getSearchCharacterCandidates() {
        mIpodBrowse.getSearchCharacterCandidates();

    }

    /**
     * @brief Method to test getCurrentTrackListItems method
     */
    @Test
    public void test_getCurrentTrackListItems() throws Exception {
        setReflectPrivateFinalField("mIsTrackListAvailable").set(mIpodBrowse, true);
        mIpodBrowse.getCurrentTrackListItems(1,2);
        setReflectPrivateFinalField("mIsTrackListAvailable").set(mIpodBrowse, false);
        mIpodBrowse.getCurrentTrackListItems(1,2);

    }

    /**
     * @brief Method to test getCurrentTrackListSize method
     */
    @Test
    public void test_getCurrentTrackListSize() throws Exception {
        setReflectPrivateFinalField("mIsTrackListAvailable").set(mIpodBrowse, true);
        mIpodBrowse.getCurrentTrackListSize();

    }

    /**
     * @brief Method to test onIpodEvent method
     */
    @Test
    public void test_onIpodEvent() throws Exception {
        mIpodBrowse.onIpodEvent(1,0);
        mIpodBrowse.onIpodEvent(0x0a,0);

    }

    /**
     * @brief Method to test onTracksNumChanged method
     */
    @Test
    public void test_onTracksNumChanged() throws Exception {

        mIpodBrowse.onTracksNumChanged(1);

    }

    /**
     * @brief Method to test getTrackListItemIndex method
     */
    @Test
    public void test_getTrackListItemIndex() throws Exception {
        Method method = mIpodBrowse.getClass().getDeclaredMethod("getTrackListItemIndex", String.class);
        method.setAccessible(true);
        method.invoke(mIpodBrowse,"1");
    }

    /**
     * @brief Method for testing registerProjectionListener.
     */
    @Test
    public void test_registerProjectionListener() {
        mIpodBrowse.registerProjectionListener(mIProjectionServiceListener);
    }
    /**
     * @brief Method for testing unregisterProjectionListener.
     */
    @Test
    public void test_unregisterProjectionListener() {
        mIpodBrowse.unRegisterProjectionListener(mIProjectionServiceListener);
        mIpodBrowse.unRegisterProjectionListener(null);
    }

    /**
     * @brief Method for testing onMediaUpdateProgress.
     */
    @Test
    public void test_onMediaUpdateProgress() {
        for (int i=1;i<101;i++)
        {
            mIpodBrowse.onMediaUpdateProgress(2,i,100);
        }
    }

    /**
     * @brief Method to test getAbcIndexTable method
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getAbcIndexTable() throws NoSuchFieldException, IllegalAccessException {
        List<IpodJumpIndexInfo> CurrentAbcIndex = new ArrayList<>();
        IpodJumpIndexInfo ipodJumpIndexInfo = new IpodJumpIndexInfo("Jumpindex1",
                Constants.DEFAULT_INT_VALUE_ONE);
        IpodJumpIndexInfo ipodJumpIndexInfo1 = new IpodJumpIndexInfo("Jumpindex2",
                Constants.DEFAULT_INT_VALUE_THREE);
        CurrentAbcIndex.add(ipodJumpIndexInfo);
        CurrentAbcIndex.add(ipodJumpIndexInfo1);
        setReflectPrivateField("mCurrentAbcIndex").set(mIpodBrowse, CurrentAbcIndex);
        assertNotNull(mIpodBrowse.getAbcIndexTable());
    }

    /**
     * @brief Method to test onJumpListSuccess method
     */
    @Test
    public void test_onJumpListSuccess() {
        List<IpodJumpIndexInfo> jumpList = new ArrayList<>();
        mIpodBrowse.onJumpListSuccess(jumpList);
    }

    /**
     * @brief Method to test mapToIpodCategory method
     */
    @Test
    public void test_mapToIpodCategory() {
        for(int i=-1;i<15;i++){
            mIpodBrowse.mapToIpodCategory(i);
        }

    }

    /**
     * @brief Method to test mapToMediaCategory method
     */
    @Test
    public void test_mapToMediaCategory() {
        for(int i=-1;i<15;i++){
            mIpodBrowse.mapToMediaCategory(i);
        }
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mIpodBrowse = null;
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mIpodBrowse.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable : name of the declared variable
     * @return Field : object of the reflection field
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mIpodBrowse.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method to test requestIndexingStatus method
     */
    @Test
    public void requestIndexingStatus() {
        mIpodBrowse.requestIndexingStatus("aa",Constants.IndexingRequest.REQ_INDEX_GET);
    }


}