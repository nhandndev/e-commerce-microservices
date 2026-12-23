# Backend CI baseline — run #2

**Observed on 2026-12-22.** [Backend CI run #2](https://github.com/nhandndev/e-commerce-microservices/actions/runs/51051883769) was triggered by a push to `main` for commit `346eb8eb417159c3b00a70f1fb000c14f85a7323`. GitHub reports the run as `completed / success`.

| Job | Observed result | What the committed workflow runs |
| --- | --- | --- |
| `backend-tests` | `completed / success`; `Setup Java 21` and `Run backend tests` steps succeeded | Temurin 21; `./mvnw --batch-mode clean test` in `backend/` |
| `docker-image-build` | `completed / success`; `Build Docker image` and `List Docker images` steps succeeded | Runs after `backend-tests` through `needs: backend-tests`; `docker build -t shopcore-backend:${{ github.sha }} ./backend` |

The test job completed at `12:00:50 UTC`; the image job started at `12:00:57 UTC`. Both jobs belong to the same run and commit. The workflow tags the image with that commit SHA **on the temporary GitHub runner**. This run does not publish an image to Docker Hub or ECR and does not deploy it.

This CI run confirms the Maven test command and Docker build steps succeeded on GitHub. The public GitHub API returned the step conclusions; it did not expose the raw run log without authentication (`/logs` returned HTTP 403). Therefore this report does not claim a test count or an image digest from that run.

Application startup and HTTP were checked separately with the local image on a temporary empty PostgreSQL database: Flyway applied 12 migrations, `/actuator/health` returned 200, and Product list returned 200. See [Docker image clean DB smoke](docker-image-clean-db-smoke.log). **The GitHub CI workflow does not currently start the image or perform HTTP smoke checks.**
