# ReviseMate Manual Testing Checklist

This document provides manual testing guidelines for the
Progress Tracker and Settings modules of ReviseMate.

## 1. Progress Tracker Testing

| Test Case | Expected Result |
|-----------|-----------------|
| Open Progress Tracker | Progress dashboard should display successfully |
| View overall progress | Correct completion percentage should be displayed |
| View completed topics | Completed topic count should be displayed correctly |
| View in-progress topics | In-progress topic count should be displayed correctly |
| View pending topics | Pending topic count should be displayed correctly |
| View subject-wise progress | Progress should be displayed for each subject |
| View progress with no data | Appropriate empty-state message should appear |
| Change topic status | Progress should update accordingly |

## 2. Settings Testing

| Test Case | Expected Result |
|-----------|-----------------|
| Open Settings | Settings page should display successfully |
| Enable dark mode | Application theme should change to dark mode |
| Enable light mode | Application theme should change to light mode |
| Restart application | Previously selected theme should be restored |
| Open clear-data confirmation | Confirmation dialog should appear |
| Cancel data clearing | Existing study data should remain unchanged |
| Confirm data clearing | Study data should be removed |
| View About section | Application information should be displayed |

## 3. Test Execution Record

| Test Case | Status | Remarks |
|-----------|--------|---------|
| Progress Tracker | Not tested | |
| Theme switching | Not tested | |
| Theme persistence | Not tested | |
| Data clearing | Not tested | |
| About section | Not tested | |

## 4. Contribution Guidelines

- Perform testing before merging new features.
- Record actual test results accurately.
- Report unexpected behaviour through GitHub Issues.
- Do not mark tests as passed unless they have been executed.