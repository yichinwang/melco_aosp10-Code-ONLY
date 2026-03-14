/**
 * @file        SiriusxmCategoryPresenterImplTest.java
 * @brief       This file contains test implementation of SiriusxmCategoryPresenterImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sanal
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.net.Uri;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmCategoryModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmCategoryView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmCategoryFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief Test for SiriusxmCategoryPresenterImplTest class.
 */
@RunWith(PowerMockRunner.class)
public class SiriusxmCategoryPresenterImplTest {

    /**
     * Variable to store object of ISiriusxmCategoryView.
     */
    @Mock
    ISiriusxmCategoryView mSiriusxmCategoryView;

    /**
     * Variable to store object of ISiriusxmCategoryModel.
     */
    @Mock
    ISiriusxmCategoryModel mSiriusxmCategoryModel;

    @Mock
    SiriusxmCategoryFragment.CategoryAdapter.CategoryViewHolder viewHolder;

    /**
     * Variable to store object of IMediaBaseView.
     */
    @Mock
    IMediaBaseView mMediaBaseView;

    /**
     * Variable to store object of IMediaBaseModel.
     */
    @Mock
    IMediaBaseModel mMediaBaseModel;

    /**
     * Variable to store object of categoryInfos ArrayList.
     */
    List<CategoryInfo> mCategoryInfos;

    /**
     * Variable to store object of SiriusxmCategoryPresenterImpl.
     */
    @InjectMocks
    SiriusxmCategoryPresenterImpl siriusxmCategoryPresenterImpl;

    /**
     * Variable to store the object of SiriusxmSubCategoryViewHolder.
     */
    @Mock
    private SiriusxmCategoryFragment.CategoryAdapter
            .CategoryViewHolder mSiriusxmCategoryViewHolder;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mCategoryInfos = new ArrayList<>();
        CategoryInfo info = new CategoryInfo();
        info.setIconUri("");
        mCategoryInfos.add(info);

