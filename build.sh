#!/usr/bin/env sh
java -version
./gradlew build && echo "SUCCESS: $(pwd)/build/libs/permafrost-1.19.2-0.6.0.jar" || echo "BUILD FAILED"
