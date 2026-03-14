/**
 * @file        DabBrowseGenreListModelImplTest.java
 * @brief       This file contains the test implementation
 *              of the Dab Genre List model class
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio.dab;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

/**
 * @brief Implementation for DabBrowseGenreListModelImplTest class.
 *        It contains the test implementation of the Dab Genre List model class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class})

public class DabBrowseGenreListModelImplTest {
    /**
     * Variable to Store the DabBrowseEnsembleListModelImpl object
     */
    private DabBrowseGenreListModelImpl mInstance;

    /**
     * Variable to store mock object of RadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;

    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * @brief Method to invoke constructor of DabBrowseEnsembleListModelImpl
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mInstance = new DabBrowseGenreListModelImpl();
        ServiceInterfaceManager serviceInterfaceManager= PowerMockito.mock(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(serviceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);
        when(serviceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
    }

    /**
     * @brief Method to check DabBrowseEnsembleListModelImpl object null or not
     */
    @Test
    public void shouldNotBeNull() {
        Assert.assertNotNull(mInstance);
    }

    /**
     * @brief Method to check #getEnsembleList()
     */
    @Test
    public void getGenreListTest() {
        mInstance.getGenreList(1003);
        Assert.assertNotNull(mInstance.getGenreList(1003));
    }

    /**
     * @brief Method to check #getEnsembleList()
     */
    @Test
    public void setFilteredStationListByPtyTest() {
        List<PtyInfo> ptyInfos =new ArrayList<>();
        for (int i = 0; i <5; i++) {
            PtyInfo ptyInfo = new PtyInfo();
            ptyInfos.add(ptyInfo);
        }
        mInstance.setFilteredStationListByPty(1003,ptyInfos);
        assertEquals(0, mInstance.setFilteredStationListByPty(1003, ptyInfos));
    }
}
