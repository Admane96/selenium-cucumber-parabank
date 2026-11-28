// Declarative Jenkins pipeline, equivalent to the GitHub Actions workflow.
// Requirements on the agent: JDK 21, Maven, Docker, Chrome.
// Plugins: Pipeline, Docker Pipeline, Allure Jenkins Plugin, Cucumber Reports (optional).
pipeline {
    agent any

    parameters {
        choice(name: 'BROWSER', choices: ['chrome', 'firefox'], description: 'Browser for UI tests')
        string(name: 'TAGS', defaultValue: 'not @wip', description: 'Cucumber tag expression, e.g. @smoke')
    }

    environment {
        BASE_URL = 'http://localhost:8080/parabank'
    }

    triggers {
        cron('H 6 * * 1-5') // every weekday morning
    }

    options {
        timestamps()
        timeout(time: 45, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {
        stage('Start ParaBank') {
            steps {
                sh 'docker compose up -d'
                sh '''
                  for i in $(seq 1 60); do
                    curl -sf "$BASE_URL/index.htm" > /dev/null && exit 0
                    sleep 5
                  done
                  exit 1
                '''
            }
        }
        stage('API tests') {
            steps {
                sh 'mvn -B -ntp test -Dsuite=testng-api.xml -Dbase.url=$BASE_URL'
            }
        }
        stage('UI tests') {
            steps {
                sh "mvn -B -ntp test -Dsuite=testng-ui.xml -Dbase.url=\$BASE_URL -Dbrowser=${params.BROWSER} -Dcucumber.filter.tags='${params.TAGS}'"
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            allure results: [[path: 'target/allure-results']]
            archiveArtifacts artifacts: 'target/cucumber-report/**', allowEmptyArchive: true
            sh 'docker compose down'
        }
    }
}
