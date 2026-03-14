/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import android.os.Parcel;
import android.os.Parcelable;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import java.util.Locale;

public final class NetFilterCommand implements Parcelable {

    public static final String IFNAME_PLACEHOLDER = "{IFNAME}";
    public static final String IPADDR_PLACEHOLDER = "{IPADDR}";

    public enum Table {
        FILTER,
        NAT,
        MANGLE,
        RAW
    }

    public enum Chain {
        INPUT,
        PREROUTING,
        POSTROUTING,
        FORWARD,
        OUTPUT
    }

    public enum Action {
        APPEND,
        DELETE,
        INSERT;

        @Override
        public String toString() {
            String result = null;
            switch (this) {
                case APPEND:
                    result = " -A ";
                    break;
                case DELETE:
                    result = " -D ";
                    break;
                case INSERT:
                    result = " -I ";
                    break;
            }
            return result;
        }
    }

    /**
     * Targets with extra parameters or extra setup MASQUERADE - like SNAT w/o setting IP ;
     * /proc/sys/net/ipv4/ip_forward QUEUE - queue packets to User-land programs; modprobe ip_queue
     * LOG --log-prefix xxx --log-level debug --log-tcp-sequence --log-ip-options NETMAP --to
     * address[/mask] mapping of the network address, while keeping host addresses intact REDIRECT
     * --to-ports , requires host or port MARK --set-mark int
     */
    public enum Target {
        ACCEPT,
        REJECT,
        DROP,
        RETURN,
        MASQUERADE,
        QUEUE,
        LOG,
        NETMAP,
        REDIRECT,
        MARK,
    }

    private static final String IPTABLES = Integer.toString(ToolId.TOOL_IPTABLES);
    private static final Logger mLog =
            new Logger(NetFilterCommand.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);

    private Table mTable;
    private Chain mChain;
    private Action mAction;
    private Target mTarget;
    private String mTemplate;

    public NetFilterCommand() {}

    public Table getTable() {
        return mTable;
    }

    public NetFilterCommand setTable(Table table) {
        mTable = table;
        return this;
    }

    public Chain getChain() {
        return mChain;
    }

    public NetFilterCommand setChain(Chain chain) {
        mChain = chain;
        return this;
    }

    public Action getAction() {
        return mAction;
    }

    public NetFilterCommand setAction(Action action) {
        mAction = action;
        return this;
    }

    public Target getTarget() {
        return mTarget;
    }

    public NetFilterCommand setTarget(Target target) {
        mTarget = target;
        return this;
    }

    public NetFilterCommand setTemplate(String template) {
        mTemplate = template;
        return this;
    }

    public String getTemplate() {
        return mTemplate;
    }

    public String toString() {
        return this.toCommand(true);
    }

    public String toCommand(boolean isAdd) {
        StringBuilder s = new StringBuilder(IPTABLES);
        if (mTable != null) {
            s.append(" -t ").append(mTable.toString().toLowerCase(Locale.ENGLISH));
        }

        if (mChain == null || mAction == null || mTemplate == null || mTarget == null) {
            throw new IllegalArgumentException(
                    "Chain, Action, Target or command template" + " are equal null");
        }

        s.append(isAdd ? mAction : Action.DELETE);
        s.append(mChain);
        s.append(" ").append(mTemplate);
        s.append(" -j ").append(mTarget);

        return s.toString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    private <E extends Enum<E>> void writeEnum(Parcel dest, E e) {
        dest.writeInt(e == null ? -1 : e.ordinal());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        mLog.d("writeToParcel: " + this);
        writeEnum(dest, mTable);
        writeEnum(dest, mChain);
        writeEnum(dest, mAction);
        writeEnum(dest, mTarget);
        dest.writeString(mTemplate);
    }

    private NetFilterCommand(Parcel in) {
        int enumIndex;

        enumIndex = in.readInt();
        mTable = enumIndex < 0 ? null : Table.values()[enumIndex];

        enumIndex = in.readInt();
        mChain = enumIndex < 0 ? null : Chain.values()[enumIndex];

        enumIndex = in.readInt();
        mAction = enumIndex < 0 ? null : Action.values()[enumIndex];

        enumIndex = in.readInt();
        mTarget = enumIndex < 0 ? null : Target.values()[enumIndex];

        mTemplate = in.readString();

        mLog.d("new from parcel: " + this);
    }

    public static final Parcelable.Creator<NetFilterCommand> CREATOR =
            new Parcelable.Creator<NetFilterCommand>() {
                public NetFilterCommand createFromParcel(Parcel in) {
                    return new NetFilterCommand(in);
                }

                public NetFilterCommand[] newArray(int size) {
                    return new NetFilterCommand[size];
                }
            };
}
