# Habit Tracker: CI/CD with Jenkins, SonarQube, Docker, Helm and Argo CD

A Spring Boot (Java 21) habit tracker, built and deployed through a GitOps pipeline.

## Flow
GitHub -> Jenkins -> Maven build and test -> SonarQube and Quality Gate ->
Docker -> Docker Hub -> Helm values update -> Git -> Argo CD -> Kubernetes (k3s)

## Repository
| Path | Contents |
| --- | --- |
| `src/`, `pom.xml` | Application and unit tests |
| `Dockerfile`, `.dockerignore` | Multi-stage, non-root image |
| `Jenkinsfile` | CI pipeline |
| `helm/habit-tracker/` | Kubernetes configuration as a Helm chart |
| `argocd/application.yaml` | Argo CD application |

## Run locally
    mvn clean package
    java -jar target/habit-tracker.jar

## Setup
1. Jenkins credentials: `sonar-token`, `dockerhub`, `github-token`.
2. SonarQube server in Jenkins named `sonarqube`, with a webhook back to Jenkins.
3. Cluster secret:

       kubectl create namespace habit
       kubectl create secret generic habit-tracker-secret -n habit --from-literal=APP_SECRET=<value>

4. Deploy: `kubectl apply -f argocd/application.yaml`

## Links
- Application: http://localhost (runs on a local k3s cluster)
- Image: https://hub.docker.com/r/mals77703/habit-tracker
- SonarQube project: `habit-tracker` (local, http://localhost:9000)

## Rollback
Revert the deployment commit and push. Argo CD restores the previous version.

## Known limitation
Data is held in memory: each replica has its own data, and a restart clears it.
