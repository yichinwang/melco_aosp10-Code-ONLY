package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountEventNotificationInterface;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

/**
 * @brief Junit Test class for PersonalAccountEventNotificationInterface.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountEventNotificationInterface.class, PersonalAccountManager.class})
public class PersonalAccountEventNotificationInterfaceTest {

    /**
     * instance of PersonalAccountManager
     */
    @Mock
    PersonalAccountManager mPersonalAccountManagerInstance;

    /**
     * instance of PersonalAccountEventNotificationInterface
     */
    @InjectMocks
    PersonalAccountEventNotificationInterface personalAccountEventNotificationInterface;

    /**
     * @brief Method to set up the instances
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.when(PersonalAccountManager.getAccountManagerInstance()).thenReturn(mPersonalAccountManagerInstance);
        personalAccountEventNotificationInterface = new PersonalAccountEventNotificationInterface();
    }

    /**
     * @brief method to test setEvent.
     * @throws Exception exception
     */
    @Test
    public void testSetEvent() throws Exception {
        when(mPersonalAccountManagerInstance.setEvent(anyInt())).thenReturn(0);

        int result = personalAccountEventNotificationInterface.setEvent(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief method to test getEvents.
     * @throws Exception exception
     */
    @Test
    public void testGetEvents() throws Exception {
        when(mPersonalAccountManagerInstance.getEvent()).thenReturn(new int[]{0});

        int[] result = personalAccountEventNotificationInterface.getEvents();
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @brief method to test removeEvent.
     * @throws Exception exception
     */
    @Test
    public void testRemoveEvent() throws Exception {
        when(mPersonalAccountManagerInstance.removeEvent(anyInt())).thenReturn(0);

        int result = personalAccountEventNotificationInterface.removeEvent(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief method to test notifyAppEventManager.
     * @throws Exception exception
     */
    @Test
    public void testNotifyAppEventManager() throws Exception {
        personalAccountEventNotificationInterface.notifyAppEventManager("event");
    }

}