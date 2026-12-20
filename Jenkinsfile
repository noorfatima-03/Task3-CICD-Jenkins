
pipeline {
    agent any

    options {
        timestamps()
    }

    environment {
        IMAGE_NAME = 'noorayfatima/task3-app'
        APP_CONTAINER = 'task3-app'
    }

    stages {

        stage('Checkout') {
            steps {
                git branch: 'main',
                    credentialsId: 'github-creds',
                    url: 'https://github.com/noorfatima-03/Task3-CICD-Jenkins.git'
            }
        }

        stage('Build') {
            steps {
                echo 'Building Java application...'
                sh 'mvn -B -DskipTests clean package'
            }
        }

        stage('Automated Tests') {
            steps {
                echo 'Running JUnit automated tests...'
                sh 'mvn -B test'
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Building Docker image...'
                sh '''
                    docker build \
                      -t "$IMAGE_NAME:$BUILD_NUMBER" \
                      -t "$IMAGE_NAME:latest" .
                '''
            }
        }

        stage('Docker Push') {
    steps {
        withCredentials([
            usernamePassword(
                credentialsId: 'dockerhub-creds',
                usernameVariable: 'DOCKERHUB_USERNAME',
                passwordVariable: 'DOCKERHUB_PASSWORD'
            )
        ]) {
            sh '''
                set +x

                printf '%s' "$DOCKERHUB_PASSWORD" |
                    docker login -u "$DOCKERHUB_USERNAME" --password-stdin
            '''

            try {
                retry(3) {
                    sh '''
                        docker push "$IMAGE_NAME:$BUILD_NUMBER"
                        docker push "$IMAGE_NAME:latest"
                    '''
                }
            } finally {
                sh 'docker logout || true'
            }
        }
    }
}

        stage('Deploy') {
            steps {
                echo 'Deploying updated application...'
                sh '''
                    docker rm -f "$APP_CONTAINER" || true

                    docker run -d \
                      --name "$APP_CONTAINER" \
                      --restart unless-stopped \
                      -p 8100:8080 \
                      "$IMAGE_NAME:$BUILD_NUMBER"
                '''
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true,
                  testResults: 'target/surefire-reports/*.xml'

            archiveArtifacts artifacts: 'target/*.jar',
                             allowEmptyArchive: true
        }

        success {
            echo 'CI/CD pipeline completed successfully!'
        }

        failure {
            echo 'CI/CD pipeline failed. Check the stage logs.'
        }
    }
}
