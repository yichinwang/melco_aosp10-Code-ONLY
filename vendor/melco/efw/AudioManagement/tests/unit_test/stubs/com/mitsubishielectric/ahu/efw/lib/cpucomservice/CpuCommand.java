/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cpucomservice;

import android.os.Parcel;
import android.os.Parcelable;

public class CpuCommand implements Parcelable {
    public int cmd;
    public int subCmd;
    private int mDataLen;
    public byte[] data;


    public CpuCommand() {
    }

    public CpuCommand(Parcel in) {
        cmd = in.readInt();
        subCmd = in.readInt();
        mDataLen = in.readInt();
        data = new byte[mDataLen];
        if (mDataLen > 0) {
            in.readByteArray(data);
        }
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(cmd);
        dest.writeInt(subCmd);
        if (data != null) {
            dest.writeInt(data.length);
            dest.writeByteArray(data);
        } else {
            dest.writeInt(0);
        }
    }

    public static final Creator<CpuCommand> CREATOR
            = new Creator<CpuCommand>() {
        public CpuCommand createFromParcel(Parcel in) {
            return new CpuCommand(in);
        }

        public CpuCommand[] newArray(int size) {
            return new CpuCommand[size];
        }
    };

    @Override
    public String toString() {
        return getClass().getName() + "["
                + "cmd: " + cmd
                + "subCmd: " + subCmd
                + "data: " + (data == null ? 0 : data.length)
                + "]";
    }
}
