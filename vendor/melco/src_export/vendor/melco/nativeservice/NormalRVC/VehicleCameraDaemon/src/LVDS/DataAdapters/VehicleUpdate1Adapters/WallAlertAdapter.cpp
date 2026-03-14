/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WallAlertAdapter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

WallAlertAdapter::WallAlertAdapter(ICpuDataProvider<EWallAlert>& wallAlertInnertLeft,
                                   ICpuDataProvider<EWallAlert>& wallAlertInnertRight,
                                   ICpuDataProvider<EWallAlert>& wallAlertOutetLeft,
                                   ICpuDataProvider<EWallAlert>& wallAlertOutetRight)
    : mWallAlertInnertLeft{wallAlertInnertLeft}
    , mWallAlertInnertRight{wallAlertInnertRight}
    , mWallAlertOutetLeft{wallAlertOutetLeft}
    , mWallAlertOutetRight{wallAlertOutetRight}
{
}

EWallAlert WallAlertAdapter::getInnerLeft() const { return mWallAlertInnertLeft.getData(); }

EWallAlert WallAlertAdapter::getInnerRight() const { return mWallAlertInnertRight.getData(); }

EWallAlert WallAlertAdapter::getOuterLeft() const { return mWallAlertOutetLeft.getData(); }

EWallAlert WallAlertAdapter::getOuterRight() const { return mWallAlertOutetRight.getData(); }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
