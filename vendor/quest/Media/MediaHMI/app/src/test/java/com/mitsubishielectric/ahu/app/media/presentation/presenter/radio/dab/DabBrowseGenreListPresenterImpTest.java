/**
 * @file        DabBrowseGenreListPresenterImpTest.java
 * @brief       This file contains the test implementation
 *              of the Dab Genre List presenter class
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabGenrePtyData;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.IDabBrowseGenreListModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabGenreManagerFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.DabGenreManagerListAdapter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * @brief Implementation for DabBrowseGenreListPresenterImpTest class.
 *        It contains the test implementation of the Dab Genre List presenter class.
 */
@RunWith(PowerMockRunner.class)

public class DabBrowseGenreListPresenterImpTest {

    /**
     * Variable to Store the DabBrowseEnsembleListPresenterImp object
     */
    @InjectMocks
    private DabBrowseGenreListPresenterImp mInstance;

    /**
     * LogUtility Instance.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * variable to store the DabGenreManagerFragment Object.
     */
    @Mock
    private DabGenreManagerFragment mDabGenreManagerFragment;

    /**
     * Variable to store object of IDabBrowseGenreListModel.
     */
    @Mock
    private IDabBrowseGenreListModel mDabBrowseGenreListModel;

    /**
     * @brief Method to invoke constructor of DabBrowseGenreListPresenterImp
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to check DabBrowseGenreListPresenterImp object null or not
     */
    @Test
    public void shouldNotBeNull() {
        Assert.assertNotNull(mInstance);
    }

    /**
     * @brief Method to check #setFilteredStationListByPty()
     */
    @Test
    public void setFilteredStationListByPtyTest() {
        List<PtyInfo> ptyInfos = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            PtyInfo ptyInfo = new PtyInfo();
            ptyInfo.setCode(2);
            ptyInfos.add(ptyInfo);
        }
        mInstance.setFilteredStationListByPty(1003, ptyInfos);
        assertEquals(0, mInstance.setFilteredStationListByPty(1003,ptyInfos));
    }

    /**
     * @brief Method to check #getGenreList()
     */
    @Test
    public void getGenreListTest() {
        try {
            setReflectPrivateField("mDabBrowseGenreListModel").set(mInstance, mDabBrowseGenreListModel);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        List<PtyInfo> ptyInfos = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            PtyInfo ptyInfo = new PtyInfo();
            ptyInfo.setCode(2);
            ptyInfos.add(ptyInfo);
        }
        Mockito.when(mDabBrowseGenreListModel.getGenreList(1003)).thenReturn(ptyInfos);
        String[] strings = {"abc","def","ghi"};
        mInstance.getGenreList(1003, strings);
        Assert.assertNotNull(mInstance.getGenreList(1003, strings));
        Mockito.verify(mDabBrowseGenreListModel,Mockito.times(2)).getGenreList(1003);
        Mockito.verifyNoMoreInteractions(mDabBrowseGenreListModel);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return Object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mInstance.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}
