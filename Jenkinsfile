pipeline {
    agent any
   environment {
    scannerHome = tool name: 'monSonarCube', type: 'hudson.plugins.sonar.SonarRunnerInstallation';
  }
    stages {
        stage('Build') {
            steps {
                // Get some code from a GitHub repository
                git branch: 'main', url: 'https://github.com/dmereaux/TPOTT2026.git'

                // Run the build on a Unix agent. You must have Maven installed.
                sh 'mvn -Dmaven.test.failure.ignore=true clean install'

                // To run Maven on a Windows agent, use
                // bat 'mvn -Dmaven.test.failure.ignore=true clean package'
            }

            post {
                // If Maven was able to run the tests, even if some of the test
                // failed, record the test results and archive the jar file.
                success {
                    junit '**/target/surefire-reports/TEST-*.xml'
                    archiveArtifacts 'target/*.war'
                }
            }
        }
        stage('sonar'){
            steps {
                withSonarQubeEnv('monSonar') { 
                    sh "${scannerHome}/bin/sonar-scanner"
                    }           
                }
        }
        stage('deploy on docker test env') {
            steps {
                // Get some code from a GitHub repository
                sh 'docker build -t tpott .'
           }

        }
        stage('launch web application') {
            steps {
                // Get some code from a GitHub repository
               sh 'docker run -d -p 8080:8080 --name tpottc tpott'

           }
        }
        stage('Lancement des tests web') {
            steps {
                // Get some code from a GitHub repository
                git branch: 'main', url: 'https://github.com/dmereaux/TPOTTWeb.git'

                // Run the build on a Unix agent. You must have Maven installed.
                sh 'mvn -Dmaven.test.failure.ignore=true clean install'

                // To run Maven on a Windows agent, use
                // bat 'mvn -Dmaven.test.failure.ignore=true clean package'
            }

            post {
                // If Maven was able to run the tests, even if some of the test
                // failed, record the test results and archive the jar file.
                success {
                    junit '**/target/surefire-reports/TEST-*.xml'
                }
            }
        } 
        stage('Prepare robotframework test environment') {
            steps {
                // Get some code from a GitHub repository
                git branch: 'main', url: 'https://github.com/dmereaux/TPOTTROBOT.git'

                sh '''python3 -m venv .venv
                source .venv/bin/activate
                pip3 install robotframework
                pip3 install robotframework-seleniumlibrary
                pip3 install robotframework-requests'''
  
            }
        }
        stage('Launch IHM test') {
            steps {
                sh returnStatus: true, script: 'robot -o web.xml  ./test/TPComplet.robot'
            }
            post {

                // If Maven was able to run the tests, even if some of the test
                // failed, record the test results and archive the jar file.
                always {
                    echo "ok"
                    robot archiveDirName: 'robot-plugin', outputPath: '.', overwriteXAxisLabel: '', passThreshold: 95.0, unstableThreshold: 90.0
                }                
            }
        }
        stage('Launch API test') {
            steps {
                sh returnStatus: true, script: 'robot -o api.xml ./test/rest.robot'
                sh returnStatus: true, script: 'rebot web.xml api.xml'
            }
            post {
                // If Maven was able to run the tests, even if some of the test
                // failed, record the test results and archive the jar file.
                always {
                    echo "ok"
                    robot archiveDirName: 'robot-plugin', outputPath: '.', overwriteXAxisLabel: '', passThreshold: 95.0, unstableThreshold: 90.0
                }                
            }
        }
    }
    post {
        always {

                // Clean up
                echo "delete docker container"
                sh returnStatus: true, script:'docker stop tpottc && docker rm tpottc'
         }

    }
}
