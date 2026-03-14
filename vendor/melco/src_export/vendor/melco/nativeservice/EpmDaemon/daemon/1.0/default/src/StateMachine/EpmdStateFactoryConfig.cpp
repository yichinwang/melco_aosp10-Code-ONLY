/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdStateFactoryConfig.h"

#include "EpmdStateFactory.h"
#include "IAecpLogger.h"
#include "IEndpointFileService.h"
#include "IEndpointPowerControl.h"
#include "IReadDiagnosisInformationController.h"
#include "IRebootRequestSender.h"
#include "IResultNotifier.h"
#include "ISignatureFileReader.h"
#include "IUpdateFileReader.h"
#include "IUpdateFileStorage.h"

// clang-format off

// Happy path
#include "InitialState.h"
#include "NormalOperation.h"
#include "OpenUpdateArchive.h"
#include "CheckStartupResult.h"
#include "StopDiagRead.h"
#include "OpenFwFile.h"
#include "CheckFwVersion.h"
#include "CloseFwFile.h"
#include "OpenCfgFile.h"
#include "CheckCfgVersion.h"
#include "CloseCfgFile.h"
#include "CheckUpdateRequired.h"
#include "RebootBootloader.h"
#include "PrepareUpdate.h"
#include "EraseFile.h"
#include "WriteFile.h"
#include "SignFile.h"
#include "VerifyFile.h"
#include "CloseFile.h"
#include "CheckAllFilesUpdated.h"
#include "RebootAfterUpdate.h"
#include "OpenFwAfterReboot.h"
#include "CheckFwAfterReboot.h"
#include "CloseFwAfterReboot.h"
#include "OpenCfgAfterReboot.h"
#include "CheckCfgAfterReboot.h"
#include "CloseCfgAfterReboot.h"
#include "NotifyUpdateResult.h"

// Corner cases
#include "HwResetAndRetry.h"
#include "SwRebootAndRetry.h"
#include "WriteOperationFailed.h"
#include "WriteOperationTimeout.h"
#include "CheckVersionTimeout.h"
#include "CheckVersionError.h"
#include "CheckVersionAfterRebootTimeout.h"
#include "CheckVersionAfterRebootError.h"

// clang-format on

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

EpmdStateFactoryConfig::EpmdStateFactoryConfig(
    EpmdStateFactory& factory,
    IEndpointFileService& endpointFileService,
    IUpdateFileStorage& updateFileStorage,
    ISignatureFileReader& signatureFileReader,
    IUpdateFileReader& updateFileReader,
    IResultNotifier& resultNotifier,
    IRebootRequestSender& startUpdateRequestSender,
    IEndpointPowerControl& endpointPowerControl,
    IReadDiagnosisInformationController& readDiagnosisInformationController,
    ITimer& timer,
    IAecpLogger& aecpLogger)
    : mFactory{factory}
    , mEndpointFileService{endpointFileService}
    , mUpdateFileStorage{updateFileStorage}
    , mSignatureFileReader{signatureFileReader}
    , mUpdateFileReader{updateFileReader}
    , mResultNotifier{resultNotifier}
    , mRebootRequestSender{startUpdateRequestSender}
    , mEndpointPowerControl{endpointPowerControl}
    , mReadDiagnosisInformationController{readDiagnosisInformationController}
    , mStopDiagReadTimer{timer}
    , mAecpLogger{aecpLogger}

{
}

