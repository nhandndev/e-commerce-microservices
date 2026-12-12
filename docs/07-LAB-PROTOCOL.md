# Stage lesson template
Path `.lab/V1/M01/S01/` (use matching version/module/stage). Agent creates only current lab. Keep solution hidden until attempted; use numbered steps. A stage must have:
- LESSON.md: goal, prerequisites, prior state, problem, key terms EN/VN, theory recap or deep lesson, sequence/flow before vs after, why chosen and what not to do, file responsibilities, short example, 3 recall/interview questions.
- TASKS.md: ordered small tasks, commands with working directory and shell assumptions, expected observable outcomes, hints first, no hidden prerequisites. Include manual lab failure case when appropriate.
- CHANGES.md: exact target paths, create/modify/delete intent, existing symbol, explanation, dependencies and config changes, what stays unchanged. No edits outside scope.
- SOLUTION/: relative paths matching real targets, snippets or full small files clearly marked; PATCH.md for modifications with context; no secrets, no automatic apply. Include test examples. Don't copy whole upstream source.
- VERIFICATION.md: acceptance checks (FR/endpoint IDs), commands, sample requests/results, negative cases, cleanup, rollback hints. Clearly distinguish expected vs observed.
- REVIEW.md: created only after user implementation; actual git diff, test output summary, issue severity/path/cause/fix, retest, remaining risks. Never say passed if not run.

Example M14 resilience stage: explain Order→Product timeout first; task stop product locally, observe latency/errors, restore; add breaker configuration and wrapper in sample; demonstrate closed/open/half-open and 503 fallback (never fake stock success); verify via logs/metrics; ask why timeout differs from breaker. No next-stage Kafka work.

Progress `.lab/PROGRESS.md`: table Stage ID | state | prerequisite | baseline commit | user implementation commit | actual hours | verification evidence path | unresolved issue. Initial states PLANNED; transition LAB_READY/USER_IMPLEMENTED/VERIFIED/BLOCKED. No marking VERIFIED without learner confirmation and evidence. Keep decisions and revision log inside .lab. Review mode cannot fix source. Learner decides whether to use code sample after attempting task.
