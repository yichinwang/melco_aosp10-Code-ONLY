package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.command;

import java.util.Map;

public interface ICommandSetup{
    public void setupCommandCallbacks(Map<String, IHandleCommand> callbacks);
    public void close();
}
