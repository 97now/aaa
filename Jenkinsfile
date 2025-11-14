pipeline {
  agent any

  environment {
    DEPLOY_PATH = "${WORKSPACE}"      // Jenkins 워크스페이스
    OPENAI_API_KEY = credentials('openai_api_key')
    GMS_KEY = credentials('gms_key')  // ✅ Jenkins Credentials에 GMS_KEY 등록 필요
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
            npm ci
            npm run build

            echo "📂 Deploying frontend to /var/www/app..."
            sudo rm -rf /var/www/app/*
            sudo cp -r dist/* /var/www/app/
            sudo chown -R www-data:www-data /var/www/app
          '''
        }
      }
    }

    // ✅ 신규 스테이지 추가 (GMS .env 파일 자동 생성)
    stage('Prepare GMS Proxy Environment') {
      steps {
        echo '🧾 Preparing .env for GMS Proxy...'
        dir('aaa-gms-proxy') {
          sh '''
            echo "GMS_KEY=$GMS_KEY" > .env
            echo "MODEL_NAME=gpt-4o-mini" >> .env
            echo "✅ Created aaa-gms-proxy/.env file"
          '''
        }
      }
    }

    stage('Build & Deploy with Docker Compose') {
      steps {
        echo '🚀 Building and Deploying containers...'
        dir("${DEPLOY_PATH}") {
          sh '''
            echo "Stopping and removing old containers..."
            docker compose down --remove-orphans || true
            docker rm -f aaa-backend aaa-frontend aaa-mysql aaa-gms-proxy aaa-nginx 2>/dev/null || true

            echo "Building new images..."
            docker compose build --pull

            echo "Starting containers..."
            docker compose up -d

            echo "Waiting for containers to be ready..."
            sleep 5

            echo "Force restarting Nginx to apply config changes..."
            docker stop aaa-nginx || true
            docker rm aaa-nginx || true
            docker compose up -d nginx

            echo "✅ Deployment completed successfully."
          '''
        }
      }
    }
  }

  post {
    always {
      echo '📊 Container Status:'
      sh 'docker ps -a | grep aaa || true'
      echo '🔍 Nginx Config Test:'
      sh 'docker exec aaa-nginx nginx -t || true'
    }
    failure {
      echo '❌ Build or deploy failed. Please check logs.'
      sh 'docker logs aaa-backend --tail 50 || true'
      sh 'docker logs aaa-nginx --tail 50 || true'
    }
    success {
      echo '🎉 Successfully deployed AI Acting Studio!'
    }
  }
}
