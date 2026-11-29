// =====================================================================
// CIM Backend - CI/CD Pipeline (GitHub -> Jenkins -> Registry -> Docker Swarm)
//
// Use it as a Jenkins *Multibranch Pipeline* pointed at the GitHub repo
// https://github.com/chandadev007/cim_devops (GitHub Branch Source plugin).
// Every GitFlow branch is built; what happens next depends on the branch:
//
//   feature/*, develop, release/*, hotfix/*, main
//              -> build + unit test + SonarQube scan (CI only, no deploy)
//   final      -> ... + docker build + Trivy scan + push image
//                 + DEPLOY to Docker Swarm (stack "cim", port 8091)
//
// "final" is the deploy-only branch: merge main into final to release.
//
// Jenkins credentials required (Manage Jenkins > Credentials):
//   ghcr-registry      Username/Password  GitHub user + Personal Access Token (write:packages)
//   swarm-manager-ssh  SSH private key    key for the Swarm leader (user below)
// SonarQube server configured in Manage Jenkins > System with name "sonarqube"
// (or set RUN_SONAR = 'false' below to skip the scan).
// =====================================================================

pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
        timeout(time: 45, unit: 'MINUTES')
    }

    environment {
        APP_NAME        = 'cim-backend'
        REGISTRY        = 'ghcr.io'
        // GitHub Container Registry (ghcr.io/<github-user>/<image>), lowercase only
        IMAGE_NAME      = 'ghcr.io/chandadev007/cim-backend'

        // Docker Swarm leader (see README > Docker Swarm cluster)
        SWARM_MANAGER   = '16.179.207.169'   // swarm-leader public IP (private 10.0.2.149)
        SWARM_USER      = 'ec2-user'
        STACK_FILE      = 'docker-stack.yml'

        // Set to 'false' until a SonarQube server named "sonarqube" is configured in Jenkins
        RUN_SONAR       = 'false'

        SHORT_SHA       = "${env.GIT_COMMIT ? env.GIT_COMMIT.take(7) : 'local'}"
    }

    stages {

        // ---------------------------------------------------------------
        stage('GitFlow Check') {
            steps {
                script {
                    def b = env.BRANCH_NAME ?: 'unknown'
                    def allowed = (b == 'main' || b == 'develop' || b == 'final' ||
                                   b ==~ /^(feature|release|hotfix)\/.+/ ||
                                   b ==~ /^(MR|PR)-\d+$/)
                    if (!allowed) {
                        error "Branch '${b}' does not follow GitFlow naming " +
                              "(main, develop, final, feature/*, release/*, hotfix/*)."
                    }

                    // Image tag per branch type
                    env.IMAGE_TAG = "${env.BUILD_NUMBER}-${env.SHORT_SHA}"
                    echo "Branch: ${b}  ->  image tag: ${env.IMAGE_TAG}"
                }
            }
        }

        // ---------------------------------------------------------------
        stage('Build') {
            steps {
                sh 'chmod +x mvnw'
                sh './mvnw -B -ntp clean package -DskipTests'
            }
        }

        // ---------------------------------------------------------------
        stage('Unit Test') {
            steps {
                sh './mvnw -B -ntp test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        // ---------------------------------------------------------------
        stage('SonarQube Scan') {
            when { environment name: 'RUN_SONAR', value: 'true' }
            steps {
                withSonarQubeEnv('sonarqube') {
                    sh './mvnw -B -ntp org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=cim'
                }
            }
        }

        stage('Quality Gate') {
            when { environment name: 'RUN_SONAR', value: 'true' }
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        // ---------------------------------------------------------------
        stage('Docker Build') {
            when { branch 'final' }
            steps {
                sh 'docker build -t ${IMAGE_NAME}:${IMAGE_TAG} .'
            }
        }

        stage('Container Scan') {
            when { branch 'final' }
            steps {
                // Report-only: a scan problem marks the stage UNSTABLE but never blocks the deploy.
                // The vulnerability DB is cached on the Jenkins host so it is downloaded only once.
                catchError(buildResult: 'SUCCESS', stageResult: 'UNSTABLE') {
                    sh '''
                        mkdir -p $HOME/.cache/trivy
                        docker run --rm \
                            -v /var/run/docker.sock:/var/run/docker.sock \
                            -v $HOME/.cache/trivy:/root/.cache/trivy \
                            aquasec/trivy:latest image --no-progress \
                            --scanners vuln --severity HIGH,CRITICAL --exit-code 0 \
                            ${IMAGE_NAME}:${IMAGE_TAG}
                    '''
                }
            }
        }

        stage('Push to Registry') {
            when { branch 'final' }
            steps {
                withCredentials([usernamePassword(credentialsId: 'ghcr-registry',
                                                  usernameVariable: 'REG_USER',
                                                  passwordVariable: 'REG_PASS')]) {
                    sh '''
                        echo "$REG_PASS" | docker login ${REGISTRY} -u "$REG_USER" --password-stdin
                        docker push ${IMAGE_NAME}:${IMAGE_TAG}
                        docker tag  ${IMAGE_NAME}:${IMAGE_TAG} ${IMAGE_NAME}:latest
                        docker push ${IMAGE_NAME}:latest
                    '''
                }
            }
        }

        // ---------------------------------------------------------------
        stage('Deploy to Swarm') {
            when { branch 'final' }
            steps {
                deployToSwarm('cim', '8091', '2')
            }
        }
    }

    post {
        always {
            // Keep the Jenkins disk from filling up with old images / build cache
            sh '''
                docker image prune -af --filter "until=24h" || true
                docker builder prune -af --filter "until=24h" || true
            '''
        }
        success {
            echo "SUCCESS: ${env.BRANCH_NAME} #${env.BUILD_NUMBER} (${env.IMAGE_TAG})"
        }
        failure {
            echo "FAILED: ${env.BRANCH_NAME} #${env.BUILD_NUMBER} - check the stage logs above."
        }
    }
}

// ---------------------------------------------------------------------
// Copies the stack file to the Swarm leader, deploys it with a rolling
// update, then smoke-tests the /health endpoint.
// ---------------------------------------------------------------------
def deployToSwarm(String stackName, String port, String replicas) {
    withCredentials([usernamePassword(credentialsId: 'ghcr-registry',
                                      usernameVariable: 'REG_USER',
                                      passwordVariable: 'REG_PASS')]) {
        sshagent(credentials: ['swarm-manager-ssh']) {
            sh """
                SSH="ssh -o StrictHostKeyChecking=no ${SWARM_USER}@${SWARM_MANAGER}"

                scp -o StrictHostKeyChecking=no ${STACK_FILE} ${SWARM_USER}@${SWARM_MANAGER}:/tmp/${stackName}-stack.yml

                echo "\$REG_PASS" | \$SSH "docker login ${REGISTRY} -u '\$REG_USER' --password-stdin"

                \$SSH "IMAGE_NAME=${IMAGE_NAME} IMAGE_TAG=${IMAGE_TAG} PUBLISHED_PORT=${port} REPLICAS=${replicas} \
                      docker stack deploy --with-registry-auth --prune \
                      -c /tmp/${stackName}-stack.yml ${stackName}"

                \$SSH "docker stack services ${stackName}"
            """
        }
    }

    // Smoke test (Tomcat + Spring needs a while to start)
    sh """
        for i in \$(seq 1 30); do
            if curl -fsS http://${SWARM_MANAGER}:${port}/health; then
                echo; echo "Health check passed for ${stackName}"; exit 0
            fi
            echo "Waiting for ${stackName} (\$i/30)..."; sleep 10
        done
        echo "Health check failed for ${stackName}"; exit 1
    """
}

// increase volumn Jenkins server
