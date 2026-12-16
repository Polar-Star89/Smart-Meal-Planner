# Smart Meal Planner

A Java Swing desktop app that tracks your ingredients, stores recipes, and shows which dishes you can cook with what you have.

![Planner tab](docs/planner.png)

## Features

| Tab | What it does |
|---|---|
| Inventory | Add, increase and delete ingredients (name, quantity, unit) |
| Recipes | Create and edit recipes with calories and required ingredients |
| Planner | Find makeable recipes, then cook one to deduct its ingredients |
| Statistics | See total calories cooked and how often each recipe was made |

Data is saved with Java serialization when you close the app, and sample data is generated on first run.

## Project structure

```
smartmealplanner/
├── main/    entry point
├── model/   AppState, Ingredient, Recipe
├── logic/   inventory, recipe matching, storage
└── ui/      Swing panels and main window
```

## Run

Requires JDK 10 or later. From the repository root:

```bash
javac -d out smartmealplanner/*/*.java
java -cp out smartmealplanner.main.SmartMealPlanner
```

## About

Final project for course X436.2, by Pengju Tao. The background photo is my own.
