/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LvdsMsgExecutor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

bool LvdsMsgExecutor::execute(ELvdsMsgIds msgId)
{
    auto result = false;
    auto msgIter = CmdStorage<ELvdsMsgIds, ILvdsMsg>::mListeners.find(msgId);
    if (msgIter != CmdStorage<ELvdsMsgIds, ILvdsMsg>::mListeners.end()) {
        msgIter->second.process();
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
