pipeline {
    agent any
    tools { maven 'Maven3' }

    environment {
        TOMCAT_URL  = 'http://192.168.100.11:8080/manager/text'
        TOMCAT_USER = 'jenkins'
        TOMCAT_PASS = 'jenkins123'
        APP_PATH    = '/myapp'
        WAR_FILE    = 'target/myapp.war'
    }

    stages {
        stage('Clone') {
            steps {
                echo '=== Code clone ho raha hai ==='
                checkout scm
            }
        }
        stage('Build') {
            steps {
                echo '=== Maven se WAR build ho rahi hai ==='
                sh 'mvn clean package -DskipTests'
                sh 'ls -lh target/myapp.war'
            }
        }
        stage('Deploy') {
            steps {
                echo '=== Tomcat pe deploy kar rahe hain ==='
                sh '''
                    curl -s -u ${TOMCAT_USER}:${TOMCAT_PASS} \
                         "${TOMCAT_URL}/undeploy?path=${APP_PATH}" || true
                    curl -s -u ${TOMCAT_USER}:${TOMCAT_PASS} \
                         -T ${WAR_FILE} \
                         "${TOMCAT_URL}/deploy?path=${APP_PATH}&update=true"
                '''
            }
        }
        stage('Verify') {
            steps {
                echo '=== Check kar rahe hain deploy hua ki nahi ==='
                sh '''
                    sleep 5
                    STATUS=$(curl -s -o /dev/null -w "%{http_code}" \
                             http://192.168.100.11:8080/myapp/employees)
                    echo "HTTP Status: $STATUS"
                    if [ "$STATUS" != "200" ]; then
                        echo "FAILED"
                        exit 1
                    fi
                    echo "SUCCESS"
                '''
            }
        }
    }
    post {
        success { echo '✅ Pipeline SUCCESS — App deployed!' }
        failure { echo '❌ Pipeline FAILED — Logs dekho' }
        always  { archiveArtifacts artifacts: 'target/*.war', allowEmptyArchive: true }
    }
}
