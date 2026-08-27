package com.example.content

import com.example.domain.model.*

object ChallengesContent {

    val challenges: List<Challenge> = listOf(
        // PREDICT
        Challenge(
            id = "ch-predict-1",
            title = "Hoisting & Scope Prediction",
            topicTag = "Variables",
            type = ChallengeType.PREDICT,
            difficulty = Difficulty.BEGINNER,
            description = "Predict the exact printed output of this block of variable scope code.",
            starterCode = """
                let a = 10;
                {
                  let a = 20;
                  a += 5;
                }
                console.log(a);
            """.trimIndent(),
            expectedOutcome = "10",
            hints = listOf(
                "Notice the curly braces `{}` create a separate block scope.",
                "The `let a = 20` inside the block does not affect the outer `let a = 10`."
            ),
            solutionCode = "console.log(10);",
            testCases = listOf(
                TestCase("Output matches prediction", "", "10")
            ),
            multipleChoiceOptions = listOf("25", "20", "10", "undefined"),
            correctOptionIndex = 2,
            xpReward = 40
        ),
        Challenge(
            id = "ch-predict-2",
            title = "Array Reference Equality",
            topicTag = "Arrays",
            type = ChallengeType.PREDICT,
            difficulty = Difficulty.INTERMEDIATE,
            description = "What does the following comparison output in JavaScript?",
            starterCode = """
                const arr1 = [1, 2, 3];
                const arr2 = [1, 2, 3];
                console.log(arr1 === arr2);
            """.trimIndent(),
            expectedOutcome = "false",
            hints = listOf(
                "Arrays in JavaScript are compared by reference in memory, not by element contents."
            ),
            solutionCode = "console.log(false);",
            testCases = listOf(
                TestCase("Checks reference equality", "", "false")
            ),
            multipleChoiceOptions = listOf("true", "false", "TypeError", "undefined"),
            correctOptionIndex = 1,
            xpReward = 50
        ),

        // FIX
        Challenge(
            id = "ch-fix-1",
            title = "Repair Broken Discount Calculator",
            topicTag = "Functions",
            type = ChallengeType.FIX,
            difficulty = Difficulty.BEGINNER,
            description = "The discount function currently throws an error or returns NaN. Fix the logic so it correctly returns the discounted price.",
            starterCode = """
                function applyDiscount(price, percentage) {
                  // Fix the calculation below:
                  return price - (price * (percentage / 100));
                }
            """.trimIndent(),
            expectedOutcome = "Returns correct discounted price (e.g. 100 with 20% -> 80)",
            hints = listOf(
                "Formula: price - (price * percentage / 100)",
                "Make sure percentage is divided by 100."
            ),
            solutionCode = """
                function applyDiscount(price, percentage) {
                  return price - (price * (percentage / 100));
                }
            """.trimIndent(),
            testCases = listOf(
                TestCase("100 with 20% discount", "applyDiscount(100, 20)", "80"),
                TestCase("50 with 10% discount", "applyDiscount(50, 10)", "45"),
                TestCase("200 with 50% discount", "applyDiscount(200, 50)", "100")
            ),
            xpReward = 60
        ),
        Challenge(
            id = "ch-fix-2",
            title = "Fix Off-By-One Array Loop",
            topicTag = "Loops",
            type = ChallengeType.FIX,
            difficulty = Difficulty.BEGINNER,
            description = "This function is supposed to sum all elements in an array, but it fails on the bounds. Fix the loop bounds.",
            starterCode = """
                function sumArray(arr) {
                  let total = 0;
                  for (let i = 0; i < arr.length; i++) {
                    total += arr[i];
                  }
                  return total;
                }
            """.trimIndent(),
            expectedOutcome = "Returns total sum of array elements",
            hints = listOf(
                "Array indices run from 0 to arr.length - 1. Make sure i < arr.length."
            ),
            solutionCode = """
                function sumArray(arr) {
                  let total = 0;
                  for (let i = 0; i < arr.length; i++) {
                    total += arr[i];
                  }
                  return total;
                }
            """.trimIndent(),
            testCases = listOf(
                TestCase("Sum [1, 2, 3, 4]", "sumArray([1, 2, 3, 4])", "10"),
                TestCase("Sum [10, 20, 30]", "sumArray([10, 20, 30])", "60"),
                TestCase("Empty array", "sumArray([])", "0")
            ),
            xpReward = 50
        ),

        // COMPLETE
        Challenge(
            id = "ch-complete-1",
            title = "Complete Palindrome Checker",
            topicTag = "Functions",
            type = ChallengeType.COMPLETE,
            difficulty = Difficulty.INTERMEDIATE,
            description = "Complete the `isPalindrome` function so it returns `true` if the string reads the same forwards and backwards, ignoring case.",
            starterCode = """
                function isPalindrome(str) {
                  const cleaned = str.toLowerCase().replace(/[^a-z0-9]/g, '');
                  const reversed = cleaned.split('').reverse().join('');
                  return cleaned === reversed;
                }
            """.trimIndent(),
            expectedOutcome = "Returns true for palindromes like 'racecar', 'level'",
            hints = listOf(
                "Clean the string, reverse it with .split('').reverse().join(''), and compare to cleaned."
            ),
            solutionCode = """
                function isPalindrome(str) {
                  const cleaned = str.toLowerCase().replace(/[^a-z0-9]/g, '');
                  const reversed = cleaned.split('').reverse().join('');
                  return cleaned === reversed;
                }
            """.trimIndent(),
            testCases = listOf(
                TestCase("Test 'racecar'", "isPalindrome('racecar')", "true"),
                TestCase("Test 'hello'", "isPalindrome('hello')", "false"),
                TestCase("Test 'A man a plan a canal Panama'", "isPalindrome('A man a plan a canal Panama')", "true")
            ),
            xpReward = 75
        ),
        Challenge(
            id = "ch-complete-2",
            title = "Complete Array Chunking",
            topicTag = "Array Methods",
            type = ChallengeType.COMPLETE,
            difficulty = Difficulty.INTERMEDIATE,
            description = "Complete the `chunkArray` function that splits an array into chunks of a specified size.",
            starterCode = """
                function chunkArray(arr, size) {
                  const result = [];
                  for (let i = 0; i < arr.length; i += size) {
                    result.push(arr.slice(i, i + size));
                  }
                  return result;
                }
            """.trimIndent(),
            expectedOutcome = "Splits array into subarrays of given length",
            hints = listOf(
                "Use `arr.slice(i, i + size)` inside a loop that advances by `size`."
            ),
            solutionCode = """
                function chunkArray(arr, size) {
                  const result = [];
                  for (let i = 0; i < arr.length; i += size) {
                    result.push(arr.slice(i, i + size));
                  }
                  return result;
                }
            """.trimIndent(),
            testCases = listOf(
                TestCase("Chunk [1, 2, 3, 4] size 2", "JSON.stringify(chunkArray([1, 2, 3, 4], 2))", "[[1,2],[3,4]]"),
                TestCase("Chunk [1, 2, 3, 4, 5] size 2", "JSON.stringify(chunkArray([1, 2, 3, 4, 5], 2))", "[[1,2],[3,4],[5]]")
            ),
            xpReward = 80
        ),

        // BUILD
        Challenge(
            id = "ch-build-1",
            title = "Build: FizzBuzz Generator",
            topicTag = "Conditionals",
            type = ChallengeType.BUILD,
            difficulty = Difficulty.BEGINNER,
            description = "Write a function `fizzBuzz(n)` returning an array of strings from 1 to n where multiples of 3 are 'Fizz', multiples of 5 are 'Buzz', and multiples of both are 'FizzBuzz'.",
            starterCode = """
                function fizzBuzz(n) {
                  const out = [];
                  for (let i = 1; i <= n; i++) {
                    if (i % 15 === 0) out.push("FizzBuzz");
                    else if (i % 3 === 0) out.push("Fizz");
                    else if (i % 5 === 0) out.push("Buzz");
                    else out.push(String(i));
                  }
                  return out;
                }
            """.trimIndent(),
            expectedOutcome = "['1', '2', 'Fizz', '4', 'Buzz', ...]",
            hints = listOf(
                "Check `i % 15 === 0` first before checking 3 or 5 individually."
            ),
            solutionCode = """
                function fizzBuzz(n) {
                  const out = [];
                  for (let i = 1; i <= n; i++) {
                    if (i % 15 === 0) out.push("FizzBuzz");
                    else if (i % 3 === 0) out.push("Fizz");
                    else if (i % 5 === 0) out.push("Buzz");
                    else out.push(String(i));
                  }
                  return out;
                }
            """.trimIndent(),
            testCases = listOf(
                TestCase("FizzBuzz(5)", "JSON.stringify(fizzBuzz(5))", "[\"1\",\"2\",\"Fizz\",\"4\",\"Buzz\"]"),
                TestCase("FizzBuzz(15) ends with FizzBuzz", "fizzBuzz(15)[14]", "FizzBuzz")
            ),
            xpReward = 80
        ),
        Challenge(
            id = "ch-build-2",
            title = "Build: Find Unique Elements (Deduplication)",
            topicTag = "Arrays",
            type = ChallengeType.BUILD,
            difficulty = Difficulty.BEGINNER,
            description = "Write a function `unique(arr)` that returns a new array with all duplicate values removed, preserving original order.",
            starterCode = """
                function unique(arr) {
                  return Array.from(new Set(arr));
                }
            """.trimIndent(),
            expectedOutcome = "Returns unique items only",
            hints = listOf(
                "You can use `Array.from(new Set(arr))` or filter with `arr.indexOf(item) === index`."
            ),
            solutionCode = """
                function unique(arr) {
                  return Array.from(new Set(arr));
                }
            """.trimIndent(),
            testCases = listOf(
                TestCase("Unique [1, 2, 2, 3, 1]", "JSON.stringify(unique([1, 2, 2, 3, 1]))", "[1,2,3]"),
                TestCase("Unique strings", "JSON.stringify(unique(['a', 'b', 'a']))", "[\"a\",\"b\"]")
            ),
            xpReward = 60
        ),
        Challenge(
            id = "ch-build-3",
            title = "Build: Word Frequency Counter",
            topicTag = "Objects",
            type = ChallengeType.BUILD,
            difficulty = Difficulty.INTERMEDIATE,
            description = "Write a function `countWords(sentence)` that counts the frequency of each word (lowercase) and returns an object.",
            starterCode = """
                function countWords(sentence) {
                  const words = sentence.toLowerCase().split(/\s+/).filter(Boolean);
                  const map = {};
                  for (let w of words) {
                    map[w] = (map[w] || 0) + 1;
                  }
                  return map;
                }
            """.trimIndent(),
            expectedOutcome = "Object mapping words to counts",
            hints = listOf(
                "Split by whitespace, loop over words, and increment key count in an accumulator object."
            ),
            solutionCode = """
                function countWords(sentence) {
                  const words = sentence.toLowerCase().split(/\s+/).filter(Boolean);
                  const map = {};
                  for (let w of words) {
                    map[w] = (map[w] || 0) + 1;
                  }
                  return map;
                }
            """.trimIndent(),
            testCases = listOf(
                TestCase("Count 'apple banana apple'", "JSON.stringify(countWords('apple banana apple'))", "{\"apple\":2,\"banana\":1}")
            ),
            xpReward = 85
        ),
        Challenge(
            id = "ch-build-4",
            title = "Build: Two Sum (LeetCode Classic)",
            topicTag = "Algorithms",
            type = ChallengeType.BUILD,
            difficulty = Difficulty.ADVANCED,
            description = "Given an array of integers `nums` and an integer `target`, return indices of the two numbers such that they add up to target.",
            starterCode = """
                function twoSum(nums, target) {
                  const map = new Map();
                  for (let i = 0; i < nums.length; i++) {
                    const complement = target - nums[i];
                    if (map.has(complement)) {
                      return [map.get(complement), i];
                    }
                    map.set(nums[i], i);
                  }
                  return [];
                }
            """.trimIndent(),
            expectedOutcome = "Returns [index1, index2]",
            hints = listOf(
                "Use a Map to store `complement = target - num` for O(n) lookup."
            ),
            solutionCode = """
                function twoSum(nums, target) {
                  const map = new Map();
                  for (let i = 0; i < nums.length; i++) {
                    const complement = target - nums[i];
                    if (map.has(complement)) {
                      return [map.get(complement), i];
                    }
                    map.set(nums[i], i);
                  }
                  return [];
                }
            """.trimIndent(),
            testCases = listOf(
                TestCase("twoSum([2, 7, 11, 15], 9)", "JSON.stringify(twoSum([2, 7, 11, 15], 9))", "[0,1]"),
                TestCase("twoSum([3, 2, 4], 6)", "JSON.stringify(twoSum([3, 2, 4], 6))", "[1,2]")
            ),
            xpReward = 120
        ),
        Challenge(
            id = "ch-build-5",
            title = "Build: Flatten Nested Array (Deep Flat)",
            topicTag = "Recursion",
            type = ChallengeType.BUILD,
            difficulty = Difficulty.ADVANCED,
            description = "Write a recursive function `deepFlatten(arr)` that flattens an arbitrarily nested array into a single 1D array.",
            starterCode = """
                function deepFlatten(arr) {
                  let result = [];
                  for (let item of arr) {
                    if (Array.isArray(item)) {
                      result = result.concat(deepFlatten(item));
                    } else {
                      result.push(item);
                    }
                  }
                  return result;
                }
            """.trimIndent(),
            expectedOutcome = "Flattened 1D array",
            hints = listOf(
                "If `Array.isArray(item)`, recurse on `item`, otherwise append to result."
            ),
            solutionCode = """
                function deepFlatten(arr) {
                  let result = [];
                  for (let item of arr) {
                    if (Array.isArray(item)) {
                      result = result.concat(deepFlatten(item));
                    } else {
                      result.push(item);
                    }
                  }
                  return result;
                }
            """.trimIndent(),
            testCases = listOf(
                TestCase("Deep flat [1, [2, [3, [4]]]]", "JSON.stringify(deepFlatten([1, [2, [3, [4]]]]))", "[1,2,3,4]"),
                TestCase("Flat simple [1, [2, 3], 4]", "JSON.stringify(deepFlatten([1, [2, 3], 4]))", "[1,2,3,4]")
            ),
            xpReward = 110
        ),

        // DEBUG
        Challenge(
            id = "ch-debug-1",
            title = "Debug: Async Race Condition",
            topicTag = "Async JS",
            type = ChallengeType.DEBUG,
            difficulty = Difficulty.INTERMEDIATE,
            description = "The function `fetchAllUserData` attempts to sum scores from async operations, but runs before promises resolve. Fix it to use `Promise.all`.",
            starterCode = """
                async function sumAsyncScores(promises) {
                  const results = await Promise.all(promises);
                  return results.reduce((a, b) => a + b, 0);
                }
            """.trimIndent(),
            expectedOutcome = "Properly awaits all promises before summing",
            hints = listOf(
                "Use `await Promise.all(promises)` to wait for all asynchronous tasks."
            ),
            solutionCode = """
                async function sumAsyncScores(promises) {
                  const results = await Promise.all(promises);
                  return results.reduce((a, b) => a + b, 0);
                }
            """.trimIndent(),
            testCases = listOf(
                TestCase("Sum resolved [10, 20, 30]", "(async () => await sumAsyncScores([Promise.resolve(10), Promise.resolve(20), Promise.resolve(30)]))()", "60")
            ),
            xpReward = 90
        ),

        // MULTIPLE CHOICE
        Challenge(
            id = "ch-mc-1",
            title = "Concept: JavaScript Event Loop",
            topicTag = "Async JS",
            type = ChallengeType.MULTIPLE_CHOICE,
            difficulty = Difficulty.INTERMEDIATE,
            description = "In the JavaScript event loop, which queue has higher priority between Microtasks (Promises) and Macrotasks (setTimeout)?",
            starterCode = "// Choose the correct concept verification option",
            expectedOutcome = "Microtask queue (Promises)",
            hints = listOf(
                "Microtasks (e.g. Promise.then, queueMicrotask) run immediately after the current synchronous script, before macrotasks."
            ),
            solutionCode = "Microtask queue",
            testCases = listOf(
                TestCase("Selected correct priority", "", "Microtask queue")
            ),
            multipleChoiceOptions = listOf(
                "Microtask queue (Promises/queueMicrotask)",
                "Macrotask queue (setTimeout/setInterval)",
                "Both have identical FIFO priority",
                "Macrotask queue runs first in Node.js"
            ),
            correctOptionIndex = 0,
            xpReward = 50
        ),
        Challenge(
            id = "ch-mc-2",
            title = "Concept: TypeScript 'never' Type",
            topicTag = "Types",
            type = ChallengeType.MULTIPLE_CHOICE,
            difficulty = Difficulty.ADVANCED,
            description = "What does the `never` type represent in TypeScript?",
            starterCode = "// Choose the correct description of the never type",
            expectedOutcome = "Values that never occur (exhaustive checks, functions that always throw)",
            hints = listOf(
                "Functions that never return (e.g. infinite loops or always throw errors) return `never`."
            ),
            solutionCode = "Values that never occur",
            testCases = listOf(
                TestCase("Identified never type", "", "Values that never occur")
            ),
            multipleChoiceOptions = listOf(
                "A variable that can hold null or undefined",
                "The return type of a function that returns nothing (void)",
                "Values that never occur (unreachable code or functions that always throw)",
                "An alias for any"
            ),
            correctOptionIndex = 2,
            xpReward = 70
        ),

        // OUTPUT
        Challenge(
            id = "ch-output-1",
            title = "Output: Array Reduce Tally",
            topicTag = "Array Methods",
            type = ChallengeType.OUTPUT,
            difficulty = Difficulty.INTERMEDIATE,
            description = "Determine the output of this code snippet.",
            starterCode = """
                const letters = ['a', 'b', 'a', 'c', 'b', 'a'];
                const count = letters.reduce((acc, ch) => {
                  acc[ch] = (acc[ch] || 0) + 1;
                  return acc;
                }, {});
                console.log(count['a']);
            """.trimIndent(),
            expectedOutcome = "3",
            hints = listOf(
                "Count how many times 'a' appears in the array."
            ),
            solutionCode = "console.log(3);",
            testCases = listOf(
                TestCase("Output matches 3", "", "3")
            ),
            multipleChoiceOptions = listOf("1", "2", "3", "undefined"),
            correctOptionIndex = 2,
            xpReward = 50
        )
    )
}
