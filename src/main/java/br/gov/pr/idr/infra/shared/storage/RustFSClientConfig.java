package br.gov.pr.idr.infra.shared.storage;

import io.minio.MinioClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cliente S3 do RustFS. O RustFS é compatível com a API S3, então o SDK Java {@code io.minio}
 * é usado apenas como cliente S3 genérico; não há servidor MinIO.
 */
@Configuration
@EnableConfigurationProperties(StorageProperties.class)
public class RustFSClientConfig {

    @Bean
    public MinioClient rustfsClient(final StorageProperties properties) {
        return MinioClient.builder()
                .endpoint(properties.url())
                .credentials(properties.accessKey(), properties.secretKey())
                .build();
    }
}
