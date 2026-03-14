/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log.h"

namespace common = com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {
namespace log_verifyer {
MessagesHolder messagesHolder;

void MessagesHolder::setId(const FunctionID& id, const IDVariant& variant)
{
    switch (variant) {
    case IDinitialize: {
        id_init = id;
    } break;
    case IDterminate: {
        id_terminate = id;
    } break;
    }
}

FunctionID MessagesHolder::getId(IDVariant variant) const
{
    FunctionID ret = no_function;
    switch (variant) {
    case IDinitialize: {
        ret = id_init;
    } break;
    case IDterminate: {
        ret = id_terminate;
    } break;
    }

    return ret;
}

}  // namespace log_verifyer

std::string getLogMessageText(uint32_t logID)
{
    std::string msg_txt;

    auto rz = std::find_if(log_verifyer::messagesHolder.format_messages.begin(),
                           log_verifyer::messagesHolder.format_messages.end(),
                           [&logID](LogFormat lf) { return lf.getLogId() == logID; });
    if (rz != log_verifyer::messagesHolder.format_messages.end()) {
        msg_txt = rz->getMsgText();
    }
    return msg_txt;
}

// namespace log_verifyer
}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

void common::InitializeFunctionID(common::FunctionID id, const common::LogMessageFormats& msgs)
{
    log_verifyer::messagesHolder.setId(id, log_verifyer::IDinitialize);
    for (auto const& m : msgs) {
        log_verifyer::messagesHolder.format_messages.push_back(m);
    }
}

void common::TerminateFunctionID(common::FunctionID id)
{
    log_verifyer::messagesHolder.setId(id, log_verifyer::IDterminate);
}

void common::DumpToCsvConfig(common::FunctionID, std::ostream&) {}
