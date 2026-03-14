/**
 * @file AbstractCommand.java
 * @brief This class inherits the functionality of CpuCommand class.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom;

import android.os.Parcel;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * @brief This class inherits the functionality of CpuCommand class.
 */
public class AbstractCommand extends CpuCommand {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Parcelable.Creator<AbstractCommand> CREATOR =
            new Parcelable.Creator<AbstractCommand>() {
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
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected AbstractCommand(Parcel in) {
        super.cmd = in.readInt();
        super.subCmd = in.readInt();
        super.data = in.createByteArray();
    }

    /**
     * @brief Default constructor
     */
    public AbstractCommand() {
    }

    /**
     * @return int : Cpu command.
     * @breif Getter for cpu command.
     */
    public int getCmd() {
        return super.cmd;
    }

    /**
     * @param cmd : Cpu command.
     * @breif Setter for cpu command.
     */
    public void setCmd(int cmd) {
        super.cmd = cmd;
    }

    /**
     * @return int : Cpu sub command.
     * @breif Getter for cpu sub command.
     */
    public int getSubCmd() {
        return super.subCmd;
    }

    /**
     * @param subCmd : Cpu sub command.
     * @breif Setter for cpu sub command.
     */
    public void setSubCmd(int subCmd) {
        super.subCmd = subCmd;
    }

    /**
     * @param data : Data byte array.
     * @breif Setter for data byte array.
     */
    public void setData(byte[] data) {
        super.data = data;
    }

    /**
     * @return int : A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     * @brief Describe the kinds of special objects contained in this Parcelable
     *        instance's marshaled representation.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @param obj : Object of AbstractCommand.
     * @return boolean : Returns true if the objects are equal.
     * @brief This overridden class is to compare the object of this class are equal.
     */
    @Override
    public boolean equals(Object obj) {
        boolean equalCheck = false;
        if (obj != null) {
            if (obj.getClass() == this.getClass()) {
                AbstractCommand abstractCommand = (AbstractCommand) obj;
                equalCheck = (abstractCommand.getCmd() == getCmd() && abstractCommand.getSubCmd() == getSubCmd());
            }
        }
        return equalCheck;
    }

    /**
     * @return int : Hash value.
     * @brief This method return the hash value of the class object.
     */
    @Override
    public int hashCode() {
        int result = getCmd();
        result = getCmd() * result + getSubCmd();
        return result;
    }
}
