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
    PROD_BLUE_PORT       = "8450"
    PROD_GREEN_PORT      = "8451"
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
      when { expression { env.ACTUAL_BRANCH in ['dev','main'] } }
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
        echo "🧪 Running tests on develop-be"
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

          def bluePort = PROD_BLUE_PORT.toInteger()
          def greenPort = PROD_GREEN_PORT.toInteger()

          // 현재 활성 컨테이너 판단 (blue 가 실행 중이면 blue, 아니면 green)
          def active = sh(
            script: "docker ps -q --filter name=${blueName}",
            returnStdout: true
          ).trim() ? blueName : greenName
          def inactive = (active == blueName) ? greenName : blueName

          def activePort = (active == blueName) ? bluePort : greenPort
          def inactivePort = (inactive == blueName) ? bluePort : greenPort

          echo "🐳 Building prod image ${tag}"
          sh "docker build -t ${tag} ."

          echo "🛑 Stopping inactive container: ${inactive}"
          sh "docker stop ${inactive} || true"

          // inactive 컨테이너 종료 대기 (최대 30초)
          int maxWait = 30
          int waited = 0
          while (waited < maxWait) {
            def running = sh(script: "docker ps -q -f name=${inactive}", returnStdout: true).trim()
            if (running == '') {
              echo "✅ 컨테이너 ${inactive} 종료 완료"
              break
            }
            echo "⏳ 컨테이너 ${inactive} 아직 종료 중... 1초 대기"
            sleep 1
            waited++
          }
          if (waited >= maxWait) {
            error "❌ 컨테이너 ${inactive} 종료 대기시간 초과"
          }

          echo "🚀 Deploying PROD container (${inactive}) on port ${inactivePort}"
          sh """
            docker rm -f ${inactive} || true
            docker run -d \\
              --name ${inactive} \\
              --network ${PROD_NETWORK} --network-alias backend \\
              -p ${inactivePort}:8080 \\
              ${tag}
          """

          echo "🔍 Health check on port ${inactivePort}"
          sh """
            for i in {1..10}; do
              sleep 3
              curl -f http://localhost:${inactivePort}/actuator/health && break
              if [ \$i -eq 10 ]; then
                echo '❌ Health check failed'; exit 1
              fi
            done
          """

          echo "🛑 Stopping old active container: ${active}"
          sh "docker stop ${active} || true"

          echo "✅ Production switched to ${inactive} (port ${inactivePort})"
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
