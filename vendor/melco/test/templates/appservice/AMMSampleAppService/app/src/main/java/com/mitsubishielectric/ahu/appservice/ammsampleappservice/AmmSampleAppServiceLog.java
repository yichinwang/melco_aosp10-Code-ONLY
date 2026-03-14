package com.mitsubishielectric.ahu.appservice.ammsampleappservice;

import java.util.Arrays;
import java.util.List;

import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayType;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;
import static java.util.Arrays.asList;

public class AmmSampleAppServiceLog {

    // FunctionID values require prior application to Melco.
    public static final int SAMPLE_FUNCTION_ID = 1051;

    public static final class LogID {
        // AmmSampleAppService
        public static final Integer START_ASP_ERROR = 1000;
        public static final Integer ONSTOP_INTERRUPT_ERROR = 1001;
        public static final Integer ACTION_LOG = 1002;
        public static final Integer ONVOLUME_STATE_LISTENER_ERROR = 1003;
        public static final Integer START_LOOP_THREAD_ERROR = 1004;
        public static final Integer STOP_LOOP_THREAD_ERROR = 1005;
        public static final Integer EXTERNAL_CONTENT_URI_NULL = 1006;
        public static final Integer NO_MEDIA_FILE = 1007;

        // AmmSampleServiceConnecter
        public static final Integer UNKNOWN_SERVICE = 2000;
        public static final Integer CONNECTED_SERVICE = 2001;
        public static final Integer STARTCOMPLETE_ERROR = 2002;
        public static final Integer STOPCOMPLETE_ERROR = 2003;
        public static final Integer RESTARTCOMPLETE_ERROR = 2004;
        public static final Integer RESUMECOMPLETE_ERROR = 2005;
    }

    public static final List<LogFormat> logMessageFormats = asList(
            // AmmSampleAppService
            new LogFormat(LogID.START_ASP_ERROR, "error in startAsp()\n"),
            new LogFormat(LogID.ONSTOP_INTERRUPT_ERROR, "error in onStopInterrupt()\n"),
            new LogFormat(LogID.ACTION_LOG,
                    "Action: %s.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeString(64, "Action"))),
            new LogFormat(LogID.ONVOLUME_STATE_LISTENER_ERROR, "error in onVolumeStateChanged()\n"),
            new LogFormat(LogID.START_LOOP_THREAD_ERROR, "error in startLoopTread()\n"),
            new LogFormat(LogID.STOP_LOOP_THREAD_ERROR, "error in stopLoopTread()\n"),

            // AmmSampleServiceConnecter
            new LogFormat(LogID.UNKNOWN_SERVICE,
                    "Unknown service: %s.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeString(128, "Service Name"))),
            new LogFormat(LogID.CONNECTED_SERVICE,
                    "Connected service: %s.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeString(128, "Service Name"))),
            new LogFormat(LogID.STARTCOMPLETE_ERROR, "startComplete() error.\n"),
            new LogFormat(LogID.STOPCOMPLETE_ERROR, "stopCompleteApp() error.\n"),
            new LogFormat(LogID.RESTARTCOMPLETE_ERROR, "restartCompleteApp() error.\n"),
            new LogFormat(LogID.RESUMECOMPLETE_ERROR, "resumeCompleteApp() error.\n")
    );
}