void EpmdStateFactoryConfig::doConfig()
{
    mFactory.addCreator(EpmdStateId::InitialState,
                        [](auto& sm) { return std::make_unique<InitialState>(sm); });

    mFactory.addCreator(EpmdStateId::NormalOperation, [this](auto& sm) {
        return std::make_unique<NormalOperation>(sm, mUpdateFileStorage);
    });

    mFactory.addCreator(EpmdStateId::OpenUpdateArchive, [this](auto& sm) {
        return std::make_unique<OpenUpdateArchive>(sm, mUpdateFileStorage, mResultNotifier);
    });

    mFactory.addCreator(EpmdStateId::CheckStartupResult, [this](auto& sm) {
        return std::make_unique<CheckStartupResult>(sm, mResultNotifier);
    });

    mFactory.addCreator(EpmdStateId::StopDiagRead, [this](auto& sm) {
        return std::make_unique<StopDiagRead>(sm, mReadDiagnosisInformationController,
                                              mStopDiagReadTimer);
    });

    mFactory.addCreator(EpmdStateId::OpenFwFile, [this](auto& sm) {
        return std::make_unique<OpenFwFile>(sm, mEndpointFileService);
    });

    mFactory.addCreator(EpmdStateId::CheckFwVersion, [this](auto& sm) {
        return std::make_unique<CheckFwVersion>(sm, mEndpointFileService, mSignatureFileReader);
    });

    mFactory.addCreator(EpmdStateId::CloseFwFile, [this](auto& sm) {
        return std::make_unique<CloseFwFile>(sm, mEndpointFileService);
    });

    mFactory.addCreator(EpmdStateId::OpenCfgFile, [this](auto& sm) {
        return std::make_unique<OpenCfgFile>(sm, mEndpointFileService);
    });

    mFactory.addCreator(EpmdStateId::CheckCfgVersion, [this](auto& sm) {
        return std::make_unique<CheckCfgVersion>(sm, mEndpointFileService, mSignatureFileReader);
    });

    mFactory.addCreator(EpmdStateId::CloseCfgFile, [this](auto& sm) {
        return std::make_unique<CloseCfgFile>(sm, mEndpointFileService);
    });

    mFactory.addCreator(EpmdStateId::CheckUpdateRequired, [this](auto& sm) {
        return std::make_unique<CheckUpdateRequired>(sm, mResultNotifier);
    });

    mFactory.addCreator(EpmdStateId::RebootBootloader, [this](auto& sm) {
        return std::make_unique<RebootBootloader>(sm, mRebootRequestSender);
    });

    mFactory.addCreator(EpmdStateId::PrepareUpdate, [this](auto& sm) {
        return std::make_unique<PrepareUpdate>(sm, mEndpointFileService);
    });

    mFactory.addCreator(EpmdStateId::EraseFile, [this](auto& sm) {
        return std::make_unique<EraseFile>(sm, mEndpointFileService);
    });

    mFactory.addCreator(EpmdStateId::WriteFile, [this](auto& sm) {
        return std::make_unique<WriteFile>(sm, mEndpointFileService, mUpdateFileReader,
                                           mAecpLogger);
    });

    mFactory.addCreator(EpmdStateId::SignFile, [this](auto& sm) {
        return std::make_unique<SignFile>(sm, mEndpointFileService, mSignatureFileReader);
    });

    mFactory.addCreator(EpmdStateId::VerifyFile, [this](auto& sm) {
        return std::make_unique<VerifyFile>(sm, mEndpointFileService, mSignatureFileReader);
    });

    mFactory.addCreator(EpmdStateId::CloseFile, [this](auto& sm) {
        return std::make_unique<CloseFile>(sm, mEndpointFileService);
    });

    mFactory.addCreator(EpmdStateId::CheckAllFilesUpdated,
                        [](auto& sm) { return std::make_unique<CheckAllFilesUpdated>(sm); });

    mFactory.addCreator(EpmdStateId::RebootAfterUpdate, [this](auto& sm) {
        return std::make_unique<RebootAfterUpdate>(sm, mRebootRequestSender, mResultNotifier);
    });

    mFactory.addCreator(EpmdStateId::OpenFwAfterReboot, [this](auto& sm) {
        return std::make_unique<OpenFwAfterReboot>(sm, mEndpointFileService);
    });

    mFactory.addCreator(EpmdStateId::CheckFwAfterReboot, [this](auto& sm) {
        return std::make_unique<CheckFwAfterReboot>(sm, mEndpointFileService, mSignatureFileReader);
    });

    mFactory.addCreator(EpmdStateId::CloseFwAfterReboot, [this](auto& sm) {
        return std::make_unique<CloseFwAfterReboot>(sm, mEndpointFileService);
    });

    mFactory.addCreator(EpmdStateId::OpenCfgAfterReboot, [this](auto& sm) {
        return std::make_unique<OpenCfgAfterReboot>(sm, mEndpointFileService);
    });

    mFactory.addCreator(EpmdStateId::CheckCfgAfterReboot, [this](auto& sm) {
        return std::make_unique<CheckCfgAfterReboot>(sm, mEndpointFileService,
                                                     mSignatureFileReader);
    });

    mFactory.addCreator(EpmdStateId::CloseCfgAfterReboot, [this](auto& sm) {
        return std::make_unique<CloseCfgAfterReboot>(sm, mEndpointFileService);
    });

    mFactory.addCreator(EpmdStateId::NotifyUpdateResult, [this](auto& sm) {
        return std::make_unique<NotifyUpdateResult>(sm, mResultNotifier);
    });

    mFactory.addCreator(EpmdStateId::HwResetAndRetry, [this](auto& sm) {
        return std::make_unique<HwResetAndRetry>(sm, mEndpointPowerControl, mResultNotifier);
    });

    mFactory.addCreator(EpmdStateId::SwRebootAndRetry, [this](auto& sm) {
        return std::make_unique<SwRebootAndRetry>(sm, mRebootRequestSender, mResultNotifier);
    });

    mFactory.addCreator(EpmdStateId::WriteOperationFailed,
                        [](auto& sm) { return std::make_unique<WriteOperationFailed>(sm); });

    mFactory.addCreator(EpmdStateId::WriteOperationTimeout,
                        [](auto& sm) { return std::make_unique<WriteOperationTimeout>(sm); });

    mFactory.addCreator(EpmdStateId::CheckVersionTimeout,
                        [](auto& sm) { return std::make_unique<CheckVersionTimeout>(sm); });

    mFactory.addCreator(EpmdStateId::CheckVersionError,
                        [](auto& sm) { return std::make_unique<CheckVersionError>(sm); });

    mFactory.addCreator(EpmdStateId::CheckVersionAfterRebootTimeout, [](auto& sm) {
        return std::make_unique<CheckVersionAfterRebootTimeout>(sm);
    });

    mFactory.addCreator(EpmdStateId::CheckVersionAfterRebootError, [](auto& sm) {
        return std::make_unique<CheckVersionAfterRebootError>(sm);
    });
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
