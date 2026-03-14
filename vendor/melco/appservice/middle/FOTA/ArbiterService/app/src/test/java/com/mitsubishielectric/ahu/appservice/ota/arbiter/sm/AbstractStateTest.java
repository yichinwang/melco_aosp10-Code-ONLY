package com.mitsubishielectric.ahu.appservice.ota.arbiter.sm;

import android.os.Handler;
import android.os.Message;

import com.android.internal.util.State;

import org.junit.Before;
import org.junit.Test;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

public class AbstractStateTest {

    private AbstractState abstractState;
    private ASMMessage testMessage = ASMMessage.SM_NO_MESSAGE_FOUND;

    @Before
    public void init(){
        abstractState = spy(new AbstractState("test"){});
    }

    @Test
    public void constructor(){
        new AbstractState(){};
    }

    @Test
    public void enter(){
        abstractState.enter();
        verify(abstractState).logState(anyString());
    }

    @Test
    public void exit(){
        abstractState.exit();
        verify(abstractState).logState(anyString());
    }

    @Test
    public void processMessage(){
        Message message = getMessage(testMessage);
        abstractState.processMessage(message);
        verify(abstractState).logState(anyString());
        verify((State)abstractState).processMessage(message);
    }

    @Test
    public void logState(){
        abstractState.logState("test");
    }

    @Test
    public void getName(){
        Whitebox.setInternalState(abstractState, "mStateName", "test");
        assertNotNull(abstractState.getName());
    }

    @Test
    public void getName_null(){
        Whitebox.setInternalState(abstractState, "mStateName", (String)null);
        assertNotNull(abstractState.getName());
    }

    @Test
    public void getStateName(){
        assertNotNull(abstractState.getStateName());
        verify(abstractState).getName();
    }

    @Test
    public void formatLogMessage() throws Exception {
        assertNotNull(Whitebox.invokeMethod(abstractState, "formatLogMessage", "test"));
    }

    private Message getMessage(ASMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }
}
