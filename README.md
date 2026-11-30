# Krillion Performance Tracker

A Java program that saves your daily Krillion results and shows which trivia categories you are weakest in.

## The Problem

Krillion is a daily trivia game with seven prompts, where rarer correct answers score more points. At the end of each dive the game shows that day's score, and how your score compares to others. I play this game every day and I wanted to know how I could improve, so I wanted to make a tool that keeps a history of my results and shows me trends in my performance and categories I could improve on.

## How It Works

![System diagram](docs/system-diagram.png)

When the program starts, it loads your saved results from a CSV file and shows a menu with three options.

1. Add a daily dive. Type the date, then all 7 results on one line, like geography:60. If something is wrong, it tells you what and asks again.
2. View past dives. See every dive you saved and its total.
3. View performance report. See your average score, best dive, streaks, scores by category and your 3 weakest categories.

## Tech Stack

- Java 17 or newer
- Java standard library only, so there is nothing extra to install
- A CSV file to store results
- Git, GitHub and draw.io

## Setup

1. Install Java 17 or newer.
2. Download the project and go into its folder:

```
git clone https://github.com/yaseminakbulut/krillion-performance-tracker.git
cd krillion-performance-tracker
```

3. Compile it:

```
javac -d out src/*.java
```

4. Run it with the sample data:

```
java -cp out KrillionTracker data/sample-results.csv
```

To start with your own empty data instead, run it without the file name:

```
java -cp out KrillionTracker
```

## Example

```
Choose an option: 1
Date of the dive (YYYY-MM-DD, blank for today): 2026-11-29
Enter 7 results as category:points, separated by spaces. Leave blank to cancel.
> geography:30 science:60 music:100 sports:0 food:85 history:10 literature:60
Saved your dive for 2026-11-29.
```

Part of the report for the sample data:

```
Average daily total: 239.6
Best dive: 2026-11-20 with 430 points

Weakest categories, worth practicing:
  1. sports (10.0 points per question)
  2. geography (11.5 points per question)
  3. history (18.8 points per question)
```

## Roadmap

- [x] Add a daily dive and save it
- [x] Show daily totals and the average
- [x] Show scores by category
- [x] Find the weakest categories
- [x] Streak counter (extra feature)
- [ ] Compare this week with last week
- [ ] Weekly summary

## Demo

Video walkthrough: 
