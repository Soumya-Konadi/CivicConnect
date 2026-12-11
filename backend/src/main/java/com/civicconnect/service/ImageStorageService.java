package com.civicconnect.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.net.URI;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;

@Service
public class ImageStorageService {
    private static final String LOCAL_PROVIDER="local";
    private static final String R2_PROVIDER="r2";
    private static final long MAX_PRESIGNED_URL_TTL_SECONDS=604800;
    private final String provider;
    private final String bucket;
    private final Path uploadDir;
    private final Duration presignedUrlTtl;
    private final Optional<S3Client> s3Client;
    private final Optional<S3Presigner> s3Presigner;

    public ImageStorageService(
        @Value("${app.storage.provider:local}") String provider,
        @Value("${app.upload.dir:./uploads}") String uploadDir,
        @Value("${app.storage.r2.endpoint:}") String endpoint,
        @Value("${app.storage.r2.region:auto}") String region,
        @Value("${app.storage.r2.bucket:}") String bucket,
        @Value("${app.storage.r2.access-key-id:}") String accessKeyId,
        @Value("${app.storage.r2.secret-access-key:}") String secretAccessKey,
        @Value("${app.storage.r2.presigned-url-ttl-seconds:3600}") long presignedUrlTtlSeconds
    ) throws IOException {
        this.provider=provider.trim().toLowerCase(Locale.ROOT);
        this.bucket=bucket.trim();
        this.uploadDir=Paths.get(uploadDir).toAbsolutePath();
        if(presignedUrlTtlSeconds<1||presignedUrlTtlSeconds>MAX_PRESIGNED_URL_TTL_SECONDS){
            throw new IllegalArgumentException("R2 presigned URL lifetime must be between 1 second and 7 days");
        }
        this.presignedUrlTtl=Duration.ofSeconds(presignedUrlTtlSeconds);

        if(LOCAL_PROVIDER.equals(this.provider)){
            Files.createDirectories(this.uploadDir);
            this.s3Client=Optional.empty();
            this.s3Presigner=Optional.empty();
            return;
        }
        if(!R2_PROVIDER.equals(this.provider)){
            throw new IllegalArgumentException("APP_STORAGE_PROVIDER must be local or r2");
        }
        if(endpoint.isBlank()||this.bucket.isBlank()||accessKeyId.isBlank()||secretAccessKey.isBlank()){
            throw new IllegalStateException("R2 storage requires endpoint, bucket, access key ID, and secret access key");
        }
        URI endpointUri=URI.create(endpoint.trim());
        if(!"https".equalsIgnoreCase(endpointUri.getScheme())||endpointUri.getHost()==null||endpointUri.getUserInfo()!=null){
            throw new IllegalArgumentException("R2 endpoint must be an HTTPS URL without embedded credentials");
        }
        var credentials=StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKeyId,secretAccessKey));
        var s3Configuration=S3Configuration.builder().pathStyleAccessEnabled(true).build();
        this.s3Client=Optional.of(S3Client.builder()
            .endpointOverride(endpointUri)
            .region(Region.of(region))
            .credentialsProvider(credentials)
            .serviceConfiguration(s3Configuration)
            .build());
        this.s3Presigner=Optional.of(S3Presigner.builder()
            .endpointOverride(endpointUri)
            .region(Region.of(region))
            .credentialsProvider(credentials)
            .serviceConfiguration(s3Configuration)
            .build());
    }

    public String store(MultipartFile file,String fileName) throws IOException {
        try(var inputStream=file.getInputStream()){
            if(LOCAL_PROVIDER.equals(provider)){
                Files.copy(inputStream,uploadDir.resolve(fileName),StandardCopyOption.REPLACE_EXISTING);
            }else{
                PutObjectRequest request=PutObjectRequest.builder()
                    .bucket(bucket)
                    .key("uploads/"+fileName)
                    .contentType(file.getContentType())
                    .build();
                s3Client.orElseThrow().putObject(request,RequestBody.fromInputStream(inputStream,file.getSize()));
            }
        }
        return "/uploads/"+fileName;
    }

    public String deliveryUrl(String storedPath){
        if(storedPath==null||storedPath.isBlank()||!R2_PROVIDER.equals(provider)||!storedPath.startsWith("/uploads/")){
            return storedPath;
        }
        GetObjectRequest getObject=GetObjectRequest.builder().bucket(bucket).key(storedPath.substring(1)).build();
        GetObjectPresignRequest request=GetObjectPresignRequest.builder()
            .signatureDuration(presignedUrlTtl)
            .getObjectRequest(getObject)
            .build();
        return s3Presigner.orElseThrow().presignGetObject(request).url().toExternalForm();
    }

    @PreDestroy
    public void close(){
        s3Client.ifPresent(S3Client::close);
        s3Presigner.ifPresent(S3Presigner::close);
    }
}
