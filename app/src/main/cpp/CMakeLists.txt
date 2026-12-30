cmake_minimum_required(VERSION 3.22.1)

project("neonrift")

# Biblioteca principal del motor
add_library(neonrift SHARED
    neonrift_engine.cxx
    jni_bridge.cxx
)

# Headers
target_include_directories(neonrift PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}
)

# Enlazar librerías del sistema Android
find_library(log-lib log)
find_library(android-lib android)

target_link_libraries(neonrift
    ${log-lib}
    ${android-lib}
)

# C++17
set_target_properties(neonrift PROPERTIES
    CXX_STANDARD 17
    CXX_STANDARD_REQUIRED YES
    CXX_EXTENSIONS NO
)

# Flags de optimización / debug
target_compile_options(neonrift PRIVATE
    -Wall
    -Wextra
    -fvisibility=hidden
)
