/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReadDiagnosisInformationController.h"

#include "IAvnuCountersHandler.h"
#include "IAvnuCountersReceiver.h"
#include "IFileDataReader.h"
#include "ILoggingConfig.h"

#include <IPeriodicTaskExecutor.h>

#include <chrono>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using common::IPeriodicTaskExecutor;

ReadDiagnosisInformationController::ReadDiagnosisInformationController(
    IPeriodicTaskExecutor& executor,
    IAvnuCountersHandler& handler,
    std::shared_ptr<IAvnuCountersReceiver> receiver,
    IFileDataReader& fileDataReader,
    ILoggingConfig& loggingConfig)
    : mExecutor{executor}
    , mAvnuCountersHandler{handler}
    , mAvnuCountersReceiver{receiver}
    , mFileDataReader{fileDataReader}
    , mLoggingConfig{loggingConfig}
{
}

void ReadDiagnosisInformationController::start()
{
    using namespace std::chrono_literals;
    constexpr auto readDiagnosisPeriod = 5000ms;

    mActive = true;
    mExecutor.submitWithFixedDelay(
        [this] {
            mLoggingConfig.updateLoggingStatus();
            mAvnuCountersHandler.requestCounters(mAvnuCountersReceiver);
        },
        std::bind(&ReadDiagnosisInformationController::active, this), readDiagnosisPeriod);
}

void ReadDiagnosisInformationController::stop()
{
    mActive = false;
    mFileDataReader.stopReading();
    mExecutor.stop();
}

bool ReadDiagnosisInformationController::active() { return mActive; }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
