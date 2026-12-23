pipeline {
    agent any

    environment {
        SPRING_PROFILES_ACTIVE="prod"
        POSTGRESQL_CRED = credentials('postgres-id')
        DB_JDBC_USER = "${POSTGRESQL_CRED_USR}"
        DB_JDBC_PASSWORD = "${POSTGRESQL_CRED_PSW}"
        SERVER_PORT=8500
        DATABASE_URL="jdbc:postgresql://postgresql:5432/idr"
        DATABASE_USERNAME="${POSTGRESQL_CRED_USR}"
        DATABASE_PASSWORD="${POSTGRESQL_CRED_PSW}"

        // Anexos no RustFS compartilhado (server-config/minio/docker-compose-rustfs.yml), pela rede docker "web".
        // Credencial = access key/secret key do usuario RustFS com acesso so a este bucket.
        RUSTFS_CRED = credentials('idr-rustfs-id')
        RUSTFS_URL="http://rustfs:9000"
        RUSTFS_BUCKET="idr"
        RUSTFS_ACCESS_KEY="${RUSTFS_CRED_USR}"
        RUSTFS_SECRET_KEY="${RUSTFS_CRED_PSW}"

        CORS_ALLOWED_ORIGINS="https://idr.app.pb.utfpr.edu.br"
    }

    stages {   
        stage('Docker Compose UP') {
            steps {
                sh 'docker compose build --pull && docker compose up -d'
            }
        }
    }
}
