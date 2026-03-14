package com.siriusxm.emma.platform.clock;

public interface IClockService {

    long currentUpTimeTickCount();

    long currentWallTimeTickCount();

    long convertESTTimeToUTC(long estTime);

    long getMidnightEpochEST();
}
