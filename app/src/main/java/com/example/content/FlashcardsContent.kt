package com.example.content

import com.example.domain.model.AnalogyFlashcard
import com.example.domain.model.Difficulty

object FlashcardsContent {

    val flashcards: List<AnalogyFlashcard> = listOf(
        AnalogyFlashcard(
            id = "flash-variables",
            conceptName = "Variables",
            category = "Basics",
            analogyTitle = "The Labeled Toy Box",
            quickHook = "A variable is like sticking a name tag onto a toy box so you can find and swap what's inside anytime!",
            analogyStory = "Imagine you have a big wooden toy box. You stick a sticker on the front that says 'playerScore'. Inside, you place 10 shiny marbles. Whenever you score again, you open the box, take out the old number, and put in 15 marbles. The label stays the same, but the treasure inside changes!",
            codeExplanation = "In code, variables give names to values stored in computer memory. 'let' means you can swap the contents, while 'const' means the box is locked with a key!",
            codeSnippet = """
                let playerScore = 10;
                playerScore = 15; // Swapped what's in the box!
                
                const playerName = "PixelHero"; // Locked name tag
            """.trimIndent(),
            funFact = "Computers have billions of tiny memory boxes, but variable names let humans talk to them like friends!",
            iconName = "inventory_2",
            imageDrawableResName = "img_analogy_variables_1787773742635",
            difficulty = Difficulty.BEGINNER,
            xpReward = 20
        ),
        AnalogyFlashcard(
            id = "flash-conditionals",
            conceptName = "If / Else Conditionals",
            category = "Control Flow",
            analogyTitle = "The Weather Outfit Decision",
            quickHook = "Conditionals are like checking the window: IF it's raining wear boots, ELSE wear sneakers!",
            analogyStory = "Every morning before running outside to play, you look out the window. IF it is raining cats and dogs, you grab your bright yellow raincoat and boots. ELSE IF it is snowy, you grab a winter coat. ELSE, you just wear your coolest t-shirt! Your computer makes decisions in the exact same smart way.",
            codeExplanation = "An 'if' statement tests whether a condition is true. If it is, the computer runs that specific block of instructions; otherwise, it jumps to the 'else' block.",
            codeSnippet = """
                let isRaining = true;
                
                if (isRaining) {
                    console.log("Grab raincoat and splash in puddles! 🌧️");
                } else {
                    console.log("Put on sunglasses and play outside! ☀️");
                }
            """.trimIndent(),
            funFact = "Video games use millions of 'if' statements every second to check if you jumped, touched a coin, or beat the boss!",
            iconName = "alt_route",
            imageDrawableResName = "img_analogy_conditionals_1787773793246",
            difficulty = Difficulty.BEGINNER,
            xpReward = 20
        ),
        AnalogyFlashcard(
            id = "flash-loops",
            conceptName = "Loops (For & While)",
            category = "Control Flow",
            analogyTitle = "The Dance Routine & Roller Coaster",
            quickHook = "A loop is like repeating your favorite dance move 5 times without having to say it over and over!",
            analogyStory = "Imagine your dance teacher says: 'Do 3 jumping jacks!' You don't need them to say 'Jump! Jump! Jump!' individually—you just count 1, 2, 3 in your head until you reach 3 and stop. Loops let your computer repeat tasks millions of times tirelessly without repeating lines of code.",
            codeExplanation = "A 'for' loop has a start count, a finish condition, and a step. It runs the code inside until the condition is met.",
            codeSnippet = """
                // Jump 3 times!
                for (let count = 1; count <= 3; count++) {
                    console.log("Jump #" + count + "! ⭐");
                }
            """.trimIndent(),
            funFact = "A computer can loop and do 100,000 math problems in less time than it takes you to blink your eye!",
            iconName = "repeat",
            imageDrawableResName = "img_analogy_loops_1787773757893",
            difficulty = Difficulty.BEGINNER,
            xpReward = 20
        ),
        AnalogyFlashcard(
            id = "flash-functions",
            conceptName = "Functions",
            category = "Functions",
            analogyTitle = "The Magical Recipe Spell Book",
            quickHook = "A function is a magic recipe: give it ingredients (inputs), say the magic word (call it), and get a delicious treat (output)!",
            analogyStory = "Think of a smoothie blender recipe named 'makeSmoothie'. You give it bananas and milk (the ingredients / parameters). The blender pushes the button, chops them up, and pours out a yummy smoothie (the return value). Once you write the recipe, you can make 100 smoothies anytime just by calling its name!",
            codeExplanation = "Functions bundle a set of reusable instructions together under a name. They accept input arguments and return an output result.",
            codeSnippet = """
                function makeSmoothie(fruit, liquid) {
                    return "Delicious " + fruit + " blended with " + liquid + "! 🥤";
                }
                
                let myDrink = makeSmoothie("Strawberry", "Milk");
                console.log(myDrink);
            """.trimIndent(),
            funFact = "Professional games like Minecraft are made of thousands of tiny functions working together like musical instruments!",
            iconName = "auto_fix_high",
            imageDrawableResName = "img_analogy_functions_1787773774810",
            difficulty = Difficulty.BEGINNER,
            xpReward = 20
        ),
        AnalogyFlashcard(
            id = "flash-arrays",
            conceptName = "Arrays & Lists",
            category = "Data Structures",
            analogyTitle = "The Numbered Toy Train Cars",
            quickHook = "An array is like a long toy train where each car holds an item, numbered starting from 0!",
            analogyStory = "Imagine a colorful toy train chugging on a track. The very first carriage (car #0) holds a Teddy Bear. Carriage #1 holds a Toy Car. Carriage #2 holds a Dinosaur. In programmer land, we always start counting train cars from zero!",
            codeExplanation = "Arrays store ordered collections of items. You access items using brackets and index numbers: `train[0]` gets the first item.",
            codeSnippet = """
                let toyTrain = ["Teddy Bear", "Toy Car", "Dinosaur"];
                
                console.log(toyTrain[0]); // "Teddy Bear"
                console.log(toyTrain.length); // 3 cars total!
            """.trimIndent(),
            funFact = "Why do programmers start counting at 0? Because index 0 represents zero distance from the starting line of memory!",
            iconName = "view_stream",
            imageDrawableResName = null,
            difficulty = Difficulty.BEGINNER,
            xpReward = 20
        ),
        AnalogyFlashcard(
            id = "flash-objects",
            conceptName = "Objects & Dictionaries",
            category = "Data Structures",
            analogyTitle = "The Superhero Identity Card",
            quickHook = "An object is like a backpack with labeled pockets: key 'heroName' has 'Sparky', key 'power' has 'Lightning'!",
            analogyStory = "Think of your school backpack or a Superhero ID card. It has labeled slots: Name: Captain Code, Superpower: Laser Eyes, Level: 99, IsFriendly: true. Unlike a train where items are numbered, in an object, every item has its own unique label (a key).",
            codeExplanation = "Objects hold key-value pairs. You access values using dot notation like `hero.power` or bracket notation `hero['power']`.",
            codeSnippet = """
                let hero = {
                    name: "Captain Code",
                    power: "Laser Spark",
                    health: 100,
                    isReady: true
                };
                
                console.log(hero.name + " casts " + hero.power + "!");
            """.trimIndent(),
            funFact = "Almost everything in JavaScript—and in web browsers—is an object under the hood!",
            iconName = "badge",
            imageDrawableResName = null,
            difficulty = Difficulty.BEGINNER,
            xpReward = 20
        ),
        AnalogyFlashcard(
            id = "flash-classes",
            conceptName = "Classes & Instances",
            category = "OOP",
            analogyTitle = "The Cookie Cutter & Fresh Cookies",
            quickHook = "A class is the cookie cutter shape; an object instance is the yummy cookie baked from it!",
            analogyStory = "If you want to bake 50 star-shaped cookies with sprinkles, you don't draw each star from scratch. You take ONE star cookie cutter (the Class) and press it into the dough. Each cookie you bake (the Object) has the same shape, but you can put blue sprinkles on one and chocolate on another!",
            codeExplanation = "A Class is a blueprint that defines properties and methods. Using 'new Cookie()' creates a unique concrete instance of that class.",
            codeSnippet = """
                class RobotCompanion {
                    constructor(name, color) {
                        this.name = name;
                        this.color = color;
                    }
                    beep() {
                        return this.name + " says: BEEP BOOP! 🤖";
                    }
                }
                
                let bot1 = new RobotCompanion("Gizmo", "Blue");
                console.log(bot1.beep());
            """.trimIndent(),
            funFact = "In 3D games, a single 'Monster' class blueprint is used to spawn thousands of unique enemy creatures in the world!",
            iconName = "category",
            imageDrawableResName = null,
            difficulty = Difficulty.INTERMEDIATE,
            xpReward = 25
        ),
        AnalogyFlashcard(
            id = "flash-debugging",
            conceptName = "Debugging",
            category = "Engineering",
            analogyTitle = "The Code Detective with a Magnifying Glass",
            quickHook = "Debugging is being a friendly detective solving a mystery when something doesn't happen quite as expected!",
            analogyStory = "If you build a LEGO spaceship and a wing keeps falling off, you don't throw away the whole ship! You inspect the loose brick, find which piece was upside down, and click it into place. Bugs are not mistakes to be sad about—they are fun puzzles waiting for you to solve!",
            codeExplanation = "Debugging means reading error messages (the detective clues), checking variable values with console.log, and fixing logic issues step by step.",
            codeSnippet = """
                let totalCookies = 5;
                let eatenCookies = 2;
                
                // Bug fix: minus instead of plus!
                let remaining = totalCookies - eatenCookies; 
                console.log("Cookies left: " + remaining); // 3!
            """.trimIndent(),
            funFact = "The word 'bug' became famous in 1947 when computer pioneer Grace Hopper found an actual real moth stuck inside a computer relay!",
            iconName = "pest_control",
            imageDrawableResName = null,
            difficulty = Difficulty.BEGINNER,
            xpReward = 20
        ),
        AnalogyFlashcard(
            id = "flash-booleans",
            conceptName = "Booleans & Logic",
            category = "Basics",
            analogyTitle = "The Bedroom Light Switch",
            quickHook = "Booleans are like a light switch: it can ONLY be ON (true) or OFF (false)—no in-betweens!",
            analogyStory = "Flip the switch UP, and the room glows bright (true). Flip the switch DOWN, and it's nighttime (false). A Boolean is the simplest piece of data in the whole universe because it only ever has two possible answers: Yes (true) or No (false).",
            codeExplanation = "Booleans represent truth values (`true` or `false`). They power every decision and comparison in software.",
            codeSnippet = """
                let isGamePaused = false;
                let hasGoldenKey = true;
                
                if (hasGoldenKey && !isGamePaused) {
                    console.log("Unlock secret castle door! 🏰");
                }
            """.trimIndent(),
            funFact = "Every computer chip is made of microscopic transistors that act like light switches turning ON and OFF millions of times a second!",
            iconName = "toggle_on",
            imageDrawableResName = null,
            difficulty = Difficulty.BEGINNER,
            xpReward = 20
        ),
        AnalogyFlashcard(
            id = "flash-return-values",
            conceptName = "Return Values",
            category = "Functions",
            analogyTitle = "The Snack Vending Machine",
            quickHook = "The return value is like the snack falling into the tray after you press the button!",
            analogyStory = "You walk up to a vending machine, put in a dollar coin, and press button 'B4'. The machine spins the spiral inside, drops a pack of fruit gummies into the slot, and YOU reach in and take it home. The fruit gummies are the RETURN value of the machine's action!",
            codeExplanation = "When a function finishes running, the `return` statement hands a final piece of data back to wherever the function was called.",
            codeSnippet = """
                function getSecretCode(agentNumber) {
                    let code = agentNumber * 7 + 42;
                    return code; // Drops code into the tray!
                }
                
                let mySecret = getSecretCode(5); // mySecret is now 77
            """.trimIndent(),
            funFact = "If a function doesn't have a return statement, it silently returns `undefined` (like pressing a button on an empty machine)!",
            iconName = "output",
            imageDrawableResName = null,
            difficulty = Difficulty.INTERMEDIATE,
            xpReward = 25
        ),
        AnalogyFlashcard(
            id = "flash-recursion",
            conceptName = "Recursion",
            category = "Control Flow",
            analogyTitle = "The Russian Nesting Dolls (Matryoshka)",
            quickHook = "Recursion is a wooden nesting doll that opens up to reveal a smaller doll, until you reach the baby doll at the center!",
            analogyStory = "Open the giant wooden doll: inside is a medium doll. Open the medium doll: inside is a tiny doll. Open the tiny doll: inside is a solid golden baby doll that doesn't open anymore (the Base Case!). Recursion is simply a function that calls a smaller version of itself until it reaches the base case.",
            codeExplanation = "A recursive function calls itself with a simpler input until it hits a base condition to avoid looping forever.",
            codeSnippet = """
                function countdown(dollSize) {
                    if (dollSize <= 1) {
                        console.log("Tiny Baby Doll found! 🪆");
                        return;
                    }
                    console.log("Opened doll size " + dollSize);
                    countdown(dollSize - 1); // Calls itself with smaller doll!
                }
                
                countdown(3);
            """.trimIndent(),
            funFact = "Recursion is how navigation apps search through branching roads to find the fastest way home!",
            iconName = "all_inclusive",
            imageDrawableResName = null,
            difficulty = Difficulty.ADVANCED,
            xpReward = 30
        ),
        AnalogyFlashcard(
            id = "flash-events",
            conceptName = "Events & Listeners",
            category = "Engineering",
            analogyTitle = "The Doorbell & Dog Barking",
            quickHook = "An event listener is like a friendly pup snoozing by the door until the 'Ding-Dong' bell rings!",
            analogyStory = "Your pup is resting peacefully on the rug. When a friend presses the doorbell (an Event occurs), the pup immediately jumps up, wags their tail, and runs to say hello (the Event Handler responds). Computers wait for clicks and taps in the exact same friendly way.",
            codeExplanation = "An event listener waits in the background for a specific user action (like a button click) and triggers a callback function when it happens.",
            codeSnippet = """
                // Button listens for the 'click' event
                button.addEventListener("click", () => {
                    console.log("Doorbell rang! Welcoming user! 🐕");
                });
            """.trimIndent(),
            funFact = "Touchscreens detect the tiny electrical charge from your fingertips to create 'touch' events in milliseconds!",
            iconName = "notifications_active",
            imageDrawableResName = null,
            difficulty = Difficulty.BEGINNER,
            xpReward = 20
        )
    )
}
