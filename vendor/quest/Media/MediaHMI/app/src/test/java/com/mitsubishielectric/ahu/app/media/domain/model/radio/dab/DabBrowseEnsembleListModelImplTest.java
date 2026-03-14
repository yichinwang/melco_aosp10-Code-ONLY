/**
 * @file        DabBrowseEnsembleListModelImplTest.java
 * @brief       This file contains the test implementation
 *              of the Dab Ensemble List model class
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio.dab;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;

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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

/**
 * @brief Implementation for DabBrowseEnsembleListModelImplTest class.
 *        It contains the test implementation of the Dab Ensemble List model class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class})

public class DabBrowseEnsembleListModelImplTest {

    /**
     * Variable to Store the DabBrowseEnsembleListModelImpl object
     */
    private DabBrowseEnsembleListModelImpl mInstance;

    /**
     * Variable to store mock object of RadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;

    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface  mRadioHmiServiceInterface;

    /**
     * @brief Method to invoke constructor of DabBrowseEnsembleListModelImpl
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mInstance = new DabBrowseEnsembleListModelImpl();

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
            EnsembleInfo ensembleInfo =new EnsembleInfo();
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
