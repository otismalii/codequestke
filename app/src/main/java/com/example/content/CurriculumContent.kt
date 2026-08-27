package com.example.content

import com.example.domain.model.Course
import com.example.domain.model.Lesson
import com.example.domain.model.Module
import com.example.domain.model.QuickCheck

object CurriculumContent {

    val courses: List<Course> = listOf(
        Course(
            id = "course-foundations",
            title = "Programming Foundations",
            description = "Master core mental models: variables, memory boxes, data types, logic, control flow, loops, and pure functions.",
            iconName = "foundation",
            order = 1,
            modules = listOf(
                Module(
                    id = "mod-pf-1",
                    courseId = "course-foundations",
                    title = "Variables & Memory Models",
                    description = "Learn how code stores, references, and mutates values in memory.",
                    iconName = "memory",
                    order = 1,
                    lessons = listOf(
                        Lesson(
                            id = "pf-1-1",
                            moduleId = "mod-pf-1",
                            courseId = "course-foundations",
                            title = "What is a Variable?",
                            objective = "Understand variables as named memory labels that point to values.",
                            estimatedMinutes = 5,
                            conceptsMarkdown = """
                                A variable is a named binding to a location in memory.
                                
                                When you write `let score = 10;`, JavaScript allocates memory, stores the primitive number `10`, and associates the identifier `score` with that location.
                                
                                * `const`: Defines an immutable binding. The identifier cannot be reassigned.
                                * `let`: Defines a mutable binding. The value can be updated over time.
                                * `var`: Legacy declaration with function scope and hoisting (avoid in modern JS).
                            """.trimIndent(),
                            codeExample = """
                                const appName = "CodeQuest";
                                let currentLevel = 1;
                                currentLevel = 2; // Valid reassignment with let
                                console.log(appName + " Level: " + currentLevel);
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "What happens if you reassign a variable declared with 'const'?",
                                options = listOf(
                                    "The variable updates silently",
                                    "A TypeError is thrown at runtime",
                                    "A new let variable is implicitly created",
                                    "The value becomes undefined"
                                ),
                                correctIndex = 1,
                                explanation = "const creates an immutable binding. Reassigning a const identifier throws a TypeError."
                            ),
                            practicePrompt = "Declare a variable named 'userName' with value 'DevCoder' and print it to the console.",
                            practiceStarterCode = """
                                // Write your code below
                                const userName = "DevCoder";
                                console.log(userName);
                            """.trimIndent(),
                            practiceExpectedOutput = "DevCoder",
                            topicTag = "Variables",
                            order = 1
                        ),
                        Lesson(
                            id = "pf-1-2",
                            moduleId = "mod-pf-1",
                            courseId = "course-foundations",
                            title = "Primitive Types & Numbers",
                            objective = "Distinguish between primitives (string, number, boolean, null, undefined) and reference types.",
                            estimatedMinutes = 6,
                            conceptsMarkdown = """
                                JavaScript has 7 primitive types that are immutable and copied by value:
                                1. `number`: 64-bit IEEE 754 floats (e.g. `42`, `3.14`)
                                2. `string`: Sequence of UTF-16 characters (`"hello"`)
                                3. `boolean`: `true` or `false`
                                4. `null`: Intentional absence of any object value
                                5. `undefined`: Uninitialized variable or missing return
                                6. `symbol`: Unique and immutable identifier
                                7. `bigint`: Arbitrary precision integers (`9007199254740991n`)
                            """.trimIndent(),
                            codeExample = """
                                let a = 5;
                                let b = a; // Copied by value
                                b = 10;
                                console.log("a is " + a + ", b is " + b); // a remains 5!
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "Which of the following is NOT a JavaScript primitive?",
                                options = listOf("Number", "Boolean", "Object", "Symbol"),
                                correctIndex = 2,
                                explanation = "Objects (including arrays and functions) are reference types, not primitives."
                            ),
                            practicePrompt = "Calculate the area of a rectangle with width 8 and height 5, and log the result.",
                            practiceStarterCode = """
                                const width = 8;
                                const height = 5;
                                const area = width * height;
                                console.log(area);
                            """.trimIndent(),
                            practiceExpectedOutput = "40",
                            topicTag = "Variables",
                            order = 2
                        ),
                        Lesson(
                            id = "pf-1-3",
                            moduleId = "mod-pf-1",
                            courseId = "course-foundations",
                            title = "Template Literals & Strings",
                            objective = "Format strings cleanly using ES6 template literals.",
                            estimatedMinutes = 4,
                            conceptsMarkdown = """
                                Template literals use backticks (`` ` ``) instead of quotes.
                                
                                They allow:
                                1. String interpolation with `${'$'}{expression}`
                                2. Multi-line strings without `\\n`
                                3. Expression evaluation inside the string
                            """.trimIndent(),
                            codeExample = """
                                const user = "Alex";
                                const rank = 4;
                                console.log(`Learner ${'$'}{user} is on Level ${'$'}{rank}`);
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "Which character is used to enclose a template literal?",
                                options = listOf("Single quote '", "Double quote \"", "Backtick `", "Angle bracket <"),
                                correctIndex = 2,
                                explanation = "Template literals are enclosed by backticks (`) and allow embedded expressions with dollar-curly braces."
                            ),
                            practicePrompt = "Given player 'Nova' and score 150, format the output as: 'Player Nova has 150 points.'",
                            practiceStarterCode = """
                                const player = "Nova";
                                const score = 150;
                                console.log(`Player ${'$'}{player} has ${'$'}{score} points.`);
                            """.trimIndent(),
                            practiceExpectedOutput = "Player Nova has 150 points.",
                            topicTag = "Variables",
                            order = 3
                        )
                    )
                ),
                Module(
                    id = "mod-pf-2",
                    courseId = "course-foundations",
                    title = "Control Flow & Decision Logic",
                    description = "Make decisions using conditionals, truthy/falsy evaluation, and strict equality.",
                    iconName = "branch",
                    order = 2,
                    lessons = listOf(
                        Lesson(
                            id = "pf-2-1",
                            moduleId = "mod-pf-2",
                            courseId = "course-foundations",
                            title = "Strict Equality vs Loose Equality",
                            objective = "Understand why `===` must always be preferred over `==`.",
                            estimatedMinutes = 6,
                            conceptsMarkdown = """
                                * `===` (Strict equality): Compares both **value** and **type** without coercion.
                                * `==` (Loose equality): Attempts implicit type coercion before comparison, leading to surprising bugs (e.g. `'0' == false` is `true`).
                                
                                Rule: **Always use `===` and `!==`.**
                            """.trimIndent(),
                            codeExample = """
                                console.log(5 === "5"); // false (different types)
                                console.log(5 == "5");  // true (implicit string to number conversion)
                                console.log(null === undefined); // false
                                console.log(null == undefined);  // true
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "What is the result of `0 === false`?",
                                options = listOf("true", "false", "undefined", "TypeError"),
                                correctIndex = 1,
                                explanation = "0 is a number and false is a boolean. Strict equality checks types without coercion, so it evaluates to false."
                            ),
                            practicePrompt = "Write a strict equality check between 100 and 100, and log the boolean result.",
                            practiceStarterCode = """
                                const a = 100;
                                const b = 100;
                                console.log(a === b);
                            """.trimIndent(),
                            practiceExpectedOutput = "true",
                            topicTag = "Conditionals",
                            order = 1
                        ),
                        Lesson(
                            id = "pf-2-2",
                            moduleId = "mod-pf-2",
                            courseId = "course-foundations",
                            title = "Conditional Branching (if / else)",
                            objective = "Control program execution paths using boolean guards.",
                            estimatedMinutes = 7,
                            conceptsMarkdown = """
                                Conditional branching lets programs make decisions based on runtime values.
                                
                                ```javascript
                                if (condition1) {
                                  // branch 1
                                } else if (condition2) {
                                  // branch 2
                                } else {
                                  // fallback
                                }
                                ```
                                
                                Falsy values in JS: `false`, `0`, `""`, `null`, `undefined`, `NaN`.
                                Everything else is truthy.
                            """.trimIndent(),
                            codeExample = """
                                function checkAccess(age) {
                                  if (age >= 18) {
                                    return "Granted";
                                  } else {
                                    return "Denied";
                                  }
                                }
                                console.log(checkAccess(20));
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "Which of these values is TRUTHY in JavaScript?",
                                options = listOf("\"\"", "0", "[] (empty array)", "null"),
                                correctIndex = 2,
                                explanation = "Empty arrays [] and objects {} are objects in memory and thus evaluate to truthy."
                            ),
                            practicePrompt = "Log 'Pass' if score is 70 or higher, else 'Fail'. Test with score = 85.",
                            practiceStarterCode = """
                                const score = 85;
                                if (score >= 70) {
                                  console.log("Pass");
                                } else {
                                  console.log("Fail");
                                }
                            """.trimIndent(),
                            practiceExpectedOutput = "Pass",
                            topicTag = "Conditionals",
                            order = 2
                        )
                    )
                ),
                Module(
                    id = "mod-pf-3",
                    courseId = "course-foundations",
                    title = "Loops & Repetition",
                    description = "Master iteration constructs: for loops, while loops, and early termination with break/continue.",
                    iconName = "repeat",
                    order = 3,
                    lessons = listOf(
                        Lesson(
                            id = "pf-3-1",
                            moduleId = "mod-pf-3",
                            courseId = "course-foundations",
                            title = "The Classic For Loop",
                            objective = "Iterate with initialization, condition, and increment expressions.",
                            estimatedMinutes = 6,
                            conceptsMarkdown = """
                                A `for` loop repeats a code block while a condition evaluates to `true`.
                                
                                Anatomy: `for (initialization; condition; increment)`
                                
                                1. **Init**: Executed once before loop starts (`let i = 0`)
                                2. **Condition**: Evaluated before each cycle (`i < 5`)
                                3. **Increment**: Executed after each iteration body (`i++`)
                            """.trimIndent(),
                            codeExample = """
                                let sum = 0;
                                for (let i = 1; i <= 4; i++) {
                                  sum += i;
                                }
                                console.log("Sum 1..4 is: " + sum); // 10
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "How many times will `for (let i = 0; i < 3; i++)` execute?",
                                options = listOf("2 times", "3 times", "4 times", "Infinite loop"),
                                correctIndex = 1,
                                explanation = "i takes values 0, 1, 2 (3 iterations) before i becomes 3 and condition fails."
                            ),
                            practicePrompt = "Use a for loop to calculate the product of numbers 1 to 4 (1 * 2 * 3 * 4) and log the result.",
                            practiceStarterCode = """
                                let product = 1;
                                for (let i = 1; i <= 4; i++) {
                                  product *= i;
                                }
                                console.log(product);
                            """.trimIndent(),
                            practiceExpectedOutput = "24",
                            topicTag = "Loops",
                            order = 1
                        )
                    )
                ),
                Module(
                    id = "mod-pf-4",
                    courseId = "course-foundations",
                    title = "Functions & Scope",
                    description = "Encapsulate re-usable logic with parameters, return statements, pure functions, and lexical scope.",
                    iconName = "code",
                    order = 4,
                    lessons = listOf(
                        Lesson(
                            id = "pf-4-1",
                            moduleId = "mod-pf-4",
                            courseId = "course-foundations",
                            title = "Writing Pure Functions",
                            objective = "Understand functional purity: same input gives same output with zero side-effects.",
                            estimatedMinutes = 7,
                            conceptsMarkdown = """
                                A **Pure Function** satisfies two rules:
                                1. Given the same arguments, it always returns the exact same result.
                                2. It produces no observable **side effects** (it does not modify external variables, mutate input objects, or perform unexpected I/O).
                                
                                Pure functions are predictable, easy to test, and impossible to break via race conditions.
                            """.trimIndent(),
                            codeExample = """
                                // PURE
                                function add(a, b) {
                                  return a + b;
                                }
                                
                                // IMPURE (mutates external state)
                                let total = 0;
                                function addToTotal(val) {
                                  total += val;
                                  return total;
                                }
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "Which of the following makes a function IMPURE?",
                                options = listOf(
                                    "Returning a new calculated number",
                                    "Modifying a global variable inside the function",
                                    "Taking two arguments instead of one",
                                    "Using Math.floor on input"
                                ),
                                correctIndex = 1,
                                explanation = "Modifying variables outside the function's local scope is a side effect that breaks purity."
                            ),
                            practicePrompt = "Create a pure function `double(x)` that returns `x * 2`. Log `double(7)`.",
                            practiceStarterCode = """
                                function double(x) {
                                  return x * 2;
                                }
                                console.log(double(7));
                            """.trimIndent(),
                            practiceExpectedOutput = "14",
                            topicTag = "Functions",
                            order = 1
                        ),
                        Lesson(
                            id = "pf-4-2",
                            moduleId = "mod-pf-4",
                            courseId = "course-foundations",
                            title = "Arrow Functions & Concise Syntax",
                            objective = "Write compact function expressions using ES6 arrow syntax.",
                            estimatedMinutes = 5,
                            conceptsMarkdown = """
                                Arrow functions provide concise syntax:
                                
                                * Standard: `const fn = (a, b) => { return a + b; };`
                                * Implicit Return: `const fn = (a, b) => a + b;`
                                * Single Parameter: `const square = x => x * x;`
                                
                                Note: Arrow functions do not bind their own `this`, `arguments`, or `super`.
                            """.trimIndent(),
                            codeExample = """
                                const multiply = (a, b) => a * b;
                                const greet = name => "Hello, " + name;
                                console.log(multiply(3, 4)); // 12
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "What does `const square = n => n * n;` return when called as `square(5)`?",
                                options = listOf("undefined", "25", "5", "TypeError"),
                                correctIndex = 1,
                                explanation = "Arrow functions without curly braces return the evaluated expression implicitly. 5 * 5 = 25."
                            ),
                            practicePrompt = "Define an arrow function `isEven(n)` that returns true if n is even, false otherwise. Test with `isEven(8)`.",
                            practiceStarterCode = """
                                const isEven = n => n % 2 === 0;
                                console.log(isEven(8));
                            """.trimIndent(),
                            practiceExpectedOutput = "true",
                            topicTag = "Functions",
                            order = 2
                        )
                    )
                ),
                Module(
                    id = "mod-pf-5",
                    courseId = "course-foundations",
                    title = "Arrays & Ordered Collections",
                    description = "Store, access, modify, and loop over indexed lists.",
                    iconName = "view_list",
                    order = 5,
                    lessons = listOf(
                        Lesson(
                            id = "pf-5-1",
                            moduleId = "mod-pf-5",
                            courseId = "course-foundations",
                            title = "Array Fundamentals",
                            objective = "Access elements by 0-based index and use length property safely.",
                            estimatedMinutes = 6,
                            conceptsMarkdown = """
                                Arrays are ordered lists of values.
                                
                                * First index: `0`
                                * Last index: `arr.length - 1`
                                * Common methods:
                                  * `push(val)`: append to end
                                  * `pop()`: remove last element
                                  * `unshift(val)`: prepend to front
                                  * `shift()`: remove first element
                            """.trimIndent(),
                            codeExample = """
                                const tools = ["git", "vscode", "terminal"];
                                tools.push("compiler");
                                console.log(tools[0]); // "git"
                                console.log(tools.length); // 4
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "If an array has 5 items, what is the index of the last element?",
                                options = listOf("5", "4", "0", "-1"),
                                correctIndex = 1,
                                explanation = "JavaScript arrays are 0-indexed, so the last element is always at index length - 1 (5 - 1 = 4)."
                            ),
                            practicePrompt = "Create an array `['alpha', 'beta', 'gamma']`, pop the last element, and log the remaining length.",
                            practiceStarterCode = """
                                const list = ['alpha', 'beta', 'gamma'];
                                list.pop();
                                console.log(list.length);
                            """.trimIndent(),
                            practiceExpectedOutput = "2",
                            topicTag = "Arrays",
                            order = 1
                        )
                    )
                )
            )
        ),
        Course(
            id = "course-js-core",
            title = "Modern JavaScript Core",
            description = "Master functional array methods (map, filter, reduce), object destructuring, asynchronous promises, and async/await.",
            iconName = "javascript",
            order = 2,
            modules = listOf(
                Module(
                    id = "mod-js-1",
                    courseId = "course-js-core",
                    title = "Functional Array Methods",
                    description = "Transform and aggregate data without mutating source arrays.",
                    iconName = "transform",
                    order = 1,
                    lessons = listOf(
                        Lesson(
                            id = "js-1-1",
                            moduleId = "mod-js-1",
                            courseId = "course-js-core",
                            title = "Transforming with Array.map()",
                            objective = "Create a new array by applying a transform callback to every item.",
                            estimatedMinutes = 6,
                            conceptsMarkdown = """
                                `map()` creates a **new array** populated with the results of calling a provided function on every element in the calling array.
                                
                                Key properties:
                                1. Does **not** mutate the original array.
                                2. Output array always has the exact same length as input array.
                            """.trimIndent(),
                            codeExample = """
                                const nums = [1, 2, 3, 4];
                                const doubled = nums.map(x => x * 2);
                                console.log(doubled.join(", ")); // "2, 4, 6, 8"
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "Does Array.prototype.map() mutate the original array?",
                                options = listOf("Yes, always", "No, it returns a new array", "Only if elements are numbers", "Only in strict mode"),
                                correctIndex = 1,
                                explanation = "map() is an immutable transformation that constructs and returns a new array without modifying the source."
                            ),
                            practicePrompt = "Given `[10, 20, 30]`, use `.map()` to add 5 to each number, and log the array.",
                            practiceStarterCode = """
                                const numbers = [10, 20, 30];
                                const result = numbers.map(n => n + 5);
                                console.log(JSON.stringify(result));
                            """.trimIndent(),
                            practiceExpectedOutput = "[15,25,35]",
                            topicTag = "Array Methods",
                            order = 1
                        ),
                        Lesson(
                            id = "js-1-2",
                            moduleId = "mod-js-1",
                            courseId = "course-js-core",
                            title = "Filtering with Array.filter()",
                            objective = "Select elements meeting a predicate function condition.",
                            estimatedMinutes = 6,
                            conceptsMarkdown = """
                                `filter()` creates a shallow copy of a portion of a given array, filtered down to just the elements from the given array that pass the test implemented by the provided function.
                                
                                The callback must return a truthy value to keep the element, or a falsy value to exclude it.
                            """.trimIndent(),
                            codeExample = """
                                const scores = [45, 82, 91, 55, 78];
                                const passing = scores.filter(s => s >= 70);
                                console.log(passing.length); // 3
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "What is returned if NO elements pass the filter condition?",
                                options = listOf("null", "undefined", "Empty array []", "Throws an error"),
                                correctIndex = 2,
                                explanation = "filter() always returns an array; if no elements match, it returns an empty array []."
                            ),
                            practicePrompt = "Filter `[1, 2, 3, 4, 5, 6]` to keep only even numbers, and log as JSON.",
                            practiceStarterCode = """
                                const nums = [1, 2, 3, 4, 5, 6];
                                const evens = nums.filter(x => x % 2 === 0);
                                console.log(JSON.stringify(evens));
                            """.trimIndent(),
                            practiceExpectedOutput = "[2,4,6]",
                            topicTag = "Array Methods",
                            order = 2
                        ),
                        Lesson(
                            id = "js-1-3",
                            moduleId = "mod-js-1",
                            courseId = "course-js-core",
                            title = "Accumulating with Array.reduce()",
                            objective = "Combine an array into a single accumulated result.",
                            estimatedMinutes = 8,
                            conceptsMarkdown = """
                                `reduce()` executes a user-supplied 'reducer' callback function on each element of the array, passing in the return value from the calculation on the preceding element.
                                
                                Syntax: `arr.reduce((accumulator, current) => nextAcc, initialValue)`
                                
                                Common uses:
                                * Summing or multiplying numbers
                                * Grouping objects by property
                                * Flattening nested data
                            """.trimIndent(),
                            codeExample = """
                                const prices = [10, 25, 40];
                                const total = prices.reduce((sum, p) => sum + p, 0);
                                console.log("Total: " + total); // 75
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "Why is providing an initialValue in reduce() recommended?",
                                options = listOf(
                                    "It improves compilation speed",
                                    "It prevents TypeError on empty arrays and guarantees accumulator type",
                                    "It automatically converts elements to numbers",
                                    "It limits array size"
                                ),
                                correctIndex = 1,
                                explanation = "Supplying an initial value avoids unexpected behaviors and prevents errors when reducing empty arrays."
                            ),
                            practicePrompt = "Use reduce to find the product of `[2, 3, 4]` starting with 1, and log the result.",
                            practiceStarterCode = """
                                const nums = [2, 3, 4];
                                const product = nums.reduce((acc, cur) => acc * cur, 1);
                                console.log(product);
                            """.trimIndent(),
                            practiceExpectedOutput = "24",
                            topicTag = "Array Methods",
                            order = 3
                        )
                    )
                ),
                Module(
                    id = "mod-js-2",
                    courseId = "course-js-core",
                    title = "Objects & Destructuring",
                    description = "Structure key-value data models, clone safely, and unpack properties.",
                    iconName = "data_object",
                    order = 2,
                    lessons = listOf(
                        Lesson(
                            id = "js-2-1",
                            moduleId = "mod-js-2",
                            courseId = "course-js-core",
                            title = "Object Destructuring",
                            objective = "Unpack properties from objects into distinct variables.",
                            estimatedMinutes = 6,
                            conceptsMarkdown = """
                                Destructuring assignment makes extracting values concise:
                                
                                ```javascript
                                const user = { id: 101, username: "dev", role: "admin" };
                                const { username, role } = user;
                                ```
                                
                                You can also rename variables:
                                `const { username: handle } = user;`
                                
                                And supply default fallbacks:
                                `const { theme = 'dark' } = settings;`
                            """.trimIndent(),
                            codeExample = """
                                const config = { timeout: 3000, debug: true };
                                const { timeout, debug } = config;
                                console.log("Timeout is " + timeout);
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "How do you provide a default fallback value during object destructuring?",
                                options = listOf(
                                    "const { prop || default } = obj",
                                    "const { prop = defaultValue } = obj",
                                    "const { prop : defaultValue } = obj",
                                    "const { prop ?? defaultValue } = obj"
                                ),
                                correctIndex = 1,
                                explanation = "The equal sign `= defaultValue` supplies a default fallback if the property is undefined."
                            ),
                            practicePrompt = "Destructure `x` and `y` from `{ x: 12, y: 34 }` and log their sum.",
                            practiceStarterCode = """
                                const point = { x: 12, y: 34 };
                                const { x, y } = point;
                                console.log(x + y);
                            """.trimIndent(),
                            practiceExpectedOutput = "46",
                            topicTag = "Objects",
                            order = 1
                        )
                    )
                ),
                Module(
                    id = "mod-js-3",
                    courseId = "course-js-core",
                    title = "Asynchronous JavaScript",
                    description = "Master the Event Loop, Promises, async/await, and error recovery.",
                    iconName = "sync",
                    order = 3,
                    lessons = listOf(
                        Lesson(
                            id = "js-3-1",
                            moduleId = "mod-js-3",
                            courseId = "course-js-core",
                            title = "Understanding Promises",
                            objective = "Model future values using pending, fulfilled, and rejected Promise states.",
                            estimatedMinutes = 8,
                            conceptsMarkdown = """
                                A `Promise` represents the eventual completion (or failure) of an asynchronous operation.
                                
                                States:
                                1. `pending`: Initial state, neither fulfilled nor rejected.
                                2. `fulfilled`: Operation completed successfully (`.then()`).
                                3. `rejected`: Operation failed (`.catch()`).
                            """.trimIndent(),
                            codeExample = """
                                const fetchData = () => Promise.resolve("Payload ready");
                                fetchData().then(data => {
                                  console.log("Received: " + data);
                                });
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "Which method handles errors thrown inside a Promise chain?",
                                options = listOf(".then()", ".catch()", ".finally()", ".error()"),
                                correctIndex = 1,
                                explanation = ".catch() attaches a rejection handler callback to the Promise pipeline."
                            ),
                            practicePrompt = "Resolve a Promise with value 'SUCCESS' and print it via .then().",
                            practiceStarterCode = """
                                Promise.resolve("SUCCESS").then(val => {
                                  console.log(val);
                                });
                            """.trimIndent(),
                            practiceExpectedOutput = "SUCCESS",
                            topicTag = "Async JS",
                            order = 1
                        ),
                        Lesson(
                            id = "js-3-2",
                            moduleId = "mod-js-3",
                            courseId = "course-js-core",
                            title = "Async / Await Syntax",
                            objective = "Write clean, linear asynchronous code using async functions and try/catch.",
                            estimatedMinutes = 7,
                            conceptsMarkdown = """
                                `async` and `await` are syntactic sugar built on top of Promises.
                                
                                * `async` functions always return a Promise.
                                * `await` pauses execution until the Promise settles, returning the resolved value or throwing the rejection.
                                * Always wrap `await` calls in `try / catch` blocks to handle errors gracefully.
                            """.trimIndent(),
                            codeExample = """
                                async function calculateTotal() {
                                  try {
                                    const base = await Promise.resolve(100);
                                    const tax = 15;
                                    return base + tax;
                                  } catch (err) {
                                    console.error(err);
                                  }
                                }
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "What does an `async` function always return?",
                                options = listOf("A primitive value", "A Promise", "A generator", "void"),
                                correctIndex = 1,
                                explanation = "Any value returned from an async function is implicitly wrapped in Promise.resolve()."
                            ),
                            practicePrompt = "Create an async function that returns 'Async Complete' and log the result.",
                            practiceStarterCode = """
                                async function runTask() {
                                  return "Async Complete";
                                }
                                runTask().then(msg => console.log(msg));
                            """.trimIndent(),
                            practiceExpectedOutput = "Async Complete",
                            topicTag = "Async JS",
                            order = 2
                        )
                    )
                )
            )
        ),
        Course(
            id = "course-ts-types",
            title = "TypeScript Essentials",
            description = "Add static type safety, interfaces, union types, and compiler guarantees to JavaScript.",
            iconName = "security",
            order = 3,
            modules = listOf(
                Module(
                    id = "mod-ts-1",
                    courseId = "course-ts-types",
                    title = "Type Systems & Interfaces",
                    description = "Define rigid domain contracts that prevent runtime bugs.",
                    iconName = "verified",
                    order = 1,
                    lessons = listOf(
                        Lesson(
                            id = "ts-1-1",
                            moduleId = "mod-ts-1",
                            courseId = "course-ts-types",
                            title = "Why TypeScript?",
                            objective = "Understand how static analysis eliminates entire classes of runtime errors.",
                            estimatedMinutes = 5,
                            conceptsMarkdown = """
                                TypeScript adds optional static types to JavaScript.
                                
                                Benefits:
                                1. **Early error detection**: Catches typos, missing properties, and invalid arguments during development.
                                2. **Self-documenting code**: Types act as living contracts.
                                3. **Refactoring safety**: Renaming properties updates all usages across files safely.
                            """.trimIndent(),
                            codeExample = """
                                interface Task {
                                  id: string;
                                  title: string;
                                  completed: boolean;
                                }
                                
                                const task: Task = {
                                  id: "t1",
                                  title: "Master TypeScript",
                                  completed: true
                                };
                                console.log(task.title);
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "When are TypeScript type errors caught?",
                                options = listOf(
                                    "Only in production",
                                    "At compile time / during editing",
                                    "Only inside browser DevTools",
                                    "When deploying to server"
                                ),
                                correctIndex = 1,
                                explanation = "TypeScript's compiler and language server check types statically before any code runs."
                            ),
                            practicePrompt = "Log 'TypeScript Safety Verified' to the console.",
                            practiceStarterCode = """
                                console.log("TypeScript Safety Verified");
                            """.trimIndent(),
                            practiceExpectedOutput = "TypeScript Safety Verified",
                            topicTag = "Types",
                            order = 1
                        ),
                        Lesson(
                            id = "ts-1-2",
                            moduleId = "mod-ts-1",
                            courseId = "course-ts-types",
                            title = "Union Types & Type Narrowing",
                            objective = "Handle multiple valid types safely using type guards (typeof, instanceof).",
                            estimatedMinutes = 7,
                            conceptsMarkdown = """
                                A **Union Type** describes a value that can be one of several types:
                                `type ID = string | number;`
                                
                                **Type Narrowing** occurs when TypeScript refines the broad union type down to a specific type using conditional branches:
                                
                                ```typescript
                                function padLeft(val: string | number) {
                                  if (typeof val === 'number') {
                                    return val.toFixed(2); // TS knows val is number here!
                                  }
                                  return val.trim();      // TS knows val is string here!
                                }
                                ```
                            """.trimIndent(),
                            codeExample = """
                                function formatId(id) {
                                  if (typeof id === 'number') {
                                    return "#" + id;
                                  }
                                  return id.toUpperCase();
                                }
                                console.log(formatId(42)); // "#42"
                                console.log(formatId("abc")); // "ABC"
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "Which operator is commonly used as a type guard for primitives?",
                                options = listOf("instanceof", "typeof", "as", "is"),
                                correctIndex = 1,
                                explanation = "typeof checks primitive types at runtime (number, string, boolean, symbol, object)."
                            ),
                            practicePrompt = "Implement a function `formatInput(x)` that returns `x * 2` if number, or `x.toUpperCase()` if string. Test with `formatInput(25)`.",
                            practiceStarterCode = """
                                function formatInput(x) {
                                  if (typeof x === 'number') return x * 2;
                                  return x.toUpperCase();
                                }
                                console.log(formatInput(25));
                            """.trimIndent(),
                            practiceExpectedOutput = "50",
                            topicTag = "Types",
                            order = 2
                        )
                    )
                )
            )
        ),
        Course(
            id = "course-cs-foundations",
            title = "Computer Science Foundations",
            description = "Data structures, Big-O asymptotic analysis, algorithms, and recursive reasoning.",
            iconName = "psychology",
            order = 4,
            modules = listOf(
                Module(
                    id = "mod-cs-1",
                    courseId = "course-cs-foundations",
                    title = "Algorithms & Big-O Complexity",
                    description = "Evaluate time and space complexity of code.",
                    iconName = "speed",
                    order = 1,
                    lessons = listOf(
                        Lesson(
                            id = "cs-1-1",
                            moduleId = "mod-cs-1",
                            courseId = "course-cs-foundations",
                            title = "Introduction to Big-O Complexity",
                            objective = "Analyze how execution time scales as input size N grows toward infinity.",
                            estimatedMinutes = 8,
                            conceptsMarkdown = """
                                Big-O notation describes the worst-case upper bound of an algorithm's growth rate:
                                
                                * **O(1) Constant**: Array lookup `arr[0]`, hash map access.
                                * **O(log N) Logarithmic**: Binary search on sorted array.
                                * **O(N) Linear**: Single loop over array of size N.
                                * **O(N log N) Linearithmic**: Efficient sorting (MergeSort, QuickSort).
                                * **O(N^2) Quadratic**: Nested loops comparing all pairs.
                            """.trimIndent(),
                            codeExample = """
                                // O(1) - Constant Time
                                function getFirst(arr) {
                                  return arr[0];
                                }
                                
                                // O(N) - Linear Time
                                function findMax(arr) {
                                  let max = arr[0];
                                  for (let i = 1; i < arr.length; i++) {
                                    if (arr[i] > max) max = arr[i];
                                  }
                                  return max;
                                }
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "What is the time complexity of searching an unsorted array of length N?",
                                options = listOf("O(1)", "O(log N)", "O(N)", "O(N^2)"),
                                correctIndex = 2,
                                explanation = "In the worst case, you must inspect every element once from index 0 to N-1, giving O(N) linear time."
                            ),
                            practicePrompt = "Write an O(N) function `sumAll(arr)` that sums all numbers in an array. Test with `[10, 20, 30]`.",
                            practiceStarterCode = """
                                function sumAll(arr) {
                                  let s = 0;
                                  for (let i = 0; i < arr.length; i++) s += arr[i];
                                  return s;
                                }
                                console.log(sumAll([10, 20, 30]));
                            """.trimIndent(),
                            practiceExpectedOutput = "60",
                            topicTag = "Algorithms",
                            order = 1
                        ),
                        Lesson(
                            id = "cs-1-2",
                            moduleId = "mod-cs-1",
                            courseId = "course-cs-foundations",
                            title = "Recursion & Base Cases",
                            objective = "Solve problems by breaking them into smaller self-similar sub-problems.",
                            estimatedMinutes = 8,
                            conceptsMarkdown = """
                                A recursive function calls itself.
                                
                                Every recursive algorithm requires two components:
                                1. **Base Case**: The termination condition that stops recursion and returns a value without further calls.
                                2. **Recursive Step**: Reduces the problem size toward the base case.
                                
                                Missing the base case causes a Stack Overflow error!
                            """.trimIndent(),
                            codeExample = """
                                function factorial(n) {
                                  // Base case
                                  if (n <= 1) return 1;
                                  // Recursive step
                                  return n * factorial(n - 1);
                                }
                                console.log(factorial(5)); // 120
                            """.trimIndent(),
                            quickCheck = QuickCheck(
                                question = "What happens if a recursive function has no base case?",
                                options = listOf(
                                    "It returns 0 automatically",
                                    "Maximum call stack size exceeded (Stack Overflow)",
                                    "The compiler optimizes it to a while loop",
                                    "It returns undefined"
                                ),
                                correctIndex = 1,
                                explanation = "Without a base case, the function keeps pushing stack frames onto the call stack until memory is exhausted."
                            ),
                            practicePrompt = "Write a recursive function `countdown(n)` that returns an array `[n, n-1, ..., 1]`. Test with `countdown(3)`.",
                            practiceStarterCode = """
                                function countdown(n) {
                                  if (n <= 0) return [];
                                  return [n, ...countdown(n - 1)];
                                }
                                console.log(JSON.stringify(countdown(3)));
                            """.trimIndent(),
                            practiceExpectedOutput = "[3,2,1]",
                            topicTag = "Recursion",
                            order = 2
                        )
                    )
                )
            )
        )
    )
}
