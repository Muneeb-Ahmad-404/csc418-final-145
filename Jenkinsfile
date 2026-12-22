pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        REG_NO    = 'FA23-BSE-145'
        APP_PORT  = '8145'
        IMAGE     = 'shopcalc-145'
        CONTAINER = 'shopcalc-145'
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B -q -DskipTests compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn -B -q -DskipTests package'
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }

        stage('Docker Image') {
            steps {
                sh "docker build -t ${IMAGE}:${BUILD_NUMBER} ."
            }
        }

        stage('Approve Deploy') {
            steps {
                timeout(time: 30, unit: 'MINUTES') {
                    input message: "Deploy ${IMAGE}:${BUILD_NUMBER} to port ${APP_PORT}?", ok: 'Deploy'
                }
            }
        }

        stage('Deploy') {
            steps {
                sh """
                    docker rm -f ${CONTAINER} || true
                    docker run -d --name ${CONTAINER} -e REG_NO=${REG_NO} -p ${APP_PORT}:8080 ${IMAGE}:${BUILD_NUMBER}
                """
            }
        }

        stage('Smoke Test') {
            steps {
                sh '''
                    for i in $(seq 1 15); do
                        curl -fs "http://localhost:${APP_PORT}/health" && break
                        sleep 2
                    done
                    R1=$(curl -fs "http://localhost:${APP_PORT}/score?x=5")
                    R2=$(curl -fs "http://localhost:${APP_PORT}/score?x=0")
                    echo "score(5)=$R1 score(0)=$R2"
                    if [ "$R1" != "17" ] || [ "$R2" != "2" ]; then
                        echo "SMOKE TEST FAILED"
                        exit 1
                    fi
                '''
            }
        }
    }

    post {
        success {
            echo "SUCCESS: ${IMAGE}:${BUILD_NUMBER} is deployed on port ${APP_PORT}."
        }
        failure {
            echo "FAILURE: build ${BUILD_NUMBER} stopped. Check the stage that failed."
        }
        always {
            sh 'docker image prune -f || true'
        }
    }
}
