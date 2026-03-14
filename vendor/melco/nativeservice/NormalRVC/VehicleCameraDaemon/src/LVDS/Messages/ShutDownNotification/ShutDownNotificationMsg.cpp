/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShutDownNotificationMsg.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ShutDownNotificationMsg::ShutDownNotificationMsg(
    ILvdsMsgSender& sender,
    ILvdsMsgConverter<ShutDownNotificationData>& converter,
    IShutDownNotificationHolder& shutDownNotificationHolder)
    : LvdsMsgBase<ShutDownNotificationData>(sender, converter, ELvdsMsgIds::ShutDownNotification)
    , mShutDownNotificationHolder(shutDownNotificationHolder)
{
}

bool ShutDownNotificationMsg::update(ShutDownNotificationData& outData)
{
    outData.PowerDown = mShutDownNotificationHolder.getShutDownState();

    return true;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
