
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.remote.http.HttpExecutor;

public abstract class ExecutionFactory {
    public static String DLSERVER;

    static {
        String s = System.getProperty("dlserver");
        if (s != null) {
            DLSERVER = s;
        } else {
            DLSERVER = "127.0.0.1:8087";
        }
    }

    public static Executor getExecutor() {
        return HttpExecutor.getExecutor(DLSERVER);
    }

    public static Executor getBrokenExecutor() {
        return HttpExecutor.getExecutor("noserver" + DLSERVER);
    }

    public static EventStream getEventStream(String name, Class<?>[] eventClasses) {
        return HttpExecutor.getEventStream(DLSERVER, name, eventClasses);
    }

    public static EventStream getBrokenEventStream() {
        return HttpExecutor.getEventStream("noserver" + DLSERVER, "broken", new Class<?>[]{});
    }
}