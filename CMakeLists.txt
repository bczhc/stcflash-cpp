cmake_minimum_required(VERSION 3.29)
project(stcflash_cpp)

set(CMAKE_POSITION_INDEPENDENT_CODE ON)
set(CMAKE_CXX_STANDARD 17)

add_executable(stcflash main.cpp)
add_subdirectory(stc_flash)

target_link_libraries(stcflash stc_flash_lib)
