// =====================================================================
// CIM Backend - CI/CD Pipeline (GitHub -> Jenkins -> Registry -> Docker Swarm)
//
// Use it as a Jenkins *Multibranch Pipeline* pointed at the GitHub repo
// https://github.com/chandadev007/cim_devops (GitHub Branch Source plugin).
// Every GitFlow branch is built; what happens next depends on the branch:
//
//   feature/*  -> build + test + SonarQube scan
//   develop    -> ... + docker build/scan/push + deploy STAGING stack (port 8092)
//   release/*  -> ... + docker build/scan/push (release candidate image)
//   hotfix/*   -> ... + docker build/scan/push (hotfix candidate image)
//   main       -> ... + docker build/scan/push + deploy PRODUCTION stack (port 8091)
//
// Jenkins credentials required (Manage Jenkins > Credentials):
//   ghcr-registry      Username/Password  GitHub user + Personal Access Token (write:packages)
//   swarm-manager-ssh  SSH private key    key for the Swarm leader (user below)
// SonarQube server configured in Manage Jenkins > System with name "sonarqube".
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
        SWARM_MANAGER   = '44.204.103.75'
        SWARM_USER      = 'ubuntu'
        STACK_FILE      = 'docker-stack.yml'

        SHORT_SHA       = "${env.GIT_COMMIT ? env.GIT_COMMIT.take(7) : 'local'}"
    }

    stages {

        // ---------------------------------------------------------------
        stage('GitFlow Check') {
            steps {
                script {
                    def b = env.BRANCH_NAME ?: 'unknown'
                    def allowed = (b == 'main' || b == 'develop' ||
                                   b ==~ /^(feature|release|hotfix)\/.+/ ||
                                   b ==~ /^(MR|PR)-\d+$/)
                    if (!allowed) {
                        error "Branch '${b}' does not follow GitFlow naming " +
                              "(main, develop, feature/*, release/*, hotfix/*)."
                    }

                    // Image tag per branch type
                    if (b == 'main') {
                        env.IMAGE_TAG = "${env.BUILD_NUMBER}-${env.SHORT_SHA}"
                    } else if (b == 'develop') {
                        env.IMAGE_TAG = "develop-${env.BUILD_NUMBER}"
                    } else if (b.startsWith('release/') || b.startsWith('hotfix/')) {
                        env.IMAGE_TAG = "${b.replace('/', '-')}-${env.BUILD_NUMBER}"
                    } else {
                        env.IMAGE_TAG = "ci-${env.BUILD_NUMBER}"
                    }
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
            steps {
                withSonarQubeEnv('sonarqube') {
                    sh './mvnw -B -ntp org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=cim'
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

        // ---------------------------------------------------------------
        stage('Docker Build') {
            when { anyOf { branch 'main'; branch 'develop'; branch 'release/*'; branch 'hotfix/*' } }
            steps {
                sh 'docker build -t ${IMAGE_NAME}:${IMAGE_TAG} .'
            }
        }

        stage('Container Scan') {
            when { anyOf { branch 'main'; branch 'develop'; branch 'release/*'; branch 'hotfix/*' } }
            steps {
                // Report-only. Change --exit-code to 1 to block on CRITICAL findings.
                sh '''
                    docker run --rm -v /var/run/docker.sock:/var/run/docker.sock \
                        aquasec/trivy:latest image --no-progress \
                        --severity HIGH,CRITICAL --exit-code 0 \
                        ${IMAGE_NAME}:${IMAGE_TAG}
                '''
            }
        }

        stage('Push to Registry') {
            when { anyOf { branch 'main'; branch 'develop'; branch 'release/*'; branch 'hotfix/*' } }
            steps {
                withCredentials([usernamePassword(credentialsId: 'ghcr-registry',
                                                  usernameVariable: 'REG_USER',
                                                  passwordVariable: 'REG_PASS')]) {
                    sh '''
                        echo "$REG_PASS" | docker login ${REGISTRY} -u "$REG_USER" --password-stdin
                        docker push ${IMAGE_NAME}:${IMAGE_TAG}
                    '''
                    script {
                        if (env.BRANCH_NAME == 'main') {
                            sh '''
                                docker tag ${IMAGE_NAME}:${IMAGE_TAG} ${IMAGE_NAME}:latest
                                docker push ${IMAGE_NAME}:latest
                            '''
                        }
                    }
                }
            }
        }

        // ---------------------------------------------------------------
        stage('Deploy Staging (Swarm)') {
            when { branch 'develop' }
            steps {
                deployToSwarm('cim-staging', '8092', '1')
            }
        }

        stage('Deploy Production (Swarm)') {
            when { branch 'main' }
            steps {
                deployToSwarm('cim', '8091', '2')
            }
        }
    }

    post {
        always {
            sh 'docker image prune -f || true'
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
