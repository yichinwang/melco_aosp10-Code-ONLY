/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EMWrapperConfigFactory.h"
#include "CameraConfigListWrapper.h"
#include "CameraConfigWrapper.h"
#include "DisplayConfigWrapper.h"
#include "DisplayInfoListWrapper.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using android::sp;
using std::vector;

android::sp<IInterfaceWrapper<BnEMDisplayConfig>> EMWrapperConfigFactory::createDisplayConfig(
    const std::shared_ptr<IDisplayConfig>& config,
    IEMConfigSelectedListener& listener)
{
    MLOGD(LogFuncId::NRVC, LogId::EMWrapperConfigFactory_createDisplayConfig);
    return android::sp<IInterfaceWrapper<BnEMDisplayConfig>>(
        new DisplayConfigWrapper(config, listener));
}

android::sp<IInterfaceWrapper<BnEMDisplayInfoList>> EMWrapperConfigFactory::createDisplayConfigList(
    const std::shared_ptr<IDisplayInfoList>& configList,
    IEMConfigSelectedListener& listener)
{
    MLOGD(LogFuncId::NRVC, LogId::EMWrapperConfigFactory_createDisplayConfigList);
    return android::sp<IInterfaceWrapper<BnEMDisplayInfoList>>(
        new DisplayInfoListWrapper(configList, listener, *this));
}

android::sp<IInterfaceWrapper<BnEMCameraConfig>> EMWrapperConfigFactory::createCameraConfig(
    const std::shared_ptr<ICameraConfig>& config,
    IEMConfigSelectedListener& listener)
{
    MLOGD(LogFuncId::NRVC, LogId::EMWrapperConfigFactory_createCameraConfig);
    return android::sp<IInterfaceWrapper<BnEMCameraConfig>>(
        new CameraConfigWrapper(config, listener, *this));
}

android::sp<IInterfaceWrapper<BnEMCameraConfigList>> EMWrapperConfigFactory::createCameraConfigList(
    const ICameraConfigListPtr& configList,
    IEMConfigSelectedListener& listener)
{
    MLOGD(LogFuncId::NRVC, LogId::EMWrapperConfigFactory_createCameraConfigList);
    return android::sp<IInterfaceWrapper<BnEMCameraConfigList>>(
        new CameraConfigListWrapper(configList, listener, *this));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
