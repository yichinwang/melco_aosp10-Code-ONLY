/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FdrStateFactoryConfig.h"

#include "FdrStateFactory.h"
#include "FdrStateId.h"
#include "IFdrState.h"

// clang-format off
// Happy path
#include "FdrNormalOperation.h"
#include "OpenFile.h"
#include "ReadData.h"
#include "WaitFileClosed.h"

// Immediate close requested path
#include "OpenFileImmediateClose.h"
#include "ReadDataImmediateClose.h"
#include "CloseFileImmediateClose.h"
#include "NotifyCloseResult.h"

// clang-format on

#include <memory>
#include <cassert>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

FdrStateFactoryConfig::FdrStateFactoryConfig(FdrStateFactory& stateFactory,
                                             IEndpointFileService& endpointFileService,
                                             IFileDataHandler& fileDataHandler,
                                             IFileCloseListener& fileCloseListener)
    : mStateFactory{stateFactory}
    , mEndpointFileService{endpointFileService}
    , mFileDataHandler{fileDataHandler}
    , mFileCloseListener{fileCloseListener}
{
}

void FdrStateFactoryConfig::doConfig()
{
    mStateFactory.addCreator(FdrStateId::NormalOperation, [](IFdrStateMachine& sm) {
        return std::make_unique<FdrNormalOperation>(sm);
    });

    mStateFactory.addCreator(FdrStateId::OpenFile, [this](IFdrStateMachine& sm) {
        return std::make_unique<OpenFile>(sm, mEndpointFileService);
    });

    mStateFactory.addCreator(FdrStateId::ReadData, [this](IFdrStateMachine& sm) {
        return std::make_unique<ReadData>(sm, mEndpointFileService, mFileDataHandler);
    });

    mStateFactory.addCreator(FdrStateId::WaitFileClosed, [](IFdrStateMachine& sm) {
        return std::make_unique<WaitFileClosed>(sm);
    });

    mStateFactory.addCreator(FdrStateId::OpenFileImmediateClose, [this](IFdrStateMachine& sm) {
        return std::make_unique<OpenFileImmediateClose>(sm, mEndpointFileService);
    });

    mStateFactory.addCreator(FdrStateId::ReadDataImmediateClose, [this](IFdrStateMachine& sm) {
        return std::make_unique<ReadDataImmediateClose>(sm, mEndpointFileService);
    });

    mStateFactory.addCreator(FdrStateId::CloseFileImmediateClose, [](IFdrStateMachine& sm) {
        return std::make_unique<CloseFileImmediateClose>(sm);
    });

    mStateFactory.addCreator(FdrStateId::NotifyCloseResult, [this](IFdrStateMachine& sm) {
        return std::make_unique<NotifyCloseResult>(sm, mFileCloseListener);
    });

    assert((static_cast<size_t>(FdrStateId::Count) == mStateFactory.getCreatorsMapSize()));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
