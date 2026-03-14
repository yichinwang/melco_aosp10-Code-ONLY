/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UserCmdProcessorHolder.h"

#include "GetFloatCmdProcessor.h"
#include "GetInt64CmdProcessor.h"
#include "GetIntCmdProcessor.h"
#include "GetRawCmdProcessor.h"
#include "SetConcurrentManyRawCmdProcessor.h"
#include "SetConcurrentOneRawCmdProcessor.h"
#include "SetFloatCmdProcessor.h"
#include "SetFreqRawCmdProcessor.h"
#include "SetInt64CmdProcessor.h"
#include "SetIntCmdProcessor.h"
#include "SetMultipleRawCmdProcessor.h"
#include "SetRawCmdProcessor.h"
#include "SubscribeFloatCmdProcessor.h"
#include "SubscribeInt64CmdProcessor.h"
#include "SubscribeIntCmdProcessor.h"
#include "SubscribeRawCmdProcessor.h"
#include "UnsubscribeFloatCmdProcessor.h"
#include "UnsubscribeInt64CmdProcessor.h"
#include "UnsubscribeIntCmdProcessor.h"
#include "UnsubscribeRawCmdProcessor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

UserCmdProcessorHolder::UserCmdProcessorHolder(std::shared_ptr<VIDClient> inVidClient)
{
    // Create User Cmd Processors
    std::shared_ptr<SubscribeRawCmdProcessor> subscribeRawCmdProcessor =
        std::make_shared<SubscribeRawCmdProcessor>(inVidClient);
    std::shared_ptr<UnsubscribeRawCmdProcessor> unsubscribeRawCmdProcessor =
        std::make_shared<UnsubscribeRawCmdProcessor>(inVidClient);
    std::shared_ptr<SetRawCmdProcessor> setRawCmdProcessor =
        std::make_shared<SetRawCmdProcessor>(inVidClient);
    std::shared_ptr<GetRawCmdProcessor> getRawCmdProcessor =
        std::make_shared<GetRawCmdProcessor>(inVidClient);
    std::shared_ptr<SetMultipleRawCmdProcessor> setMultipleRawCmdProcessor =
        std::make_shared<SetMultipleRawCmdProcessor>(inVidClient);
    std::shared_ptr<SetFreqRawCmdProcessor> setFreqRawCmdProcessor =
        std::make_shared<SetFreqRawCmdProcessor>(inVidClient);
    std::shared_ptr<SetConcurrentOneRawCmdProcessor> setConcurrentOneRawCmdProcessor =
        std::make_shared<SetConcurrentOneRawCmdProcessor>(inVidClient);
    std::shared_ptr<SetConcurrentManyRawCmdProcessor> setConcurrentManyRawCmdProcessor =
        std::make_shared<SetConcurrentManyRawCmdProcessor>(inVidClient);
    std::shared_ptr<SubscribeIntCmdProcessor> subscribeIntCmdProcessor =
        std::make_shared<SubscribeIntCmdProcessor>(inVidClient);
    std::shared_ptr<UnsubscribeIntCmdProcessor> unsubscribeIntCmdProcessor =
        std::make_shared<UnsubscribeIntCmdProcessor>(inVidClient);
    std::shared_ptr<SetIntCmdProcessor> setIntCmdProcessor =
        std::make_shared<SetIntCmdProcessor>(inVidClient);
    std::shared_ptr<GetIntCmdProcessor> getIntCmdProcessor =
        std::make_shared<GetIntCmdProcessor>(inVidClient);
    std::shared_ptr<SubscribeInt64CmdProcessor> subscribeInt64CmdProcessor =
        std::make_shared<SubscribeInt64CmdProcessor>(inVidClient);
    std::shared_ptr<UnsubscribeInt64CmdProcessor> unsubscribeInt64CmdProcessor =
        std::make_shared<UnsubscribeInt64CmdProcessor>(inVidClient);
    std::shared_ptr<SetInt64CmdProcessor> setInt64CmdProcessor =
        std::make_shared<SetInt64CmdProcessor>(inVidClient);
    std::shared_ptr<GetInt64CmdProcessor> getInt64CmdProcessor =
        std::make_shared<GetInt64CmdProcessor>(inVidClient);
    std::shared_ptr<SubscribeFloatCmdProcessor> subscribeFloatCmdProcessor =
        std::make_shared<SubscribeFloatCmdProcessor>(inVidClient);
    std::shared_ptr<UnsubscribeFloatCmdProcessor> unsubscribeFloatCmdProcessor =
        std::make_shared<UnsubscribeFloatCmdProcessor>(inVidClient);
    std::shared_ptr<SetFloatCmdProcessor> setFloatCmdProcessor =
        std::make_shared<SetFloatCmdProcessor>(inVidClient);
    std::shared_ptr<GetFloatCmdProcessor> getFloatCmdProcessor =
        std::make_shared<GetFloatCmdProcessor>(inVidClient);

    // Add User Cmd Processors to the map
    mCommandProcessorsMap["subscriberaw"] = subscribeRawCmdProcessor;
    mCommandProcessorsMap["unsubscriberaw"] = unsubscribeRawCmdProcessor;
    mCommandProcessorsMap["setraw"] = setRawCmdProcessor;
    mCommandProcessorsMap["getraw"] = getRawCmdProcessor;
    mCommandProcessorsMap["setmultipleraw"] = setMultipleRawCmdProcessor;
    mCommandProcessorsMap["setfreqraw"] = setFreqRawCmdProcessor;
    mCommandProcessorsMap["setconcurrentoneraw"] = setConcurrentOneRawCmdProcessor;
    mCommandProcessorsMap["setconcurrentmanyraw"] = setConcurrentManyRawCmdProcessor;
    mCommandProcessorsMap["subscribeint"] = subscribeIntCmdProcessor;
    mCommandProcessorsMap["unsubscribeint"] = unsubscribeIntCmdProcessor;
    mCommandProcessorsMap["setint"] = setIntCmdProcessor;
    mCommandProcessorsMap["getint"] = getIntCmdProcessor;
    mCommandProcessorsMap["subscribeint64"] = subscribeInt64CmdProcessor;
    mCommandProcessorsMap["unsubscribeint64"] = unsubscribeInt64CmdProcessor;
    mCommandProcessorsMap["setint64"] = setInt64CmdProcessor;
    mCommandProcessorsMap["getint64"] = getInt64CmdProcessor;
    mCommandProcessorsMap["subscribefloat"] = subscribeFloatCmdProcessor;
    mCommandProcessorsMap["unsubscribefloat"] = unsubscribeFloatCmdProcessor;
    mCommandProcessorsMap["setfloat"] = setFloatCmdProcessor;
    mCommandProcessorsMap["getfloat"] = getFloatCmdProcessor;
}

std::shared_ptr<IUserCmdProcessor> UserCmdProcessorHolder::getUserCmdProcessor(
    const std::string& cmdName) const
{
    auto processor = mCommandProcessorsMap.find(cmdName);
    if (processor != mCommandProcessorsMap.end()) {
        return processor->second;
    }
    else {
        return std::shared_ptr<IUserCmdProcessor>();
    }
}

}  // namespace vidclienttestapp
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
