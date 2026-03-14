package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.os.Handler;
import android.os.Message;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
public class MessageTimerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    @Mock
    MessageTimer sMessageTimer;

    @Mock
    ITimerCallBack mTimerCallBack;

    @Mock
    Handler mHandler;

    @Mock
    MessageTimer messageTimer;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        messageTimer = MessageTimer.getInstance();
    }

    @Test
    public void testGetInstance() throws Exception {
        MessageTimer result = MessageTimer.getInstance();
        Assert.assertNotNull(result);
    }

    @Test
    public void testCancel() throws Exception {
        messageTimer.cancel();
    }

    @Test
    public void testReStart() throws Exception {
        messageTimer.reStart(0);
    }

    @Test
    public void testStart() throws Exception {
        messageTimer.start(0, 0, null);
    }

    @Test
    public void test_isMessageTimerRunning() throws Exception{
        messageTimer.isMessageTimerRunning();
    }

    @Test
    public void test_handleMessage() throws Exception{
        Field field = messageTimer.getClass().getDeclaredField("mHandler");
        field.setAccessible(true);
        Object object = field.get(messageTimer);
        Method method= object.getClass().getDeclaredMethod("handleMessage", Message.class);
        method.setAccessible(true);
        method.invoke(object, mock(Message.class));

    }

    @Test
    public void test_handleMessage_else() throws Exception{
        Field field = messageTimer.getClass().getDeclaredField("mHandler");
        field.setAccessible(true);
        Object object = field.get(messageTimer);
        Method method= object.getClass().getDeclaredMethod("handleMessage", Message.class);
        method.setAccessible(true);
        Whitebox.setInternalState(messageTimer,"mStopTimeInFuture",1111);
        method.invoke(object, mock(Message.class));

    }
}