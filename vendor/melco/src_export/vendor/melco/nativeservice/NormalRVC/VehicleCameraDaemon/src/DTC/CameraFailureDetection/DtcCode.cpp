/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DtcCode.h"
#include "CpuComInteraction/CpuCommands.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

namespace {
const size_t DTC_CLEAR_CODE_HIGH_DATA = 0;
const size_t DTC_CLEAR_CODE_MIDDLE_DATA = 1;
const size_t DTC_CLEAR_CODE_LOW_DATA = 2;
}  // namespace

bool DtcCode::isValid() const
{
    return !(mDtcCode[DTC_CLEAR_CODE_HIGH_DATA] == EMPTY_BYTE &&
             mDtcCode[DTC_CLEAR_CODE_MIDDLE_DATA] == EMPTY_BYTE &&
             mDtcCode[DTC_CLEAR_CODE_LOW_DATA] == EMPTY_BYTE);
}

bool DtcCode::operator==(const DtcCode& that) const { return that.mDtcCode == mDtcCode; }

uint8_t DtcCode::getHigh() const { return mDtcCode[DTC_CLEAR_CODE_HIGH_DATA]; }

uint8_t DtcCode::getMiddle() const { return mDtcCode[DTC_CLEAR_CODE_MIDDLE_DATA]; }

uint8_t DtcCode::getLow() const { return mDtcCode[DTC_CLEAR_CODE_LOW_DATA]; }
