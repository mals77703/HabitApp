pipeline {
    agent any

    options {
        disableConcurrentBuilds()
    }

    environment {
        JAVA_HOME = '/usr/lib/jvm/java-21-openjdk-amd64'
        PATH = "/usr/lib/jvm/java-21-openjdk-amd64/bin:${env.PATH}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Maven Build') {
            steps {
                sh 'mvn -B clean compile'
            }
        }
        stage('Unit Test') {
            steps {
                sh 'mvn -B package'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('sonarqube') {
                    sh 'mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=habit-tracker -Dsonar.projectName=habit-tracker'
                }
            }
        }
        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }
        stage('Docker Build') {
            steps {
                sh 'docker build -t mals77703/habit-tracker:latest .'
            }
        }
        stage('Image Versioning') {
            steps {
                sh 'docker tag mals77703/habit-tracker:latest mals77703/habit-tracker:$(git rev-parse --short=7 HEAD)'
            }
        }
        stage('Push Image') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'DH_USER', passwordVariable: 'DH_TOKEN')]) {
                    sh 'echo "$DH_TOKEN" | docker login -u "$DH_USER" --password-stdin'
                    sh 'docker push mals77703/habit-tracker:$(git rev-parse --short=7 HEAD)'
                }
            }
            post {
                always {
                    sh 'docker logout'
                }
            }
        }
        stage('Update Helm Configuration') {
            steps {
                sh '''
                    TAG=$(git rev-parse --short=7 HEAD)
                    sed -i "s/^  tag:.*/  tag: '$TAG'/" helm/habit-tracker/values.yaml
                '''
            }
        }
        stage('Commit Deployment Change') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'github-token', usernameVariable: 'GH_USER', passwordVariable: 'GH_TOKEN')]) {
                    sh '''
                        git config user.name "Jenkins"
                        git config user.email "jenkins@localhost"
                        git add helm/habit-tracker/values.yaml
                        git diff --cached --quiet || git commit -m "Deploy image $(git rev-parse --short=7 HEAD)"
                        git -c credential.helper='!f() { echo username=$GH_USER; echo password=$GH_TOKEN; }; f' push origin HEAD:main
                    '''
                }
            }
        }
    }
}
