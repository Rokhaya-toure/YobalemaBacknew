pipeline {
    agent any
    environment {
        IMAGE = 'rokhayatoure/yobalema-backend:latest'
    }
    stages {
        stage('Compiler') {
            steps {
                bat 'mvn clean package -DskipTests'
            }
        }
        stage('Publier image') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'U', passwordVariable: 'P')]) {
                    bat 'mvn compile com.google.cloud.tools:jib-maven-plugin:3.4.6:build -Dimage=%IMAGE% -Djib.to.auth.username=%U% -Djib.to.auth.password=%P%'
                }
            }
        }
        stage('Deployer') {
            steps {
                withCredentials([string(credentialsId: 'render-hook', variable: 'HOOK')]) {
                    bat 'curl -f -X POST "%HOOK%"'
                }
            }
        }
    }
}