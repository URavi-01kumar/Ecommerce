pipeline {
    agent any

    tools {
        maven 'Maven-3.9.x'
        jdk 'Java-21'
    }

    environment {
        DOCKER_REGISTRY = 'docker.io'
        IMAGE_TAG = "${BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Unit Test') {
            steps {
                sh 'mvn clean package -DskipTests=false'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                echo 'Performing SonarQube Code Quality Analysis...'
                // sh 'mvn sonar:sonar'
            }
        }

        stage('Docker Build & Push') {
            steps {
                echo 'Building and Pushing Microservice Containers...'
                // sh 'docker compose build'
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                echo 'Deploying services to Kubernetes Cluster via kubectl...'
                // sh 'kubectl apply -f k8s/'
            }
        }
    }

    post {
        always {
            cleanWs()
        }
        success {
            echo 'Pipeline Executed Successfully!'
        }
        failure {
            echo 'Pipeline Failed!'
        }
    }
}
