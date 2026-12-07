#!/bin/bash
# Runs SEMANT on every input/NAME.txt (the course tests) and on every
# tests/input/NAME.txt (our own tests, if any), and compares the result with
# expected_output/NAME_Expected_Output.txt.
# Usage (from the ex3 directory, after running make):  bash tests/run_tests.sh

cd "$(dirname "$0")/.." || exit 1

if [ ! -f SEMANT ]; then
	echo "SEMANT not found - run make first"
	exit 1
fi

OUT_DIR=$(mktemp -d)
pass=0
fail=0

# Finds the expected output for a test name. Falls back to the name without
# "_Error", because the course named test 19's expected output without it.
expected_for() { # expected output dir, test name
	if [ -f "$1/${2}_Expected_Output.txt" ]; then
		echo "$1/${2}_Expected_Output.txt"
	elif [ -f "$1/${2%_Error}_Expected_Output.txt" ]; then
		echo "$1/${2%_Error}_Expected_Output.txt"
	fi
}

run_suite() { # input dir, expected output dir
	[ -d "$1" ] || return
	for input in "$1"/*.txt; do
		[ -f "$input" ] || continue
		name=$(basename "$input" .txt)
		expected=$(expected_for "$2" "$name")
		if [ -z "$expected" ]; then
			# e.g. input/Input.txt, the skeleton's scratch input
			echo "SKIP $name (no expected output)"
			continue
		fi
		output="$OUT_DIR/$name.txt"
		java -jar SEMANT "$input" "$output" > /dev/null 2>&1
		if [ -f "$output" ] && [ "$(tr -d '\r' < "$output")" = "$(tr -d '\r' < "$expected")" ]; then
			pass=$((pass + 1))
		else
			fail=$((fail + 1))
			echo "FAIL $name"
			echo "  expected: $(tr -d '\r' < "$expected")"
			echo "  got:      $( [ -f "$output" ] && tr -d '\r' < "$output" || echo '<no output file>')"
		fi
	done
}

run_suite input expected_output
run_suite tests/input tests/expected_output

rm -rf "$OUT_DIR"
echo "Passed: $pass, Failed: $fail"
[ "$fail" -eq 0 ]
