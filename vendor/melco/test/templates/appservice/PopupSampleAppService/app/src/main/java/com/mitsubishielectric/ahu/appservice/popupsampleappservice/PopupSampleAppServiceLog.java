package com.mitsubishielectric.ahu.appservice.popupsampleappservice;

import java.util.Arrays;
import java.util.List;

import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayType;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;
import static java.util.Arrays.asList;

public class PopupSampleAppServiceLog {

    // FunctionID values require prior application to Melco.
    public static final int SAMPLE_FUNCTION_ID = 1049;

    public static final class LogID {
        // PopupSampleAppService
        public static final Integer POPUP_STRING          = 1000;
        public static final Integer POPUP_INTEGER         = 1001;

        // PopupSampleServiceConnecter
        public static final Integer UNKNOWN_SERVICE       = 2000;
        public static final Integer CONNECTED_SERVICE     = 2001;
        public static final Integer STARTCOMPLETE_ERROR   = 2002;
        public static final Integer STOPCOMPLETE_ERROR    = 2003;
        public static final Integer RESTARTCOMPLETE_ERROR = 2004;
        public static final Integer RESUMECOMPLETE_ERROR  = 2005;
    }

    public static final List<LogFormat> logMessageFormats = asList(
            // PopupSampleAppService
            new LogFormat(LogID.POPUP_STRING,
                    "Message: %s.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeString(128, "Message"))),
            new LogFormat(LogID.POPUP_INTEGER,
                    "showPriority: %d, displayTime: %d.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("showPriority"),
                            new DisplayTypeDecInt("displayTime"))),

            // PopupSampleServiceConnecter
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
