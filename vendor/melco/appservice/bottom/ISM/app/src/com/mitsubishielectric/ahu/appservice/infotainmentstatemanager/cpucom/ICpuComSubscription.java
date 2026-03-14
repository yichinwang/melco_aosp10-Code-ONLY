package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import java.util.List;

/** This interface should be used for subscribing listeners to CpuCom notifications */
public interface ICpuComSubscription {
    /**
     * Subscribe listener to receive updates for given CpuCommand
     *
     * @param cpuCommand cpu command, CpuCommand
     * @param listener implementation of listener to subscribe
     */
    void subscribeListener(CpuCommand cpuCommand, ICpuComServiceListener listener);

    /**
     * Subscribe single listener to receive updates for a list of given CpuCommands
     *
     * @param cpuCommands list consisting of CpuCommand objects
     * @param listener implementation of listener to subscribe
     */
    void subscribeListenerCommandList(
            List<CpuCommand> cpuCommands, ICpuComServiceListener listener);

    /**
     * Unsubscribe subscribed listener for given CpuCommand
     *
     * @param cpuCommand cpu command, CpuCommand
     * @param listener implementation of listener to unsubscribe
     */
    void unsubscribeListener(CpuCommand cpuCommand, ICpuComServiceListener listener);

    /** Subscribe listener to receive error messages from CpuCom */
    void subscribeErrorListener();

    /** Unsubscribe listener to receive error messages from CpuCom */
    void unsubscribeErrorListener();
}
