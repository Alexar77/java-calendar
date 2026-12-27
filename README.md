# Java calendar

A desktop calendar that reads and writes standard iCalendar (`.ics`) files, so its events also open in other calendar programs.

Made by a team of three for the second object-oriented programming course at Harokopio University of Athens (winter 2023-24).

| Events and filters | Reminder |
|---|---|
| ![List of events](images/calendar4.png) | ![Reminder](images/calendar16.png) |

## What it does

- Opens an `.ics` file, or creates a new one.
- Shows appointments and tasks, filtered by day, week, month, past dates, tasks to do and overdue tasks.
- Adds appointments (with a duration) and tasks (with a due date and a "completed" box).
- Edits an event with a right click and saves it back to its file.
- Works with several calendar files at the same time.
- Shows a reminder when something starts or is due in the next five minutes.

## Built with

Java, Swing, Maven, [iCal4j](https://www.ical4j.org) for the files, JDatePicker, and the time library that the university gave us for the course.

## How to run

You need Java 17 or newer and Maven. Start the program from the project folder, so it finds its icons:

```bash
mvn package
java -jar target/ProjectForJava2-1.0.jar
```

Click the button in the window and choose `events.ics` to see an example.

Every event in the file needs a title, a description and an id, and every task also a status and a due date. The program does not open files where one of them is missing.

The original [guide in Greek](docs/guide.el.md) shows every window and explains every class.

## Changes since the coursework version

- A negative or zero duration was accepted, and after that the calendar file could not be opened again.
- Changing the duration of an event did not change what the program showed, and the next edit brought the old duration back.
- Editing an event deleted everything the program doesn't use, such as its location or its repeat rule.
- Events with `VALUE=DATE-TIME` in their date were silently skipped.
- Completed tasks still gave reminders.
- A title with only spaces failed without any message, and choosing a broken file closed the program.
- An error while saving could leave an empty or half-written file.
- The project builds with Java 17. Before, it needed Java 19.

## Tested

- 7 automatic tests, which run with `mvn package`. Four of them fail on the coursework version.
- The windows for adding and editing an event and the reminders were tested on Linux by a small program that clicks the buttons.

## Authors

Alex Aratos, Giannis Tsitas ([JohnyTs2021](https://github.com/JohnyTs2021)) and Christos Papoukas ([WOKiD](https://github.com/WOKiD)).
