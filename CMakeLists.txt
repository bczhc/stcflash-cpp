cmake_minimum_required(VERSION 3.10.0)
project(stcflash_cpp)

set(CMAKE_POSITION_INDEPENDENT_CODE ON)
set(CMAKE_CXX_STANDARD 17)

add_executable(stcflash main.cpp)
add_subdirectory(stc_flash)

# Rust CLI parser
find_library(RUST_LIB cli
        PATHS "${CMAKE_CURRENT_SOURCE_DIR}/cli/target/debug"
)

add_custom_target(rust_cargo_build ALL
        COMMAND cargo build
        WORKING_DIRECTORY "${CMAKE_CURRENT_SOURCE_DIR}/cli"
        COMMENT "Building Rust library"
)

add_dependencies(stcflash rust_cargo_build)
target_link_libraries(stcflash PRIVATE
        stc_flash_lib
        ${RUST_LIB}
)