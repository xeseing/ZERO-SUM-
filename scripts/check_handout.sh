#!/usr/bin/env bash
# check_handout.sh - handout-compliance gate for ZERO-SUM (agents.md section 7).
# Why: catches non-handout imports, banned language features and unused classes
# before a task is ticked in progress.md.
# Usage: bash scripts/check_handout.sh [src_dir]     (default: src/main/java)
# Exit:  0 = PASS, 1 = FAIL
set -u

# ---- Allow-list (context.md section 5): one fully-qualified class per line ----
# com.zerosum.* imports are always allowed and need no entry here.
ALLOWED='
java.util.ArrayList
java.util.LinkedList
java.util.HashSet
java.util.LinkedHashSet
java.util.TreeSet
java.util.HashMap
java.util.LinkedHashMap
java.util.TreeMap
java.util.Queue
java.util.Deque
java.util.PriorityQueue
java.util.Iterator
java.util.ListIterator
java.util.Comparator
java.util.Collections
java.util.List
java.util.Map
java.util.Set
java.util.Collection
java.util.Optional
java.util.Arrays
java.util.Objects
java.util.DoubleSummaryStatistics
java.util.concurrent.ExecutorService
java.util.concurrent.Executors
java.util.concurrent.Callable
java.util.concurrent.Future
java.util.concurrent.ScheduledExecutorService
java.util.concurrent.TimeUnit
java.util.concurrent.ExecutionException
java.util.function.Predicate
java.util.function.Function
java.util.function.Consumer
java.util.function.Supplier
java.util.stream.Stream
java.util.stream.Collectors
java.sql.DriverManager
java.sql.Connection
java.sql.Statement
java.sql.PreparedStatement
java.sql.ResultSet
java.sql.ResultSetMetaData
java.sql.DatabaseMetaData
java.sql.SQLException
java.io.FileReader
java.io.FileWriter
java.io.BufferedReader
java.io.BufferedWriter
java.io.InputStreamReader
java.io.FileInputStream
java.io.FileOutputStream
java.io.StreamTokenizer
java.io.IOException
java.io.FileNotFoundException
java.io.File
java.time.LocalDateTime
java.time.Duration
'

# ---- Banned tokens: one extended regex per entry (\b = word boundary) ----
# Word boundaries keep identifiers like variance, recordId, GameRecord, varName safe.
BANNED_PATTERNS=(
  '\bScanner\b'
  '\bjava\.util\.Random\b'
  '\bnew[[:space:]]+Random[[:space:]]*\('
  '\bProperties\b'
  '\bConcurrentHashMap\b'
  '\bjava\.util\.concurrent\.atomic\b'
  '\bAtomic(Integer|Long)\b'
  '\bjava\.util\.concurrent\.locks\b'
  '\bReentrantLock\b'
  '\bCompletableFuture\b'
  '\bparallelStream\b'
  '\bofVirtual\b'
  '\bnewVirtualThreadPerTaskExecutor\b'
  '\bjava\.nio\b'
  '\bObject(Output|Input)Stream\b'
  '\bjava\.util\.logging\b'
  '\bArrayDeque\b'
  '\bIntStream\b'
  '\brecord[[:space:]]+[A-Za-z_][A-Za-z0-9_]*[[:space:]]*[(<]'
  '\bsealed\b'
  '\bpermits[[:space:]]+[A-Z]'
  '\bvar[[:space:]]+[A-Za-z_][A-Za-z0-9_]*[[:space:]]*[=:]'
  '"""'
  '\bcase\b[^:]*->'
  '\bdefault[[:space:]]*->'
  '\borg\.junit\b'
  '\bjavax\.swing\b'
  '\bjava\.awt\b'
  '\bjavafx\b'
  '\binstanceof[[:space:]]+[A-Za-z_][A-Za-z0-9_.]*[[:space:]]+[a-z_][A-Za-z0-9_]*'
)
BANNED=$(IFS='|'; printf '%s' "${BANNED_PATTERNS[*]}")

SRC="${1:-src/main/java}"
TEST="src/test/java"
fail=0

if [ ! -d "$SRC" ]; then
  echo "ERROR: source dir not found: $SRC"
  echo "HANDOUT: FAIL"
  exit 1
fi

# Collect .java files NUL-separated so paths with spaces survive.
src_files=()
while IFS= read -r -d '' f; do src_files+=("$f"); done \
  < <(find "$SRC" -type f -name '*.java' -print0)
all_files=("${src_files[@]}")
if [ -d "$TEST" ]; then
  while IFS= read -r -d '' f; do all_files+=("$f"); done \
    < <(find "$TEST" -type f -name '*.java' -print0)
fi

# ---- Check 1: every import is on the allow-list ----
for f in "${all_files[@]}"; do
  while IFS=: read -r num text; do
    text=${text%$'\r'}
    name=$(sed -E 's/^[[:space:]]*import[[:space:]]+//; s/[[:space:]]*;.*$//' <<< "$text")
    case "$name" in
      static[[:space:]]*) why="static import" ;;
      *'.*')              why="wildcard import" ;;
      com.zerosum.*)      continue ;;
      *) grep -qxF -- "$name" <<< "$ALLOWED" && continue
         why="not on allow-list" ;;
    esac
    echo "IMPORT: $f:$num: $name ($why)"
    fail=1
  done < <(grep -nE '^[[:space:]]*import[[:space:]]' -- "$f")
done

# ---- Check 2: no banned tokens (comments are scanned too, by design) ----
for f in "${all_files[@]}"; do
  while IFS= read -r hit; do
    echo "BANNED: $f:${hit%$'\r'}"
    fail=1
  done < <(grep -nE -- "$BANNED" "$f")
done

# ---- Check 3: every class is referenced by at least one other file ----
unused=0
for f in "${src_files[@]}"; do
  name=$(basename "$f" .java)
  case "$name" in Main|ManualTestRunner) continue ;; esac
  users=$(grep -lwF -- "$name" "${all_files[@]}" | grep -cvxF -- "$f")
  if [ "$users" -eq 0 ]; then
    echo "UNUSED: $f ($name is not referenced by any other file)"
    unused=$((unused + 1))
    fail=1
  fi
done

# ---- Summary ----
n=${#src_files[@]}
echo "CLASSES: $n files, $unused unused"
if [ "$n" -lt 30 ]; then echo "NOTE: $n class files, minimum is 30"; fi
if [ "$fail" -eq 0 ]; then
  echo "HANDOUT: PASS"
  exit 0
fi
echo "HANDOUT: FAIL"
exit 1
