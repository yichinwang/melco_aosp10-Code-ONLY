/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NCDFacadeBuilder.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

NCDFacadeBuilder::NCDFacadeBuilder() {}

std::unique_ptr<INCD> NCDFacadeBuilder::build(CarlineType carline,
                                              IFileWrapperFactory& fileWrapperFactory)
{
    std::unique_ptr<INCD> mNCDFacade;

    switch (carline) {
    case CarlineType::CL_DT25:
        mNCDFacade = createDT25Carline(carline, fileWrapperFactory);
        break;
    case CarlineType::CL_DT:
        mNCDFacade = createDTCarline(carline, fileWrapperFactory);
        break;
    case CarlineType::CL_D2:
    case CarlineType::CL_DF:
    case CarlineType::CL_DJ:
    case CarlineType::CL_DP:
    case CarlineType::CL_DD:
        mNCDFacade = createHDCCCarline(carline, fileWrapperFactory);
        break;
    case CarlineType::CL_WL:
        mNCDFacade = createWLCarline(carline, fileWrapperFactory);
        break;
    case CarlineType::CL_DS:
        mNCDFacade = createDSCarline(carline, fileWrapperFactory);
        break;
    case CarlineType::CL_RU:
        mNCDFacade = createRUCarline(carline, fileWrapperFactory);
        break;
    case CarlineType::CL_UNDEFINED:
        mNCDFacade = createUndefinedCarline(carline, fileWrapperFactory);
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::NCDFacadeBuilder_wrong_carline,
              static_cast<uint8_t>(carline));
        break;
    }

    return mNCDFacade;
}

std::unique_ptr<NCDFacade> NCDFacadeBuilder::createDT25Carline(
    CarlineType carline,
    IFileWrapperFactory& fileWrapperFactory)
{
    std::unique_ptr<NCDFacade> mNCDFacade =
        std::make_unique<NCDFacade>(carline, fileWrapperFactory);

    mNCDFacade->createTRSCStatusHandler();
    mNCDFacade->createQCarCamAdapter();
    mNCDFacade->createGearBoxTypeProvider();
    mNCDFacade->createCameraOptionsController();
    mNCDFacade->createIgnitionCameraSystemAdapter();
    mNCDFacade->createAirSuspensionValidity();
    mNCDFacade->createFFCViewAWDJudge();
    mNCDFacade->createTHAStatusHandler();
    mNCDFacade->createGearEngagedStatusHandler();
    mNCDFacade->createTrailerReverseAssistStatusAdapter();
    mNCDFacade->createZoomTrailerReverseAssistStatusAdapter();
    mNCDFacade->createSteeringAngleHandler();
    mNCDFacade->createDisplayModeNotifier();
    mNCDFacade->createCameraDisplayModeHandler();
    mNCDFacade->createLVDSFacade();
    mNCDFacade->createCameraConfiguration();
    mNCDFacade->createAutomaticModeController();
    mNCDFacade->registerListeners();
    mNCDFacade->registerVCpuListeners();
    mNCDFacade->createNCDFacade();

    return mNCDFacade;
}

