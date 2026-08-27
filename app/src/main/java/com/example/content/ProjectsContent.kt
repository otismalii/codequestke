package com.example.content

import com.example.domain.model.*

object ProjectsContent {

    val projects: List<Project> = listOf(
        Project(
            id = "proj-1",
            title = "Calculator Core Engine",
            description = "Build a robust arithmetic calculation engine that handles order of operations, decimal precision, and error states.",
            difficulty = Difficulty.BEGINNER,
            estimatedHours = "1.5 hours",
            objective = "Implement a stateful calculator engine with evaluate, add, subtract, multiply, divide, and clear operations.",
            requirements = listOf(
                "Support 4 basic operators: +, -, *, /",
                "Handle division by zero gracefully by returning 'Error'",
                "Maintain state of current input and history buffer",
                "Format floats up to 4 decimal places"
            ),
            starterStructure = """
                class Calculator {
                  constructor() {
                    this.currentValue = 0;
                  }
                  
                  compute(a, op, b) {
                    if (op === '+') return a + b;
                    if (op === '-') return a - b;
                    if (op === '*') return a * b;
                    if (op === '/') return b === 0 ? "Error" : a / b;
                    return 0;
                  }
                }
            """.trimIndent(),
            milestones = listOf(
                Milestone(
                    id = "m1",
                    title = "Basic Arithmetic",
                    description = "Implement addition, subtraction, multiplication, and division.",
                    hint = "Use conditional branches or a switch on operator string.",
                    validationSnippet = "new Calculator().compute(10, '+', 5) === 15"
                ),
                Milestone(
                    id = "m2",
                    title = "Division by Zero Guard",
                    description = "Ensure dividing any number by 0 returns 'Error'.",
                    hint = "Check if divisor b === 0 before dividing.",
                    validationSnippet = "new Calculator().compute(8, '/', 0) === 'Error'"
                )
            ),
            completionCriteria = "All arithmetic methods pass unit verification tests without uncaught exceptions.",
            hints = listOf(
                "Check for edge cases like negative numbers and float precision (0.1 + 0.2)."
            ),
            solutionStructure = """
                class Calculator {
                  compute(a, op, b) {
                    if (op === '+') return a + b;
                    if (op === '-') return a - b;
                    if (op === '*') return a * b;
                    if (op === '/') return b === 0 ? "Error" : a / b;
                    return 0;
                  }
                }
            """.trimIndent(),
            topicTag = "Functions",
            xpReward = 200
        ),
        Project(
            id = "proj-2",
            title = "Offline To-Do State Manager",
            description = "Build an in-memory task manager with CRUD operations, toggle completion, filtering (all/active/completed), and priority sorting.",
            difficulty = Difficulty.BEGINNER,
            estimatedHours = "2.0 hours",
            objective = "Manage collection of tasks using pure array transformations (map, filter, sort).",
            requirements = listOf(
                "Add task with unique ID, title, and priority (high, medium, low)",
                "Toggle completion status by task ID",
                "Delete task by ID",
                "Filter tasks by status: 'all', 'active', 'completed'",
                "Sort active tasks by priority"
            ),
            starterStructure = """
                class TodoManager {
                  constructor() {
                    this.tasks = [];
                  }
                  
                  addTask(title, priority = 'medium') {
                    const task = {
                      id: Date.now() + Math.random(),
                      title,
                      priority,
                      completed: false
                    };
                    this.tasks.push(task);
                    return task;
                  }
                  
                  toggleTask(id) {
                    const task = this.tasks.find(t => t.id === id);
                    if (task) task.completed = !task.completed;
                    return task;
                  }
                  
                  getFiltered(status) {
                    if (status === 'active') return this.tasks.filter(t => !t.completed);
                    if (status === 'completed') return this.tasks.filter(t => t.completed);
                    return this.tasks;
                  }
                }
            """.trimIndent(),
            milestones = listOf(
                Milestone(
                    id = "m1",
                    title = "Task Creation & ID generation",
                    description = "Allow adding tasks with default completed = false.",
                    hint = "Push task object to internal array.",
                    validationSnippet = "const m = new TodoManager(); m.addTask('Test'); m.tasks.length === 1"
                ),
                Milestone(
                    id = "m2",
                    title = "Filtering logic",
                    description = "Filter active and completed tasks cleanly.",
                    hint = "Use Array.prototype.filter().",
                    validationSnippet = "const m = new TodoManager(); const t = m.addTask('A'); m.toggleTask(t.id); m.getFiltered('completed').length === 1"
                )
            ),
            completionCriteria = "Task list supports seamless additions, deletions, toggles, and multi-mode filter views.",
            hints = listOf(
                "Use `find` to locate tasks by ID without mutating indices."
            ),
            solutionStructure = """
                class TodoManager {
                  constructor() { this.tasks = []; }
                  addTask(title, priority = 'medium') {
                    const task = { id: Date.now() + Math.random(), title, priority, completed: false };
                    this.tasks.push(task);
                    return task;
                  }
                  toggleTask(id) {
                    const task = this.tasks.find(t => t.id === id);
                    if (task) task.completed = !task.completed;
                    return task;
                  }
                  getFiltered(status) {
                    if (status === 'active') return this.tasks.filter(t => !t.completed);
                    if (status === 'completed') return this.tasks.filter(t => t.completed);
                    return this.tasks;
                  }
                }
            """.trimIndent(),
            topicTag = "Array Methods",
            xpReward = 250
        ),
        Project(
            id = "proj-3",
            title = "Interactive Quiz & Scoring Engine",
            description = "Build a dynamic quiz engine with question progression, score tracking, time limits, and streak multipliers.",
            difficulty = Difficulty.INTERMEDIATE,
            estimatedHours = "2.5 hours",
            objective = "Manage question queues, validate user answers, calculate accuracy percentages, and award bonus XP.",
            requirements = listOf(
                "Track current question index and total score",
                "Support multiple choice and true/false questions",
                "Apply a streak multiplier (e.g. 1.2x score on 3+ consecutive correct)",
                "Generate final report with accuracy percentage"
            ),
            starterStructure = """
                class QuizEngine {
                  constructor(questions) {
                    this.questions = questions;
                    this.currentIndex = 0;
                    this.score = 0;
                    this.streak = 0;
                  }
                  
                  submitAnswer(selectedIndex) {
                    const current = this.questions[this.currentIndex];
                    const isCorrect = current.correctIndex === selectedIndex;
                    if (isCorrect) {
                      this.streak++;
                      const multiplier = this.streak >= 3 ? 1.5 : 1.0;
                      this.score += Math.round(100 * multiplier);
                    } else {
                      this.streak = 0;
                    }
                    this.currentIndex++;
                    return { isCorrect, score: this.score, isFinished: this.currentIndex >= this.questions.length };
                  }
                }
            """.trimIndent(),
            milestones = listOf(
                Milestone(
                    id = "m1",
                    title = "Answer Validation",
                    description = "Verify user index matches question's correct index.",
                    hint = "Compare `question.correctIndex === selectedIndex`.",
                    validationSnippet = "new QuizEngine([{correctIndex: 1}]).submitAnswer(1).isCorrect === true"
                )
            ),
            completionCriteria = "Quiz engine computes accurate scores, streak bonuses, and end-of-game summary reports.",
            hints = listOf(
                "Ensure `currentIndex` increments and `isFinished` triggers when queue is exhausted."
            ),
            solutionStructure = "// Complete Quiz Engine",
            topicTag = "Conditionals",
            xpReward = 300
        ),
        Project(
            id = "proj-4",
            title = "Expense Tracker & Category Aggregator",
            description = "Develop an offline budget analyzer that tallies expenses, categorizes spending, and finds top expense categories.",
            difficulty = Difficulty.INTERMEDIATE,
            estimatedHours = "2.5 hours",
            objective = "Master object aggregation and array reduce for real-world financial calculations.",
            requirements = listOf(
                "Record expenses with amount, category ('food', 'transport', 'tech'), date",
                "Calculate total spent across all transactions",
                "Aggregate spending grouped by category",
                "Find the highest expense category"
            ),
            starterStructure = """
                class ExpenseTracker {
                  constructor() {
                    this.expenses = [];
                  }
                  
                  add(amount, category) {
                    this.expenses.push({ amount, category, date: Date.now() });
                  }
                  
                  getTotal() {
                    return this.expenses.reduce((sum, e) => sum + e.amount, 0);
                  }
                  
                  getByCategory() {
                    return this.expenses.reduce((acc, e) => {
                      acc[e.category] = (acc[e.category] || 0) + e.amount;
                      return acc;
                    }, {});
                  }
                }
            """.trimIndent(),
            milestones = listOf(
                Milestone(
                    id = "m1",
                    title = "Category Breakdown",
                    description = "Group sums by category key.",
                    hint = "Use reduce to tally amounts onto an object dictionary.",
                    validationSnippet = "const t = new ExpenseTracker(); t.add(10, 'food'); t.add(20, 'food'); t.getByCategory()['food'] === 30"
                )
            ),
            completionCriteria = "Calculates total expenditure and categorized breakdown accurately.",
            hints = listOf(
                "Initialize reducer with `{}`."
            ),
            solutionStructure = "// Expense Tracker complete structure",
            topicTag = "Objects",
            xpReward = 320
        ),
        Project(
            id = "proj-5",
            title = "Lightweight Markdown Parser",
            description = "Build a regex-based offline parser that converts Markdown headers (#), bold (**), italic (*), code blocks (```), and links into clean HTML.",
            difficulty = Difficulty.ADVANCED,
            estimatedHours = "3.0 hours",
            objective = "Use regular expressions and string replacement to generate sanitized HTML markup.",
            requirements = listOf(
                "Convert `# Heading` to `<h1>Heading</h1>`",
                "Convert `**bold**` to `<strong>bold</strong>`",
                "Convert `*italic*` to `<em>italic</em>`",
                "Convert `` `code` `` to `<code>code</code>`"
            ),
            starterStructure = """
                function parseMarkdown(md) {
                  return md
                    .replace(/^# (.*$)/gim, '<h1>$1</h1>')
                    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
                    .replace(/\*(.*?)\*/g, '<em>$1</em>')
                    .replace(/`(.*?)`/g, '<code>$1</code>');
                }
            """.trimIndent(),
            milestones = listOf(
                Milestone(
                    id = "m1",
                    title = "Bold & Header parsing",
                    description = "Replace Markdown tokens with matching HTML tags.",
                    hint = "Use regex capture groups `$1` in String.prototype.replace.",
                    validationSnippet = "parseMarkdown('# Title') === '<h1>Title</h1>'"
                )
            ),
            completionCriteria = "Converts core markdown elements into valid HTML output.",
            hints = listOf(
                "Use non-greedy matchers `(.*?)` to avoid over-matching multiple bold blocks."
            ),
            solutionStructure = "// Complete Markdown Parser",
            topicTag = "Functions",
            xpReward = 350
        )
    )
}
