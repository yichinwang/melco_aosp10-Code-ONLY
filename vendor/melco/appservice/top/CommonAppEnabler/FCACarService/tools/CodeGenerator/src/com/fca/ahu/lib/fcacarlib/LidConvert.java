package com.fca.ahu.lib.fcacarlib;

public class LidConvert {

    public LidConvert(String[] _bitChangeFrom, String[] _bitChangeTo) {
        this._bitChangeFrom = _bitChangeFrom;
        this._bitChangeTo = _bitChangeTo;
    }

    private String[] _bitChangeFrom;

    private String[] _bitChangeTo;

    public String[] get_bitChangeFrom() {
        return _bitChangeFrom;
    }

    public void set_bitChangeFrom(String[] _bitChangeFrom) {
        this._bitChangeFrom = _bitChangeFrom;
    }

    public String[] get_bitChangeTo() {
        return _bitChangeTo;
    }

    public void set_bitChangeTo(String[] _bitChangeTo) {
        this._bitChangeTo = _bitChangeTo;
    }
}
