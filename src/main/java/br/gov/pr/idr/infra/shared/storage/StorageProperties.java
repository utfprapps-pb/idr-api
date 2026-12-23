package br.gov.pr.idr.infra.shared.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Conexão com o storage S3-compatível (RustFS). Um bucket por ambiente. */
@ConfigurationProperties(prefix = "storage")
public record StorageProperties(String url, String accessKey, String secretKey, String bucketName) {}
