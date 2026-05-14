# Mock API Structure - Grama Suvidha Portal

This document describes the local JSON "Mock API" used by the app.

## File Location

- `app/src/main/assets/mock_projects.json`

## Top-level Structure

```json
{
  "projects": [ /* array of Project */ ]
}
```

## Project Object

```json
{
  "id": "p1",
  "name": {
    "en": "Main Road Repair",
    "kn": "ಮುಖ್ಯ ರಸ್ತೆಯ ದುರಸ್ತಿ"
  },
  "budget": 2500000,
  "expectedCompletionDate": "2026-12-15",
  "progressPercent": 50,
  "statusText": "In progress",
  "images": {
    "before": "before_p1.jpg",
    "after": "after_p1.jpg"
  },
  "updates": [
    {
      "timestamp": "2026-04-01",
      "message": "Work started at Phase 1"
    }
  ]
}
```

### Field Description

- `id` (String): Unique project id.
- `name.en` (String): Project name in English.
- `name.kn` (String): Project name in Kannada.
- `budget` (Number): Sanctioned amount in rupees.
- `expectedCompletionDate` (String): Date in `yyyy-MM-dd` format.
- `progressPercent` (Number): 0–100, used directly to drive the progress bar.
- `statusText` (String): Short human-readable status.
- `images.before` (String): Local image identifier for "before" state.
- `images.after` (String): Local image identifier for "after" state.
- `updates` (Array of objects):
  - `timestamp` (String): Date of the update (`yyyy-MM-dd`).
  - `message` (String): Status message to show in the project detail timeline.

