pipeline {
    agent any

    stages {
        stage('拉取后端代码') {
            steps {
                sh 'ls -al'
            }
        }

        stage('Maven打包') {
            steps {
                dir('./sakura-oj-api') {
                    // some block
                    sh 'ls -al'
                }
            }
            
        }
    }

  
}