package com.example.tbd.services;

import java.net.URI;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

/**
 * Object storage on Cloudflare R2, which speaks the S3 API - the only reason the AWS S3 SDK is
 * still a dependency now that nothing else here runs on AWS.
 */
@Service
public class S3Service {

    private S3Client s3Client;

    @Value("${r2.endpoint}")
    private String endpoint;

    @Value("${r2.bucket}")
    private String bucket;

    @Value("${r2.cdn}")
    private String cdn;

    @Value("${r2.access-key-id}")
    private String accessId;

    @Value("${r2.secret-key}")
    private String accessKey;

    /**
     * Built once at startup rather than per request. Every call used to construct a fresh client,
     * which re-did credential and endpoint resolution and opened a new connection pool for a
     * single upload. The client is immutable and thread-safe, so one is all that is needed.
     *
     * It is built here instead of as an injected bean because the old configuration published a
     * plain S3Client with no endpoint or credentials: it resolved the AWS default chain at
     * startup, and would refuse to start on a box with no AWS credentials on it.
     */
    @PostConstruct
    void connect(){
        this.s3Client = S3Client.builder()
                .endpointOverride(URI.create(this.endpoint))
                // R2 rejects real region names; "auto" is the literal value it expects.
                .region(Region.of("auto"))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(this.accessId, this.accessKey)))
                .build();
    }

    /**
     * Takes already-sanitized bytes rather than the raw upload, so there is no path that puts an
     * untouched file into the bucket - the only way to call this is with cleaned pixels.
     */
    public String addObject(Long objectId, byte[] image) throws S3Exception, AwsServiceException, SdkClientException {
        String key = "listing/" + objectId + "/" + UUID.randomUUID() + ImageSanitizer.OUTPUT_EXTENSION;
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(this.bucket)
                .key(key)
                .contentType(ImageSanitizer.OUTPUT_CONTENT_TYPE)
                .build();
        this.s3Client.putObject(request, RequestBody.fromBytes(image));
        return key;
    }

    /** Erasure: a deleted user's photos have to leave the bucket, not just the database. */
    public void deleteObject(String keyName){
        this.s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(this.bucket)
                .key(keyName)
                .build());
    }

    public String getExtension(String url){
        int index = url.lastIndexOf(".");
        return index == -1 ? "" : url.substring(index);
    }

    public String retrieveObject(String keyName){
        return this.cdn + "/" + keyName;
    }
}
