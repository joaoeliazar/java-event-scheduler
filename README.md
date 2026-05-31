# Java Event Scheduler

A console-based event scheduling application built in Java that supports timezone-aware scheduling and time tracking.

## Features

- Add events with date, time, timezone, and duration
- Display all events in multiple date formats
- Show time remaining until any event
- Convert event times to different timezones
- Find upcoming events within a specified number of days

## How to Run

**Compile:**

```
javac Event.java EventScheduler.java
```

**Run:**

```
java EventScheduler
```

## Menu Options

| Option | Description |
|--------|-------------|
| `1` | Add a new event |
| `2` | Display all events |
| `3` | Show time until an event |
| `4` | Convert event time to a different timezone |
| `5` | Find upcoming events within N days |
| `6` | Exit |

## Technologies

- Java SE (java.time, java.util)
