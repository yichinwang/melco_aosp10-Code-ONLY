package com.mitsubishielectric.ahu.app.engmode.domain.model;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

@RunWith(PowerMockRunner.class)
public class EngModePropertyPoolTest {
    @InjectMocks
    EngModePropertyPool mEngModePropertyPool;

    /**
     * Instance to store DealerModePropertyPool.
     */
    @Mock
    EngModePropertyPool mInstance;

    /**
     * Instance to store DealerModeProperty for mDealerModeView.
     */
    @Mock
    EngModeProperty mEngModeView;

    /**
     * Instance to store DealerModeProperty for mDealerModeListItems.
     */
    @Mock
    ArrayList<EngModeListItem> mEngModeListItems;

    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to setPrivateMethod.
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mEngModePropertyPool.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * Method to test getInstance.
     */
    @Test
    public void test_getInstance() {
        EngModePropertyPool result = EngModePropertyPool.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * Method to test getObservable.
     */
    @Test
    public void test_getObservable() {
        mEngModeView = new EngModeProperty(
                EngModeHmiConstants.EngModePropertyId.ENG_MODE_VIEW);
        EngModeProperty result = mEngModePropertyPool.getObservable(0);
        Assert.assertEquals(mEngModeView.getPropertyData(), result.getPropertyData());
    }

    /**
     * Method to test getEngineeringProperty.
     *
     * @return
     */
    @Test
    public void test_getEngineeringProperty() throws Exception {
        Method method = setPrivateMethod("getEngineeringProperty", int.class);
        int a = 10;
        method.invoke(mEngModePropertyPool, a);
    }

    /**
     * Method to test getDealerModeProperty for Invalid PropertyType.
     */
    @Test
    public void test_getEngineeringProperty_Inavlid_PropertyType() throws Exception {
        Method method = setPrivateMethod("getEngineeringProperty", int.class);
        method.setAccessible(true);
        method.invoke(mEngModePropertyPool, EngModeHmiConstants.EngModePropertyId.ENG_MODE_VIEW);
        method.invoke(mEngModePropertyPool, EngModeHmiConstants.EngModePropertyId.ENG_MODE_ID);
        method.invoke(mEngModePropertyPool, EngModeHmiConstants.EngModePropertyId.ENG_MODE_CHANGED_ID);
    }

    /**
     * Method to test getDealerModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList() throws Exception {
        List<EngModeListItem> engModeListItems = new ArrayList<>();
        EngModeListItem item1 = new EngModeListItem(1, 1, "nn", "nn");
        EngModeListItem item2 = new EngModeListItem(1, 1, "nn", "nn");
        engModeListItems.add(item1);
        engModeListItems.add(item2);
        mEngModePropertyPool = EngModePropertyPool.getInstance();
        mEngModePropertyPool.setEngModeDetailList(engModeListItems);
        List<EngModeListItem> result = mEngModePropertyPool.getEngModeDetailList();
        Assert.assertEquals(engModeListItems.get(0).getPropertyId(), result.get(0).getPropertyId());
    }
}

