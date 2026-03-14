/**
 * @file      AbstractCommand.java
 * @brief     This class inherits the functionality of CpuCommand class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Jayadev
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom;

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
     * @brief Default constructor
     */
    public AbstractCommand(CpuCommand command) {
        setCmd(command.cmd);
        setSubCmd(command.subCmd);
        setData(command.data);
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
     * @return int : A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

/*    *//**
     * @brief Overridden method for writing data to parcel
     * @param dest  : parcel type
     * @param flags : int type
     *//*
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(super.cmd);
        dest.writeInt(super.subCmd);
        dest.writeByteArray(super.data);
    }*/

    /**
     * @brief This overridden class is to compare the object of this class are equal.
     * @param obj : Object of AbstractCommand.
     * @return boolean : Returns true if the objects are equal.
     */
    @Override
    public boolean equals(Object obj) {
        boolean equalCheck = false;
        if (obj != null) {
            if (obj.getClass() == this.getClass()) {
                AbstractCommand abstractCommand = (AbstractCommand) obj;
                equalCheck = (abstractCommand.getCmd() == getCmd() && abstractCommand.getSubCmd()
                        == getSubCmd());
            }
        }
        return  equalCheck;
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
}
