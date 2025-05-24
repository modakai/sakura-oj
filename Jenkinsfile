pipeline {
    agent any

    environment {
        OSS_ACCESS_KEY = credentials('oss-access-key')
        OSS_SECRET_KEY = credentials('oss-secret-key')
    }
    
    stages {
        stage('查看代码目录') {
            steps {
                sh 'ls -al'
            }
        }
        stage('并行打包') {
            parallel {
                // stage('后端Maven打包') {
                //     steps {
                //         dir('./sakura-oj-api') {
                //             sh 'ls -al'
                //             withDockerContainer(
                //                 image: 'maven:3.8.5-openjdk-17',
                //                 args: '-v /var/maven/.m2:/root/.m2 -e MAVEN_CONFIG=/root/.m2'
                //             ) {
                //                 // 显示Maven和Java版本
                //                 sh 'mvn --version'
                //                 sh 'java -version'
                                
                //                 // 配置Maven使用阿里云镜像源（可选）
                //                 sh '''
                //                 echo '<?xml version="1.0" encoding="UTF-8"?>
                //                 <settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
                //                         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                //                         xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 http://maven.apache.org/xsd/settings-1.0.0.xsd">
                //                     <mirrors>
                //                         <mirror>
                //                             <id>aliyunmaven</id>
                //                             <mirrorOf>central</mirrorOf>
                //                             <name>阿里云公共仓库</name>
                //                             <url>https://maven.aliyun.com/repository/public</url>
                //                         </mirror>
                //                     </mirrors>
                //                 </settings>' > ~/.m2/settings.xml
                //                 '''

                //                 sh """
                //                 mvn clean package -P prod -DskipTests
                //                 """
                            
                //             }
                //         }
                //     }
                // }
                stage('前端打包') {
                    steps {
                        dir('./sakura-oj-web') {
                            sh 'ls -al'
                            withDockerContainer(
                                image: 'node:16',
                                args: '-v /var/node/cache:/root/.npm'
                            ) {
                                sh 'node -v'
                                sh 'npm -v'
                                
                                // 安装依赖并打包
                                sh '''
                                npm config set registry https://registry.npmmirror.com
                                npm install
                                npm run build
                                '''
                                
                                // 打包dist目录为制品
                                sh 'tar -czvf sakura-oj-web-dist.tar.gz ./dist *'
                            }
                        }
                    }
                }
            }
        }
        stage("制品打包") {
            // 将dockerfile和对应的jar包打包
            steps {
                // // jar包目录
                // dir('./sakura-oj-api/target') {
                //     sh 'tar -czvf sakura-oj-api-artifact.tar.gz ../Dockerfile sakura-oj-api.jar'
                //     sh 'ls -al'
                //     archiveArtifacts artifacts: 'sakura-oj-api-artifact.tar.gz',
                //                                 allowEmptyArchive: true,
                //                                 fingerprint: true,
                //                                 onlyIfSuccessful: true
                // }
                
                // 前端制品归档
                dir('./sakura-oj-web') {
                    archiveArtifacts artifacts: 'sakura-oj-web-dist.tar.gz',
                                    allowEmptyArchive: true,
                                    fingerprint: true,
                                    onlyIfSuccessful: true
                }
            }
        }

        stage('上传文件至服务器') {
            steps {
                script {
                    def remote = [:]
                    remote.name = 'server'
                    remote.host = params.SERVER_HOST
                    remote.allowAnyHosts = true

                    withCredentials([usernamePassword(
                        credentialsId: 'sakura-oj-service',
                        usernameVariable: 'SSH_USER',
                        passwordVariable: 'SSH_PASS'
                    )]) {
                        remote.user = "${env.SSH_USER}"
                        remote.password = "${env.SSH_PASS}"
                    }
                    
                    // // 上传后端制品
                    // dir('./sakura-oj-api/target') {
                    //     sshPut remote: remote, from: 'sakura-oj-api-artifact.tar.gz', into: '/app/service'
                    // }
                    
                    // 上传前端制品
                    dir('./sakura-oj-web') {
                        sshPut remote: remote, from: 'sakura-oj-web-dist.tar.gz', into: '/app/web'
                    }
                }
            }
        }
        stage('部署服务') {
            parallel {
                // stage('部署后端服务') {
                //     steps {
                //         script {
                //             def remote = [:]
                //             remote.name = 'server'
                //             remote.host = params.SERVER_HOST
                //             remote.allowAnyHosts = true

                //             withCredentials([usernamePassword(
                //                 credentialsId: 'sakura-oj-service',
                //                 usernameVariable: 'SSH_USER',
                //                 passwordVariable: 'SSH_PASS'
                //             )]) {
                //                 remote.user = "${env.SSH_USER}"
                //                 remote.password = "${env.SSH_PASS}"
                //             }
                            
                //             // 然后执行部署命令
                //             sshCommand remote: remote, command: """
                //                 cd /app/service
                //                 tar -zxvf sakura-oj-api-artifact.tar.gz

                //                 docker build -f Dockerfile -t sakura-oj-api:latest .

                //                 docker rm -f sakura-oj-api || true

                //                 docker run -d -p 8127:8127 --network sakura-oj --name sakura-oj-api \\
                //                 -e OSS_ACCESS_KEY=${OSS_ACCESS_KEY} \\
                //                 -e OSS_SECRET_KEY=${OSS_SECRET_KEY} \\
                //                 sakura-oj-api:latest

                //                 docker ps
                //                 rm -rf sakura-oj-api-artifact.tar.gz
                //                 echo "后端部署完成!"
                //             """
                //         }
                //     }
                // }
                stage('部署前端服务') {
                    steps {
                        script {
                            def remote = [:]
                            remote.name = 'server'
                            remote.host = params.SERVER_HOST
                            remote.allowAnyHosts = true

                            withCredentials([usernamePassword(
                                credentialsId: 'sakura-oj-service',
                                usernameVariable: 'SSH_USER',
                                passwordVariable: 'SSH_PASS'
                            )]) {
                                remote.user = "${env.SSH_USER}"
                                remote.password = "${env.SSH_PASS}"
                            }
                            
                            // 执行前端部署命令
                            sshCommand remote: remote, command: """
                                cd /app/web
                                tar -zxvf sakura-oj-web-dist.tar.gz
                                rm -rf sakura-oj-web-dist.tar.gz dist
                                echo "前端部署完成!"
                            """
                        }
                    }
                }
            }
        }
    }

    post {
        // 清理工作空间
        success {
            cleanWs()
        }
       
    }

  
}