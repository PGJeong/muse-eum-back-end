pipeline {
  agent any

  parameters {
    string(name: 'GIT_REF', defaultValue: '', description: 'refs/heads/<branch>')
    string(name: 'jenkins-generic-webhook-trigger-plugin_uuid', defaultValue: '', description: 'jenkins-generic-webhook-trigger-plugin_uuid')
  }

  environment {
    DOCKER_IMAGE_NAME    = "museeum/backend-app"
    TEST_NETWORK         = "test-net"
    PROD_NETWORK         = "prod-net"
    TEST_PORT            = "8444"
    PROD_PORT            = "8443"
    TEST_CONTAINER       = "museeum-BE-test"
    PROD_BLUE_CONTAINER  = "museeum-BE-prod-blue"
    PROD_GREEN_CONTAINER = "museeum-BE-prod-green"
  }

  stages {
    stage('Prepare') {
      steps {
        withCredentials([file(credentialsId: 'SECRETFILE', variable: 'APPLICATION_YML')]) {
          sh 'cp "$APPLICATION_YML" src/main/resources/application.yml'
        }
      }
    }

    stage('Determine Branch') {
      steps {
        script {
          env.ACTUAL_BRANCH = params.GIT_REF.replaceFirst(/^refs\/heads\//, '')
          echo "▶ Deploy branch: ${env.ACTUAL_BRANCH}"
        }
      }
    }

    stage('Build') {
      when { expression { env.ACTUAL_BRANCH in ['dev', 'main'] } }
      steps {
        echo "🚀 Building on ${env.ACTUAL_BRANCH}"
        sh '''
          chmod +x ./gradlew
          ./gradlew --no-daemon build -x test
        '''
      }
    }

    stage('Test') {
      when { expression { env.ACTUAL_BRANCH == 'dev' } }
      steps {
        echo "🧪 Running tests on dev"
        sh './gradlew --no-daemon test'
      }
    }

    stage('Prepare Networks') {
      steps {
        sh """
          docker network create ${TEST_NETWORK} || true
          docker network create ${PROD_NETWORK} || true
        """
      }
    }

    stage('Deploy to Test Env') {
      when { expression { env.ACTUAL_BRANCH == 'dev' } }
      steps {
        script {
          def tag = "${DOCKER_IMAGE_NAME}:dev-${BUILD_NUMBER}"
          echo "🐳 Building test image ${tag}"
          sh "docker build -t ${tag} ."

          echo "🚀 Deploying TEST container (${TEST_CONTAINER}) on port ${TEST_PORT}"
          sh """
            docker rm -f ${TEST_CONTAINER} || true
            docker run -d \\
              --name ${TEST_CONTAINER} \\
              --network ${TEST_NETWORK} --network-alias backend-test \\
              -p ${TEST_PORT}:8080 \\
              ${tag}
          """
        }
      }
    }

    stage('Deploy (Blue/Green) to Prod') {
      when { expression { env.ACTUAL_BRANCH == 'main' } }
      steps {
        script {
          def tag      = "${DOCKER_IMAGE_NAME}:prod-${BUILD_NUMBER}"
          def blueName = PROD_BLUE_CONTAINER
          def greenName= PROD_GREEN_CONTAINER

          // 실행 중인 컨테이너 판단
          def blueRunning = sh(script: "docker ps -q --filter name=${blueName}", returnStdout: true).trim()
          def greenRunning = sh(script: "docker ps -q --filter name=${greenName}", returnStdout: true).trim()

          def active = ""
          def inactive = ""

          if (blueRunning && !greenRunning) {
            active = blueName
            inactive = greenName
          } else if (!blueRunning && greenRunning) {
            active = greenName
            inactive = blueName
          } else if (!blueRunning && !greenRunning) {
            active = ""
            inactive = blueName
          } else {
            active = blueName
            inactive = greenName
          }

          echo "🐳 Building prod image ${tag}"
          sh "docker build -t ${tag} ."

          echo "🚀 Deploying PROD container (${inactive}) on port ${PROD_PORT}"
          sh """
            docker rm -f ${inactive} || true
            docker run -d \\
              --name ${inactive} \\
              --network ${PROD_NETWORK} --network-alias backend \\
              -p ${PROD_PORT}:8080 \\
              ${tag}
          """

          echo "🔍 Health check on port ${PROD_PORT}"
          sh """
            for i in {1..10}; do
              sleep 3
              curl -f http://localhost:${PROD_PORT}/actuator/health && break
              if [ \$i -eq 10 ]; then
                echo '❌ Health check failed'; exit 1
              fi
            done
          """

          if (active != "") {
            echo "🛑 Stopping old active container: ${active}"
            sh "docker stop ${active} || true"
          } else {
            echo "🛑 No active container to stop"
          }

          echo "✅ Production switched to ${inactive}"
        }
      }
    }
  }

  post {
    always {
      echo "📦 Pipeline finished with status: ${currentBuild.currentResult}"
      sh 'rm -f src/main/resources/application.yml || true'
    }
  }
}
