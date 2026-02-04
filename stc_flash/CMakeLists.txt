cmake_minimum_required(VERSION 3.10.0)
project(stc_flash_lib)

set(CMAKE_CXX_STANDARD 17)

add_library(bczhc_lib STATIC
        mylib/file.cpp
        mylib/concurrent.cpp
        mylib/utils.cpp
        mylib/string.cpp
        mylib/io.cpp
        mylib/exception.cpp
        mylib/utf8.cpp
)

add_library(stc_flash_lib STATIC
        serial_linux.cpp
        stc_flash_lib.cpp
)

target_link_libraries(stc_flash_lib bczhc_lib)
