package br.gov.pr.idr.infra.shared.storage;

import br.gov.pr.idr.domain.shared.tactical.exceptions.NotFoundException;
import br.gov.pr.idr.domain.shared.storage.StorageGateway;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.errors.ErrorResponseException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Set;

/**
 * Anexos no RustFS. A API acessa o storage pela rede interna e entrega os arquivos ao navegador;
 * o bucket fica privado e nunca é acessado direto pelo cliente.
 */
@Slf4j
@Component
public class RustFSStorageGateway implements StorageGateway {

    private static final Set<String> NOT_FOUND_CODES = Set.of("NoSuchKey", "NoSuchObject", "NotFound");

    private final MinioClient client;
    private final StorageProperties properties;

    public RustFSStorageGateway(final MinioClient client, final StorageProperties properties) {
        this.client = client;
        this.properties = properties;
    }

    /**
     * Só verifica o bucket. Ele é criado no console do RustFS, e a credencial da aplicação não tem
     * permissão para criar buckets. Falha aqui não impede a aplicação de subir.
     */
    @PostConstruct
    public void checkBucket() {
        try {
            final var exists = client.bucketExists(BucketExistsArgs.builder()
                    .bucket(properties.bucketName())
                    .build());
            if (!exists) {
                log.warn("Bucket do storage não encontrado: {}", properties.bucketName());
            }
        } catch (Exception e) {
            log.warn("Não foi possível verificar o bucket do storage: {}", properties.bucketName(), e);
        }
    }

    @Override
    public void store(final String key, final String contentType, final byte[] content) {
        try (final InputStream stream = new ByteArrayInputStream(content)) {
            client.putObject(PutObjectArgs.builder()
                    .bucket(properties.bucketName())
                    .object(key)
                    .stream(stream, content.length, -1L)
                    .contentType(contentType)
                    .build());
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao armazenar o arquivo no storage: " + key, e);
        }
    }

    @Override
    public byte[] retrieve(final String key) {
        try (final var response = client.getObject(GetObjectArgs.builder()
                .bucket(properties.bucketName())
                .object(key)
                .build())) {
            return response.readAllBytes();
        } catch (ErrorResponseException e) {
            if (NOT_FOUND_CODES.contains(e.errorResponse().code())) {
                throw NotFoundException.with("Arquivo não encontrado no storage: " + key);
            }
            throw new IllegalStateException("Falha ao recuperar o arquivo do storage: " + key, e);
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao recuperar o arquivo do storage: " + key, e);
        }
    }

    @Override
    public void delete(final String key) {
        try {
            client.removeObject(RemoveObjectArgs.builder()
                    .bucket(properties.bucketName())
                    .object(key)
                    .build());
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao remover o arquivo do storage: " + key, e);
        }
    }
}
