/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LVDS/Messages/GridZoomRequest/GridZoomRequestMsg.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

GridZoomRequestMsg::GridZoomRequestMsg(ILvdsMsgSender& sender,
                                       ILvdsMsgConverter<GridZoomRequestData>& converter,
                                       IVirtualWallStatusHolder& virtualWallStatusHolder,
                                       IStaticGridStatusHolder& staticGridStatusHolder,
                                       IDynamicGridStatusHolder& dynamicGridStatusHolder)
    : LvdsMsgBase<GridZoomRequestData>(sender, converter, ELvdsMsgIds::GridZoomRequest)
    , mVirtualWallStatusHolder(virtualWallStatusHolder)
    , mStaticGridStatusHolder(staticGridStatusHolder)
    , mDynamicGridStatusHolder(dynamicGridStatusHolder)
{
}

bool GridZoomRequestMsg::update(GridZoomRequestData& outData)
{
    outData.StaticGridRQSts = mStaticGridStatusHolder.getGridStatus();
    outData.DynamicGridRQSts = mDynamicGridStatusHolder.getGridStatus();
    outData.VirtualWallRQSts = mVirtualWallStatusHolder.getWallStatus();

    return true;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
