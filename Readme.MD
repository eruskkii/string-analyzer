What it does and endpoints with examples.

How to run locally:

mvn spring-boot:run


Docker build and run.

No external env vars required for Stage 1.

Notes on error codes:

201 on create

409 if value already exists

400 for bad body or bad query param

422 reserved for future conflict checks in natural language parsing

404 when not found