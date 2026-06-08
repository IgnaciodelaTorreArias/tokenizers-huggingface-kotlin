#!/bin/sh
"$GITHUB_WORKSPACE/$LLVM_TOOLCHAIN/bin/clang" -nostdinc -nostdlib -nobuiltininc -nostdinc++ \
-isystem "$GITHUB_WORKSPACE/$LLVM_TOOLCHAIN/lib/clang/$LLVM_VERSION/include" \
-isystem "$GITHUB_WORKSPACE/msys2-mingw-w64-x86_64-2/include/c++/9.2.0" \
-isystem "$GITHUB_WORKSPACE/msys2-mingw-w64-x86_64-2/include/c++/9.2.0/x86_64-w64-mingw32" \
-isystem "$GITHUB_WORKSPACE/msys2-mingw-w64-x86_64-2/x86_64-w64-mingw32/include" \
-B "$GITHUB_WORKSPACE/$LLVM_TOOLCHAIN/bin" \
-fno-stack-protector -target x86_64-pc-windows-gnu \
--sysroot="$GITHUB_WORKSPACE/msys2-mingw-w64-x86_64-2" \
$@
