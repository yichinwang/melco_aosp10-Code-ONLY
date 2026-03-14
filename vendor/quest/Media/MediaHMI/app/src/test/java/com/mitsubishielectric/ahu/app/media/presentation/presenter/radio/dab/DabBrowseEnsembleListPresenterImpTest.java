/**
 * @file        DabBrowseEnsembleSubListModeImplTest.java
 * @brief       This file contains the test implementation
 *              of the Dab Ensemble List presenter class
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.IDabBrowseEnsembleListModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabEnsambleListFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.IDabBrowseEnsembleListView;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.DabEnsambleListAdapter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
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
 * @brief Implementation for DabBrowseEnsembleListPresenterImpTest class.
 *        It contains the test implementation of the Dab Ensemble List presenter class.
 */

@RunWith(PowerMockRunner.class)

public class DabBrowseEnsembleListPresenterImpTest {

    /**
     * Variable to Store the DabBrowseEnsembleListPresenterImp object
     */
    @InjectMocks
    private DabBrowseEnsembleListPresenterImp mInstance;

    /**
     * Variable to Store the DabEnsambleListFragment object
     */
    @Mock
    private DabEnsambleListFragment mDabEnsambleListFragment;

    /**
     * LogUtility Instance.
     */
    @Mock
    private LogUtility mLogUtility;


    /**
     * Variable to store object of IDabBrowseEnsembleListModel.
     */
    @Mock
    private IDabBrowseEnsembleListModel mDabBrowseEnsembleListModel;

    /**
     * Variable to store object of IDabBrowseEnsembleListView.
     */
    @Mock
    private IDabBrowseEnsembleListView mDabBrowseEnsembleListView;

    /**
     * @brief Method to invoke constructor of DabBrowseEnsembleListPresenterImp
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to check DabBrowseEnsembleListPresenterImp object null or not
     */
    @Test
    public void shouldNotBeNull() {
        Assert.assertNotNull(mInstance);
    }

    /**
     * @brief Method to check #getEnsembleList()
     */
    @Test
    public void getEnsembleListTest() {
        mInstance.getEnsembleList();
        Assert.assertNotNull(mInstance.getEnsembleList());
    }

    /**
     * @brief Method to check #setFilteredStationListByEnsemble()
     */
    @Test
    public void setFilteredStationListByEnsembleTest() {
        List<EnsembleInfo> ensembleInfos = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            EnsembleInfo ensembleInfo = new EnsembleInfo();
            ensembleInfos.add(ensembleInfo);
        }
        mInstance.setFilteredStationListByEnsemble(1003, ensembleInfos);
        assertEquals(0, mInstance.setFilteredStationListByEnsemble(1003,ensembleInfos));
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
