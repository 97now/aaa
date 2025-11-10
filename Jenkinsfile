pipeline {
  agent any

  environment {
    DEPLOY_PATH = "${WORKSPACE}"   // ✅ Jenkins 워크스페이스 내부 사용
    OPENAI_API_KEY = credentials('openai_api_key')
  }

  stages {
    stage('Checkout') {
      steps {
        echo '📦 Pulling latest code from GitLab...'
        checkout scm
      }
    }

    stage('Build Frontend') {
      steps {
        echo '🧱 Building frontend...'
        dir('aaa-frontend') {
          sh '''
            npm install
            npm run build

            echo "📂 Deploying frontend to /var/www/app..."
            sudo rm -rf /var/www/app/*
            sudo cp -r dist/* /var/www/app/
          '''
        }
      }
    }

    stage('Build & Deploy with Docker Compose') {
      steps {
        echo '🚀 Building and Deploying containers...'
        dir("${DEPLOY_PATH}") {
          sh '''
            echo "Stopping old containers..."
            docker compose down || true

            echo "Building new images..."
            docker compose build

            echo "Starting containers..."
            docker compose up -d

            echo "✅ Deployment completed successfully."
          '''
        }
      }
    }
  }

  post {
    failure {
      echo '❌ Build or deploy failed. Please check logs.'
    }
    success {
      echo '🎉 Successfully deployed AI Acting Studio!'
    }
  }
}
