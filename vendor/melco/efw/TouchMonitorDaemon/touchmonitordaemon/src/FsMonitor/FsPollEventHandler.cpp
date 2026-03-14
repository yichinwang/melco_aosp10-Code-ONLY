/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FsPollEventHandler.h"

#include "IFsEventHandler.h"
#include "IInotifyEventReader.h"

#include "TmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

FsPollEventHandler::FsPollEventHandler(IInotifyEventReader& inotifyEventReader,
                                       IFsEventHandler& fsEventHandler)
    : mInotifyEventReader{inotifyEventReader}
    , mFsEventHandler{fsEventHandler}
{
}

void FsPollEventHandler::onPollEvent(const std::vector<int>& fds)
{
    for (const auto fd : fds) {
        const auto inotifyEvents = mInotifyEventReader.readEvents(fd);
        for (const auto& inotifyEvent : inotifyEvents) {
            switch (inotifyEvent.type) {
            case EInotifyEventType::Create:
                mFsEventHandler.onFileCreate(inotifyEvent.name);
                break;
            case EInotifyEventType::Delete:
                mFsEventHandler.onFileDelete(inotifyEvent.name);
                break;
            default:
                MLOGW(FuncId::TMD_ID, LogId::FsPollEventHandler_unknownEvent,
                      inotifyEvent.name.c_str());
                break;
            }
        }
    }
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