        CategoryInfo info2 = new CategoryInfo();
        info2.setIconUri("http://uri");
        mCategoryInfos.add(info2);
        siriusxmCategoryPresenterImpl.setCategoryList(mCategoryInfos);
    }

    /**
     * @brief Method to test get GetFilteredCategoryList returns valid list .
     */
    @Test
    public void test_GetFilteredCategoryHashList() throws Exception {
        List<CategoryInfo> info = new ArrayList<>();
        when(mSiriusxmCategoryModel.getFilteredCategoryHashList(anyString())).thenReturn(info);
        List<CategoryInfo> result = siriusxmCategoryPresenterImpl.getFilteredCategoryHashList("superCategoryName");
        Assert.assertEquals(info, result);
    }

    /**
     * @brief Method to test get GetFilteredCategoryList returns non null value .
     */
    @Test
    public void test_GetFilteredCategoryHashList_NotNull() throws Exception {
        ArrayList<CategoryInfo> info = new ArrayList<>();
        when(mSiriusxmCategoryModel.getFilteredCategoryHashList(anyString())).thenReturn(info);
        List<CategoryInfo> result = siriusxmCategoryPresenterImpl.getFilteredCategoryHashList("superCategoryName");
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test get GetFilteredCategoryList returns non null value .
     */
    @Test
    public void test_GetFilteredCategoryHashList_invocation() throws Exception {
        siriusxmCategoryPresenterImpl.getFilteredCategoryHashList("superCategoryName");
        verify(mSiriusxmCategoryModel,times(1)).getFilteredCategoryHashList("superCategoryName");
    }

    /**
     * @brief Method to test get GetLiveSportsChannelList returns valid value .
     */
    @Test
    public void test_GetLiveSportsChannelList() throws Exception {
        siriusxmCategoryPresenterImpl.getLiveSportsChannelList();
    }

    /**
     * @brief Method to test get GetLiveSportsChannelList returns non null value .
     */
    @Test
    public void test_GetLiveSportsChannelList_invocation() throws Exception {
        siriusxmCategoryPresenterImpl.getLiveSportsChannelList();
        verify(mSiriusxmCategoryModel,times(1)).getLiveSportsChannelList();
    }

    /**
     * @brief Method to test get GetImageUriString returns non null value .
     */
    @Test
    public void test_GetImageUriString() throws Exception {
        Uri imageUri = Uri.parse("/storage/Media/123.jpg");
        when(mSiriusxmCategoryModel.getImageUriString(anyInt(), anyString())).thenReturn(imageUri);
        Uri result = siriusxmCategoryPresenterImpl.getImageUriString(0, "superCategoryName");
    }

    /**
     * @brief Method to test OnNotifyBrowseLiveSportsList invoked properly.
     */
    @Test
    public void test_OnNotifyBrowseLiveSportsList() throws Exception {
        List<MetadataInfo> MetadataInfo = Arrays.<MetadataInfo>asList(new MetadataInfo());
        siriusxmCategoryPresenterImpl.onNotifyBrowseLiveSportsList(MetadataInfo);
        verify(mSiriusxmCategoryView,times(1)).onNotifyBrowseLiveSportsList(MetadataInfo);
    }

    /**
     * @brief Method to test OnNotifyBrowseLiveSportsList invoked properly.
     */
    @Test
    public void testOnNotifyBrowseCategoryList() throws Exception {
        List<CategoryInfo> infos = Arrays.<CategoryInfo>asList(new CategoryInfo());
        siriusxmCategoryPresenterImpl.onNotifyBrowseCategoryList(infos);
        verify(mSiriusxmCategoryView,times(1)).onNotifyCategoryInfoList(infos);
    }

    /**
     * @brief Method to test getCategoryRecycle returns null;
     */
    @Test
    public void test_GetCategoryRecyclerState() throws Exception {
        when(mSiriusxmCategoryModel.getCategoryRecyclerState(anyString())).thenReturn(null);

        Parcelable result = siriusxmCategoryPresenterImpl.getCategoryRecyclerState("type");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test SetCategoryRecyclerState is invoked properly.
     */
    @Test
    public void testSetCategoryRecyclerState() throws Exception {
        siriusxmCategoryPresenterImpl.setCategoryRecyclerState("type", null);
        verify(mSiriusxmCategoryModel,times(1)).setCategoryRecyclerState("type",null);
    }

    /**
     * @brief Method to test setCategoryList is invoked properly.
     */
    @Test
    public void testSetCategoryList() throws Exception {
        siriusxmCategoryPresenterImpl.setCategoryList(mCategoryInfos);
    }

    /**
     * @brief Method to test getRowCount is invoked properly.
     */
    @Test
    public void testGetRowCount() throws Exception {
        List<CategoryInfo> superCategoryAdapterList = new ArrayList<>();
        superCategoryAdapterList.add(new CategoryInfo());
        superCategoryAdapterList.add(new CategoryInfo());
        siriusxmCategoryPresenterImpl.setCategoryList(superCategoryAdapterList);
        int result = siriusxmCategoryPresenterImpl.getRowCount();
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Method to test onBindRepositoryRowViewAtPosition is invoked properly.
     */
    @Test
    public void testOnBindRepositoryRowViewAtPosition() throws Exception {
        siriusxmCategoryPresenterImpl.onBindRepositoryRowViewAtPosition(viewHolder,
                0, "Sport", 5,1);
    }

    /**
     * @brief Method to test set live sports available to true.
     */
    @Test
    public void test_set_live_sports_available_true() throws Exception {
        siriusxmCategoryPresenterImpl.setLiveSportsAvailable(true);
    }

    /**
     * @brief Method to test set live sports available to false.
     */
    @Test
    public void test_set_live_sports_available_false() throws Exception {
        siriusxmCategoryPresenterImpl.setLiveSportsAvailable(false);
    }

    /**
     * @brief Method to test is live sports available  true.
     */
    @Test
    public void test_is_live_sports_available_true() throws Exception {
        when(mSiriusxmCategoryModel.isLiveSportsAvailable()).thenReturn(true);
        siriusxmCategoryPresenterImpl.isLiveSportsAvailable();
    }

    /**
     * @brief Method to test is live sports available false.
     */
    @Test
    public void test_is_live_sports_available_false() throws Exception {
        when(mSiriusxmCategoryModel.isLiveSportsAvailable()).thenReturn(false);
        siriusxmCategoryPresenterImpl.isLiveSportsAvailable();
    }

    /**
     * @brief Method to test to call category api.
     */
    @Test
    public void test_call_category_api() throws Exception {
        siriusxmCategoryPresenterImpl.callCategoryApi();
    }

    /**
     * @brief Method to test to update the category list.
     */
    @Test
    public void test_update_category_list() throws Exception {
        siriusxmCategoryPresenterImpl.updateList();
    }

    /**
     * @brief Method to test get category list size.
     */
    @Test
    public void test_get_category_list_size() throws Exception {
        siriusxmCategoryPresenterImpl.getLiveSportsChannelListSize();
    }

    /**
     * @brief Method to test to update the category list.
     */
    @Test
    public void test_get_category_list() throws Exception {
        siriusxmCategoryPresenterImpl.getFilteredCategoryList("Music");
    }

    /**
     * @brief Method to test sports count in on bind repository
     */
    @Test
    public void test_on_bind_repository_sports() throws Exception {
        siriusxmCategoryPresenterImpl.
                onBindRepositoryRowViewAtPosition(viewHolder,
                        0,"sports",3,1);
    }

    /**
     * @brief Method to test sports count zero in on bind repository
     */
    @Test
    public void test_on_bind_repository_sports_count_zero() throws Exception {
        siriusxmCategoryPresenterImpl.
                onBindRepositoryRowViewAtPosition(viewHolder,
                        0,"sports",0,1);
    }

    /**
     * @brief Method to test music on bind repository
     */
    @Test
    public void test_on_bind_repository_not_sports() throws Exception {
        siriusxmCategoryPresenterImpl.
                onBindRepositoryRowViewAtPosition(viewHolder,
                        0,"music",0,1);
    }

    /**
     * @brief Method to test uri on bind repository
     */
    @Test
    public void test_on_bind_repository_uri_sting() throws Exception {
        siriusxmCategoryPresenterImpl.
                onBindRepositoryRowViewAtPosition(viewHolder,
                        1,"music",0,1);
    }

    /**
     * @brief Method to test onNotifyLogoUpdateEvent.
     */
    @Test
    public void test_onNotifyLogoUpdateEvent() {
        siriusxmCategoryPresenterImpl.onNotifyLogoUpdateEvent();
    }

    /**
     * @brief Method to test onItemClick.
     */
    @Test
    public void test_onItemClick() {
        String superCategoryName = "superCategoryName";
        siriusxmCategoryPresenterImpl.onItemClick(1,superCategoryName,1);
    }

    /**
     * @brief Method to test updateTuneKnobDetails.
     */
    @Test
    public void test_updateTuneKnobDetails() {
        siriusxmCategoryPresenterImpl.updateTuneKnobDetails(1,true);
    }

}
