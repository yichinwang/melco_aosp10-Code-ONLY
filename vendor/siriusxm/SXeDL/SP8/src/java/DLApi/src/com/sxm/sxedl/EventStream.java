package com.sxm.sxedl;

import java.io.Closeable;
import java.io.IOException;
import java.util.Hashtable;
import java.util.Map;

public abstract class EventStream implements Closeable {
    protected final String mStreamName;

    private final Map<String, Class<?>> mEvents = new Hashtable<String, Class<?>>();

    public void registerEvent(Class<?> c) {
        SxmEvent e = null;
        try {
            e = (SxmEvent)c.newInstance();
        } catch (Exception e1) {
            return;
        }
        if(e.getName() != null) { // filter out UntypedEvent
            mEvents.put(e.getName(), c);
        }
    }
        
    public EventStream(String name, Class<?>[] eventClasses) {
        mStreamName = name;
        registerEvent(SxmEvent.StreamID.class);
        for(Class<?> c : eventClasses) {
            if(SxmEvent.class.isAssignableFrom(c)) {
                registerEvent(c);
            }
        }
    }

    public abstract SxmEvent read() throws DlException;

    protected SxmEvent createEvent(String name) {
        Class<?> eventClass = mEvents.get(name);
        if(eventClass == null) {
            return null;
        }
        try {
            return (SxmEvent)eventClass.newInstance();
        } catch (InstantiationException e) {
            return null;
        } catch (IllegalAccessException e) {
            return null;
        }
    }

}
