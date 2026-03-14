package com.fca.ahu.lib.fcacarlib;

import java.util.ArrayList;

public class Parameter implements Comparable<Parameter> {
    private String LID;
    private ArrayList<String> validity;
    private String invResult;
    private boolean subscribed;
    private String lidTypeTfx;
    private String lidTypeApi;
    private ArrayList<String> proxyName;
    private ArrayList<String> proxyType;
    private ArrayList<String> unitChangeFactor;
    private ArrayList<String> unitChangeOffset;
    private ArrayList<String> bitChangeCount;
    private ArrayList<String> unit;
    private String baseArch;
    private ArrayList<String> bitChangeFromPN;
    private ArrayList<String> fromPNto;
    private ArrayList<String> bitChangeFromPN2;
    private ArrayList<String> fromPN2to;
    private ArrayList<String> bitChangeFromATL;
    private ArrayList<String> fromATLto;
    private ArrayList<String> bitChangeFromATLH;
    private ArrayList<String> fromATLHto;
    private final ArrayList<CanSignal> canSignals = new ArrayList<>();

    @Override
    public int compareTo(Parameter parameter) {
        return this.getLID().compareTo(parameter.getLID());
    }

    public String getLID() {
        return LID;
    }

    public void setLID(String LID) {
        this.LID = LID;
    }

    public void addCanSignal(CanSignal canSignal) {
        this.canSignals.add(canSignal);
    }

    public ArrayList<CanSignal> getCanSignals() {
        return canSignals;
    }

    public ArrayList<String> getValidity() {
        return validity;
    }

    public void setValidity(ArrayList<String> validity) {
        this.validity = validity;
    }

    public String getInvResult() {
        return invResult;
    }

    public void setInvResult(String invResult) {
        this.invResult = invResult;
    }

    public boolean isSubscribed() {
        return subscribed;
    }

    public void setSubscribed(boolean subscribed) {
        this.subscribed = subscribed;
    }

    public String getLidTypeTfx() {
        return lidTypeTfx;
    }

    public void setLidTypeTfx(String lidTypeTfx) {
        this.lidTypeTfx = lidTypeTfx;
    }

    public String getLidTypeApi() {
        return lidTypeApi;
    }

    public void setLidTypeApi(String lidTypeApi) {
        this.lidTypeApi = lidTypeApi;
    }

    public ArrayList<String> getProxyName() {
        return proxyName;
    }

    public void setProxyName(ArrayList<String> proxyName) {
        this.proxyName = proxyName;
    }

    public ArrayList<String> getProxyType() {
        return proxyType;
    }

    public void setProxyType(ArrayList<String> proxyType) {
        this.proxyType = proxyType;
    }

    public ArrayList<String> getUnitChangeFactor() {
        return unitChangeFactor;
    }

    public void setUnitChangeFactor(ArrayList<String> unitChangeFactor) {
        this.unitChangeFactor = unitChangeFactor;
    }

    public ArrayList<String> getUnitChangeOffset() {
        return unitChangeOffset;
    }

    public void setUnitChangeOffset(ArrayList<String> unitChangeOffset) {
        this.unitChangeOffset = unitChangeOffset;
    }

    public ArrayList<String> getBitChangeCount() {
        return bitChangeCount;
    }

    public void setBitChangeCount(ArrayList<String> bitChangeCount) {
        this.bitChangeCount = bitChangeCount;
    }

    public String getBaseArch() {
        return baseArch;
    }

    public void setBaseArch(String baseArch) {
        this.baseArch = baseArch;
    }

    public ArrayList<String> getBitChangeFromPN() {
        return bitChangeFromPN;
    }

    public void setBitChangeFromPN(ArrayList<String> bitChangeFromPN) {
        this.bitChangeFromPN = bitChangeFromPN;
    }

    public ArrayList<String> getFromPNto() {
        return fromPNto;
    }

    public void setFromPNto(ArrayList<String> fromPNto) {
        this.fromPNto = fromPNto;
    }

    public ArrayList<String> getBitChangeFromPN2() {
        return bitChangeFromPN2;
    }

    public void setBitChangeFromPN2(ArrayList<String> bitChangeFromPN2) {
        this.bitChangeFromPN2 = bitChangeFromPN2;
    }

    public ArrayList<String> getFromPN2to() {
        return fromPN2to;
    }

    public void setFromPN2to(ArrayList<String> fromPN2to) {
        this.fromPN2to = fromPN2to;
    }

    public ArrayList<String> getBitChangeFromATL() {
        return bitChangeFromATL;
    }

    public void setBitChangeFromATL(ArrayList<String> bitChangeFromATL) {
        this.bitChangeFromATL = bitChangeFromATL;
    }

    public ArrayList<String> getFromATLto() {
        return fromATLto;
    }

    public void setFromATLto(ArrayList<String> fromATLto) {
        this.fromATLto = fromATLto;
    }

    public ArrayList<String> getBitChangeFromATLH() {
        return bitChangeFromATLH;
    }

    public void setBitChangeFromATLH(ArrayList<String> bitChangeFromATLH) {
        this.bitChangeFromATLH = bitChangeFromATLH;
    }

    public ArrayList<String> getFromATLHto() {
        return fromATLHto;
    }

    public void setFromATLHto(ArrayList<String> fromATLHto) {
        this.fromATLHto = fromATLHto;
    }

    public ArrayList<String> getUnit() {
        return unit;
    }

    public void setUnit(ArrayList<String> unit) {
        this.unit = unit;
    }

    public static class CanSignal implements Comparable<CanSignal> {
        private int priority;
        private ArrayList<String> signal;
        private ArrayList<String> message;
        private ArrayList<String> channel;

        @Override
        public int compareTo(CanSignal canSignal) {
            return Integer.compare(this.priority, this.priority);
        }

        public ArrayList<String> getSignal() {
            return signal;
        }

        public void setSignal(ArrayList<String> signal) {
            this.signal = signal;
        }

        public ArrayList<String> getMessage() {
            return message;
        }

        public void setMessage(ArrayList<String> message) {
            this.message = message;
        }

        public ArrayList<String> getChannel() {
            return channel;
        }

        public void setChannel(ArrayList<String> channel) {
            this.channel = channel;
        }

        public int getPriority() {
            return priority;
        }

        public void setPriority(int priority) {
            this.priority = priority;
        }
    }
}