std::unique_ptr<NCDFacade> NCDFacadeBuilder::createDTCarline(
    CarlineType carline,
    IFileWrapperFactory& fileWrapperFactory)
{
    std::unique_ptr<NCDFacade> mNCDFacade =
        std::make_unique<NCDFacade>(carline, fileWrapperFactory);

    mNCDFacade->createTRSCStatusHandler();
    mNCDFacade->createQCarCamAdapter();
    mNCDFacade->createTransmissionEquipedProvider();
    mNCDFacade->createCameraOptionsController();
    mNCDFacade->createIgnitionCameraSystemAdapter();
    mNCDFacade->createAirSuspensionValidity();
    mNCDFacade->createAutomaticModeController();
    mNCDFacade->createFFCViewAWDJudge();
    mNCDFacade->createSteeringAngleHandlerSR22();
    mNCDFacade->createDisplayModeNotifier();
    mNCDFacade->createTrailerReverseAssistStatusAdapter();
    mNCDFacade->createZoomTrailerReverseAssistStatusAdapter();
    mNCDFacade->createCameraDisplayModeHandler();
    mNCDFacade->createLVDSFacade();
    mNCDFacade->createCameraConfiguration();
    mNCDFacade->createCameraImageShownFilter();
    mNCDFacade->createTrailerCameraConfiguration();
    mNCDFacade->registerListeners();
    mNCDFacade->registerVCpuListeners();
    mNCDFacade->createNCDFacade();

    return mNCDFacade;
}
std::unique_ptr<NCDFacade> NCDFacadeBuilder::createWLCarline(
    CarlineType carline,
    IFileWrapperFactory& fileWrapperFactory)
{
    std::unique_ptr<NCDFacade> mNCDFacade =
        std::make_unique<NCDFacade>(carline, fileWrapperFactory);

    mNCDFacade->createGearBoxTypeProvider();
    mNCDFacade->createQCarCamAdapter();
    mNCDFacade->createCameraOptionsController();
    mNCDFacade->createIgnitionCameraSystemAdapter();
    mNCDFacade->createDTVFeatureProvider();
    mNCDFacade->createAirSuspensionValidity();
    mNCDFacade->createWallAlert();
    mNCDFacade->createSteeringAngleHandler();
    mNCDFacade->createFFCViewAWDJudge();
    mNCDFacade->createDisplayModeNotifier();
    mNCDFacade->createCameraDisplayModeHandler();
    mNCDFacade->createLVDSFacade();
    mNCDFacade->createCameraConfiguration();
    mNCDFacade->createVcpuEventHandler();
    mNCDFacade->registerListeners();
    mNCDFacade->registerVCpuListeners();
    mNCDFacade->createNCDFacade();

    return mNCDFacade;
}
std::unique_ptr<NCDFacade> NCDFacadeBuilder::createHDCCCarline(
    CarlineType carline,
    IFileWrapperFactory& fileWrapperFactory)
{
    std::unique_ptr<NCDFacade> mNCDFacade =
        std::make_unique<NCDFacade>(carline, fileWrapperFactory);

    mNCDFacade->createTRSCStatusHandler();
    mNCDFacade->createTransmissionEquipedProvider();
    mNCDFacade->createQCarCamAdapter();
    mNCDFacade->createCameraOptionsController();
    mNCDFacade->createIgnitionCameraSystemAdapter();
    mNCDFacade->createAirSuspensionValidity();
    mNCDFacade->createFFCViewAWDJudge();
    mNCDFacade->createSteeringAngleHandler();
    mNCDFacade->createDisplayModeNotifier();
    mNCDFacade->createTrailerReverseAssistStatusAdapter();
    mNCDFacade->createCameraDisplayModeHandler();
    mNCDFacade->createLVDSFacade();
    mNCDFacade->createCameraConfiguration();
    mNCDFacade->createAutomaticModeController();
    mNCDFacade->createCameraImageShownFilter();
    mNCDFacade->createTrailerCameraConfiguration();
    mNCDFacade->registerListeners();
    mNCDFacade->registerVCpuListeners();
    mNCDFacade->createNCDFacade();

    return mNCDFacade;
}
std::unique_ptr<NCDFacade> NCDFacadeBuilder::createRUCarline(
    CarlineType carline,
    IFileWrapperFactory& fileWrapperFactory)
{
    std::unique_ptr<NCDFacade> mNCDFacade =
        std::make_unique<NCDFacade>(carline, fileWrapperFactory);

    mNCDFacade->createTransmissionEquipedProvider();
    mNCDFacade->createIgnitionCameraSystemAdapter();
    mNCDFacade->createAutomaticModeController();
    mNCDFacade->registerVCpuListeners();
    mNCDFacade->registerListeners();
    mNCDFacade->createNCDFacade();

    return mNCDFacade;
}
std::unique_ptr<NCDFacade> NCDFacadeBuilder::createDSCarline(
    CarlineType carline,
    IFileWrapperFactory& fileWrapperFactory)
{
    std::unique_ptr<NCDFacade> mNCDFacade =
        std::make_unique<NCDFacade>(carline, fileWrapperFactory);

    mNCDFacade->createTransmissionEquipedProvider();
    mNCDFacade->createIgnitionCameraSystemAdapter();
    mNCDFacade->createDisplayModeNotifier();
    mNCDFacade->createCameraDisplayModeHandler();
    mNCDFacade->createCameraConfiguration();
    mNCDFacade->createAutomaticModeController();
    mNCDFacade->registerVCpuListeners();
    mNCDFacade->registerListeners();
    mNCDFacade->createNCDFacade();

    return mNCDFacade;
}

std::unique_ptr<NCDFacade> NCDFacadeBuilder::createUndefinedCarline(
    CarlineType carline,
    IFileWrapperFactory& fileWrapperFactory)
{
    std::unique_ptr<NCDFacade> mNCDFacade =
        std::make_unique<NCDFacade>(carline, fileWrapperFactory);

    mNCDFacade->createNCDFacade();

    return mNCDFacade;
}
