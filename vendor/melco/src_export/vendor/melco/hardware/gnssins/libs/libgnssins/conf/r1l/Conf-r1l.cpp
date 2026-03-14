// -*- C++ -*-
/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "LocSvcMe_Conf"

#include "Conf-r1l.h"

#include <Error.h>
#include <IVehicleConfigReader.h>

#include "log/Macros.h"

namespace libgnssins {
namespace conf {

namespace r1l {

static VehicleConfig gVehicleConfig{
    0x00,
    VehicleConfig::COUNTRY_CODE_WORLD,
    VehicleConfig::COUNTRY_CODE_WORLD};

const VehicleConfig&
getVehicleConfig()
{ return gVehicleConfig; }

}  // namespace r1l

using ::com::mitsubishielectric::ahu::common::ERR_SUCCESS;
using ::com::mitsubishielectric::ahu::vehicleconfig::IVehicleConfigReader;

static Conf gConf{false};

const Conf&
get()
{ return gConf; }

void
configure()
{
    std::unique_ptr<IVehicleConfigReader> vcr = IVehicleConfigReader::create();
    if (vcr == nullptr) {
        LOC_LOGE("%s]: IVehicleConfigReader::create() returns nullptr",
                 __func__);
        return;
    }

    int ret{ERR_SUCCESS};

    uint8_t eolNonResetFlag{0x00};
    ret = vcr->getByte("EOL_NON_RESET_FLAG", eolNonResetFlag);
    if (ret != ERR_SUCCESS) {
        LOC_LOGW("%s]: IVehicleConfigReader::getByte: EOL_NON_RESET_FLAG: ret=%d",
                 __func__, ret);
    }

    uint8_t proxiCountryCode{r1l::VehicleConfig::COUNTRY_CODE_WORLD};
    ret = vcr->getByte("PROXI_COUNTRY_CODE", proxiCountryCode);
    if (ret != ERR_SUCCESS) {
        LOC_LOGW("%s]: IVehicleConfigReader::getByte: PROXI_COUNTRY_CODE: ret=%d",
                 __func__, ret);
    }

    uint8_t pnetProxiDestination{r1l::VehicleConfig::COUNTRY_CODE_WORLD};
    ret = vcr->getByte("PNET_PROXI_DESTINATION", pnetProxiDestination);
    if (ret != ERR_SUCCESS) {
        LOC_LOGW("%s]: IVehicleConfigReader::getByte: PNET_PROXI_DESTINATION: ret=%d",
                 __func__, ret);
    }

    r1l::gVehicleConfig = {
        eolNonResetFlag, proxiCountryCode, pnetProxiDestination};

    gConf = {
        ((eolNonResetFlag == 0x01) &&
         ((proxiCountryCode == r1l::VehicleConfig::COUNTRY_CODE_CHINA_MAINLAND) ||
          (proxiCountryCode == r1l::VehicleConfig::COUNTRY_CODE_SOUTH_KOREA) ||
          (pnetProxiDestination == r1l::VehicleConfig::COUNTRY_CODE_CHINA_MAINLAND) ||
          (pnetProxiDestination == r1l::VehicleConfig::COUNTRY_CODE_SOUTH_KOREA)))};
}

}  // namespace conf
}  // namespace libgnssins
