package com.example.content

import com.example.domain.model.*

object QuestsContent {

    val quests: List<Quest> = listOf(
        Quest(
            id = "quest-1",
            questNumber = 1,
            title = "First Code & Variables",
            topicTag = "Variables",
            objective = "Master variables, declarations, memory boxes, and string templates.",
            tasks = listOf(
                QuestTask("q1-t1", "Complete Lesson: What is a Variable?", "LESSON", "pf-1-1"),
                QuestTask("q1-t2", "Complete Lesson: Primitive Types & Numbers", "LESSON", "pf-1-2"),
                QuestTask("q1-t3", "Solve Challenge: Hoisting & Scope Prediction", "CHALLENGE", "ch-predict-1")
            ),
            xpReward = 120,
            requiredLevel = 1
        ),
        Quest(
            id = "quest-2",
            questNumber = 2,
            title = "Decision Control & Equality",
            topicTag = "Conditionals",
            objective = "Understand strict equality `===`, conditional branching, and truthiness.",
            tasks = listOf(
                QuestTask("q2-t1", "Complete Lesson: Strict Equality vs Loose Equality", "LESSON", "pf-2-1"),
                QuestTask("q2-t2", "Complete Lesson: Conditional Branching (if/else)", "LESSON", "pf-2-2"),
                QuestTask("q2-t3", "Solve Challenge: FizzBuzz Generator", "CHALLENGE", "ch-build-1")
            ),
            xpReward = 150,
            requiredLevel = 1
        ),
        Quest(
            id = "quest-3",
            questNumber = 3,
            title = "Loops & Iterations",
            topicTag = "Loops",
            objective = "Iterate through bounds, accumulate sums, and prevent off-by-one errors.",
            tasks = listOf(
                QuestTask("q3-t1", "Complete Lesson: The Classic For Loop", "LESSON", "pf-3-1"),
                QuestTask("q3-t2", "Solve Challenge: Fix Off-By-One Array Loop", "CHALLENGE", "ch-fix-2")
            ),
            xpReward = 140,
            requiredLevel = 2
        ),
        Quest(
            id = "quest-4",
            questNumber = 4,
            title = "Pure Functions & Reusability",
            topicTag = "Functions",
            objective = "Encapsulate logic with arguments, returns, and arrow expressions.",
            tasks = listOf(
                QuestTask("q4-t1", "Complete Lesson: Writing Pure Functions", "LESSON", "pf-4-1"),
                QuestTask("q4-t2", "Complete Lesson: Arrow Functions & Concise Syntax", "LESSON", "pf-4-2"),
                QuestTask("q4-t3", "Solve Challenge: Repair Discount Calculator", "CHALLENGE", "ch-fix-1"),
                QuestTask("q4-t4", "Build Mini-Project: Calculator Core Engine", "PROJECT", "proj-1")
            ),
            xpReward = 220,
            requiredLevel = 2
        ),
        Quest(
            id = "quest-5",
            questNumber = 5,
            title = "Array Mastery & Collections",
            topicTag = "Arrays",
            objective = "Store, access, mutate, and manipulate ordered lists.",
            tasks = listOf(
                QuestTask("q5-t1", "Complete Lesson: Array Fundamentals", "LESSON", "pf-5-1"),
                QuestTask("q5-t2", "Solve Challenge: Array Reference Equality", "CHALLENGE", "ch-predict-2"),
                QuestTask("q5-t3", "Solve Challenge: Unique Elements Deduplication", "CHALLENGE", "ch-build-2")
            ),
            xpReward = 180,
            requiredLevel = 3
        ),
        Quest(
            id = "quest-6",
            questNumber = 6,
            title = "Functional Array Methods",
            topicTag = "Array Methods",
            objective = "Transform data with map(), filter(), and reduce() pipelines.",
            tasks = listOf(
                QuestTask("q6-t1", "Complete Lesson: Transforming with Array.map()", "LESSON", "js-1-1"),
                QuestTask("q6-t2", "Complete Lesson: Filtering with Array.filter()", "LESSON", "js-1-2"),
                QuestTask("q6-t3", "Complete Lesson: Accumulating with Array.reduce()", "LESSON", "js-1-3"),
                QuestTask("q6-t4", "Solve Challenge: Array Chunking", "CHALLENGE", "ch-complete-2"),
                QuestTask("q6-t5", "Build Mini-Project: Offline To-Do State Manager", "PROJECT", "proj-2")
            ),
            xpReward = 280,
            requiredLevel = 3
        ),
        Quest(
            id = "quest-7",
            questNumber = 7,
            title = "Objects & Destructuring",
            topicTag = "Objects",
            objective = "Master key-value dictionaries, destructuring, and aggregation.",
            tasks = listOf(
                QuestTask("q7-t1", "Complete Lesson: Object Destructuring", "LESSON", "js-2-1"),
                QuestTask("q7-t2", "Solve Challenge: Word Frequency Counter", "CHALLENGE", "ch-build-3"),
                QuestTask("q7-t3", "Build Mini-Project: Expense Tracker", "PROJECT", "proj-4")
            ),
            xpReward = 260,
            requiredLevel = 4
        ),
        Quest(
            id = "quest-8",
            questNumber = 8,
            title = "Asynchronous JavaScript",
            topicTag = "Async JS",
            objective = "Harness Promises, async/await, and event loop priority queues.",
            tasks = listOf(
                QuestTask("q8-t1", "Complete Lesson: Understanding Promises", "LESSON", "js-3-1"),
                QuestTask("q8-t2", "Complete Lesson: Async / Await Syntax", "LESSON", "js-3-2"),
                QuestTask("q8-t3", "Solve Challenge: Debug Async Race Condition", "CHALLENGE", "ch-debug-1")
            ),
            xpReward = 240,
            requiredLevel = 4
        ),
        Quest(
            id = "quest-9",
            questNumber = 9,
            title = "Type Safety & Interfaces",
            topicTag = "Types",
            objective = "Write bulletproof code with interfaces, union types, and narrowing.",
            tasks = listOf(
                QuestTask("q9-t1", "Complete Lesson: Why TypeScript?", "LESSON", "ts-1-1"),
                QuestTask("q9-t2", "Complete Lesson: Union Types & Type Narrowing", "LESSON", "ts-1-2"),
                QuestTask("q9-t3", "Solve Challenge: TypeScript 'never' Type", "CHALLENGE", "ch-mc-2")
            ),
            xpReward = 220,
            requiredLevel = 5
        ),
        Quest(
            id = "quest-10",
            questNumber = 10,
            title = "Algorithms & Big-O Foundations",
            topicTag = "Algorithms",
            objective = "Analyze asymptotic complexity and master two-pointer & recursion techniques.",
            tasks = listOf(
                QuestTask("q10-t1", "Complete Lesson: Introduction to Big-O Complexity", "LESSON", "cs-1-1"),
                QuestTask("q10-t2", "Complete Lesson: Recursion & Base Cases", "LESSON", "cs-1-2"),
                QuestTask("q10-t3", "Solve Challenge: Two Sum (LeetCode Classic)", "CHALLENGE", "ch-build-4"),
                QuestTask("q10-t4", "Solve Challenge: Flatten Nested Array", "CHALLENGE", "ch-build-5")
            ),
            xpReward = 320,
            requiredLevel = 5
        )
    )
}
