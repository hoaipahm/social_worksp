FROM ubuntu:24.04@sha256:168a88cc61bdd95c8f871e3903d4e0a525e340c2b28a70dadd6d1503ecc7c391 AS build
ENV DEBIAN_FRONTEND=noninteractive CMAKE_BUILD_PARALLEL_LEVEL=2
RUN apt-get update && apt-get install -y --no-install-recommends default-jdk g++ git gperf make perl php-cli unzip wget ca-certificates && rm -rf /var/lib/apt/lists/*
COPY . /src/td
RUN test "$(git -C /src/td rev-parse HEAD)" = "ba53e6aefe05047ca11c476bfad519c5d580e7d5"
WORKDIR /src/td/example/android
RUN ./fetch-sdk.sh /opt/android-sdk 23.2.8568313
RUN wget -q https://github.com/openssl/openssl/releases/download/openssl-3.5.10/openssl-3.5.10.tar.gz -O /tmp/openssl.tar.gz && echo '809c73022dfbda5dc7c6c6908cb838d59cbbace61c02f4e6b5cbf0b3c456ca03  /tmp/openssl.tar.gz' | sha256sum -c - && tar xzf /tmp/openssl.tar.gz -C /tmp
RUN cd /tmp/openssl-3.5.10 && export ANDROID_NDK_ROOT=/opt/android-sdk/ndk/23.2.8568313 && export PATH="$ANDROID_NDK_ROOT/toolchains/llvm/prebuilt/linux-x86_64/bin:$PATH" && LDFLAGS='-Wl,-z,max-page-size=16384' ./Configure android-arm64 no-shared no-tests -D__ANDROID_API__=26 --prefix=/opt/openssl/arm64-v8a --libdir=lib && make -j2 && make install_sw
RUN ./build-tdlib.sh /opt/android-sdk 23.2.8568313 /opt/openssl c++_static JSONJava 26 arm64-v8a
RUN mkdir -p /export/jniLibs/arm64-v8a /export/java/org/drinkless/tdlib /export/licenses && cp tdlib/libs/arm64-v8a/*.so /export/jniLibs/arm64-v8a/ && cp tdlib/java/org/drinkless/tdlib/JsonClient.java /export/java/org/drinkless/tdlib/ && cp /src/td/LICENSE_1_0.txt /export/licenses/TDLib-Boost.txt && cp /tmp/openssl-3.5.10/LICENSE.txt /export/licenses/OpenSSL-Apache-2.0.txt
FROM scratch
COPY --from=build /export/ /
