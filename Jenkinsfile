
pipeline {
    agent any

    environment {
        EC2_HOST = '13.220.57.45'
        EC2_USER = 'ec2-user'
        EC2_APP_DIR = '/home/ec2-user/ride-booking'

        RIDE_SERVICE_IMAGE = "ride-service:${BUILD_NUMBER}"
        IMAGE_ARCHIVE = "ride-service-${BUILD_NUMBER}.tar"
    }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out Ride Booking source code'
                checkout scm
            }
        }

        stage('Environment') {
            steps {
                sh '''
                    set -e
                    java -version
                    mvn -version
                    docker version
                    docker compose version
                    docker buildx version
                '''
            }
        }

        stage('Build and Test') {
            steps {
                echo 'Building Ride Booking and running tests'
                sh 'mvn -B clean verify'
            }
        }

        stage('Docker Build AMD64') {
            steps {
                echo "Building ${RIDE_SERVICE_IMAGE}"

                sh '''
                    set -e

                    docker buildx build \
                        --platform linux/amd64 \
                        -f ride-service/Dockerfile \
                        -t "$RIDE_SERVICE_IMAGE" \
                        --load \
                        .

                    docker image inspect "$RIDE_SERVICE_IMAGE" \
                        --format 'Architecture={{.Architecture}} OS={{.Os}}'
                '''
            }
        }

        stage('Create Image Archive') {
            steps {
                sh '''
                    set -e

                    docker save \
                        -o "$WORKSPACE/$IMAGE_ARCHIVE" \
                        "$RIDE_SERVICE_IMAGE"

                    ls -lh "$WORKSPACE/$IMAGE_ARCHIVE"
                    shasum -a 256 "$WORKSPACE/$IMAGE_ARCHIVE"
                '''
            }
        }

        stage('Approve EC2 Deployment') {
            steps {
                input(
                    message: "Deploy ${RIDE_SERVICE_IMAGE} to AWS EC2?",
                    ok: 'Approve Deployment'
                )
            }
        }

        stage('Deploy to EC2') {
            steps {
                withCredentials([
                    file(
                        credentialsId: 'ride-booking-ec2-key-file',
                        variable: 'SSH_KEY'
                    )
                ]) {
                    sh '''
                        set -eu
                        set +x

                        ARCHIVE_PATH="$WORKSPACE/$IMAGE_ARCHIVE"

                        echo "Transferring Docker image to EC2..."

                        scp \
                            -i "$SSH_KEY" \
                            -o BatchMode=yes \
                            -o StrictHostKeyChecking=yes \
                            "$ARCHIVE_PATH" \
                            "$EC2_USER@$EC2_HOST:/tmp/$IMAGE_ARCHIVE"

                        echo "Starting remote deployment..."

                        ssh \
                            -i "$SSH_KEY" \
                            -o BatchMode=yes \
                            -o StrictHostKeyChecking=yes \
                            "$EC2_USER@$EC2_HOST" \
                            "bash -s -- '$BUILD_NUMBER' '$RIDE_SERVICE_IMAGE'" \
                            <<'REMOTE_SCRIPT'

                        set -Eeuo pipefail

                        BUILD_ID="$1"
                        NEW_IMAGE="$2"

                        APP_DIR="/home/ec2-user/ride-booking"
                        ARCHIVE="/tmp/ride-service-${BUILD_ID}.tar"
                        OVERRIDE_FILE="$APP_DIR/docker-compose.deploy-${BUILD_ID}.yml"

                        cd "$APP_DIR"

                        trap 'rm -f "$OVERRIDE_FILE" "$ARCHIVE"' EXIT

                        echo "Loading new Docker image..."

                        docker load -i "$ARCHIVE"

                        docker image inspect "$NEW_IMAGE" >/dev/null

                        ARCHITECTURE=$(docker image inspect "$NEW_IMAGE" \
                            --format '{{.Architecture}}')

                        if [ "$ARCHITECTURE" != "amd64" ]; then
                            echo "ERROR: Image architecture is not AMD64"
                            exit 1
                        fi

                        echo "Checking currently deployed image..."

                        PREVIOUS_IMAGE=$(docker inspect ride-booking-service \
                            --format '{{.Config.Image}}')

                        if [ -z "$PREVIOUS_IMAGE" ]; then
                            echo "ERROR: Cannot determine previous image"
                            exit 1
                        fi

                        docker image inspect "$PREVIOUS_IMAGE" >/dev/null

                        echo "Previous image: $PREVIOUS_IMAGE"
                        echo "New image: $NEW_IMAGE"

                        create_override() {
                            cat > "$OVERRIDE_FILE" <<EOF
services:
  ride-service:
    image: $1
    pull_policy: never
EOF
                        }

                        create_override "$NEW_IMAGE"

                        echo "Deploying new Ride Service..."

                        DEPLOY_OK=1

                        if ! docker compose \
                            -p ride-booking \
                            -f docker-compose.yml \
                            -f "$OVERRIDE_FILE" \
                            up -d --no-deps --no-build ride-service
                        then
                            DEPLOY_OK=0
                        fi

                        HEALTHY=0

                        if [ "$DEPLOY_OK" -eq 1 ]; then
                            echo "Checking application readiness..."

                            for i in $(seq 1 30); do
                                if docker exec ride-booking-service \
                                    curl -fsS \
                                    http://localhost:8081/actuator/health/readiness
                                then
                                    HEALTHY=1
                                    break
                                fi

                                sleep 5
                            done
                        fi

                        if [ "$HEALTHY" -eq 1 ]; then
                            echo "Deployment successful!"
                            docker image inspect "$NEW_IMAGE"
                            exit 0
                        fi

                        echo "Deployment failed. Starting rollback..."

                        docker logs --tail 100 ride-booking-service || true

                        create_override "$PREVIOUS_IMAGE"

                        if ! docker compose \
                            -p ride-booking \
                            -f docker-compose.yml \
                            -f "$OVERRIDE_FILE" \
                            up -d --no-deps --no-build ride-service
                        then
                            echo "CRITICAL: Rollback command failed!"
                            docker logs --tail 100 ride-booking-service || true
                            exit 1
                        fi

                        echo "Checking rollback readiness..."

                        for i in $(seq 1 30); do
                            if docker exec ride-booking-service \
                                curl -fsS \
                                http://localhost:8081/actuator/health/readiness
                            then
                                echo "Rollback successful!"
                                exit 1
                            fi

                            sleep 5
                        done

                        echo "CRITICAL: Rollback failed!"
                        docker logs --tail 100 ride-booking-service || true
                        exit 1

REMOTE_SCRIPT
                    '''
                }
            }
        }
    }

    post {
        always {
            junit(
                testResults: '**/target/surefire-reports/TEST-*.xml, **/target/failsafe-reports/TEST-*.xml',
                allowEmptyResults: true
            )

            sh '''
                rm -f "$WORKSPACE/$IMAGE_ARCHIVE"
            '''
        }

        success {
            echo 'Ride Booking CI/CD pipeline completed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check the Jenkins console output.'
        }

        aborted {
            echo 'Pipeline was aborted.'
        }
    }
}
