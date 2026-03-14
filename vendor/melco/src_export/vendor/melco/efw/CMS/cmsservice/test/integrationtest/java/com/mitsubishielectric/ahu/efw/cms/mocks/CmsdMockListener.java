package com.mitsubishielectric.ahu.efw.cms.mocks;

public interface CmsdMockListener {

    boolean onAoapCall(String serial);

    boolean onCarplayCall(String serial);

    boolean onCarlifeCall(String serial);
}
