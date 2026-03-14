/**
 * @file      AbstractCommand.java
 * @brief     This class inherits the functionality of CpuCommand class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * @brief This class inherits the functionality of CpuCommand class.
 */
public class AbstractCommand extends CpuCommand {

    /**
      * @brief Interface that must be implemented and provided as a public CREATOR
      *        field that generates instances of your Parcelable class from a Parcel.
      */
    public static final Creator<AbstractCommand> CREATOR = new Creator<AbstractCommand>() {
        @Override
        public AbstractCommand createFromParcel(Parcel in) {
            return new AbstractCommand(in);
        }

        @Override
        public AbstractCommand[] newArray(int size) {
            return new AbstractCommand[size];
        }
    };

    /**
     * @brief variable to store the total frame count.
     */
    protected int mFrameCount;

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected AbstractCommand(Parcel in) {
        super.cmd = in.readInt();
        super.subCmd = in.readInt();
        super.data = in.createByteArray();
    }

    /**
     * @brief Default constructor
     */
    protected AbstractCommand() {
    }

    /**
     * @breif Getter for cpu command.
     * @return int : Cpu command.
     */
    public int getCmd() {
        return super.cmd;
    }

    /**
     * @breif Setter for cpu command.
     * @param cmd : Cpu command.
     */
    public void setCmd(int cmd) {
        super.cmd = cmd;
    }

    /**
     * @breif Getter for cpu sub command.
     * @return int : Cpu sub command.
     */
    public int getSubCmd() {
        return super.subCmd;
    }

    /**
     * @breif Setter for cpu sub command.
     * @param subCmd : Cpu sub command.
     */
    public void setSubCmd(int subCmd) {
        super.subCmd = subCmd;
    }

    /**
     * @breif Getter for data byte array.
     * @return byte[] : Data byte array.
     */
    public byte[] getData() {
        return super.data;
    }

    /**
     * @breif Setter for data byte array.
     * @param data : Data byte array.
     */
    public void setData(byte[] data) {
        super.data = data;
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation.
     * @return int: A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief This overridden class is to compare the object of this class are equal.
     * @param obj : Object of AbstractCommand.
     * @return boolean : Returns true if the objects are equal.
     */
    @Override
    public boolean equals(Object obj) {
        boolean equalCheck;
        if (obj != null) {
            if (obj == this) {
                equalCheck = true;
            } else if (this.getClass() == obj.getClass()) {
                AbstractCommand absractCommand = (AbstractCommand) obj;
                equalCheck = (absractCommand.getCmd() == getCmd() && absractCommand.getSubCmd()
                        == getSubCmd());
            } else {
                equalCheck = false;
            }
        } else {
            equalCheck = false;
        }
        return equalCheck;
    }

    /**
     * @brief This method return the hash value of the class object.
     * @return int : Hash value.
     */
    @Override
    public int hashCode() {
        int result = getCmd();
        result = getCmd() * result + getSubCmd();
        return result;
    }

    /**
     * @brief Method get the timing related to Frame Number.
     * @return waiting timing for message processing.
     */
    public int getFrameTime() {
        entryLog();
        exitLog();
        return Util.getInstance().getFrameTiming(mFrameCount);
    }

    /**
     * @brief Method to fill the data.
     * @param infoCode : Info code of request data.
     * @return byte[]:byte array
     */
    protected byte[] fillInfoCode(byte infoCode) {
        entryLog();
        byte[] dataArray = new byte[]{infoCode};
        exitLog();
        return dataArray;
    }

    /**
     * @brief Method to check the data is empty or not.
     * @param message Current string message object.
     * @return Empty or not.
     */
    protected boolean isEmptyData(String message) {
        boolean isNotPresent;
        if (message != null) {
            isNotPresent = message.isEmpty();
        } else {
            isNotPresent = true;
        }
        return isNotPresent;
    }
}
