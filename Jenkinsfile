pipeline {
    agent any

    parameters {
        choice(name: 'FITNESS_ENV', choices: ['dev', 'test'], description: 'Application environment')
    }

    tools {
        maven 'Maven-3.10.0'
    }

    environment {
        JAVA_HOME = 'C:/Program Files/Eclipse Adoptium/jdk-25.0.4.101-hotspot'
    }

    options {
        skipDefaultCheckout(true)
        timestamps()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                bat 'git rev-parse HEAD'
            }
        }

        stage('Build') {
            steps {
                bat 'mvn clean compile'
            }
        }

        stage('Static Analysis') {
            steps {
                bat 'mvn checkstyle:check'
            }
        }

        stage('Test') {
            steps {
                bat 'mvn test'
            }
        }

        stage('Package') {
            steps {
                bat 'mvn package -DskipTests'
            }
        }
        stage('Check configuration') {
            steps {
                bat '"%JAVA_HOME%\\bin\\java.exe" -Dfitness.config=config/%FITNESS_ENV%.properties -jar target/fitness-center-1.0-SNAPSHOT.jar --check-config'
            }
        }
        stage('Run fitness center') {
            steps {
                withCredentials([string(credentialsId: 'fitness-admin-demo', variable: 'FITNESS_ADMIN_TOKEN')]) {
                    bat '@"%JAVA_HOME%\\bin\\java.exe" -Dfitness.config=config/%FITNESS_ENV%.properties -jar target/fitness-center-1.0-SNAPSHOT.jar --admin-demo'
                }
            }
        }
    }
}
