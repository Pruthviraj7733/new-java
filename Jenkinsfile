pipeline {
 agent any
 options { timestamps(); disableConcurrentBuilds() }
 stages {
  stage('Checkout') { steps { checkout scm } }
  stage('Tests and Package') { steps { sh 'mvn -B -ntp clean verify' } }
  stage('Docker Build') { steps { sh 'docker build -t order-service:' + env.BUILD_NUMBER + ' .' } }
  stage('Trivy Scan') { steps { sh 'trivy image --exit-code 1 --severity HIGH,CRITICAL order-service:' + env.BUILD_NUMBER } }
 }
 post {
  always {
   junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
   archiveArtifacts allowEmptyArchive: true, artifacts: 'target/*.jar'
  }
 }
}