/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "INCD.h"
#include "Base/FileWrapper/IFileWrapperFactory.h"
#include "ConfigProvider/CarLineDetector.h"
#include "ConfigProvider/TrscmProvider.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "NCDFacade.h"
#include "NCDFacadeBuilder.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

std::unique_ptr<INCD> INCD::createNCD(IFileWrapperFactory& fileWrapperFactory)
{
    auto vehicleConfigReader = vehicleconfig::IVehicleConfigReader::create();

    CarlineType carlineType = CarLineDetector::getCarLineType(std::move(vehicleConfigReader));
    MLOGI(LogFuncId::NRVC, LogId::INCD_createNCD_current_carline, static_cast<int>(carlineType));

    NCDFacadeBuilder facadeBuilder;

    std::unique_ptr<INCD> facade = facadeBuilder.build(carlineType, fileWrapperFactory);

    return facade;
}
