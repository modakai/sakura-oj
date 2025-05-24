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
                   sh 'ls -al'
                    withDockerContainer(
                        image: 'maven:3.8.5-openjdk-17',
                        args: '-v /var/maven/.m2:/root/.m2 -e MAVEN_CONFIG=/root/.m2'
                    ) {
                        // 显示Maven和Java版本
                        sh 'mvn --version'
                        sh 'java -version'
                        
                        // 配置Maven使用阿里云镜像源（可选）
                        sh '''
                        echo '<?xml version="1.0" encoding="UTF-8"?>
                        <settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
                                  xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                                  xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 http://maven.apache.org/xsd/settings-1.0.0.xsd">
                            <mirrors>
                                <mirror>
                                    <id>aliyunmaven</id>
                                    <mirrorOf>central</mirrorOf>
                                    <name>阿里云公共仓库</name>
                                    <url>https://maven.aliyun.com/repository/public</url>
                                </mirror>
                            </mirrors>
                        </settings>' > ~/.m2/settings.xml
                        '''
                        
                        // 执行Maven打包
                        sh 'mvn clean package -DskipTests'
                    }
                    sh 'ls -al'
                }
            }
            
        }
    }

  
}