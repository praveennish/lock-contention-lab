echo "=== Logging with synchronized lock ==="
/usr/bin/time -v java LoggingWithLock
perf stat -e cycles,instructions,cs,migrations java LoggingWithLock

echo "=== Logging with async queue ==="
/usr/bin/time -v java LoggingWithAsync
perf stat -e cycles,instructions,cs,migrations java LoggingWithAsync

echo "=== Cache with synchronizedMap ==="
/usr/bin/time -v java CacheWithSynchronizedMap
perf stat -e cycles,instructions,cs,migrations java CacheWithSynchronizedMap

echo "=== Cache with ConcurrentHashMap ==="
/usr/bin/time -v java CacheWithConcurrentHashMap
perf stat -e cycles,instructions,cs,migrations java CacheWithConcurrentHashMap
