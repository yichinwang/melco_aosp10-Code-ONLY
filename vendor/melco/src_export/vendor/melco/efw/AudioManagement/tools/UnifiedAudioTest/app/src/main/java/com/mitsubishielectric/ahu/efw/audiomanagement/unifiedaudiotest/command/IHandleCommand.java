package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.command;

public interface IHandleCommand {
    public void handle(String commandName, Object value);
}
