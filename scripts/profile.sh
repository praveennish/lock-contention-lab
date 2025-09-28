#!/usr/bin/env bash
set -euo pipefail

: "${ASYNC_PROFILER:=/home/async-profiler/build}"
DURATION=${1:-20}
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SRC="$ROOT/src"
OUT_BASE="$ROOT/cpu-$(date +%s)"

JAVA_FLAGS="-XX:+UnlockDiagnosticVMOptions -XX:+DebugNonSafepoints"

cd "$SRC"
javac *.java

echo "Profiling LoggingWithLock..."
java $JAVA_FLAGS \
  -agentpath:$ASYNC_PROFILER/build/lib/libasyncProfiler.so=start,event=cpu,duration=$DURATION,file=${OUT_BASE}-logging-lock.html,cstack=fp \
  LoggingWithLock
echo "Saved ${OUT_BASE}-logging-lock.html"

echo "Profiling LoggingWithAsync..."
java $JAVA_FLAGS \
  -agentpath:$ASYNC_PROFILER/build/lib/libasyncProfiler.so=start,event=cpu,duration=$DURATION,file=${OUT_BASE}-logging-async.html,cstack=fp \
  LoggingWithAsync
echo "Saved ${OUT_BASE}-logging-async.html"

echo "Profiling CacheWithSynchronizedMap..."
java $JAVA_FLAGS \
  -agentpath:$ASYNC_PROFILER/build/lib/libasyncProfiler.so=start,event=cpu,duration=$DURATION,file=${OUT_BASE}-cache-syncmap.html,cstack=fp \
  CacheWithSynchronizedMap
echo "Saved ${OUT_BASE}-cache-syncmap.html"

echo "Profiling CacheWithConcurrentHashMap..."
java $JAVA_FLAGS \
  -agentpath:$ASYNC_PROFILER/build/lib/libasyncProfiler.so=start,event=cpu,duration=$DURATION,file=${OUT_BASE}-cache-concurrentmap.html,cstack=fp \
  CacheWithConcurrentHashMap
echo "Saved ${OUT_BASE}-cache-concurrentmap.html"
