/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayResourceStateChange.java
/// @brief    CarPlayResourceStateChange.
/// @details  CarPlayResourceStateChange.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.common;

/**
 * ResourceStateChange module of CarPlay.
 */

public class CarPlayResourceStateChange {

    public CarPlayResourceStateChange() {
    }

    public CpConst.CarPlayPriority   transferPriority;
    public CpConst.CarPlayConstraint takeConstraint;
    public CpConst.CarPlayConstraint borrowOrUnborrowConstraint;
    public CpConst.BorrowType        borrowType;

    public int transferPriorityValue;
    public int takeConstraintValue;
    public int borrowOrUnborrowConstraintValue;
}