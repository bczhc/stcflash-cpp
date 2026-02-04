CMAKE_MINIMUM_REQUIRED(VERSION 3.10.0)
project(jni)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)
set(CMAKE_CXX_STANDARD 17)

include_directories(../../../../..)

add_library(stc_flash_jni SHARED
        src/stc_flash.cpp
        src/serial_jni.cpp
        src/utils/jni_help.cpp
)

add_subdirectory(../../../../../stc_flash ${CMAKE_CURRENT_SOURCE_DIR}/build)
target_link_libraries(stc_flash_jni stc_flash_lib)
