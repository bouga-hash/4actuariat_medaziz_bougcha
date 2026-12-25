
pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
    }

    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
    }

    environment {
        BACKEND_IMAGE = 'bouga003/medazizbougcha_4actuariat_gestionprojets-backend'
        FRONTEND_IMAGE = 'bouga003/medazizbougcha_4actuariat_gestionprojets-frontend'
        IMAGE_TAG = "build-${BUILD_NUMBER}"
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
                sh 'docker version'
                sh 'kubectl version --client'
            }
        }

        stage('Build and Test Backend') {
            steps {
                dir('backend') {
                    withCredentials([
                        usernamePassword(
                            credentialsId: 'mysql-ci',
                            usernameVariable: 'SPRING_DATASOURCE_USERNAME',
                            passwordVariable: 'SPRING_DATASOURCE_PASSWORD'
                        )
                    ]) {
                        withEnv([
                            'SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3307/gestion_projets_test'
                        ]) {
                            sh 'mvn -B clean package'
                        }
                    }
                }
            }

            post {
                always {
                    junit testResults: 'backend/target/surefire-reports/*.xml',
                          allowEmptyResults: true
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
                            set +x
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

        stage('Docker Build') {
            steps {
                sh '''
                    docker build -t "$BACKEND_IMAGE:$IMAGE_TAG" backend
                    docker build -t "$FRONTEND_IMAGE:$IMAGE_TAG" frontend
                '''
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-devops',
                        usernameVariable: 'DOCKERHUB_USERNAME',
                        passwordVariable: 'DOCKERHUB_TOKEN'
                    )
                ]) {
                    sh '''
                        set +x
                        set -eu

                        export DOCKER_CONFIG="$(mktemp -d)"
                        trap 'rm -rf "$DOCKER_CONFIG"' EXIT

                        printf '%s' "$DOCKERHUB_TOKEN" |
                        docker login --username "$DOCKERHUB_USERNAME" --password-stdin

                        docker push "$BACKEND_IMAGE:$IMAGE_TAG"
                        docker push "$FRONTEND_IMAGE:$IMAGE_TAG"
                    '''
                }
            }
        }

        stage('Deploy Kubernetes') {
            steps {
                withEnv([
                    'KUBECONFIG=/var/lib/jenkins/.kube/gestion-projets.yaml'
                ]) {
                    sh '''
                        set -eu

                        kubectl set image \
                          deployment/gestion-projets-backend \
                          backend="$BACKEND_IMAGE:$IMAGE_TAG" \
                          -n gestion-projets

                        kubectl rollout status \
                          deployment/gestion-projets-backend \
                          -n gestion-projets --timeout=20m

                        kubectl set image \
                          deployment/gestion-projets-frontend \
                          frontend="$FRONTEND_IMAGE:$IMAGE_TAG" \
                          -n gestion-projets

                        kubectl rollout status \
                          deployment/gestion-projets-frontend \
                          -n gestion-projets --timeout=19m
                    '''
                }
            }
        }

        stage('Verify Deployment') {
            steps {
                withEnv([
                    'KUBECONFIG=/var/lib/jenkins/.kube/gestion-projets.yaml'
                ]) {
                    sh '''
                        kubectl get deployments -n gestion-projets
                        kubectl get pods -n gestion-projets
                        kubectl get services -n gestion-projets
                    '''
                }
            }
        }
    }

        
	    post {
        success {
            echo 'Pipeline CI/CD réussi'
            echo "Images publiées : ${IMAGE_TAG}"
            echo 'Déploiement Kubernetes réussi'
        }

        failure {
            echo 'Pipeline CI/CD échoué'
            echo 'Consulter les logs Jenkins'
        }

        cleanup {
            script {
                def status = currentBuild.currentResult

                try {
                    emailext(
                        to: 'mohamedaziz.bougacha@esen.tn',
                        subject: "[Jenkins] ${status} - ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                        mimeType: 'text/plain',
                        body: """
Projet : ${env.JOB_NAME}
Build : #${env.BUILD_NUMBER}
Statut : ${status}
Durée : ${currentBuild.durationString}
Tag Docker prévu : ${env.IMAGE_TAG}

Consulter le pipeline :
${env.BUILD_URL}

Consulter les logs :
${env.BUILD_URL}console

Notification automatique Jenkins CI/CD.
"""
                    )
                } catch (Exception e) {
                    echo "Échec de la notification email : ${e.message}"
                }
            }
        }
    }


}
