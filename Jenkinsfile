
pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
    }

    options {
        skipDefaultCheckout(true)
    }

    stages {

        stage('Checkout Git') {
            steps {
                checkout scm
            }
        }

        stage('Check Environment') {
            steps {
                sh 'java -version'
                sh 'mvn -version'
                sh 'node -v'
                sh 'npm -v'
            }
        }

        stage('Build Backend') {
            steps {
                dir('backend') {
                    sh 'mvn -B clean compile'
                }
            }
        }

        stage('Build Frontend') {
            steps {
                dir('frontend') {
                    sh 'npm ci'
                    sh 'npm run build'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube-DevOps') {
                        sh '''
                            export SONAR_TOKEN="$SONAR_AUTH_TOKEN"
                            mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                            -Dsonar.projectKey=4actuariat_medaziz_bougcha \
                            -Dsonar.host.url="$SONAR_HOST_URL"
                        '''
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    script {
                        def result = waitForQualityGate()
                        if (result.status != 'OK') {
                            error("Quality Gate: ${result.status}")
                        }
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'Pipeline CI réussi'
        }
        failure {
            echo 'Pipeline CI échoué'
        }
    }
}
