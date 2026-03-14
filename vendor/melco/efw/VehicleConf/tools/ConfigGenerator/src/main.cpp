/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <cstring>
#include <iostream>
#include <memory>
#include <string>
#include <sys/stat.h>

#include "ConfigGenerator.h"
#include "ExtendedVehicleConfigFactory.h"
#include "XlsxGenerator.h"
#include "libVehicleConfigInternal.h"

using com::mitsubishielectric::ahu::vehicleconfig::impl::ExtendedVehicleConfigFactory;
using com::mitsubishielectric::ahu::vehicleconfig::impl::
    InitializeLibVehicleConfigInternalLogMessages;
using com::mitsubishielectric::ahu::vehicleconfig::impl::
    TerminateLibVehicleConfigInternalLogMessages;
using com::mitsubishielectric::ahu::vehicleconfig::impl::VehicleConfigReaderInternal;
using com::mitsubishielectric::ahu::vehicleconfig::impl::VehicleConfigWriterInternal;

using com::mitsubishielectric::ahu::vehicleconfig::ConfigGenerator;
using com::mitsubishielectric::ahu::vehicleconfig::IXlsxReader;
using com::mitsubishielectric::ahu::vehicleconfig::IXlsxWriter;
using com::mitsubishielectric::ahu::vehicleconfig::XlsxGenerator;

bool checkConfigDir(std::string& outputDir, bool autoCreate = false)
{
    bool result = false;
    struct stat statBuf = {};
    if (stat(outputDir.data(), &statBuf) != -1) {
        result = S_ISDIR(statBuf.st_mode);
    }

    if (!result && autoCreate) {
        if (mkdir(outputDir.c_str(), S_IRWXU | S_IRWXG | S_IROTH | S_IXOTH) != -1) {
            result = true;
        }
    }

    if (result) {
        char* absPath = realpath(outputDir.c_str(), nullptr);
        if (absPath) {
            outputDir = absPath;
            if (outputDir.back() != '/') {
                outputDir += '/';
            }
        }
        else {
            result = false;
        }
    }

    return result;
}

int main(int argc, char* argv[])
{
    InitializeLibVehicleConfigInternalLogMessages();

    if (argc == 3) {
        std::string inputFile(argv[1]);
        std::string outputDir(argv[2]);
        if (checkConfigDir(outputDir, true)) {
            std::unique_ptr<VehicleConfigWriterInternal> configWriter =
                ExtendedVehicleConfigFactory::createWriter(outputDir, outputDir);
            std::unique_ptr<IXlsxReader> xlsxReader = IXlsxReader::create(inputFile);
            if (configWriter && xlsxReader) {
                configWriter->initializeAllConfig();
                ConfigGenerator::generate(*xlsxReader, *configWriter);
            }
        }
        else {
            std::cout << "Error preparing output directory " << outputDir << std::endl;
        }
    }
    else if (argc == 4 && strcmp(argv[1], "-r") == 0) {
        std::string inputDir(argv[2]);
        std::string outputFile(argv[3]);
        if (checkConfigDir(inputDir)) {
            std::unique_ptr<VehicleConfigReaderInternal> configReader =
                ExtendedVehicleConfigFactory::createReader(inputDir, inputDir);
            std::unique_ptr<IXlsxWriter> xlsxWriter = IXlsxWriter::create(outputFile);
            if (configReader && xlsxWriter) {
                XlsxGenerator::generate(*xlsxWriter, *configReader);
            }
        }
        else {
            std::cout << "Error reading input directory " << inputDir << std::endl;
        }
    }
    else {
        // clang-format off
        std::cout << "Usage: \n"
                  "    " << argv[0] << " <input_file.xlsx> <output_dir>\n"
                  "    " << argv[0] << " -r <input_dir> <output_file.xlsx>" << std::endl;
        // clang-format on
    }

    TerminateLibVehicleConfigInternalLogMessages();
}
