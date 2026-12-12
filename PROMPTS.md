# Prompt sử dụng với Agent
## BOOTSTRAP (chạy một lần)
```text
Read START-HERE.md, AGENTS.md and .lab/document/remake/INDEX.md. Inspect .originalProject read-only; record exact commit, license, modules, controllers, DTOs, entities, migrations, messaging, security, tests, compose and workflows. Use hoangtien2k3/ecommerce-microservices at the pinned commit. Compare against the remake roadmap and Shopcore baseline by requirement, source path and symbol. Separate verified facts from proposed design. Generate .lab/bootstrap/REPO-ANALYSIS.md, MAPPING.md, DOC-REVIEW.md, DECISIONS.md and .lab/PROGRESS.md. Identify missing API contracts, contradictory requirements, dependency compatibility, scope and stage ordering. Propose changes as markdown in .lab/bootstrap only; do not alter approved docs or any application files. If upstream missing, stop and report. Do not create code or start stage M01.S01. Stop for approval.
```
## STAGE
```text
Read AGENTS.md, .lab/document/remake/INDEX.md and .lab/PROGRESS.md. Prepare only Mxx.Syy from the remake module-stage-task index. Inspect my current source and diff, verify prerequisites. Generate the stage lesson, tasks, change manifest and verification guide inside .lab only. Give each Task a lowercase material/ folder with its DTOs, code snippets, fixtures or configs as needed, and keep worked solutions under material/solution/. Teach in Vietnamese with English keywords; V1 quick recap, V2/V3 detailed first-principles explanation and failure lab. Do not edit main source, configs or docs. Stop after LAB_READY.
```
## REVIEW
```text
Review my implementation of Mxx.Syy against its acceptance criteria and approved contracts. Read git diff and relevant files. Do not modify main source. Run only safe local build/tests if I authorize; record actual output and failures. Give severity, file/line, cause, fix suggestion and retest steps. Put review in the stage folder. Mark VERIFIED only when evidence passes and I confirm. Do not start next stage.
```
## HINT / RETRY / DOC CHANGE
`Give me a hint for the current task without showing the full solution.`
`Re-explain the current stage flow from entrypoint to storage, with a small example. No edits.`
`Propose a contract change in .lab/decisions; list impacted endpoints, schema, tests, stages and migration. Wait for approval.`
