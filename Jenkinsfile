pipeline {
    agent any

    stages {
        stage('拉取后端代码') {
            steps {
                sh 'ls -al'
            }

            dir('./sakura-oj-api') {
                sh 'ls -al'
            }
        }
    }

  
}